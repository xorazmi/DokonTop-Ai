package uz.dokontop.app.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GeminiAiService {

    private const val TAG = "GeminiAiService"

    // Prioritized active fast Gemini Flash model IDs (newest / active first; no deprecated gemini-2.5-flash)
    private val PREFERRED_FLASH_MODELS = listOf(
        "gemini-2.5-flash-lite",
        "gemini-3-flash-preview",
        "gemini-3.5-flash-lite",
        "gemini-3.8-flash",
        "gemini-flash-latest",
        "gemini-2.0-flash"
    )

    @Volatile
    private var cachedWorkingModel: String? = null

    private data class ModelAttemptResult(
        val httpCode: Int,
        val body: String,
        val isNetworkError: Boolean = false
    )

    suspend fun searchNearbyStoresWithAi(
        userQuery: String,
        storesInRadius: List<StoreComputedMetrics>,
        activeRealDeals: List<RealDeal>,
        radiusMeters: Int,
        areaLabel: String
    ): AiMapSearchResult = withContext(Dispatchers.IO) {
        val cleanQuery = userQuery.trim()
        if (cleanQuery.isBlank()) {
            return@withContext AiMapSearchResult(
                query = cleanQuery,
                summary = "",
                matches = emptyList(),
                isSuccess = false,
                errorMessage = "Qidiruv matnini kiriting."
            )
        }

        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isBlank() || apiKey == "GEMINI_API_KEY_DEFAULT_VALUE" || apiKey.contains("YOUR_", ignoreCase = true)) {
            Log.e(TAG, "GEMINI_API_KEY is not configured in BuildConfig.")
            return@withContext AiMapSearchResult(
                query = cleanQuery,
                summary = "",
                matches = emptyList(),
                isSuccess = false,
                errorMessage = "AI qidiruv hali sozlanmagan."
            )
        }

        if (storesInRadius.isEmpty()) {
            return@withContext AiMapSearchResult(
                query = cleanQuery,
                summary = "Tanlangan hudud va radiusda real do'konlar topilmadi.",
                matches = emptyList(),
                isSuccess = true
            )
        }

        val dealsByStore = activeRealDeals
            .filter { it.isActive && it.quantityLeft > 0 }
            .groupBy { it.storeId }

        val validStoreIds = storesInRadius.map { it.store.id }.toSet()

        // Cap context at 40 closest real stores so prompt stays fast and accurate
        val candidateStores = storesInRadius.take(40)
        val storesContextArray = JSONArray()
        candidateStores.forEach { metric ->
            val store = metric.store
            val storeDeals = dealsByStore[store.id].orEmpty()
            val dealsArr = JSONArray()
            storeDeals.forEach { d ->
                dealsArr.put(
                    JSONObject().apply {
                        put("title", d.title)
                        if (d.description.isNotBlank()) put("description", d.description)
                        if (d.category.isNotBlank()) put("category", d.category)
                        if (d.originalPriceUzs > 0) put("original_price_uzs", d.originalPriceUzs)
                        if (d.dealPriceUzs > 0) put("deal_price_uzs", d.dealPriceUzs)
                        if (d.effectiveDiscountPercent > 0) put("discount_percent", d.effectiveDiscountPercent)
                        put("quantity_left", d.quantityLeft)
                        put("unit", d.unit)
                        if (!d.expiresAt.isNullOrBlank()) put("expires_at", d.expiresAt)
                    }
                )
            }
            storesContextArray.put(
                JSONObject().apply {
                    put("store_id", store.id)
                    put("name", store.name)
                    put("store_type", store.storeType)
                    put("distance_m", metric.distanceMeters)
                    if (store.address.isNotBlank()) put("address", store.address)
                    if (store.effectiveLandmarkNote.isNotBlank()) put("landmark", store.effectiveLandmarkNote)
                    if (store.workingHours.isNotBlank()) put("working_hours", store.workingHours)
                    put("is_partner", store.isPartner)
                    put("is_from_supabase", store.isFromSupabase)
                    if (metric.effectiveQualityRating > 0.0 && store.qualityVotesCount > 0) {
                        put("quality_rating", metric.effectiveQualityRating)
                        put("review_count", store.qualityVotesCount)
                    }
                    if (dealsArr.length() > 0) {
                        put("real_deals", dealsArr)
                    }
                }
            )
        }

        val prompt = """
            You are DokonTop AI Smart Map Assistant in Uzbekistan.
            The user searched in natural language (Uzbek, Russian, or English):
            Query: "$cleanQuery"
            Area: "$areaLabel", Radius: ${radiusMeters}m.

            STRICT RULES:
            1. Use ONLY the real stores and real_deals JSON list below. NEVER invent stores, prices, discounts, ratings, or facts.
            2. Select between 1 and 5 best matching stores from the list (or 0 if truly none match the request).
            3. Respond in the SAME language as the user's query (Uzbek if Uzbek or unclear, Russian if Russian, English if English).
            4. For each selected store, write a concise 1-line "reason" (max 95 characters) explaining why it matches based strictly on real fields (distance, type, real_deals, landmark, partner status).
            5. Write a short "summary" (1-2 crisp sentences) summarizing the best options found.
            6. Return ONLY valid JSON matching this schema:
               {
                 "summary": "short helpful summary",
                 "matches": [
                   { "store_id": "exact store_id from input", "reason": "1-line grounded match reason" }
                 ]
               }

            REAL STORES IN RADIUS:
            $storesContextArray
        """.trimIndent()

        val requestBody = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                }
            )
        }.toString()

        // 1. Build ordered candidate model list starting with last cached working model
        val triedModels = mutableSetOf<String>()
        val initialModels = buildList {
            cachedWorkingModel?.let { add(it) }
            addAll(PREFERRED_FLASH_MODELS)
        }.distinct()

        var lastHttpCode = 0
        var sawNetworkError = false

        for (modelId in initialModels) {
            triedModels.add(modelId)
            val attempt = invokeGenerateContent(modelId, apiKey, requestBody)
            if (attempt.httpCode in 200..299) {
                val parsed = parseGeminiResponse(cleanQuery, attempt.body, validStoreIds)
                if (parsed.isSuccess) {
                    cachedWorkingModel = modelId
                    return@withContext parsed
                }
                Log.w(TAG, "Failed to parse response from model=$modelId")
                continue
            }

            lastHttpCode = attempt.httpCode
            if (attempt.isNetworkError) {
                sawNetworkError = true
                break
            }

            Log.w(TAG, "Model $modelId failed with HTTP ${attempt.httpCode}: ${attempt.body.take(400)}")

            // Stop retrying other models if key itself is invalid or quota is exceeded
            if (attempt.httpCode == 401 || attempt.httpCode == 429) {
                break
            }
            if (!shouldTryFallbackModel(attempt.httpCode, attempt.body)) {
                break
            }
        }

        // 2. Dynamic active model discovery fallback via v1beta/models if preferred models were unavailable
        if (!sawNetworkError && lastHttpCode != 401 && lastHttpCode != 429) {
            val discoveredModels = discoverActiveFlashModels(apiKey)
                .filterNot { it in triedModels }
                .take(4)

            for (modelId in discoveredModels) {
                val attempt = invokeGenerateContent(modelId, apiKey, requestBody)
                if (attempt.httpCode in 200..299) {
                    val parsed = parseGeminiResponse(cleanQuery, attempt.body, validStoreIds)
                    if (parsed.isSuccess) {
                        cachedWorkingModel = modelId
                        return@withContext parsed
                    }
                } else {
                    lastHttpCode = attempt.httpCode
                    if (attempt.isNetworkError) {
                        sawNetworkError = true
                        break
                    }
                    Log.w(TAG, "Discovered model $modelId failed with HTTP ${attempt.httpCode}: ${attempt.body.take(400)}")
                    if (attempt.httpCode == 401 || attempt.httpCode == 429) break
                }
            }
        }

        val friendlyUzError = when {
            sawNetworkError -> "Internet aloqasini tekshiring va qayta urinib ko'ring."
            lastHttpCode == 429 -> "AI xizmati vaqtincha band. Bir ozdan so'ng qayta urinib ko'ring."
            lastHttpCode == 401 || lastHttpCode == 403 -> "AI xizmati kalitini tekshiring yoki qayta urinib ko'ring."
            else -> "AI qidiruv vaqtincha ishlamayapti. Oddiy qidiruvdan foydalanishingiz mumkin."
        }

        AiMapSearchResult(
            query = cleanQuery,
            summary = "",
            matches = emptyList(),
            isSuccess = false,
            errorMessage = friendlyUzError
        )
    }

    private fun shouldTryFallbackModel(httpCode: Int, errorBody: String): Boolean {
        if (httpCode == 404 || httpCode == 400 || httpCode == 403 || httpCode == 503) {
            val lower = errorBody.lowercase()
            return httpCode == 404 ||
                httpCode == 503 ||
                lower.contains("model") ||
                lower.contains("not found") ||
                lower.contains("no longer available") ||
                lower.contains("deprecated") ||
                lower.contains("not supported")
        }
        return false
    }

    private fun invokeGenerateContent(
        modelId: String,
        apiKey: String,
        requestBody: String
    ): ModelAttemptResult {
        val normalizedModel = modelId.removePrefix("models/").trim()
        var conn: HttpURLConnection? = null
        return try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$normalizedModel:generateContent?key=$apiKey"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 9000
                readTimeout = 18000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(requestBody)
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()
            ModelAttemptResult(httpCode = code, body = body)
        } catch (e: Exception) {
            Log.e(TAG, "Network error calling model=$normalizedModel", e)
            ModelAttemptResult(httpCode = 0, body = e.message.orEmpty(), isNetworkError = true)
        } finally {
            conn?.disconnect()
        }
    }

    private fun discoverActiveFlashModels(apiKey: String): List<String> {
        var conn: HttpURLConnection? = null
        return try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "Model discovery HTTP $code")
                return emptyList()
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val modelsArr = JSONObject(body).optJSONArray("models") ?: return emptyList()
            val candidates = mutableListOf<String>()
            for (i in 0 until modelsArr.length()) {
                val item = modelsArr.optJSONObject(i) ?: continue
                val rawName = item.optString("name", "").removePrefix("models/").trim()
                if (rawName.isBlank()) continue
                val lower = rawName.lowercase()
                if (!lower.startsWith("gemini")) continue
                if (
                    lower.contains("embedding") ||
                    lower.contains("tts") ||
                    lower.contains("image") ||
                    lower.contains("audio") ||
                    lower.contains("vision") ||
                    lower.contains("aqa") ||
                    lower.contains("robotics") ||
                    lower.contains("computer-use") ||
                    lower.contains("live") ||
                    lower.contains("veo") ||
                    lower.contains("imagen")
                ) continue

                val methods = item.optJSONArray("supportedGenerationMethods") ?: continue
                var supportsGenerate = false
                for (m in 0 until methods.length()) {
                    if (methods.optString(m) == "generateContent") {
                        supportsGenerate = true
                        break
                    }
                }
                if (supportsGenerate) {
                    candidates.add(rawName)
                }
            }

            // Rank: flash models first, prefer newer versions, deprioritize deprecated 1.0/1.5/exp
            candidates.sortedByDescending { id ->
                val lower = id.lowercase()
                var score = 0
                if (lower.contains("flash")) score += 100
                if (lower.contains("flash-lite")) score += 20
                if (lower.contains("gemini-3") || lower.contains("gemini-4")) score += 60
                if (lower.contains("gemini-2.5")) score += 30
                if (lower.contains("gemini-2.0")) score += 20
                if (lower.contains("latest")) score += 15
                if (lower.contains("exp") || lower.contains("1.5") || lower.contains("1.0")) score -= 80
                score
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to discover active Gemini models", e)
            emptyList()
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseGeminiResponse(
        query: String,
        rawResponse: String,
        validStoreIds: Set<String>
    ): AiMapSearchResult {
        return try {
            val root = JSONObject(rawResponse)
            val candidates = root.optJSONArray("candidates")
            val text = candidates
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                ?.trim()
                .orEmpty()

            if (text.isBlank()) {
                Log.w(TAG, "Gemini returned empty text candidate.")
                return AiMapSearchResult(
                    query = query,
                    summary = "",
                    matches = emptyList(),
                    isSuccess = false,
                    errorMessage = "AI javob qaytarmadi. Qayta urinib ko'ring."
                )
            }

            val cleanedJson = text
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val parsed = JSONObject(cleanedJson)
            val summary = parsed.optString("summary", "").trim()
            val matchesArr = parsed.optJSONArray("matches") ?: JSONArray()
            val seenIds = mutableSetOf<String>()
            val matches = mutableListOf<AiStoreMatch>()

            for (i in 0 until matchesArr.length()) {
                if (matches.size >= 5) break
                val item = matchesArr.optJSONObject(i) ?: continue
                val storeId = item.optString("store_id", "").trim()
                val reason = item.optString("reason", "").trim()
                if (storeId in validStoreIds && seenIds.add(storeId) && reason.isNotBlank()) {
                    matches.add(
                        AiStoreMatch(
                            storeId = storeId,
                            reason = reason,
                            rank = matches.size + 1
                        )
                    )
                }
            }

            val finalSummary = summary.ifBlank {
                if (matches.isNotEmpty()) {
                    "${matches.size} ta mos do'kon saralandi."
                } else {
                    "So'rovingizga mos real do'kon topilmadi."
                }
            }

            AiMapSearchResult(
                query = query,
                summary = finalSummary,
                matches = matches,
                isSuccess = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing Gemini JSON response", e)
            AiMapSearchResult(
                query = query,
                summary = "",
                matches = emptyList(),
                isSuccess = false,
                errorMessage = "AI javobini o'qishda xatolik. Qayta urinib ko'ring."
            )
        }
    }

    // ---------- PHASE 2: REAL SELLER AI DEMAND RADAR ----------

    suspend fun analyzeSellerDemandRadar(
        store: Store,
        storeDeals: List<RealDeal>,
        storeReservations: List<RealDealReservation>,
        recentSearchSignals: List<AiSearchSignalRecord>
    ): SellerAiRadarReport = withContext(Dispatchers.IO) {
        val nowTimeLabel = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date())
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isBlank() || apiKey == "GEMINI_API_KEY_DEFAULT_VALUE" || apiKey.contains("YOUR_", ignoreCase = true)) {
            Log.e(TAG, "GEMINI_API_KEY is not configured in BuildConfig for Seller Radar.")
            return@withContext SellerAiRadarReport(
                demandInsights = emptyList(),
                pricingAdvice = "",
                actionSteps = emptyList(),
                analyzedDealsCount = storeDeals.size,
                analyzedReservationsCount = storeReservations.size,
                analyzedSignalsCount = recentSearchSignals.size,
                generatedAtLabel = nowTimeLabel,
                isSuccess = false,
                errorMessage = "AI tahlil hali sozlanmagan."
            )
        }

        val dealsJson = JSONArray()
        storeDeals.take(30).forEach { deal ->
            dealsJson.put(
                JSONObject().apply {
                    put("title", deal.title)
                    put("original_price_uzs", deal.originalPriceUzs)
                    put("deal_price_uzs", deal.dealPriceUzs)
                    put("discount_percent", deal.effectiveDiscountPercent)
                    put("quantity_left", deal.quantityLeft)
                    put("unit", deal.unit)
                    put("is_active", deal.isActive)
                    if (!deal.expiresAt.isNullOrBlank()) put("expires_at", deal.expiresAt)
                }
            )
        }

        val reservationsJson = JSONArray()
        storeReservations.take(40).forEach { res ->
            reservationsJson.put(
                JSONObject().apply {
                    put("code", res.reservationCode)
                    put("deal_title", res.dealTitle)
                    put("quantity", res.quantity)
                    put("total_price_uzs", res.totalPriceUzs)
                    put("status", res.status)
                }
            )
        }

        val signalsJson = JSONArray()
        recentSearchSignals.take(35).forEach { sig ->
            signalsJson.put(
                JSONObject().apply {
                    put("query_text", sig.queryText)
                    if (sig.areaLabel.isNotBlank()) put("area_label", sig.areaLabel)
                    put("matched_count", sig.matchedCount)
                    if (!sig.createdAt.isNullOrBlank()) put("created_at", sig.createdAt)
                }
            )
        }

        val storeJson = JSONObject().apply {
            put("name", store.name)
            put("store_type", store.storeType)
            if (store.address.isNotBlank()) put("address", store.address)
            if (store.effectiveLandmarkNote.isNotBlank()) put("landmark", store.effectiveLandmarkNote)
            put("is_partner", store.isPartner)
        }

        val prompt = """
            You are DokonTop AI Business Advisor for a real retail shop owner in Uzbekistan.
            Analyze ONLY the real Supabase records below and respond strictly in concise, natural Uzbek (Latin script).

            STRICT RULES (ZERO HALLUCINATIONS):
            1. NEVER invent numbers, fake percentages, fake conversion rates, or imaginary products.
            2. If `recent_ai_search_signals` is empty (`[]`), `demand_insights` MUST contain ONLY one item:
               "Hozircha hududda yetarli AI qidiruv signali to'planmagan"
               Otherwise summarize 2-3 real shopper demand trends strictly seen in `recent_ai_search_signals`.
            3. `pricing_advice`: 1-2 short practical Uzbek sentences analyzing the store's real `store_deals` and `store_reservations` (if there are no deals yet, advise what kind of simple first real discount to launch based on store type).
            4. `action_steps`: 2 or 3 crisp, actionable steps for the next 24 hours (each max 110 characters).
            5. Return ONLY valid JSON matching this exact schema:
               {
                 "demand_insights": ["string"],
                 "pricing_advice": "string",
                 "action_steps": ["string", "string"]
               }

            STORE INFO:
            $storeJson

            STORE REAL DEALS (${storeDeals.size}):
            $dealsJson

            STORE REAL RESERVATIONS (${storeReservations.size}):
            $reservationsJson

            RECENT AI SEARCH SIGNALS (${recentSearchSignals.size}):
            $signalsJson
        """.trimIndent()

        val requestBody = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", prompt))
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.25)
                    put("responseMimeType", "application/json")
                }
            )
        }.toString()

        val triedModels = mutableSetOf<String>()
        val initialModels = buildList {
            cachedWorkingModel?.let { add(it) }
            addAll(PREFERRED_FLASH_MODELS)
        }.distinct()

        var lastHttpCode = 0
        var sawNetworkError = false

        for (modelId in initialModels) {
            triedModels.add(modelId)
            val attempt = invokeGenerateContent(modelId, apiKey, requestBody)
            if (attempt.httpCode in 200..299) {
                val parsed = parseSellerRadarResponse(
                    rawResponse = attempt.body,
                    dealsCount = storeDeals.size,
                    reservationsCount = storeReservations.size,
                    signalsCount = recentSearchSignals.size,
                    generatedAtLabel = nowTimeLabel
                )
                if (parsed.isSuccess) {
                    cachedWorkingModel = modelId
                    return@withContext parsed
                }
                Log.w(TAG, "Failed to parse seller radar response from model=$modelId")
                continue
            }

            lastHttpCode = attempt.httpCode
            if (attempt.isNetworkError) {
                sawNetworkError = true
                break
            }
            Log.w(TAG, "Seller radar model $modelId failed HTTP ${attempt.httpCode}: ${attempt.body.take(300)}")
            if (attempt.httpCode == 401 || attempt.httpCode == 429) break
            if (!shouldTryFallbackModel(attempt.httpCode, attempt.body)) break
        }

        if (!sawNetworkError && lastHttpCode != 401 && lastHttpCode != 429) {
            val discoveredModels = discoverActiveFlashModels(apiKey)
                .filterNot { it in triedModels }
                .take(4)

            for (modelId in discoveredModels) {
                val attempt = invokeGenerateContent(modelId, apiKey, requestBody)
                if (attempt.httpCode in 200..299) {
                    val parsed = parseSellerRadarResponse(
                        rawResponse = attempt.body,
                        dealsCount = storeDeals.size,
                        reservationsCount = storeReservations.size,
                        signalsCount = recentSearchSignals.size,
                        generatedAtLabel = nowTimeLabel
                    )
                    if (parsed.isSuccess) {
                        cachedWorkingModel = modelId
                        return@withContext parsed
                    }
                } else {
                    lastHttpCode = attempt.httpCode
                    if (attempt.isNetworkError) {
                        sawNetworkError = true
                        break
                    }
                    Log.w(TAG, "Discovered radar model $modelId failed HTTP ${attempt.httpCode}: ${attempt.body.take(300)}")
                    if (attempt.httpCode == 401 || attempt.httpCode == 429) break
                }
            }
        }

        val friendlyUzError = when {
            sawNetworkError -> "Internet aloqasini tekshiring va qayta urinib ko'ring."
            lastHttpCode == 429 -> "AI xizmati vaqtincha band. Bir ozdan so'ng qayta urinib ko'ring."
            lastHttpCode == 401 || lastHttpCode == 403 -> "AI xizmati sozlamasini tekshiring."
            else -> "AI tahlilini yaratib bo'lmadi. Birozdan so'ng qayta urinib ko'ring."
        }

        SellerAiRadarReport(
            demandInsights = emptyList(),
            pricingAdvice = "",
            actionSteps = emptyList(),
            analyzedDealsCount = storeDeals.size,
            analyzedReservationsCount = storeReservations.size,
            analyzedSignalsCount = recentSearchSignals.size,
            generatedAtLabel = nowTimeLabel,
            isSuccess = false,
            errorMessage = friendlyUzError
        )
    }

    private fun parseSellerRadarResponse(
        rawResponse: String,
        dealsCount: Int,
        reservationsCount: Int,
        signalsCount: Int,
        generatedAtLabel: String
    ): SellerAiRadarReport {
        return try {
            val root = JSONObject(rawResponse)
            val text = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                ?.trim()
                .orEmpty()

            if (text.isBlank()) {
                return SellerAiRadarReport(
                    demandInsights = emptyList(),
                    pricingAdvice = "",
                    actionSteps = emptyList(),
                    analyzedDealsCount = dealsCount,
                    analyzedReservationsCount = reservationsCount,
                    analyzedSignalsCount = signalsCount,
                    generatedAtLabel = generatedAtLabel,
                    isSuccess = false,
                    errorMessage = "AI javob qaytarmadi. Qayta urinib ko'ring."
                )
            }

            val cleanedJson = text
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val parsed = JSONObject(cleanedJson)

            val rawInsights = mutableListOf<String>()
            val insightsArr = parsed.optJSONArray("demand_insights")
            if (insightsArr != null) {
                for (i in 0 until insightsArr.length()) {
                    val line = insightsArr.optString(i, "").trim()
                    if (line.isNotBlank()) rawInsights.add(line)
                }
            } else {
                val singleInsight = parsed.optString("demand_insights", "").trim()
                if (singleInsight.isNotBlank()) rawInsights.add(singleInsight)
            }

            // Hard deterministic empty-signal guard so AI can never fabricate demand
            val finalInsights = if (signalsCount == 0) {
                listOf("Hozircha hududda yetarli AI qidiruv signali to'planmagan")
            } else {
                rawInsights.ifEmpty {
                    listOf("Hududda $signalsCount ta real qidiruv signali qayd etilgan.")
                }.take(4)
            }

            val pricingAdvice = parsed.optString("pricing_advice", "").trim().ifBlank {
                if (dealsCount == 0) {
                    "Hozircha faol chegirmalaringiz yo'q. Xaridorlarni jalb qilish uchun 1–2 ta asosiy mahsulotga qisqa muddatli real chegirma e'lon qilib ko'ring."
                } else {
                    "Mavjud $dealsCount ta chegirmangiz va $reservationsCount ta bandlov bo'yicha talab yuqori mahsulotlar qoldig'ini kuzatib boring."
                }
            }

            val actionSteps = mutableListOf<String>()
            val stepsArr = parsed.optJSONArray("action_steps")
            if (stepsArr != null) {
                for (i in 0 until stepsArr.length()) {
                    val step = stepsArr.optString(i, "").trim()
                    if (step.isNotBlank()) actionSteps.add(step)
                }
            }
            val finalSteps = actionSteps.take(3).ifEmpty {
                listOf(
                    "Bugun faol chegirmalar ro'yxatini ko'rib chiqing va muddati tugayotganlarini yangilang.",
                    "Kutilayotgan DT-kod bandlovlarini xaridorlarga o'z vaqtida topshiring."
                )
            }

            SellerAiRadarReport(
                demandInsights = finalInsights,
                pricingAdvice = pricingAdvice,
                actionSteps = finalSteps,
                analyzedDealsCount = dealsCount,
                analyzedReservationsCount = reservationsCount,
                analyzedSignalsCount = signalsCount,
                generatedAtLabel = generatedAtLabel,
                isSuccess = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing Seller AI Radar JSON", e)
            SellerAiRadarReport(
                demandInsights = emptyList(),
                pricingAdvice = "",
                actionSteps = emptyList(),
                analyzedDealsCount = dealsCount,
                analyzedReservationsCount = reservationsCount,
                analyzedSignalsCount = signalsCount,
                generatedAtLabel = generatedAtLabel,
                isSuccess = false,
                errorMessage = "AI tahlilini o'qishda xatolik. Qayta urinib ko'ring."
            )
        }
    }
}
