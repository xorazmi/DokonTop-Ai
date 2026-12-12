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
import java.net.URLEncoder
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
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

data class SupabaseReservationsFetchResult(
    val reservations: List<RealDealReservation>,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

data class SupabaseStoreClaimSubmitResult(
    val claim: StoreClaimRequest? = null,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

data class SupabaseStoreClaimListResult(
    val claims: List<StoreClaimRequest>,
    val isSuccess: Boolean,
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
    val ownerUserId: String? = null,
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

    private const val TAG = "SupabaseStoreService"
    private val secureRandom = SecureRandom()

    private fun authBearer(apiKey: String): String =
        SupabaseAuthService.currentAccessToken?.takeIf { it.isNotBlank() } ?: apiKey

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
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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
                        setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                        setRequestProperty("Accept", "application/json")
                    }
                    val code = conn.responseCode
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    val body = stream?.let { s ->
                        BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
                    }.orEmpty()

                    if (code in 200..299) {
                        val deals = parseRealDeals(body)
                            .filter { it.isActive && it.quantityLeft > 0 && it.isPublished }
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
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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

        val cleanPhone = normalizeUzPhoneNumber(buyerPhone)
        if (cleanPhone.filter { it.isDigit() }.length < 7) {
            return@withContext SupabaseReservationResult(
                isSuccess = false,
                errorMessage = "Iltimos, to'g'ri telefon raqamingizni kiriting"
            )
        }

        val safeQty = quantity.coerceIn(1, deal.quantityLeft.coerceAtLeast(1))
        var reservationCode = generateReservationCode()
        var totalPrice = (deal.dealPriceUzs * safeQty).coerceAtLeast(0)
        val savedAmount = (((deal.originalPriceUzs - deal.dealPriceUzs).coerceAtLeast(0)) * safeQty)
        var insertedId = ""
        var insertedCreatedAtEpochSec = System.currentTimeMillis() / 1000L

        // 1. Primary path: atomic RPC `reserve_deal_atomic` (stock safety + anti-spam guard)
        val atomicPayloads = listOf(
            JSONObject().apply {
                put("p_deal_id", deal.id)
                put("p_buyer_phone", cleanPhone)
                put("p_quantity", safeQty)
                put("p_reservation_code", reservationCode)
            },
            JSONObject().apply {
                put("p_deal_id", deal.id)
                put("p_buyer_phone", cleanPhone)
                put("p_quantity", safeQty)
            }
        )
        val atomicRes = callRpcWithSignatureFallback(
            baseUrl = baseUrl,
            apiKey = apiKey,
            rpcName = "reserve_deal_atomic",
            payloads = atomicPayloads
        )

        if (atomicRes.isSuccess) {
            val parsedObj = extractRpcResultObject(atomicRes.body)
            if (parsedObj != null) {
                if (parsedObj.has("success") && !parsedObj.optBoolean("success", true)) {
                    val rawErr = parsedObj.optCleanString("error") ?: parsedObj.optCleanString("message").orEmpty()
                    Log.w(TAG, "reserve_deal_atomic rejected: $rawErr")
                    return@withContext SupabaseReservationResult(
                        isSuccess = false,
                        errorMessage = mapRpcErrorToUzbek(rawErr, defaultMsg = "Bandlovni rasmiylashtirib bo'lmadi.")
                    )
                }
                insertedId = parsedObj.optCleanString("reservation_id")
                    ?: parsedObj.optCleanString("id")
                    ?: insertedId
                reservationCode = parsedObj.optCleanString("reservation_code")
                    ?: parsedObj.optCleanString("code")
                    ?: reservationCode
                val rpcTotal = parsedObj.optFlexibleInt("total_price", "total_price_uzs")
                if (rpcTotal > 0) totalPrice = rpcTotal
                insertedCreatedAtEpochSec = parseIsoTimestampToEpochSec(parsedObj.optCleanString("created_at"))
                    ?: insertedCreatedAtEpochSec
            }
        } else if (!atomicRes.isFunctionNotFound) {
            Log.w(TAG, "reserve_deal_atomic failed (HTTP ${atomicRes.httpCode}): ${atomicRes.body.take(300)}")
            return@withContext SupabaseReservationResult(
                isSuccess = false,
                errorMessage = mapRpcErrorToUzbek(
                    atomicRes.body,
                    defaultMsg = "Bandlovni rasmiylashtirib bo'lmadi. Birozdan so'ng qayta urinib ko'ring."
                )
            )
        } else {
            // Fallback ONLY if `reserve_deal_atomic` RPC is not deployed on the server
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
                Log.w(TAG, "reserveRealDeal fallback insert failed: ${insertResponse.second}")
                return@withContext SupabaseReservationResult(
                    isSuccess = false,
                    errorMessage = "Bandlovni saqlab bo'lmadi. Qayta urinib ko'ring."
                )
            }

            val insertedObj = runCatching {
                JSONArray(insertResponse.second.orEmpty()).optJSONObject(0)
            }.getOrNull()
            insertedId = insertedObj?.optCleanString("id").orEmpty()
            insertedCreatedAtEpochSec = parseIsoTimestampToEpochSec(insertedObj?.optCleanString("created_at"))
                ?: insertedCreatedAtEpochSec

            // Best-effort decrement `quantity_left` on `real_deals`
            val nextQtyLeft = (deal.quantityLeft - safeQty).coerceAtLeast(0)
            patchRealDealQuantity(baseUrl, apiKey, deal.id, nextQtyLeft)
        }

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
            notificationChannel = notificationChannel,
            createdAtEpochSec = insertedCreatedAtEpochSec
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
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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

    suspend fun uploadStorePhoto(
        jpegBytes: ByteArray,
        filePrefix: String = "store"
    ): Result<String> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext Result.failure(IllegalStateException("Supabase kalitlari sozlanmagan"))

        if (jpegBytes.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Rasm ma'lumoti bo'sh"))
        }

        val safePrefix = filePrefix.filter { it.isLetterOrDigit() || it == '_' }.ifBlank { "store" }
        val fileName = "${safePrefix}_${UUID.randomUUID()}.jpg"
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
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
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

    // ---------- PHASE 2: SELLER LINKING, DEAL MANAGEMENT, RESERVATIONS & AI SIGNALS ----------

    suspend fun searchApprovedStores(query: String = "", limit: Int = 30): List<Store> =
        withContext(Dispatchers.IO) {
            val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext emptyList()
            val clean = query.trim()
            val nameFilter = if (clean.isNotBlank()) {
                "&name=ilike.*${URLEncoder.encode(clean, "UTF-8")}*"
            } else {
                ""
            }
            val endpoint = "$baseUrl/rest/v1/stores?status=eq.approved$nameFilter&order=name.asc&limit=$limit"
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) {
                    Log.w(TAG, "searchApprovedStores HTTP ${conn.responseCode}")
                    return@withContext emptyList()
                }
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                parseStores(body, "")
            } catch (e: Exception) {
                Log.e(TAG, "searchApprovedStores failed", e)
                emptyList()
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun fetchStoreById(storeId: String): Store? = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext null
        val encodedId = URLEncoder.encode(storeId.trim(), "UTF-8")
        var conn: HttpURLConnection? = null
        try {
            conn = (URL("$baseUrl/rest/v1/stores?id=eq.$encodedId&limit=1").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            parseStores(body, "").firstOrNull()
        } catch (e: Exception) {
            Log.e(TAG, "fetchStoreById failed", e)
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun linkStoreToOwner(
        storeId: String,
        ownerUserId: String,
        ownerPhone: String,
        ownerTelegramChatId: String?
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val cleanPhone = normalizeUzPhoneNumber(ownerPhone)
        if (cleanPhone.filter { it.isDigit() }.length < 7) {
            return@withContext false to "To'g'ri aloqa telefon raqamini kiriting."
        }
        val cleanTg = ownerTelegramChatId?.trim()?.takeIf { it.isNotBlank() }
        val encodedId = URLEncoder.encode(storeId.trim(), "UTF-8")

        val fullPayload = JSONObject().apply {
            put("owner_user_id", ownerUserId)
            put("owner_phone", cleanPhone)
            if (cleanTg != null) put("owner_telegram_chat_id", cleanTg)
            put("is_partner", true)
            put("is_owner_verified", true)
        }
        val compactPayload = JSONObject().apply {
            put("owner_user_id", ownerUserId)
            put("owner_phone", cleanPhone)
            if (cleanTg != null) put("owner_telegram_chat_id", cleanTg)
            put("is_partner", true)
        }
        val minimalPayload = JSONObject().apply {
            put("owner_phone", cleanPhone)
            if (cleanTg != null) put("owner_telegram_chat_id", cleanTg)
            put("is_partner", true)
        }

        val patched = patchJsonWithFallback(
            url = "$baseUrl/rest/v1/stores?id=eq.$encodedId",
            apiKey = apiKey,
            payloads = listOf(fullPayload, compactPayload, minimalPayload)
        )
        if (!patched.first) {
            Log.w(TAG, "linkStoreToOwner failed: ${patched.second}")
            return@withContext false to "Do'konni bog'lashda xatolik yuz berdi. Qayta urinib ko'ring."
        }
        true to null
    }

    // ---------- STORE OWNERSHIP VERIFICATION (`store_claim_requests` + verified `stores`) ----------

    suspend fun fetchMyVerifiedStore(userId: String): Store? = withContext(Dispatchers.IO) {
        val cleanUserId = userId.trim()
        if (cleanUserId.isBlank()) return@withContext null
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext null
        val encodedUserId = URLEncoder.encode(cleanUserId, "UTF-8")
        var conn: HttpURLConnection? = null
        try {
            val endpoint = "$baseUrl/rest/v1/stores?owner_user_id=eq.$encodedUserId&is_owner_verified=eq.true&limit=1"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) {
                Log.w(TAG, "fetchMyVerifiedStore HTTP ${conn.responseCode}")
                return@withContext null
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            parseStores(body, "").firstOrNull()
        } catch (e: Exception) {
            Log.e(TAG, "fetchMyVerifiedStore failed", e)
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun fetchMyStoreClaimRequests(userId: String): SupabaseStoreClaimListResult =
        withContext(Dispatchers.IO) {
            val cleanUserId = userId.trim()
            if (cleanUserId.isBlank()) {
                return@withContext SupabaseStoreClaimListResult(emptyList(), isSuccess = true)
            }
            val (baseUrl, apiKey) = configuredCredentials()
                ?: return@withContext SupabaseStoreClaimListResult(
                    claims = emptyList(),
                    isSuccess = false,
                    errorMessage = "Server sozlamalari topilmadi."
                )

            val encodedUserId = URLEncoder.encode(cleanUserId, "UTF-8")
            val endpoints = listOf(
                "$baseUrl/rest/v1/store_claim_requests?user_id=eq.$encodedUserId&status=in.(pending,rejected)&select=*,stores(name)&order=created_at.desc&limit=20",
                "$baseUrl/rest/v1/store_claim_requests?user_id=eq.$encodedUserId&status=in.(pending,rejected)&select=*&order=created_at.desc&limit=20",
                "$baseUrl/rest/v1/store_claim_requests?user_id=eq.$encodedUserId&select=*,stores(name)&order=created_at.desc&limit=20",
                "$baseUrl/rest/v1/store_claim_requests?user_id=eq.$encodedUserId&select=*&order=created_at.desc&limit=20"
            )

            for (endpoint in endpoints) {
                var conn: HttpURLConnection? = null
                try {
                    conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 10000
                        setRequestProperty("apikey", apiKey)
                        setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                        setRequestProperty("Accept", "application/json")
                    }
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        Log.w(TAG, "fetchMyStoreClaimRequests HTTP $code")
                        continue
                    }
                    val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    val parsed = parseStoreClaimRequests(body)
                        .filter { it.isPending || it.isRejected }
                    return@withContext SupabaseStoreClaimListResult(claims = parsed, isSuccess = true)
                } catch (e: Exception) {
                    Log.w(TAG, "fetchMyStoreClaimRequests attempt failed: ${e.message}")
                } finally {
                    conn?.disconnect()
                }
            }

            SupabaseStoreClaimListResult(
                claims = emptyList(),
                isSuccess = false,
                errorMessage = "Ariza holatini yuklab bo'lmadi. Internet aloqasini tekshiring."
            )
        }

    suspend fun submitStoreClaimRequest(
        storeId: String,
        storeName: String,
        userId: String,
        ownerPhone: String,
        ownerTelegramChatId: String?,
        proofPhotoBytes: ByteArray?,
        proofNote: String = ""
    ): SupabaseStoreClaimSubmitResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseStoreClaimSubmitResult(
                isSuccess = false,
                errorMessage = "Server sozlamalari topilmadi."
            )

        val cleanUserId = userId.trim()
        val cleanStoreId = storeId.trim()
        val cleanStoreName = storeName.trim()
        if (cleanUserId.isBlank() || cleanStoreId.isBlank()) {
            return@withContext SupabaseStoreClaimSubmitResult(
                isSuccess = false,
                errorMessage = "Do'kon yoki foydalanuvchi ma'lumoti topilmadi."
            )
        }

        val cleanPhone = normalizeUzPhoneNumber(ownerPhone)
        if (cleanPhone.filter { it.isDigit() }.length < 7) {
            return@withContext SupabaseStoreClaimSubmitResult(
                isSuccess = false,
                errorMessage = "To'g'ri telefon raqamini kiriting."
            )
        }

        var uploadedProofUrl: String? = null
        if (proofPhotoBytes != null && proofPhotoBytes.isNotEmpty()) {
            val uploadResult = uploadStorePhoto(proofPhotoBytes, filePrefix = "claim")
            uploadedProofUrl = uploadResult.getOrElse { err ->
                Log.w(TAG, "submitStoreClaimRequest photo upload failed: ${err.message}")
                return@withContext SupabaseStoreClaimSubmitResult(
                    isSuccess = false,
                    errorMessage = "Isbot rasmini yuklab bo'lmadi. Internet aloqasini tekshiring."
                )
            }
        }

        val cleanTg = ownerTelegramChatId?.trim()?.takeIf { it.isNotBlank() }
        val cleanNote = proofNote.trim()

        val fullPayload = JSONObject().apply {
            put("store_id", cleanStoreId)
            if (cleanStoreName.isNotBlank()) put("store_name", cleanStoreName)
            put("user_id", cleanUserId)
            put("owner_phone", cleanPhone)
            if (cleanTg != null) put("owner_telegram_chat_id", cleanTg)
            if (uploadedProofUrl != null) put("proof_photo_url", uploadedProofUrl)
            if (cleanNote.isNotBlank()) put("proof_note", cleanNote)
            put("status", "pending")
        }
        val withoutStoreNamePayload = JSONObject().apply {
            put("store_id", cleanStoreId)
            put("user_id", cleanUserId)
            put("owner_phone", cleanPhone)
            if (cleanTg != null) put("owner_telegram_chat_id", cleanTg)
            if (uploadedProofUrl != null) put("proof_photo_url", uploadedProofUrl)
            if (cleanNote.isNotBlank()) put("proof_note", cleanNote)
            put("status", "pending")
        }
        val minimalPayload = JSONObject().apply {
            put("store_id", cleanStoreId)
            put("user_id", cleanUserId)
            put("owner_phone", cleanPhone)
            if (uploadedProofUrl != null) put("proof_photo_url", uploadedProofUrl)
            put("status", "pending")
        }

        val response = postJsonWithFallback(
            url = "$baseUrl/rest/v1/store_claim_requests",
            apiKey = apiKey,
            payloads = listOf(fullPayload, withoutStoreNamePayload, minimalPayload),
            preferRepresentation = true
        )

        if (!response.first) {
            val rawErr = response.second.orEmpty()
            Log.w(TAG, "submitStoreClaimRequest failed: ${rawErr.take(350)}")
            val userMsg = when {
                rawErr.contains("23505") || rawErr.contains("409") || rawErr.contains("duplicate", ignoreCase = true) ->
                    "Ushbu do'kon uchun arizangiz allaqachon yuborilgan."
                else -> "Arizani yuborishda xatolik yuz berdi. Qayta urinib ko'ring."
            }
            return@withContext SupabaseStoreClaimSubmitResult(
                isSuccess = false,
                errorMessage = userMsg
            )
        }

        val created = runCatching {
            parseStoreClaimRequests(response.second.orEmpty()).firstOrNull()
        }.getOrNull()

        val nowSec = System.currentTimeMillis() / 1000L
        val resolvedClaim = (created ?: StoreClaimRequest(
            id = "claim_$nowSec",
            storeId = cleanStoreId,
            storeName = cleanStoreName,
            ownerPhone = cleanPhone,
            ownerTelegramChatId = cleanTg,
            proofPhotoUrl = uploadedProofUrl,
            proofNote = cleanNote,
            status = "pending",
            userId = cleanUserId,
            createdAtEpochSec = nowSec
        )).let { item ->
            item.copy(
                storeName = item.storeName.ifBlank { cleanStoreName },
                proofPhotoUrl = item.proofPhotoUrl ?: uploadedProofUrl,
                createdAtEpochSec = item.createdAtEpochSec ?: nowSec
            )
        }

        SupabaseStoreClaimSubmitResult(
            claim = resolvedClaim,
            isSuccess = true
        )
    }

    private fun parseStoreClaimRequests(jsonBody: String): List<StoreClaimRequest> {
        val arr = runCatching { JSONArray(jsonBody) }.getOrNull() ?: return emptyList()
        val result = mutableListOf<StoreClaimRequest>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val storeId = obj.optCleanString("store_id") ?: continue
            val joinedStore = obj.optJSONObject("stores")
            val storeName = obj.optCleanString("store_name")
                ?: joinedStore?.optCleanString("name")
                ?: ""
            val createdAtRaw = obj.optCleanString("created_at")
            val createdAtEpoch = parseIsoTimestampToEpochSec(createdAtRaw)
            val rawPhone = obj.optCleanString("owner_phone").orEmpty()
            result.add(
                StoreClaimRequest(
                    id = obj.optCleanString("id") ?: "claim_$i",
                    storeId = storeId,
                    storeName = storeName,
                    ownerPhone = normalizeUzPhoneNumber(rawPhone).ifBlank { rawPhone },
                    ownerTelegramChatId = obj.optCleanString("owner_telegram_chat_id"),
                    proofPhotoUrl = obj.optCleanString("proof_photo_url"),
                    proofNote = obj.optCleanString("proof_note").orEmpty(),
                    status = obj.optCleanString("status")?.lowercase() ?: "pending",
                    userId = obj.optCleanString("user_id").orEmpty(),
                    createdAt = createdAtRaw,
                    createdAtEpochSec = createdAtEpoch
                )
            )
        }
        return result
    }

    // ---------- TELEGRAM-STYLE OWNER / ADMIN RBAC, AUDIT LOGS & RPCS ----------

    suspend fun fetchMyActiveStoreMembership(userId: String): Pair<StoreMember, Store?>? =
        withContext(Dispatchers.IO) {
            val cleanUserId = userId.trim()
            if (cleanUserId.isBlank()) return@withContext null
            val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext null
            val encodedUserId = URLEncoder.encode(cleanUserId, "UTF-8")

            val endpoints = listOf(
                "$baseUrl/rest/v1/store_members?user_id=eq.$encodedUserId&is_active=eq.true&select=*,stores(*)&order=role.desc&limit=1",
                "$baseUrl/rest/v1/store_members?user_id=eq.$encodedUserId&is_active=eq.true&select=*&order=role.desc&limit=1"
            )

            for (endpoint in endpoints) {
                var conn: HttpURLConnection? = null
                try {
                    conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 10000
                        setRequestProperty("apikey", apiKey)
                        setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                        setRequestProperty("Accept", "application/json")
                    }
                    if (conn.responseCode !in 200..299) {
                        Log.w(TAG, "fetchMyActiveStoreMembership HTTP ${conn.responseCode}")
                        continue
                    }
                    val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    val arr = runCatching { JSONArray(body) }.getOrNull() ?: continue
                    val obj = arr.optJSONObject(0) ?: break
                    val member = parseStoreMemberObject(obj) ?: break
                    val joinedStore = obj.optJSONObject("stores")?.let { parseStoreDto(it)?.toStore("") }
                        ?: fetchStoreById(member.storeId)
                    return@withContext member to joinedStore
                } catch (e: Exception) {
                    Log.w(TAG, "fetchMyActiveStoreMembership attempt failed: ${e.message}")
                } finally {
                    conn?.disconnect()
                }
            }

            // Backward-compatible fallback for already verified owners in `stores`
            val verifiedStore = fetchMyVerifiedStore(cleanUserId) ?: return@withContext null
            val fallbackOwner = StoreMember(
                id = "owner_${verifiedStore.id}",
                storeId = verifiedStore.id,
                userId = cleanUserId,
                role = "owner",
                memberTitle = "Do'kon egasi",
                canPostDeals = true,
                canManageReservations = true,
                canReplyComplaints = true,
                canViewAnalytics = true,
                maxDiscountPercent = 95,
                dailyDealLimit = 100,
                isActive = true
            )
            fallbackOwner to verifiedStore
        }

    suspend fun fetchStoreMembers(storeId: String): List<StoreMember> = withContext(Dispatchers.IO) {
        val cleanStoreId = storeId.trim()
        if (cleanStoreId.isBlank()) return@withContext emptyList()
        val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext emptyList()
        val encodedStoreId = URLEncoder.encode(cleanStoreId, "UTF-8")

        val endpoints = listOf(
            "$baseUrl/rest/v1/store_members?store_id=eq.$encodedStoreId&is_active=eq.true&select=*,user_profiles(full_name,phone,email)&order=role.desc,created_at.asc",
            "$baseUrl/rest/v1/store_members?store_id=eq.$encodedStoreId&is_active=eq.true&select=*&order=role.desc,created_at.asc"
        )

        for (endpoint in endpoints) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) {
                    Log.w(TAG, "fetchStoreMembers HTTP ${conn.responseCode}")
                    continue
                }
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val arr = runCatching { JSONArray(body) }.getOrNull() ?: return@withContext emptyList()
                val members = mutableListOf<StoreMember>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    parseStoreMemberObject(obj)?.let { members.add(it) }
                }
                return@withContext members
            } catch (e: Exception) {
                Log.w(TAG, "fetchStoreMembers attempt failed: ${e.message}")
            } finally {
                conn?.disconnect()
            }
        }
        emptyList()
    }

    suspend fun fetchStoreAuditLogs(storeId: String, limit: Int = 50): List<StoreAuditLog> =
        withContext(Dispatchers.IO) {
            val cleanStoreId = storeId.trim()
            if (cleanStoreId.isBlank()) return@withContext emptyList()
            val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext emptyList()
            val encodedStoreId = URLEncoder.encode(cleanStoreId, "UTF-8")

            var conn: HttpURLConnection? = null
            try {
                val endpoint = "$baseUrl/rest/v1/store_audit_logs?store_id=eq.$encodedStoreId&order=created_at.desc&limit=$limit"
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) {
                    Log.w(TAG, "fetchStoreAuditLogs HTTP ${conn.responseCode}")
                    return@withContext emptyList()
                }
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val arr = runCatching { JSONArray(body) }.getOrNull() ?: return@withContext emptyList()
                val logs = mutableListOf<StoreAuditLog>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val createdAtRaw = obj.optCleanString("created_at")
                    val detailsText = formatAuditDetails(obj.opt("details"))
                    logs.add(
                        StoreAuditLog(
                            id = obj.optCleanString("id") ?: "audit_$i",
                            actorLabel = obj.optCleanString("actor_label")
                                ?: obj.optCleanString("actor_name")
                                ?: "Foydalanuvchi",
                            actorRole = obj.optCleanString("actor_role")?.lowercase() ?: "admin",
                            action = obj.optCleanString("action").orEmpty(),
                            createdAt = createdAtRaw,
                            details = detailsText,
                            createdAtEpochSec = parseIsoTimestampToEpochSec(createdAtRaw)
                        )
                    )
                }
                logs
            } catch (e: Exception) {
                Log.w(TAG, "fetchStoreAuditLogs failed: ${e.message}")
                emptyList()
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun upsertStoreAdmin(
        storeId: String,
        targetIdentifier: String,
        memberTitle: String,
        canPostDeals: Boolean,
        canManageReservations: Boolean,
        canReplyComplaints: Boolean,
        canViewAnalytics: Boolean,
        maxDiscountPercent: Int,
        dailyDealLimit: Int
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val rawId = targetIdentifier.trim()
        if (rawId.length < 4) {
            return@withContext false to "Email yoki telefon raqamini to'g'ri kiriting."
        }
        val cleanedIdentifier = if (rawId.contains("@")) {
            rawId.lowercase()
        } else {
            normalizeUzPhoneNumber(rawId).ifBlank { rawId }
        }
        val cleanTitle = memberTitle.trim().ifBlank { "Admin" }
        val safeMaxDiscount = maxDiscountPercent.coerceIn(5, 90)
        val safeDailyLimit = dailyDealLimit.coerceIn(1, 100)

        val primaryPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_identifier", cleanedIdentifier)
            put("p_member_title", cleanTitle)
            put("p_can_post_deals", canPostDeals)
            put("p_can_manage_reservations", canManageReservations)
            put("p_can_reply_complaints", canReplyComplaints)
            put("p_can_view_analytics", canViewAnalytics)
            put("p_max_discount_percent", safeMaxDiscount)
            put("p_daily_deal_limit", safeDailyLimit)
        }
        val altPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_target_email_or_phone", cleanedIdentifier)
            put("p_member_title", cleanTitle)
            put("p_can_post_deals", canPostDeals)
            put("p_can_manage_reservations", canManageReservations)
            put("p_can_reply_complaints", canReplyComplaints)
            put("p_can_view_analytics", canViewAnalytics)
            put("p_max_discount_percent", safeMaxDiscount)
            put("p_daily_deal_limit", safeDailyLimit)
        }

        val res = callRpcWithSignatureFallback(
            baseUrl = baseUrl,
            apiKey = apiKey,
            rpcName = "upsert_store_admin",
            payloads = listOf(primaryPayload, altPayload)
        )
        if (!res.isSuccess) {
            Log.w(TAG, "upsert_store_admin HTTP ${res.httpCode}: ${res.body.take(300)}")
            return@withContext false to mapRpcErrorToUzbek(
                res.body,
                defaultMsg = "Adminni saqlab bo'lmadi. Email yoki telefon raqamini tekshiring."
            )
        }
        val obj = extractRpcResultObject(res.body)
        if (obj != null && obj.has("success") && !obj.optBoolean("success", true)) {
            val rawErr = obj.optCleanString("error") ?: obj.optCleanString("message").orEmpty()
            return@withContext false to mapRpcErrorToUzbek(rawErr, "Adminni saqlab bo'lmadi.")
        }
        true to null
    }

    suspend fun revokeStoreAdmin(
        storeId: String,
        targetUserId: String,
        deactivateRecentDeals24h: Boolean
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."

        val primaryPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_admin_user_id", targetUserId)
            put("p_deactivate_recent_deals", deactivateRecentDeals24h)
        }
        val altPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_user_id", targetUserId)
            put("p_deactivate_recent_deals", deactivateRecentDeals24h)
        }
        val altPayload2 = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_target_user_id", targetUserId)
            put("p_stop_recent_deals", deactivateRecentDeals24h)
        }

        val res = callRpcWithSignatureFallback(
            baseUrl = baseUrl,
            apiKey = apiKey,
            rpcName = "revoke_store_admin",
            payloads = listOf(primaryPayload, altPayload, altPayload2)
        )
        if (!res.isSuccess) {
            Log.w(TAG, "revoke_store_admin HTTP ${res.httpCode}: ${res.body.take(300)}")
            return@withContext false to mapRpcErrorToUzbek(
                res.body,
                defaultMsg = "Adminni chetlatib bo'lmadi. Qayta urinib ko'ring."
            )
        }
        val obj = extractRpcResultObject(res.body)
        if (obj != null && obj.has("success") && !obj.optBoolean("success", true)) {
            val rawErr = obj.optCleanString("error") ?: obj.optCleanString("message").orEmpty()
            return@withContext false to mapRpcErrorToUzbek(rawErr, "Adminni chetlatib bo'lmadi.")
        }
        true to null
    }

    suspend fun transferStoreOwnership(
        storeId: String,
        newOwnerIdentifier: String,
        keepOldOwnerAsAdmin: Boolean
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val rawId = newOwnerIdentifier.trim()
        if (rawId.length < 4) {
            return@withContext false to "Yangi eganing email yoki telefon raqamini kiriting."
        }
        val cleanedIdentifier = if (rawId.contains("@")) {
            rawId.lowercase()
        } else {
            normalizeUzPhoneNumber(rawId).ifBlank { rawId }
        }

        val primaryPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_new_owner_identifier", cleanedIdentifier)
            put("p_keep_old_owner_as_admin", keepOldOwnerAsAdmin)
        }
        val altPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_identifier", cleanedIdentifier)
            put("p_keep_as_admin", keepOldOwnerAsAdmin)
        }
        val altPayload2 = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_new_owner_email_or_phone", cleanedIdentifier)
            put("p_keep_old_owner_as_admin", keepOldOwnerAsAdmin)
        }

        val res = callRpcWithSignatureFallback(
            baseUrl = baseUrl,
            apiKey = apiKey,
            rpcName = "transfer_store_ownership",
            payloads = listOf(primaryPayload, altPayload, altPayload2)
        )
        if (!res.isSuccess) {
            Log.w(TAG, "transfer_store_ownership HTTP ${res.httpCode}: ${res.body.take(300)}")
            return@withContext false to mapRpcErrorToUzbek(
                res.body,
                defaultMsg = "Egalikni o'tkazib bo'lmadi. Yangi ega tizimda ro'yxatdan o'tganligini tekshiring."
            )
        }
        val obj = extractRpcResultObject(res.body)
        if (obj != null && obj.has("success") && !obj.optBoolean("success", true)) {
            val rawErr = obj.optCleanString("error") ?: obj.optCleanString("message").orEmpty()
            return@withContext false to mapRpcErrorToUzbek(rawErr, "Egalikni o'tkazib bo'lmadi.")
        }
        true to null
    }

    suspend fun updateStoreContacts(
        storeId: String,
        ownerPhone: String,
        ownerTelegramChatId: String?
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val cleanPhone = normalizeUzPhoneNumber(ownerPhone)
        if (cleanPhone.filter { it.isDigit() }.length < 7) {
            return@withContext false to "To'g'ri telefon raqamini kiriting."
        }
        val cleanTg = ownerTelegramChatId?.trim()?.takeIf { it.isNotBlank() }

        val primaryPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_owner_phone", cleanPhone)
            if (cleanTg != null) put("p_owner_telegram_chat_id", cleanTg) else put("p_owner_telegram_chat_id", JSONObject.NULL)
        }
        val altPayload = JSONObject().apply {
            put("p_store_id", storeId)
            put("p_phone", cleanPhone)
            if (cleanTg != null) put("p_telegram_chat_id", cleanTg) else put("p_telegram_chat_id", JSONObject.NULL)
        }

        val res = callRpcWithSignatureFallback(
            baseUrl = baseUrl,
            apiKey = apiKey,
            rpcName = "update_store_contacts",
            payloads = listOf(primaryPayload, altPayload)
        )
        if (!res.isSuccess) {
            Log.w(TAG, "update_store_contacts HTTP ${res.httpCode}: ${res.body.take(300)}")
            return@withContext false to mapRpcErrorToUzbek(
                res.body,
                defaultMsg = "Do'kon aloqa ma'lumotlarini saqlab bo'lmadi."
            )
        }
        true to null
    }

    suspend fun reviewPendingDeal(
        dealId: String,
        approve: Boolean
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val encodedId = URLEncoder.encode(dealId.trim(), "UTF-8")
        val payload = JSONObject().apply {
            put("approval_status", if (approve) "published" else "rejected")
            put("is_active", approve)
        }
        val fallbackPayload = JSONObject().apply {
            put("is_active", approve)
        }
        val patched = patchJsonWithFallback(
            url = "$baseUrl/rest/v1/real_deals?id=eq.$encodedId",
            apiKey = apiKey,
            payloads = listOf(payload, fallbackPayload)
        )
        if (!patched.first) {
            Log.w(TAG, "reviewPendingDeal failed: ${patched.second}")
            return@withContext false to "E'lon holatini yangilab bo'lmadi."
        }
        true to null
    }

    private data class RpcCallResponse(
        val isSuccess: Boolean,
        val httpCode: Int,
        val body: String,
        val isFunctionNotFound: Boolean = false
    )

    private fun callRpcWithSignatureFallback(
        baseUrl: String,
        apiKey: String,
        rpcName: String,
        payloads: List<JSONObject>
    ): RpcCallResponse {
        var lastResp = RpcCallResponse(isSuccess = false, httpCode = 0, body = "", isFunctionNotFound = true)
        for (payload in payloads) {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("$baseUrl/rest/v1/rpc/$rpcName")
                conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 9000
                    readTimeout = 12000
                    doOutput = true
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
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
                    return RpcCallResponse(isSuccess = true, httpCode = code, body = body)
                }
                val notFound = code == 404 || body.contains("PGRST202") || body.contains("Could not find the function")
                lastResp = RpcCallResponse(isSuccess = false, httpCode = code, body = body, isFunctionNotFound = notFound)
                if (!notFound) {
                    return lastResp
                }
            } catch (e: Exception) {
                lastResp = RpcCallResponse(isSuccess = false, httpCode = 0, body = e.message.orEmpty(), isFunctionNotFound = false)
                return lastResp
            } finally {
                conn?.disconnect()
            }
        }
        return lastResp
    }

    private fun extractRpcResultObject(rawBody: String): JSONObject? {
        val trimmed = rawBody.trim()
        if (trimmed.isBlank()) return null
        return runCatching {
            when {
                trimmed.startsWith("{") -> JSONObject(trimmed)
                trimmed.startsWith("[") -> JSONArray(trimmed).optJSONObject(0)
                else -> null
            }
        }.getOrNull()
    }

    private fun mapRpcErrorToUzbek(rawBody: String, defaultMsg: String): String {
        val lower = rawBody.lowercase()
        return when {
            lower.contains("not found") && (lower.contains("user") || lower.contains("profile")) ->
                "Bunday email yoki telefon raqamli foydalanuvchi topilmadi."
            lower.contains("own store") || lower.contains("self") ->
                "O'z do'koningiz chegirmasini band qila olmaysiz."
            lower.contains("spam") || lower.contains("too many") || lower.contains("rate") || lower.contains("limit") ->
                "Juda ko'p so'rov yuborildi. Birozdan so'ng qayta urinib ko'ring."
            lower.contains("stock") || lower.contains("quantity") || lower.contains("qolma") || lower.contains("sold out") ->
                "Kechirasiz, ushbu mahsulotdan yetarli qoldiq qolmagan."
            lower.contains("owner") && (lower.contains("only") || lower.contains("permission") || lower.contains("denied")) ->
                "Bu amal faqat do'kon egasi uchun ruxsat etilgan."
            lower.contains("already") && lower.contains("owner") ->
                "Ushbu foydalanuvchi allaqachon do'kon egasi."
            else -> defaultMsg
        }
    }

    private fun parseStoreMemberObject(obj: JSONObject): StoreMember? {
        val storeId = obj.optCleanString("store_id") ?: return null
        val userProfileObj = obj.optJSONObject("user_profiles")
        val role = obj.optCleanString("role")?.lowercase() ?: "admin"
        val isOwner = role == "owner"
        val rawPhone = userProfileObj?.optCleanString("phone")
            ?: obj.optCleanString("phone")
            ?: obj.optCleanString("member_phone")
            ?: ""
        return StoreMember(
            id = obj.optCleanString("id") ?: "mem_${storeId}_${obj.optCleanString("user_id").orEmpty()}",
            storeId = storeId,
            userId = obj.optCleanString("user_id").orEmpty(),
            role = role,
            memberTitle = obj.optCleanString("member_title") ?: if (isOwner) "Do'kon egasi" else "Admin",
            canPostDeals = if (isOwner) true else obj.optBoolean("can_post_deals", true),
            canManageReservations = if (isOwner) true else obj.optBoolean("can_manage_reservations", true),
            canReplyComplaints = if (isOwner) true else obj.optBoolean("can_reply_complaints", false),
            canViewAnalytics = if (isOwner) true else obj.optBoolean("can_view_analytics", false),
            maxDiscountPercent = if (isOwner) 95 else obj.optInt("max_discount_percent", 30).coerceIn(5, 95),
            dailyDealLimit = if (isOwner) 100 else obj.optInt("daily_deal_limit", 5).coerceIn(1, 100),
            isActive = obj.optBoolean("is_active", true),
            displayName = userProfileObj?.optCleanString("full_name")
                ?: obj.optCleanString("full_name")
                ?: obj.optCleanString("member_name")
                ?: "",
            phone = normalizeUzPhoneNumber(rawPhone).ifBlank { rawPhone },
            email = userProfileObj?.optCleanString("email")
                ?: obj.optCleanString("email")
                ?: ""
        )
    }

    private fun formatAuditDetails(raw: Any?): String {
        if (raw == null || raw == JSONObject.NULL) return ""
        return when (raw) {
            is String -> raw.trim()
            is JSONObject -> {
                val parts = mutableListOf<String>()
                val keys = raw.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = raw.opt(k)?.toString()?.trim().orEmpty()
                    if (v.isNotBlank() && v != "null") {
                        parts.add("$k: $v")
                    }
                }
                parts.joinToString(" · ")
            }
            else -> raw.toString().trim()
        }
    }

    suspend fun fetchAllDealsForStore(storeId: String): SupabaseDealsFetchResult = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext SupabaseDealsFetchResult(emptyList(), false, "Server sozlamalari topilmadi.")
        val encodedId = URLEncoder.encode(storeId.trim(), "UTF-8")
        var conn: HttpURLConnection? = null
        try {
            val endpoint = "$baseUrl/rest/v1/real_deals?store_id=eq.$encodedId&order=created_at.desc"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }.orEmpty()
            if (code !in 200..299) {
                Log.w(TAG, "fetchAllDealsForStore HTTP $code: ${body.take(250)}")
                return@withContext SupabaseDealsFetchResult(emptyList(), false, "Chegirmalarni yuklab bo'lmadi.")
            }
            SupabaseDealsFetchResult(parseRealDeals(body, includeInactive = true), true)
        } catch (e: Exception) {
            Log.e(TAG, "fetchAllDealsForStore error", e)
            SupabaseDealsFetchResult(emptyList(), false, "Internet aloqasini tekshiring.")
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun createRealDeal(
        storeId: String,
        storeName: String,
        title: String,
        originalPriceUzs: Int,
        dealPriceUzs: Int,
        quantityTotal: Int,
        unit: String = "dona",
        durationHours: Int = 24,
        description: String = "",
        createdByLabel: String? = null,
        approvalStatus: String = "published"
    ): Pair<RealDeal?, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext null to "Server sozlamalari topilmadi."

        val cleanTitle = title.trim()
        if (cleanTitle.length < 2) {
            return@withContext null to "Mahsulot nomini kiriting."
        }
        if (originalPriceUzs <= 0 || dealPriceUzs <= 0 || dealPriceUzs >= originalPriceUzs) {
            return@withContext null to "Chegirma narxi eski narxdan arzon bo'lishi kerak."
        }
        if (quantityTotal <= 0) {
            return@withContext null to "Mahsulot sonini kiriting."
        }

        val discountPct = (((originalPriceUzs - dealPriceUzs).toDouble() / originalPriceUzs.toDouble()) * 100.0)
            .toInt()
            .coerceIn(1, 95)

        val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val expiresAtIso = isoFmt.format(Date(System.currentTimeMillis() + durationHours.coerceIn(1, 168) * 3600_000L))
        val cleanUnit = unit.trim().ifBlank { "dona" }
        val cleanApproval = if (approvalStatus.equals("pending_owner_approval", ignoreCase = true)) {
            "pending_owner_approval"
        } else {
            "published"
        }
        val isActiveNow = cleanApproval == "published"
        val cleanAuthor = createdByLabel?.trim()?.takeIf { it.isNotBlank() }

        val fullPayloadWithMeta = JSONObject().apply {
            put("store_id", storeId)
            put("title", cleanTitle)
            if (description.isNotBlank()) put("description", description.trim())
            put("original_price", originalPriceUzs)
            put("deal_price", dealPriceUzs)
            put("discount_percent", discountPct)
            put("quantity_total", quantityTotal)
            put("quantity_left", quantityTotal)
            put("unit", cleanUnit)
            put("expires_at", expiresAtIso)
            put("is_active", isActiveNow)
            put("approval_status", cleanApproval)
            if (cleanAuthor != null) put("created_by_label", cleanAuthor)
        }
        val fullPayload = JSONObject().apply {
            put("store_id", storeId)
            put("title", cleanTitle)
            if (description.isNotBlank()) put("description", description.trim())
            put("original_price", originalPriceUzs)
            put("deal_price", dealPriceUzs)
            put("discount_percent", discountPct)
            put("quantity_total", quantityTotal)
            put("quantity_left", quantityTotal)
            put("unit", cleanUnit)
            put("expires_at", expiresAtIso)
            put("is_active", isActiveNow)
        }
        val standardPayload = JSONObject().apply {
            put("store_id", storeId)
            put("title", cleanTitle)
            put("original_price", originalPriceUzs)
            put("deal_price", dealPriceUzs)
            put("discount_percent", discountPct)
            put("quantity_left", quantityTotal)
            put("unit", cleanUnit)
            put("expires_at", expiresAtIso)
            put("is_active", isActiveNow)
        }
        val altPricePayload = JSONObject().apply {
            put("store_id", storeId)
            put("title", cleanTitle)
            put("original_price_uzs", originalPriceUzs)
            put("deal_price_uzs", dealPriceUzs)
            put("quantity_left", quantityTotal)
            put("expires_at", expiresAtIso)
            put("is_active", isActiveNow)
        }

        val res = postJsonWithFallback(
            url = "$baseUrl/rest/v1/real_deals",
            apiKey = apiKey,
            payloads = listOf(fullPayloadWithMeta, fullPayload, standardPayload, altPricePayload),
            preferRepresentation = true
        )
        if (!res.first) {
            Log.w(TAG, "createRealDeal failed: ${res.second}")
            return@withContext null to "Chegirmani saqlab bo'lmadi. Qayta urinib ko'ring."
        }

        val created = runCatching {
            parseRealDeals(res.second.orEmpty(), includeInactive = true).firstOrNull()
        }.getOrNull() ?: RealDeal(
            id = "deal_${System.currentTimeMillis()}",
            storeId = storeId,
            storeName = storeName,
            title = cleanTitle,
            description = description.trim(),
            originalPriceUzs = originalPriceUzs,
            dealPriceUzs = dealPriceUzs,
            discountPercent = discountPct,
            quantityLeft = quantityTotal,
            unit = cleanUnit,
            expiresAt = expiresAtIso,
            isActive = isActiveNow,
            createdByLabel = cleanAuthor,
            approvalStatus = cleanApproval
        )

        val enriched = created.copy(
            storeName = created.storeName.ifBlank { storeName },
            createdByLabel = created.createdByLabel ?: cleanAuthor,
            approvalStatus = created.approvalStatus.ifBlank { cleanApproval }
        )
        enriched to null
    }

    suspend fun deactivateRealDeal(dealId: String): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val encodedId = URLEncoder.encode(dealId.trim(), "UTF-8")
        val patched = patchJsonWithFallback(
            url = "$baseUrl/rest/v1/real_deals?id=eq.$encodedId",
            apiKey = apiKey,
            payloads = listOf(JSONObject().put("is_active", false))
        )
        if (!patched.first) {
            Log.w(TAG, "deactivateRealDeal failed: ${patched.second}")
            return@withContext false to "Chegirmani to'xtatib bo'lmadi."
        }
        true to null
    }

    suspend fun fetchReservationsByBuyerPhone(buyerPhone: String): SupabaseReservationsFetchResult =
        withContext(Dispatchers.IO) {
            val (baseUrl, apiKey) = configuredCredentials()
                ?: return@withContext SupabaseReservationsFetchResult(
                    reservations = emptyList(),
                    isSuccess = false,
                    errorMessage = "Server sozlamalari topilmadi."
                )
            val normalized = normalizeUzPhoneNumber(buyerPhone)
            val digits = normalized.filter { it.isDigit() }
            if (digits.length < 7) {
                return@withContext SupabaseReservationsFetchResult(
                    reservations = emptyList(),
                    isSuccess = true
                )
            }
            val encodedNormalized = URLEncoder.encode(normalized, "UTF-8")

            // Match both standardized "+998XXXXXXXXX" and any older rows stored with spaces/hyphens
            val ilikePattern = if (digits.length >= 9) {
                val last9 = digits.takeLast(9)
                "*${last9.substring(0, 2)}*${last9.substring(2, 5)}*${last9.substring(5, 7)}*${last9.substring(7, 9)}*"
            } else {
                "*$digits*"
            }
            val encodedIlike = URLEncoder.encode(ilikePattern, "UTF-8")

            val endpoints = listOf(
                "$baseUrl/rest/v1/deal_reservations?buyer_phone=ilike.$encodedIlike&select=*,real_deals(title),stores(name)&order=created_at.desc&limit=50",
                "$baseUrl/rest/v1/deal_reservations?buyer_phone=eq.$encodedNormalized&select=*,real_deals(title),stores(name)&order=created_at.desc&limit=50",
                "$baseUrl/rest/v1/deal_reservations?buyer_phone=ilike.$encodedIlike&select=*&order=created_at.desc&limit=50",
                "$baseUrl/rest/v1/deal_reservations?buyer_phone=eq.$encodedNormalized&select=*&order=created_at.desc&limit=50"
            )
            val result = fetchReservationsFromEndpoints(endpoints, apiKey)
            if (!result.isSuccess) return@withContext result

            val filtered = result.reservations.filter { res ->
                val resNorm = normalizeUzPhoneNumber(res.buyerPhone)
                resNorm == normalized ||
                    (digits.length >= 9 && resNorm.filter { it.isDigit() }.endsWith(digits.takeLast(9)))
            }
            SupabaseReservationsFetchResult(reservations = filtered, isSuccess = true)
        }

    suspend fun fetchReservationsByStore(storeId: String): SupabaseReservationsFetchResult =
        withContext(Dispatchers.IO) {
            val (baseUrl, apiKey) = configuredCredentials()
                ?: return@withContext SupabaseReservationsFetchResult(
                    reservations = emptyList(),
                    isSuccess = false,
                    errorMessage = "Server sozlamalari topilmadi."
                )
            val encodedId = URLEncoder.encode(storeId.trim(), "UTF-8")
            val endpoints = listOf(
                "$baseUrl/rest/v1/deal_reservations?store_id=eq.$encodedId&select=*,real_deals(title),stores(name)&order=created_at.desc&limit=100",
                "$baseUrl/rest/v1/deal_reservations?store_id=eq.$encodedId&select=*&order=created_at.desc&limit=100"
            )
            fetchReservationsFromEndpoints(endpoints, apiKey)
        }

    suspend fun updateReservationStatus(
        reservationId: String,
        newStatus: String
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (baseUrl, apiKey) = configuredCredentials()
            ?: return@withContext false to "Server sozlamalari topilmadi."
        val safeStatus = when (newStatus.lowercase()) {
            "completed" -> "completed"
            "cancelled" -> "cancelled"
            "expired" -> "expired"
            else -> "pending"
        }
        val encodedId = URLEncoder.encode(reservationId.trim(), "UTF-8")
        val patched = patchJsonWithFallback(
            url = "$baseUrl/rest/v1/deal_reservations?id=eq.$encodedId",
            apiKey = apiKey,
            payloads = listOf(JSONObject().put("status", safeStatus))
        )
        if (!patched.first) {
            Log.w(TAG, "updateReservationStatus failed: ${patched.second}")
            return@withContext false to "Bandlov holatini yangilab bo'lmadi."
        }
        true to null
    }

    suspend fun cancelReservationAndRestoreQuantity(
        reservation: RealDealReservation
    ): Pair<Boolean, String?> = withContext(Dispatchers.IO) {
        val (updated, err) = updateReservationStatus(reservation.id, "cancelled")
        if (!updated) return@withContext false to err

        val creds = configuredCredentials()
        if (creds != null && reservation.dealId.isNotBlank() && reservation.quantity > 0) {
            val (baseUrl, apiKey) = creds
            val currentQty = fetchDealQuantityLeft(baseUrl, apiKey, reservation.dealId)
            if (currentQty != null) {
                patchRealDealQuantity(
                    baseUrl = baseUrl,
                    apiKey = apiKey,
                    dealId = reservation.dealId,
                    nextQuantityLeft = (currentQty + reservation.quantity).coerceAtLeast(0)
                )
            }
        }
        true to null
    }

    private fun fetchDealQuantityLeft(baseUrl: String, apiKey: String, dealId: String): Int? {
        var conn: HttpURLConnection? = null
        return try {
            val encodedId = URLEncoder.encode(dealId.trim(), "UTF-8")
            val url = URL("$baseUrl/rest/v1/real_deals?id=eq.$encodedId&select=quantity_left&limit=1")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 8000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode !in 200..299) return null
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val obj = JSONArray(body).optJSONObject(0) ?: return null
            if (obj.has("quantity_left") && !obj.isNull("quantity_left")) obj.optInt("quantity_left", 0) else null
        } catch (e: Exception) {
            Log.w(TAG, "fetchDealQuantityLeft failed: ${e.message}")
            null
        } finally {
            conn?.disconnect()
        }
    }

    suspend fun fetchRecentAiSearchSignals(limit: Int = 35): List<AiSearchSignalRecord> =
        withContext(Dispatchers.IO) {
            val (baseUrl, apiKey) = configuredCredentials() ?: return@withContext emptyList()
            var conn: HttpURLConnection? = null
            try {
                val endpoint = "$baseUrl/rest/v1/ai_search_signals?select=*&order=created_at.desc&limit=$limit"
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode !in 200..299) {
                    Log.w(TAG, "fetchRecentAiSearchSignals HTTP ${conn.responseCode}")
                    return@withContext emptyList()
                }
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                val arr = JSONArray(body)
                val records = mutableListOf<AiSearchSignalRecord>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val query = obj.optCleanString("query_text") ?: obj.optCleanString("query") ?: continue
                    records.add(
                        AiSearchSignalRecord(
                            id = obj.optCleanString("id") ?: "sig_$i",
                            queryText = query,
                            areaLabel = obj.optCleanString("area_label").orEmpty(),
                            matchedCount = obj.optInt("matched_count", 0),
                            createdAt = obj.optCleanString("created_at")
                        )
                    )
                }
                records
            } catch (e: Exception) {
                Log.e(TAG, "fetchRecentAiSearchSignals error", e)
                emptyList()
            } finally {
                conn?.disconnect()
            }
        }

    private fun fetchReservationsFromEndpoints(
        endpoints: List<String>,
        apiKey: String
    ): SupabaseReservationsFetchResult {
        var lastError: String? = null
        for (endpoint in endpoints) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8000
                    readTimeout = 10000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Accept", "application/json")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    lastError = "HTTP $code"
                    continue
                }
                val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                return SupabaseReservationsFetchResult(
                    reservations = parseDealReservations(body),
                    isSuccess = true
                )
            } catch (e: Exception) {
                lastError = e.message
                Log.w(TAG, "fetchReservationsFromEndpoints failed: ${e.message}")
            } finally {
                conn?.disconnect()
            }
        }
        return SupabaseReservationsFetchResult(
            reservations = emptyList(),
            isSuccess = false,
            errorMessage = "Bandlovlarni yuklab bo'lmadi. Internet aloqasini tekshiring."
        )
    }

    private fun patchJsonWithFallback(
        url: String,
        apiKey: String,
        payloads: List<JSONObject>
    ): Pair<Boolean, String?> {
        var lastError: String? = null
        for (payload in payloads) {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PATCH"
                    connectTimeout = 8000
                    readTimeout = 10000
                    doOutput = true
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Authorization", "Bearer ${authBearer(apiKey)}")
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("Prefer", "return=minimal")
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

    private fun parseDealReservations(jsonBody: String): List<RealDealReservation> {
        val arr = runCatching { JSONArray(jsonBody) }.getOrNull() ?: return emptyList()
        val list = mutableListOf<RealDealReservation>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optCleanString("id") ?: "res_$i"
            val code = obj.optCleanString("reservation_code") ?: continue
            val joinedDeal = obj.optJSONObject("real_deals")
            val joinedStore = obj.optJSONObject("stores")
            val dealTitle = joinedDeal?.optCleanString("title")
                ?: obj.optCleanString("deal_title")
                ?: "Chegirma mahsuloti"
            val storeName = joinedStore?.optCleanString("name")
                ?: obj.optCleanString("store_name")
                ?: ""
            val createdEpoch = parseIsoTimestampToEpochSec(obj.optCleanString("created_at"))
                ?: (System.currentTimeMillis() / 1000L)
            val rawBuyerPhone = obj.optCleanString("buyer_phone").orEmpty()
            val normalizedBuyerPhone = normalizeUzPhoneNumber(rawBuyerPhone).ifBlank { rawBuyerPhone }
            list.add(
                RealDealReservation(
                    id = id,
                    reservationCode = code,
                    dealId = obj.optCleanString("deal_id").orEmpty(),
                    storeId = obj.optCleanString("store_id").orEmpty(),
                    storeName = storeName,
                    dealTitle = dealTitle,
                    buyerPhone = normalizedBuyerPhone,
                    quantity = obj.optInt("quantity", 1).coerceAtLeast(1),
                    totalPriceUzs = obj.optFlexibleInt("total_price", "total_price_uzs"),
                    savedAmountUzs = obj.optFlexibleInt("saved_amount", "saved_amount_uzs"),
                    status = obj.optCleanString("status")?.lowercase() ?: "pending",
                    createdAtEpochSec = createdEpoch
                )
            )
        }
        return list
    }

    private fun parseIsoTimestampToEpochSec(raw: String?): Long? {
        val text = raw?.trim()?.takeIf { it.isNotBlank() } ?: return null
        // Normalize ISO-8601 variants: strip fractional seconds and normalize trailing Z / +00:00
        val clean = text
            .replace(" ", "T")
            .replace(Regex("\\.\\d+"), "")
            .replace(Regex("([+-]\\d\\d):(\\d\\d)$")) { "${it.groupValues[1]}${it.groupValues[2]}" }
            .replace(Regex("([+-]\\d\\d)$")) { "${it.groupValues[1]}00" }
            .replace("Z", "+0000")
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (pattern in patterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = fmt.parse(clean)
                if (date != null) return date.time / 1000L
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return null
    }

    // ---------- JSON PARSING ----------

    private fun parseRealDeals(jsonBody: String, includeInactive: Boolean = false): List<RealDeal> {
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
            if (!includeInactive && (!isActive || quantityLeft <= 0)) continue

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
                    createdAt = obj.optCleanString("created_at"),
                    createdByLabel = obj.optCleanString("created_by_label"),
                    approvalStatus = obj.optCleanString("approval_status")?.lowercase() ?: "published"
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
            ownerUserId = obj.optCleanString("owner_user_id"),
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
            ownerUserId = ownerUserId,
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
