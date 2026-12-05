package uz.dokontop.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class OverpassFetchResult(
    val stores: List<Store>,
    val isFromLiveOsm: Boolean
)

object OverpassStoreService {

    private const val OVERPASS_ENDPOINT = "https://overpass-api.de/api/interpreter"
    private const val CONNECT_TIMEOUT_MS = 6000
    private const val READ_TIMEOUT_MS = 8000

    suspend fun fetchNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 2500
    ): OverpassFetchResult = withContext(Dispatchers.IO) {
        val liveStores = runCatching {
            queryOverpassApi(lat, lng, areaLabel, radiusMeters)
        }.getOrNull()

        if (!liveStores.isNullOrEmpty()) {
            OverpassFetchResult(
                stores = liveStores.sortedBy { distanceMeters(lat, lng, it.lat, it.lng) },
                isFromLiveOsm = true
            )
        } else {
            val fallback = buildOfflineNearbyStores(lat, lng, areaLabel)
            OverpassFetchResult(
                stores = fallback.sortedBy { distanceMeters(lat, lng, it.lat, it.lng) },
                isFromLiveOsm = false
            )
        }
    }

    private fun queryOverpassApi(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int
    ): List<Store> {
        val query = """
            [out:json][timeout:8];
            (
              node["shop"~"supermarket|convenience|grocery|greengrocer|bakery|butcher"](around:$radiusMeters,$lat,$lng);
              way["shop"~"supermarket|convenience|grocery|greengrocer|bakery|butcher"](around:$radiusMeters,$lat,$lng);
            );
            out center 25;
        """.trimIndent()

        val url = URL(OVERPASS_ENDPOINT)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
            setRequestProperty("User-Agent", "DokonTopAndroid/1.0")
        }

        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write("data=" + URLEncoder.encode(query, "UTF-8"))
                writer.flush()
            }

            if (conn.responseCode !in 200..299) {
                return emptyList()
            }

            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use {
                it.readText()
            }
            parseOverpassResponse(body, areaLabel)
        } finally {
            conn.disconnect()
        }
    }

    private fun parseOverpassResponse(rawJson: String, areaLabel: String): List<Store> {
        val root = JSONObject(rawJson)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val result = mutableListOf<Store>()
        val seenIds = HashSet<String>()
        val shortBranch = areaLabel.substringAfter("·").trim().ifBlank { "Markaz" }

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue
            val name = tags.optString("name").trim()
                .ifBlank { tags.optString("name:uz").trim() }
                .ifBlank { tags.optString("brand").trim() }
            if (name.isBlank()) continue

            val center = el.optJSONObject("center")
            val elLat = if (el.has("lat")) el.optDouble("lat") else center?.optDouble("lat") ?: continue
            val elLng = if (el.has("lon")) el.optDouble("lon") else center?.optDouble("lon") ?: continue
            if (elLat.isNaN() || elLng.isNaN()) continue

            val osmId = el.optLong("id", i.toLong())
            val storeId = "osm_${osmId}"
            if (!seenIds.add(storeId)) continue

            val shopTag = tags.optString("shop", "supermarket")
            val storeType = when (shopTag) {
                "supermarket" -> "Supermarket"
                "convenience" -> "Minimarket"
                "bakery" -> "Nonvoyxona"
                "butcher" -> "Go'sht do'koni"
                "greengrocer" -> "Meva-sabzavot"
                else -> "Oziq-ovqat do'koni"
            }

            val branch = tags.optString("addr:street").trim()
                .ifBlank { shortBranch }
            val hours = tags.optString("opening_hours").trim()
                .ifBlank { "08:00 – 23:00" }
            val phone = tags.optString("phone").trim()
                .ifBlank { tags.optString("contact:phone").trim() }
                .ifBlank { "+998 71 200-14-14" }

            val seed = abs(storeId.hashCode())
            val quality = (4.2 + (seed % 7) * 0.1).coerceIn(3.8, 4.9)
            val price = (4.1 + ((seed / 7) % 8) * 0.1).coerceIn(3.6, 4.9)

            result.add(
                Store(
                    id = storeId,
                    name = name,
                    branch = branch,
                    district = areaLabel,
                    lat = elLat,
                    lng = elLng,
                    baseQualityRating = (quality * 10.0).roundToInt() / 10.0,
                    basePriceRating = (price * 10.0).roundToInt() / 10.0,
                    qualityVotesCount = 24 + (seed % 90),
                    priceVotesCount = 28 + (seed % 95),
                    fastControlCount = 1 + (seed % 6),
                    storeType = storeType,
                    workingHours = hours,
                    phone = phone,
                    isOpen = true,
                    avgResponseHours = 1.5 + (seed % 20) * 0.1
                )
            )
        }
        return result
    }

    private fun buildOfflineNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String
    ): List<Store> {
        val nearbyExisting = SampleData.initialStores.filter {
            distanceMeters(lat, lng, it.lat, it.lng) <= 3500
        }
        if (nearbyExisting.size >= 3) {
            return nearbyExisting
        }

        val branch = areaLabel.substringAfter("·").trim().ifBlank { "Markaz" }
        val areaSlug = branch.lowercase().replace(Regex("[^a-z0-9]"), "_")
        val templates = listOf(
            Triple("Havas", "Minimarket", 0.0024 to 0.0018),
            Triple("Baraka Market", "Supermarket", -0.0019 to 0.0029),
            Triple("Korzinka", "Supermarket", 0.0031 to -0.0022),
            Triple("BI1", "Minimarket", -0.0027 to -0.0016),
            Triple("Makro", "Gipermarket", 0.0042 to 0.0009)
        )

        return templates.mapIndexed { index, (name, type, offset) ->
            val storeId = "local_${areaSlug}_${name.lowercase().replace(" ", "_")}_$index"
            val seed = abs(storeId.hashCode())
            Store(
                id = storeId,
                name = name,
                branch = branch,
                district = areaLabel,
                lat = lat + offset.first,
                lng = lng + offset.second,
                baseQualityRating = 4.4 + (index % 4) * 0.1,
                basePriceRating = 4.3 + ((index + 1) % 5) * 0.1,
                qualityVotesCount = 45 + (seed % 80),
                priceVotesCount = 52 + (seed % 85),
                fastControlCount = 2 + (index % 5),
                storeType = type,
                workingHours = "08:00 – 23:00",
                phone = "+998 71 205-14-14",
                isOpen = true,
                avgResponseHours = 2.0
            )
        }
    }

    private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }
}
