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

object SupabaseStoreService {

    suspend fun searchNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 1000,
        searchQuery: String? = null,
        filterTypes: List<String>? = null,
        sortBy: String = "distance"
    ): SupabaseStoreFetchResult = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_KEY.trim()

        if (baseUrl.isBlank() || apiKey.isBlank() || baseUrl.contains("your_supabase")) {
            return@withContext SupabaseStoreFetchResult(
                stores = emptyList(),
                isSuccess = false,
                errorMessage = "Supabase kalitlari sozlanmagan"
            )
        }

        var conn: HttpURLConnection? = null
        try {
            val url = URL("$baseUrl/rest/v1/rpc/search_nearby_stores")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 8000
                readTimeout = 10000
                doOutput = true
                setRequestProperty("apikey", apiKey)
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

    suspend fun createStore(
        name: String,
        storeTypeCode: String,
        lat: Double,
        lng: Double,
        address: String,
        landmark: String,
        areaLabel: String,
        submittedBy: String? = null,
        photoUrl: String? = null
    ): SupabaseCreateStoreResult = withContext(Dispatchers.IO) {
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_KEY.trim()

        if (baseUrl.isBlank() || apiKey.isBlank() || baseUrl.contains("your_supabase")) {
            return@withContext SupabaseCreateStoreResult(
                isSuccess = false,
                errorMessage = "Supabase kalitlari sozlanmagan"
            )
        }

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

            val payload = JSONObject().apply {
                put("name", name.trim())
                put("store_type", storeTypeCode.trim().lowercase())
                put("lat", lat)
                put("lng", lng)
                put("address", address.trim())
                put("landmark", landmark.trim())
                put("status", "pending")
                put("is_door_pin_verified", true)
                if (!submittedBy.isNullOrBlank()) put("submitted_by", submittedBy.trim())
                if (!photoUrl.isNullOrBlank()) put("photo_url", photoUrl.trim())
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
        val baseUrl = BuildConfig.SUPABASE_URL.trim().trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_KEY.trim()

        if (baseUrl.isBlank() || apiKey.isBlank() || baseUrl.contains("your_supabase")) {
            return@withContext Result.failure(IllegalStateException("Supabase kalitlari sozlanmagan"))
        }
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

    private fun parseStores(jsonBody: String, areaLabel: String): List<Store> {
        val array = JSONArray(jsonBody)
        val result = mutableListOf<Store>()

        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id").trim()
            val name = obj.optString("name").trim()
            if (id.isBlank() || name.isBlank()) continue

            val typeCode = obj.optString("store_type", "market").lowercase()
            val address = obj.optCleanString("address").orEmpty()
            val landmark = obj.optCleanString("landmark").orEmpty()
            val branch = address.ifBlank {
                landmark.ifBlank { areaLabel.substringAfter("·").trim().ifBlank { "Yaqin filial" } }
            }
            val reviewCount = obj.optInt("review_count", 0)

            result.add(
                Store(
                    id = id,
                    name = name,
                    branch = branch,
                    district = areaLabel,
                    lat = obj.optDouble("lat", 0.0),
                    lng = obj.optDouble("lng", 0.0),
                    baseQualityRating = obj.optDouble("quality_rating", 0.0),
                    basePriceRating = obj.optDouble("price_rating", 0.0),
                    qualityVotesCount = reviewCount,
                    priceVotesCount = reviewCount,
                    fastControlCount = 0,
                    storeType = mapStoreTypeLabel(typeCode),
                    storeTypeCode = typeCode,
                    address = address,
                    landmark = landmark,
                    photoUrl = obj.optCleanString("photo_url"),
                    communicationRating = obj.optDouble("communication_rating", 0.0),
                    isDoorPinVerified = obj.optBoolean("is_door_pin_verified", false),
                    isOwnerVerified = obj.optBoolean("is_owner_verified", false),
                    hasVerifiedReceiptBadge = obj.optBoolean("has_verified_receipt_badge", false),
                    qrCodeId = obj.optCleanString("qr_code_id"),
                    isFromSupabase = true
                )
            )
        }
        return result
    }

    private fun mapStoreTypeLabel(code: String): String = when (code) {
        "market" -> "Oddiy do'kon"
        "minimarket" -> "Minimarket"
        "supermarket" -> "Supermarket"
        "gipermarket" -> "Gipermarket"
        else -> "Do'kon"
    }

    private fun JSONObject.optCleanString(key: String): String? {
        if (isNull(key)) return null
        return optString(key, "").trim().ifBlank { null }
    }
}
