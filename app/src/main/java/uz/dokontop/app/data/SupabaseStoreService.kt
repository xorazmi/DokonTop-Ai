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
    val avgResponseHours: Double = 2.4,
    val communicationRating: Double = 0.0,
    val reviewCount: Int = 0,
    val qrCodeId: String? = null,
    val osmId: String? = null,
    val status: String = "approved"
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

    suspend fun getNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 1000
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
            avgResponseHours = obj.optNullableDouble("avg_response_hours") ?: 2.4,
            communicationRating = obj.optDouble("communication_rating", 0.0).takeIf { !it.isNaN() } ?: 0.0,
            reviewCount = obj.optInt("review_count", 0),
            qrCodeId = obj.optCleanString("qr_code_id"),
            osmId = obj.optCleanString("osm_id"),
            status = obj.optCleanString("status")?.lowercase() ?: "approved"
        )
    }

    private fun SupabaseStoreDto.toStore(areaLabel: String): Store {
        val resolvedType = StoreType.fromCodeOrLabel(storeType)
        val resolvedLandmark = landmarkNote.ifBlank { landmark }
        val resolvedPhoto = storefrontPhotoUrl?.takeIf { it.isNotBlank() }
            ?: photoUrl?.takeIf { it.isNotBlank() }
        val branch = address.ifBlank {
            resolvedLandmark.ifBlank { areaLabel.substringAfter("·").trim().ifBlank { "Yaqin filial" } }
        }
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
            isFromSupabase = true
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
}
