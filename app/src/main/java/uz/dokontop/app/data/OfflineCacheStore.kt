package uz.dokontop.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dokonDataStore by preferencesDataStore(name = "dokontop_offline_cache")

data class CachedAppSnapshot(
    val userPoints: Int,
    val selectedDistrict: String,
    val lastCacheTime: String,
    val cartItems: List<CartItem>,
    val favoriteIds: Set<String>,
    val priceAlerts: List<PriceAlertRule>,
    val familyMembers: List<FamilyMember>,
    val totalSpentUzs: Int,
    val totalSavedUzs: Int
)

class OfflineCacheStore(private val context: Context) {

    private object Keys {
        val USER_POINTS = intPreferencesKey("user_points")
        val DISTRICT = stringPreferencesKey("selected_district")
        val LAST_SYNC = stringPreferencesKey("last_sync_hhmm")
        val CART_JSON = stringPreferencesKey("cart_json")
        val FAVORITES_JSON = stringPreferencesKey("favorites_json")
        val PRICE_ALERTS_JSON = stringPreferencesKey("price_alerts_json")
        val FAMILY_JSON = stringPreferencesKey("family_json")
        val TOTAL_SPENT = intPreferencesKey("total_spent_uzs")
        val TOTAL_SAVED = intPreferencesKey("total_saved_uzs")
    }

    suspend fun loadOrNull(): CachedAppSnapshot? {
        return try {
            val prefs = context.dokonDataStore.data.first()
            val lastSync = prefs[Keys.LAST_SYNC] ?: return null
            val points = prefs[Keys.USER_POINTS] ?: 1240
            val district = prefs[Keys.DISTRICT] ?: "Toshkent · Yunusobod"
            val spent = prefs[Keys.TOTAL_SPENT] ?: 1_420_000
            val saved = prefs[Keys.TOTAL_SAVED] ?: 145_000

            val cart = parseCart(prefs[Keys.CART_JSON]) ?: SampleData.initialCart
            val favorites = parseStringSet(prefs[Keys.FAVORITES_JSON]) ?: SampleData.initialFavorites
            val priceAlerts = parsePriceAlerts(prefs[Keys.PRICE_ALERTS_JSON]) ?: SampleData.initialPriceAlerts
            val family = parseFamily(prefs[Keys.FAMILY_JSON]) ?: SampleData.initialFamilyMembers

            CachedAppSnapshot(
                userPoints = points,
                selectedDistrict = district,
                lastCacheTime = lastSync,
                cartItems = cart,
                favoriteIds = favorites,
                priceAlerts = priceAlerts,
                familyMembers = family,
                totalSpentUzs = spent,
                totalSavedUzs = saved
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun save(state: DokonTopUiState): String {
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        try {
            context.dokonDataStore.edit { prefs ->
                prefs[Keys.USER_POINTS] = state.userPoints
                prefs[Keys.DISTRICT] = state.selectedDistrict
                prefs[Keys.LAST_SYNC] = nowTime
                prefs[Keys.CART_JSON] = serializeCart(state.cartItems)
                prefs[Keys.FAVORITES_JSON] = serializeStringSet(state.favoriteProductIds)
                prefs[Keys.PRICE_ALERTS_JSON] = serializePriceAlerts(state.priceAlerts)
                prefs[Keys.FAMILY_JSON] = serializeFamily(state.familyMembers)
                prefs[Keys.TOTAL_SPENT] = state.monthlyExpense.totalSpentUzs
                prefs[Keys.TOTAL_SAVED] = state.monthlyExpense.totalSavedUzs
            }
        } catch (_: Exception) {
            // Keep UI responsive even if disk write is temporarily unavailable
        }
        return nowTime
    }

    private fun serializeCart(items: List<CartItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.productId)
                    .put("qty", item.quantity)
                    .put("checked", item.isChecked)
            )
        }
        return arr.toString()
    }

    private fun parseCart(raw: String?): List<CartItem>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            CartItem(
                productId = obj.getString("id"),
                quantity = obj.optInt("qty", 1).coerceAtLeast(1),
                isChecked = obj.optBoolean("checked", true)
            )
        }
    }

    private fun serializeStringSet(values: Set<String>): String {
        val arr = JSONArray()
        values.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun parseStringSet(raw: String?): Set<String>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        return buildSet {
            for (i in 0 until arr.length()) add(arr.getString(i))
        }
    }

    private fun serializePriceAlerts(rules: List<PriceAlertRule>): String {
        val arr = JSONArray()
        rules.forEach { rule ->
            arr.put(
                JSONObject()
                    .put("id", rule.productId)
                    .put("target", rule.targetPriceUzs)
                    .put("active", rule.isActive)
            )
        }
        return arr.toString()
    }

    private fun parsePriceAlerts(raw: String?): List<PriceAlertRule>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            PriceAlertRule(
                productId = obj.getString("id"),
                targetPriceUzs = obj.optInt("target", 10_000),
                isActive = obj.optBoolean("active", true)
            )
        }
    }

    private fun serializeFamily(members: List<FamilyMember>): String {
        val arr = JSONArray()
        members.forEach { m ->
            arr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("name", m.name)
                    .put("role", m.role)
            )
        }
        return arr.toString()
    }

    private fun parseFamily(raw: String?): List<FamilyMember>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            FamilyMember(
                id = obj.getString("id"),
                name = obj.getString("name"),
                role = obj.optString("role", "Oila a'zosi")
            )
        }
    }
}
