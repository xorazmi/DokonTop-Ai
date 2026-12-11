package uz.dokontop.app.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SearchAreaPlace(
    val id: String,
    val title: String,
    val subtitle: String,
    val lat: Double,
    val lng: Double
)

object NominatimSearchService {

    private const val TAG = "NominatimSearchService"

    val quickCityPresets: List<SearchAreaPlace> = listOf(
        SearchAreaPlace("city_tashkent", "Toshkent", "Toshkent shahri markazi", 41.3111, 69.2797),
        SearchAreaPlace("city_fergana", "Farg'ona", "Farg'ona shahri markazi", 40.3864, 71.7864),
        SearchAreaPlace("city_andijan", "Andijon", "Andijon shahri markazi", 40.7821, 72.3442),
        SearchAreaPlace("city_namangan", "Namangan", "Namangan shahri markazi", 40.9983, 71.6726),
        SearchAreaPlace("city_samarkand", "Samarqand", "Samarqand shahri markazi", 39.6542, 66.9597),
        SearchAreaPlace("city_bukhara", "Buxoro", "Buxoro shahri markazi", 39.7747, 64.4286)
    )

    suspend fun searchPlaces(query: String): List<SearchAreaPlace> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.length < 2) return@withContext emptyList()

        val uzResults = fetchFromNominatim(clean, restrictToUz = true)
        if (uzResults.isNotEmpty()) return@withContext uzResults

        fetchFromNominatim(clean, restrictToUz = false)
    }

    private fun fetchFromNominatim(query: String, restrictToUz: Boolean): List<SearchAreaPlace> {
        var conn: HttpURLConnection? = null
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val countryParam = if (restrictToUz) "&countrycodes=uz" else ""
            val endpoint =
                "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=5$countryParam&accept-language=uz,ru,en&q=$encoded"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 10000
                setRequestProperty("User-Agent", "DokonTopAndroid/1.0 (uz.dokontop.app)")
                setRequestProperty("Accept", "application/json")
            }

            if (conn.responseCode !in 200..299) {
                Log.w(TAG, "Nominatim HTTP ${conn.responseCode}")
                return emptyList()
            }

            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            val arr = JSONArray(body)
            val places = mutableListOf<SearchAreaPlace>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val lat = obj.optString("lat").toDoubleOrNull() ?: continue
                val lng = obj.optString("lon").toDoubleOrNull() ?: continue
                val placeId = obj.optString("place_id").ifBlank { "nom_$i" }
                val rawName = obj.optString("name", "").trim()
                val displayName = obj.optString("display_name", "").trim()
                val parts = displayName.split(",").map { it.trim() }.filter { it.isNotBlank() }
                val title = rawName.ifBlank { parts.firstOrNull().orEmpty().ifBlank { query } }
                val subtitle = parts.drop(1).take(2).joinToString(", ").ifBlank { displayName }
                places.add(
                    SearchAreaPlace(
                        id = placeId,
                        title = title,
                        subtitle = subtitle,
                        lat = lat,
                        lng = lng
                    )
                )
            }
            places
        } catch (e: Exception) {
            Log.e(TAG, "Nominatim search failed for '$query'", e)
            emptyList()
        } finally {
            conn?.disconnect()
        }
    }
}
