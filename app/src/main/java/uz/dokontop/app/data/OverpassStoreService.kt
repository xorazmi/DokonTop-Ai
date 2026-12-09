package uz.dokontop.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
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

    private val endpoints = listOf(
        "https://overpass-api.de/api/interpreter",
        "https://overpass.kumi.systems/api/interpreter"
    )

    private const val OSM_SHOP_REGEX =
        "supermarket|convenience|grocery|general|kiosk|greengrocer|bakery|butcher|department_store|mall|wholesale"

    suspend fun fetchNearbyStores(
        lat: Double,
        lng: Double,
        areaLabel: String,
        radiusMeters: Int = 2500
    ): OverpassFetchResult = withContext(Dispatchers.IO) {
        val query = """
            [out:json][timeout:12];
            (
              node["shop"~"$OSM_SHOP_REGEX"](around:$radiusMeters,$lat,$lng);
              way["shop"~"$OSM_SHOP_REGEX"](around:$radiusMeters,$lat,$lng);
              relation["shop"~"$OSM_SHOP_REGEX"](around:$radiusMeters,$lat,$lng);
            );
            out center 60;
        """.trimIndent()

        for (endpoint in endpoints) {
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = URL("$endpoint?data=$encoded")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 10000
                    setRequestProperty("User-Agent", "DokonTopAndroid/1.0")
                    setRequestProperty("Accept", "application/json")
                }

                if (conn.responseCode in 200..299) {
                    val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
                    conn.disconnect()
                    val parsed = parseOverpassResponse(body, lat, lng, areaLabel)
                    if (parsed.isNotEmpty()) {
                        return@withContext OverpassFetchResult(
                            stores = parsed,
                            isFromLiveOsm = true
                        )
                    }
                } else {
                    conn.disconnect()
                }
            } catch (_: Exception) {
                // Try next mirror or graceful offline fallback
            }
        }

        OverpassFetchResult(
            stores = buildOfflineFallbackStores(lat, lng, areaLabel),
            isFromLiveOsm = false
        )
    }

    private fun parseOverpassResponse(
        jsonBody: String,
        userLat: Double,
        userLng: Double,
        areaLabel: String
    ): List<Store> {
        val root = JSONObject(jsonBody)
        val elements = root.optJSONArray("elements") ?: return emptyList()
        val seenKeys = mutableSetOf<String>()
        val results = mutableListOf<Store>()

        for (i in 0 until elements.length()) {
            val el = elements.optJSONObject(i) ?: continue
            val tags = el.optJSONObject("tags") ?: continue
            val rawName = tags.optString("name:uz")
                .ifBlank { tags.optString("name") }
                .ifBlank { tags.optString("brand") }
                .trim()
            if (rawName.isBlank()) continue

            val center = el.optJSONObject("center")
            val elLat = if (el.has("lat")) el.optDouble("lat", Double.NaN) else center?.optDouble("lat", Double.NaN) ?: Double.NaN
            val elLng = if (el.has("lon")) el.optDouble("lon", Double.NaN) else center?.optDouble("lon", Double.NaN) ?: Double.NaN
            if (elLat.isNaN() || elLng.isNaN()) continue

            val elType = el.optString("type", "node").trim().lowercase().ifBlank { "node" }
            val idNum = el.optLong("id", i.toLong())
            val canonicalOsmId = "$elType/$idNum"
            val dedupKey = "${rawName.lowercase()}_${(elLat * 500).roundToInt()}_${(elLng * 500).roundToInt()}"
            if (!seenKeys.add(dedupKey)) continue

            val street = tags.optString("addr:street").trim()
            val branch = street.ifBlank { areaLabel.substringAfter("·").trim().ifBlank { "Yaqin filial" } }
            val shopKind = tags.optString("shop", "").trim().lowercase()
            val classifiedType = StoreType.fromOsmShopTag(shopKind, rawName)

            val seed = abs((rawName + idNum).hashCode())
            val baseQuality = when {
                rawName.contains("havas", true) || rawName.contains("korzinka", true) -> 4.6 + (seed % 3) * 0.1
                rawName.contains("baraka", true) || rawName.contains("makro", true) || rawName.contains("bi1", true) -> 4.5 + (seed % 3) * 0.1
                else -> 4.2 + (seed % 6) * 0.1
            }.coerceAtMost(4.9)

            val basePrice = when {
                rawName.contains("havas", true) || rawName.contains("bi1", true) -> 4.6 + (seed % 2) * 0.1
                rawName.contains("baraka", true) || rawName.contains("makro", true) -> 4.4 + (seed % 3) * 0.1
                rawName.contains("korzinka", true) -> 4.2 + (seed % 2) * 0.1
                else -> 4.1 + (seed % 6) * 0.1
            }.coerceAtMost(4.8)

            val hours = tags.optString("opening_hours").ifBlank { "08:00 – 23:00" }
            val phone = tags.optString("phone").ifBlank { "+998 71 200-${10 + (seed % 89)}-${10 + ((seed / 7) % 89)}" }

            results.add(
                Store(
                    id = "osm_$idNum",
                    name = rawName,
                    branch = branch,
                    district = areaLabel,
                    lat = elLat,
                    lng = elLng,
                    baseQualityRating = (baseQuality * 10.0).roundToInt() / 10.0,
                    basePriceRating = (basePrice * 10.0).roundToInt() / 10.0,
                    qualityVotesCount = 45 + (seed % 160),
                    priceVotesCount = 40 + (seed % 150),
                    fastControlCount = 2 + (seed % 8),
                    hasFakeDiscountFlag = false,
                    storeType = classifiedType.labelUz,
                    storeTypeCode = classifiedType.code,
                    workingHours = hours,
                    phone = phone,
                    isOpen = true,
                    avgResponseHours = (1.5 + (seed % 18) * 0.1).let { (it * 10.0).roundToInt() / 10.0 },
                    osmId = canonicalOsmId,
                    status = "approved",
                    isFromSupabase = false
                )
            )
        }

        return results
            .sortedBy { haversineMeters(userLat, userLng, it.displayLat, it.displayLng) }
            .take(40)
    }

    private fun buildOfflineFallbackStores(lat: Double, lng: Double, areaLabel: String): List<Store> {
        val branchTag = areaLabel.substringAfter("·").trim().ifBlank { "Markaz" }
        val nearExisting = SampleData.initialStores.filter {
            haversineMeters(lat, lng, it.displayLat, it.displayLng) <= 6500
        }
        if (nearExisting.size >= 4) {
            return nearExisting.sortedBy { haversineMeters(lat, lng, it.displayLat, it.displayLng) }
        }

        return listOf(
            Store(
                id = "local_havas_${(lat * 100).roundToInt()}",
                name = "Havas",
                branch = branchTag,
                district = areaLabel,
                lat = lat + 0.0024,
                lng = lng + 0.0018,
                baseQualityRating = 4.8,
                basePriceRating = 4.7,
                qualityVotesCount = 128,
                priceVotesCount = 136,
                fastControlCount = 8,
                storeType = "Minimarket",
                workingHours = "08:00 – 23:00",
                phone = "+998 71 205-95-95",
                avgResponseHours = 1.7
            ),
            Store(
                id = "local_baraka_${(lat * 100).roundToInt()}",
                name = "Baraka Market",
                branch = branchTag,
                district = areaLabel,
                lat = lat - 0.0021,
                lng = lng + 0.0026,
                baseQualityRating = 4.6,
                basePriceRating = 4.6,
                qualityVotesCount = 92,
                priceVotesCount = 104,
                fastControlCount = 6,
                storeType = "Supermarket",
                workingHours = "08:00 – 23:00",
                phone = "+998 78 140-14-14",
                avgResponseHours = 2.0
            ),
            Store(
                id = "local_korzinka_${(lat * 100).roundToInt()}",
                name = "Korzinka",
                branch = branchTag,
                district = areaLabel,
                lat = lat + 0.0016,
                lng = lng - 0.0031,
                baseQualityRating = 4.7,
                basePriceRating = 4.3,
                qualityVotesCount = 186,
                priceVotesCount = 174,
                fastControlCount = 5,
                storeType = "Supermarket",
                workingHours = "08:00 – 00:00",
                phone = "+998 78 140-14-20",
                avgResponseHours = 2.3
            ),
            Store(
                id = "local_bi1_${(lat * 100).roundToInt()}",
                name = "BI1",
                branch = branchTag,
                district = areaLabel,
                lat = lat - 0.0032,
                lng = lng - 0.0019,
                baseQualityRating = 4.6,
                basePriceRating = 4.7,
                qualityVotesCount = 84,
                priceVotesCount = 91,
                fastControlCount = 4,
                storeType = "Minimarket",
                workingHours = "08:00 – 23:00",
                phone = "+998 71 268-11-20",
                avgResponseHours = 1.9
            )
        )
    }

    private fun haversineMeters(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }
}
