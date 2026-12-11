package uz.dokontop.app.data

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
import java.net.URLEncoder
import java.security.SecureRandom
import java.util.UUID

data class SupabaseStoreFetchResult(
    val stores: List<Store>,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

data class SupabaseCreateStoreResult(
    val store: Store? = null,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

data class SupabaseDealsFetchResult(
    val deals: List<RealDeal>,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

data class SupabaseReservationResult(
    val reservation: RealDealReservation? = null,
    val isSuccess: Boolean,
    val notificationSent: Boolean = false,
    val notificationChannel: String? = null,
    val errorMessage: String? = null
)

data class StoreOwnerContact(
    val storeId: String,
    val storeName: String,
    val ownerPhone: String?,
    val ownerTelegramChatId: String?,
    val isPartner: Boolean
)

data class SupabaseStoreDto(
    val id: String,
    val name: String,
    val storeType: String,
    val lat: Double,
    val lng: Double,
    val entranceLat: Double? = null,
    val entranceLng: Double? = null,
    val address: String = "",
    val landmark: String = "",
    val landmarkNote: String = "",
    val photoUrl: String? = null,
    val storefrontPhotoUrl: String? = null,
    val locationVerified: Boolean = false,
    val isDoorPinVerified: Boolean = false,
    val isOwnerVerified: Boolean = false,
    val hasVerifiedReceiptBadge: Boolean = false,
    val qualityRating: Double = 0.0,
    val priceRating: Double = 0.0,
    val avgResponseHours: Double = 0.0,
    val communicationRating: Double = 0.0,
    val reviewCount: Int = 0,
    val qrCodeId: String? = null,
    val osmId: String? = null,
    val status: String = "approved",
    val workingHours: String = "",
    val phone: String = "",
    val isOpen: Boolean = true,
    val ownerPhone: String? = null,
    val ownerTelegramChatId: String? = null,
    val isPartner: Boolean = false
)

object SupabaseStoreService {

    private val secureRandom = SecureRandom()

    private fun configuredCredentials(): Pair<String, String>? {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_KEY.trim()
        if (baseUrl.isBlank() || apiKey.isBlank() || baseUrl.contains("your_supabase")) {
            return null
        }
        return baseUrl to apiKey
    }

    suspend fun searchNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 1000,
        searchQuery: String? = null,
        filterTypes: List<String>? = null,
        sortBy: String = "distance"
    ): SupabaseStoreFetchResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseStoreFetchResult(
                stores = emptyList(),
                isSuccess = false,
                errorMessage = "Supabase kalitlari sozlanmagan"
            )

        var conn: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl/rest/v1/rpc/search_nearby_stores")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val payload = JSONObject().apply {
                put("user_lat", lat)
                put("user_lng", lng)
                put("radius_meters", radiusMeters)
                if (!searchQuery.isNullOrBlank()) {
                    put("search_query", searchQuery.trim())
                } else {
                    put("search_query", JSONObject.NULL)
                }
                if (!filterTypes.isNullOrEmpty()) {
                    put("filter_types", JSONArray(filterTypes))
                } else {
                    put("filter_types", JSONObject.NULL)
                }
                put("sort_by", sortBy)
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                return@withContext SupabaseStoreFetchResult(
                    stores = emptyList(),
                    isSuccess = false,
                    errorMessage = "HTTP $code: $body"
                )
            }

            val stores = parseStores(body, areaLabel)
            SupabaseStoreFetchResult(stores = stores, isSuccess = true)
        } catch (e: Exception) {
            SupabaseStoreFetchResult(
                stores = emptyList(),
                isSuccess = false,
                errorMessage = e.message ?: "Tarmoq xatosi"
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun getNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 1000
    ): SupabaseStoreFetchResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseStoreFetchResult(
                stores = emptyList(),
                isSuccess = false,
                errorMessage = "Supabase kalitlari sozlanmagan"
            )

        var conn: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl/rest/v1/rpc/get_nearby_stores")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val payload = JSONObject().apply {
                put("user_lat", lat)
                put("user_lng", lng)
                put("radius_meters", radiusMeters)
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                return@withContext SupabaseStoreFetchResult(
                    stores = emptyList(),
                    isSuccess = false,
                    errorMessage = "HTTP $code: $body"
                )
            }

            SupabaseStoreFetchResult(stores = parseStores(body, areaLabel), isSuccess = true)
        } catch (e: Exception) {
            SupabaseStoreFetchResult(
                stores = emptyList(),
                isSuccess = false,
                errorMessage = e.message ?: "Tarmoq xatosi"
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun fetchAdjacentStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 25
    ): SupabaseStoreFetchResult = searchNearbyStores(
        lat = lat,
        lng = lng,
        areaLabel = areaLabel,
        radiusMeters = radiusMeters,
        sortBy = "distance"
    )

    // ---------- REAL DEALS (Supabase `real_deals`) ----------

    suspend fun fetchActiveRealDeals(storeId: String? = null): SupabaseDealsFetchResult =
        withContext(Dispatchers.IO) {
            val (baseUrl, apiKey) = configuredCredentials()
                ?: return@withContext SupabaseDealsFetchResult(
                    deals = emptyList(),
                    isSuccess = false,
                    errorMessage = "Supabase kalitlari sozlanmagan"
                )

            val storeFilter = storeId?.trim()?.takeIf { it.isNotBlank() }?.let {
                "&store_id=eq.${URLEncoder.encode(it, "UTF-8")}"
            }.orEmpty()

            // Try joined select with stores first, fallback to select=* if FK relationship is absent
            val candidateUrls = listOf(
                "$baseUrl/rest/v1/real_deals?select=*,stores(name,address,owner_phone,owner_telegram_chat_id,is_partner)&is_active=eq.true&quantity_left=gt.0$storeFilter&order=created_at.desc",
                "$baseUrl/rest/v1/real_deals?select=*&is_active=eq.true&quantity_left=gt.0$storeFilter&order=created_at.desc"
            )

            var lastError: String? = null
            for (endpoint in candidateUrls) {
                var conn: HttpURLConnection? = null
                try {
                    val url = URL(endpoint)
                    conn = (url.openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 10000
                        setRequestProperty("apikey", apiKey)
                        setRequestProperty("Authorization", "Bearer $apiKey")
                        setRequestProperty("Accept", "application/json")
                    }
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val body = stream?.let { s ->
                        BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
                    }.orEmpty()

                    if (code in 200..299) {
                        val deals = parseRealDeals(body)
                            .filter { it.isActive && it.quantityLeft > 0 }
                        return@withContext SupabaseDealsFetchResult(deals = deals, isSuccess = true)
                    } else {
                        lastError = "HTTP $code: $body"
                    }
                } catch (e: Exception) {
                    lastError = e.message ?: "Tarmoq xatosi"
                } finally {
                    conn?.disconnect()
                }
            }

            SupabaseDealsFetchResult(
                deals = emptyList(),
                isSuccess = false,
                errorMessage = lastError ?: "Chegirmalarni yuklab bo'lmadi"
            )
        }

    suspend fun fetchStoreOwnerContact(storeId: String): StoreOwnerContact? = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext null
        val encodedId = URLEncoder.encode(storeId.trim(), "UTF-8")
        var conn: HttpURLConnection? = null
        try {
            val url = URL(
                "$baseUrl/rest/v1/stores?id=eq.$encodedId&select=id,name,owner_phone,owner_telegram_chat_id,is_partner&limit=1"
            )
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 8000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val arr = JSONArray(body)
            val obj = arr.optJSONObject(0) ?: return@withContext null
            StoreOwnerContact(
                storeId = obj.optString("id", storeId),
                storeName = obj.optCleanString("name").orEmpty(),
                ownerPhone = obj.optCleanString("owner_phone"),
                ownerTelegramChatId = obj.optCleanString("owner_telegram_chat_id"),
                isPartner = obj.optBoolean("is_partner", false)
            )
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    // ---------- DEAL RESERVATIONS (`deal_reservations` + `store_notifications`) ----------

    fun generateReservationCode(): String {
        val digits = 1000 + secureRandom.nextInt(9000)
        return "DT-$digits"
    }

    suspend fun reserveRealDeal(
        deal: RealDeal,
        store: Store?,
        buyerPhone: String,
        quantity: Int
    ): SupabaseReservationResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseReservationResult(
                isSuccess = false,
                errorMessage = "Supabase kalitlari sozlanmagan"
            )

        val cleanPhone = buyerPhone.trim()
        if (cleanPhone.length < 7) {
            return@withContext SupabaseReservationResult(
                isSuccess = false,
                errorMessage = "Iltimos, to'g'ri telefon raqamingizni kiriting"
            )
        }

        val safeQty = quantity.coerceIn(1, deal.quantityLeft.coerceAtLeast(1))
        val reservationCode = generateReservationCode()
        val totalPrice = (deal.dealPriceUzs * safeQty).coerceAtLeast(0)
        val savedAmount = (((deal.originalPriceUzs - deal.dealPriceUzs).coerceAtLeast(0)) * safeQty)

        // 1. Insert into `deal_reservations`
        val primaryReservationPayload = JSONObject().apply {
            put("deal_id", deal.id)
            put("store_id", deal.storeId)
            put("reservation_code", reservationCode)
            put("buyer_phone", cleanPhone)
            put("quantity", safeQty)
            put("total_price", totalPrice)
            put("status", "pending")
        }
        val minimalReservationPayload = JSONObject().apply {
            put("deal_id", deal.id)
            put("store_id", deal.storeId)
            put("reservation_code", reservationCode)
            put("buyer_phone", cleanPhone)
            put("quantity", safeQty)
        }

        val insertResponse = postJsonWithFallback(
            url = "$baseUrl/rest/v1/deal_reservations",
            apiKey = apiKey,
            payloads = listOf(primaryReservationPayload, minimalReservationPayload),
            preferRepresentation = true
        )

        if (!insertResponse.first) {
            return@withContext SupabaseReservationResult(
                isSuccess = false,
                errorMessage = insertResponse.second ?: "Bandlovni saqlab bo'lmadi"
            )
        }

        val insertedId = runCatching {
            val arr = JSONArray(insertResponse.second.orEmpty())
            arr.optJSONObject(0)?.optString("id").orEmpty()
        }.getOrDefault("")

        // 2. Best-effort decrement `quantity_left` on `real_deals`
        val nextQtyLeft = (deal.quantityLeft - safeQty).coerceAtLeast(0)
        patchRealDealQuantity(baseUrl, apiKey, deal.id, nextQtyLeft)

        // 3. Resolve owner contact and write to `store_notifications` if owner_telegram_chat_id or owner_phone exists
        val ownerTelegramChatId = store?.ownerTelegramChatId?.takeIf { it.isNotBlank() }
        val ownerPhone = store?.ownerPhone?.takeIf { it.isNotBlank() }
        val resolvedContact = if (ownerTelegramChatId != null || ownerPhone != null) {
            StoreOwnerContact(
                storeId = deal.storeId,
                storeName = store.name,
                ownerPhone = ownerPhone,
                ownerTelegramChatId = ownerTelegramChatId,
                isPartner = store.isPartner
            )
        } else {
            fetchStoreOwnerContact(deal.storeId)
        }

        val tgChatId = resolvedContact?.ownerTelegramChatId?.takeIf { it.isNotBlank() }
        val ownerPhoneVal = resolvedContact?.ownerPhone?.takeIf { it.isNotBlank() }
        var notificationSent = false
        var notificationChannel: String? = null

        if (tgChatId != null || ownerPhoneVal != null) {
            val channel = if (tgChatId != null) "telegram" else "sms"
            val recipient = tgChatId ?: ownerPhoneVal.orEmpty()
            val messageText = "Yangi bandlov ($reservationCode): ${deal.title} × $safeQty ${deal.unit}. Xaridor tel: $cleanPhone"
            val metaPayload = JSONObject().apply {
                put("reservation_code", reservationCode)
                put("deal_id", deal.id)
                put("deal_title", deal.title)
                put("quantity", safeQty)
                put("total_price", totalPrice)
                put("buyer_phone", cleanPhone)
                if (tgChatId != null) put("owner_telegram_chat_id", tgChatId)
                if (ownerPhoneVal != null) put("owner_phone", ownerPhoneVal)
            }

            val fullNotifPayload = JSONObject().apply {
                put("store_id", deal.storeId)
                put("event_type", "reservation")
                put("channel", channel)
                put("recipient", recipient)
                put("message", messageText)
                put("payload", metaPayload)
                put("status", "pending")
            }
            val compactNotifPayload = JSONObject().apply {
                put("store_id", deal.storeId)
                put("event_type", "reservation")
                put("channel", channel)
                put("message", messageText)
            }

            val notifRes = postJsonWithFallback(
                url = "$baseUrl/rest/v1/store_notifications",
                apiKey = apiKey,
                payloads = listOf(fullNotifPayload, compactNotifPayload),
                preferRepresentation = false
            )
            notificationSent = notifRes.first
            if (notificationSent) {
                notificationChannel = channel
            }
        }

        val resolvedStoreName = store?.fullTitle
            ?: resolvedContact?.storeName?.takeIf { it.isNotBlank() }
            ?: deal.storeName.ifBlank { "Do'kon" }

        val reservation = RealDealReservation(
            id = insertedId,
            reservationCode = reservationCode,
            dealId = deal.id,
            storeId = deal.storeId,
            storeName = resolvedStoreName,
            dealTitle = deal.title,
            buyerPhone = cleanPhone,
            quantity = safeQty,
            totalPriceUzs = totalPrice,
            savedAmountUzs = savedAmount,
            status = "pending",
            notificationChannel = notificationChannel
        )

        SupabaseReservationResult(
            reservation = reservation,
            isSuccess = true,
            notificationSent = notificationSent,
            notificationChannel = notificationChannel
        )
    }

    // ---------- AI SEARCH SIGNALS (`ai_search_signals`) ----------

    suspend fun logAiSearchSignal(
        query: String,
        userLat: Double,
        userLng: Double,
        radiusMeters: Int,
        areaLabel: String,
        matchedStoreIds: List<String>,
        aiSummary: String
    ): Boolean = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext false

        val fullPayload = JSONObject().apply {
            put("query_text", query.trim())
            put("source_platform", "android")
            put("user_lat", userLat)
            put("user_lng", userLng)
            put("radius_meters", radiusMeters)
            put("area_label", areaLabel)
            put("matched_store_ids", JSONArray(matchedStoreIds))
            put("matched_count", matchedStoreIds.size)
            put("ai_summary", aiSummary)
        }
        val compactPayload = JSONObject().apply {
            put("query_text", query.trim())
            put("source_platform", "android")
            put("user_lat", userLat)
            put("user_lng", userLng)
            put("radius_meters", radiusMeters)
            put("matched_store_ids", JSONArray(matchedStoreIds))
        }
        val minimalPayload = JSONObject().apply {
            put("query", query.trim())
            put("source_platform", "android")
            put("user_lat", userLat)
            put("user_lng", userLng)
            put("radius_meters", radiusMeters)
        }

        postJsonWithFallback(
            url = "$baseUrl/rest/v1/ai_search_signals",
            apiKey = apiKey,
            payloads = listOf(fullPayload, compactPayload, minimalPayload),
            preferRepresentation = false
        ).first
    }

    // ---------- CREATE STORE & UPLOAD PHOTO ----------

    suspend fun createStore(
        name: String,
        storeTypeCode: String,
        lat: Double,
        lng: Double,
        entranceLat: Double = lat,
        entranceLng: Double = lng,
        address: String,
        landmark: String,
        landmarkNote: String = landmark,
        areaLabel: String,
        submittedBy: String? = null,
        photoUrl: String? = null
    ): SupabaseCreateStoreResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseCreateStoreResult(
                isSuccess = false,
                errorMessage = "Supabase kalitlari sozlanmagan"
            )

        var conn: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl/rest/v1/stores")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
                setRequestProperty("Prefer", "return=representation")
            }

            val cleanLandmarkNote = landmarkNote.trim().ifBlank { landmark.trim() }
            val payload = JSONObject().apply {
                put("name", name.trim())
                put("store_type", StoreType.fromCodeOrLabel(storeTypeCode).code)
                put("lat", lat)
                put("lng", lng)
                put("entrance_lat", entranceLat)
                put("entrance_lng", entranceLng)
                put("address", address.trim())
                put("landmark", cleanLandmarkNote)
                put("landmark_note", cleanLandmarkNote)
                put("status", "pending")
                put("is_door_pin_verified", true)
                put("location_verified", true)
                if (!submittedBy.isNullOrBlank()) put("submitted_by", submittedBy.trim())
                if (!photoUrl.isNullOrBlank()) put("storefront_photo_url", photoUrl.trim())
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                return@withContext SupabaseCreateStoreResult(
                    isSuccess = false,
                    errorMessage = "HTTP $code: $body"
                )
            }

            val created = parseStores(body, areaLabel).firstOrNull()
            SupabaseCreateStoreResult(store = created, isSuccess = true)
        } catch (e: Exception) {
            SupabaseCreateStoreResult(
                isSuccess = false,
                errorMessage = e.message ?: "Tarmoq xatosi"
            )
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun uploadStorePhoto(jpegBytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext Result.failure(IllegalStateException("Supabase kalitlari sozlanmagan"))

        if (jpegBytes.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Rasm ma'lumoti bo'sh"))
        }

        val fileName = "store_${UUID.randomUUID()}.jpg"
        var conn: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl/storage/v1/object/store-photos/$fileName")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12000
                readTimeout = 20000
                doOutput = true
                setFixedLengthStreamingMode(jpegBytes.size)
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "image/jpeg")
            }

            conn.outputStream.use { out ->
                out.write(jpegBytes)
                out.flush()
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()

            if (code in 200..299) {
                Result.success("$baseUrl/storage/v1/object/public/store-photos/$fileName")
            } else {
                Result.failure(IllegalStateException("Rasm yuklash xatosi (HTTP $code): $body"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    // ---------- INTERNAL HTTP HELPERS ----------

    private fun postJsonWithFallback(
        url: String,
        apiKey: String,
        payloads: List<JSONObject>,
        preferRepresentation: Boolean
    ): Pair<Boolean, String?> {
        var lastError: String? = null
        for (payload in payloads) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 10000
                    doOutput = true
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer $apiKey")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    if (preferRepresentation) {
                        setRequestProperty("Prefer", "return=representation")
                    }
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val body = stream?.let { s ->
                    BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
                }.orEmpty()

                if (code in 200..299) {
                    return true to body
                }
                lastError = "HTTP $code: $body"
            } catch (e: Exception) {
                lastError = e.message ?: "Tarmoq xatosi"
            } finally {
                conn?.disconnect()
            }
        }
        return false to lastError
    }

    private fun patchRealDealQuantity(
        baseUrl: String,
        apiKey: String,
        dealId: String,
        nextQuantityLeft: Int
    ) {
        var conn: HttpURLConnection? = null
        try {
            val encodedId = URLEncoder.encode(dealId, "UTF-8")
            val url = URL("$baseUrl/rest/v1/real_deals?id=eq.$encodedId")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                connectTimeout = 6000
                readTimeout = 8000
                doOutput = true
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Prefer", "return=minimal")
            }
            val payload = JSONObject().put("quantity_left", nextQuantityLeft)
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            conn.responseCode
        } catch (_: Exception) {
            // Best-effort update; reservation itself is already persisted
        } finally {
            conn?.disconnect()
        }
    }

    // ---------- JSON PARSING ----------

    private fun parseRealDeals(jsonBody: String): List<RealDeal> {
        val array = JSONArray(jsonBody)
        val result = mutableListOf<RealDeal>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optCleanString("id") ?: continue
            val storeId = obj.optCleanString("store_id") ?: continue
            val title = obj.optCleanString("title")
                ?: obj.optCleanString("product_name")
                ?: obj.optCleanString("name")
                ?: continue
            val isActive = if (obj.has("is_active") && !obj.isNull("is_active")) {
                obj.optBoolean("is_active", true)
            } else {
                true
            }
            val quantityLeft = obj.optInt("quantity_left", 0)
            if (!isActive || quantityLeft <= 0) continue

            val origPrice = obj.optFlexibleInt("original_price", "original_price_uzs", "old_price")
            val dealPrice = obj.optFlexibleInt("deal_price", "discount_price", "deal_price_uzs", "price")
            val rawDiscountPct = obj.optInt("discount_percent", 0)
            val computedPct = when {
                rawDiscountPct > 0 -> rawDiscountPct
                origPrice > dealPrice && origPrice > 0 ->
                    (((origPrice - dealPrice).toDouble() / origPrice.toDouble()) * 100.0).toInt()
                else -> 0
            }

            val joinedStore = obj.optJSONObject("stores")
            val storeName = joinedStore?.optCleanString("name")
                ?: obj.optCleanString("store_name")
                ?: ""

            result.add(
                RealDeal(
                    id = id,
                    storeId = storeId,
                    storeName = storeName,
                    title = title,
                    description = obj.optCleanString("description")
                        ?: obj.optCleanString("note")
                        ?: "",
                    category = obj.optCleanString("category").orEmpty(),
                    originalPriceUzs = origPrice,
                    dealPriceUzs = dealPrice,
                    discountPercent = computedPct,
                    quantityLeft = quantityLeft,
                    unit = obj.optCleanString("unit")
                        ?: obj.optCleanString("unit_label")
                        ?: "dona",
                    expiresAt = obj.optCleanString("expires_at")
                        ?: obj.optCleanString("expiry_date")
                        ?: obj.optCleanString("valid_until"),
                    imageUrl = obj.optCleanString("image_url")
                        ?: obj.optCleanString("photo_url"),
                    isActive = isActive,
                    createdAt = obj.optCleanString("created_at")
                )
            )
        }
        return result
    }

    private fun parseStores(jsonBody: String, areaLabel: String): List<Store> {
        val array = JSONArray(jsonBody)
        val result = mutableListOf<Store>()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val dto = parseStoreDto(obj) ?: continue
            result.add(dto.toStore(areaLabel))
        }
        return result
    }

    private fun parseStoreDto(obj: JSONObject): SupabaseStoreDto? {
        val id = obj.optString("id").trim()
        val name = obj.optString("name").trim()
        if (id.isBlank() || name.isBlank()) return null

        val rawLat = obj.optNullableDouble("lat")
        val rawLng = obj.optNullableDouble("lng")
        val entranceLat = obj.optNullableDouble("entrance_lat")
        val entranceLng = obj.optNullableDouble("entrance_lng")
        val resolvedLat = rawLat ?: entranceLat ?: 0.0
        val resolvedLng = rawLng ?: entranceLng ?: 0.0

        val storefrontPhoto = obj.optCleanString("storefront_photo_url")
        val legacyPhoto = obj.optCleanString("photo_url")
        val landmarkNote = obj.optCleanString("landmark_note").orEmpty()
        val legacyLandmark = obj.optCleanString("landmark").orEmpty()
        val isDoorPinVerified = obj.optBoolean("is_door_pin_verified", false)
        val locationVerified = if (obj.has("location_verified") && !obj.isNull("location_verified")) {
            obj.optBoolean("location_verified", isDoorPinVerified)
        } else {
            isDoorPinVerified
        }

        val ownerPhone = obj.optCleanString("owner_phone")
        val ownerTelegramChatId = obj.optCleanString("owner_telegram_chat_id")
        val isPartner = obj.optBoolean("is_partner", false)
        val phone = obj.optCleanString("phone").orEmpty()
        val workingHours = obj.optCleanString("working_hours").orEmpty()
        val isOpen = if (obj.has("is_open") && !obj.isNull("is_open")) {
            obj.optBoolean("is_open", true)
        } else {
            true
        }

        return SupabaseStoreDto(
            id = id,
            name = name,
            storeType = obj.optString("store_type", "market").lowercase(),
            lat = resolvedLat,
            lng = resolvedLng,
            entranceLat = entranceLat,
            entranceLng = entranceLng,
            address = obj.optCleanString("address").orEmpty(),
            landmark = legacyLandmark.ifBlank { landmarkNote },
            landmarkNote = landmarkNote.ifBlank { legacyLandmark },
            photoUrl = storefrontPhoto ?: legacyPhoto,
            storefrontPhotoUrl = storefrontPhoto ?: legacyPhoto,
            locationVerified = locationVerified,
            isDoorPinVerified = isDoorPinVerified,
            isOwnerVerified = obj.optBoolean("is_owner_verified", false),
            hasVerifiedReceiptBadge = obj.optBoolean("has_verified_receipt_badge", false),
            qualityRating = obj.optDouble("quality_rating", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            priceRating = obj.optDouble("price_rating", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            avgResponseHours = obj.optNullableDouble("avg_response_hours") ?: 0.0,
            communicationRating = obj.optDouble("communication_rating", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            reviewCount = obj.optInt("review_count", 0),
            qrCodeId = obj.optCleanString("qr_code_id"),
            osmId = obj.optCleanString("osm_id"),
            status = obj.optCleanString("status")?.lowercase() ?: "approved",
            workingHours = workingHours,
            phone = phone,
            isOpen = isOpen,
            ownerPhone = ownerPhone,
            ownerTelegramChatId = ownerTelegramChatId,
            isPartner = isPartner
        )
    }

    private fun SupabaseStoreDto.toStore(areaLabel: String): Store {
        val resolvedType = StoreType.fromCodeOrLabel(storeType)
        val resolvedLandmark = landmarkNote.ifBlank { landmark }
        val resolvedPhoto = storefrontPhotoUrl?.takeIf { it.isNotBlank() }
            ?: photoUrl?.takeIf { it.isNotBlank() }
        val branch = address.ifBlank { resolvedLandmark }
        return Store(
            id = id,
            name = name,
            branch = branch,
            district = areaLabel,
            lat = lat,
            lng = lng,
            entranceLat = entranceLat,
            entranceLng = entranceLng,
            baseQualityRating = qualityRating,
            basePriceRating = priceRating,
            qualityVotesCount = reviewCount,
            priceVotesCount = reviewCount,
            fastControlCount = 0,
            storeType = resolvedType.labelUz,
            workingHours = workingHours,
            phone = phone.ifBlank { ownerPhone.orEmpty() },
            isOpen = isOpen,
            avgResponseHours = avgResponseHours,
            storeTypeCode = resolvedType.code,
            address = address,
            landmark = resolvedLandmark,
            landmarkNote = resolvedLandmark,
            photoUrl = resolvedPhoto,
            storefrontPhotoUrl = resolvedPhoto,
            communicationRating = communicationRating,
            isDoorPinVerified = isDoorPinVerified,
            locationVerified = locationVerified,
            isOwnerVerified = isOwnerVerified,
            hasVerifiedReceiptBadge = hasVerifiedReceiptBadge,
            qrCodeId = qrCodeId,
            osmId = osmId,
            status = status,
            isFromSupabase = true,
            ownerPhone = ownerPhone,
            ownerTelegramChatId = ownerTelegramChatId,
            isPartner = isPartner
        )
    }

    private fun JSONObject.optCleanString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key, "").trim().ifBlank { null }
    }

    private fun JSONObject.optNullableDouble(key: String): Double? {
        if (!has(key) || isNull(key)) return null
        val value = optDouble(key, Double.NaN)
        return if (value.isNaN()) null else value
    }

    private fun JSONObject.optFlexibleInt(vararg keys: String): Int {
        for (key in keys) {
            if (has(key) && !isNull(key)) {
                val dbl = optDouble(key, Double.NaN)
                if (!dbl.isNaN()) return dbl.toInt()
            }
        }
        return 0
    }
}
