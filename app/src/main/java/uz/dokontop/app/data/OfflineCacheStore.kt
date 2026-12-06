package uz.dokontop.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import uz.dokontop.app.ui.components.ProductVisualType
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
    val totalSavedUzs: Int,
    val expiryDeals: List<ExpiryDeal>?,
    val dealReservations: List<DealReservation>?,
    val nasiyaRecords: List<NasiyaRecord>?,
    val healthPreferences: HealthPreferences?,
    val scannedReceipts: List<ScannedReceipt>?,
    val watchedProductIds: Set<String>?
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
        val EXPIRY_DEALS_JSON = stringPreferencesKey("expiry_deals_json")
        val DEAL_RESERVATIONS_JSON = stringPreferencesKey("deal_reservations_json")
        val NASIYA_JSON = stringPreferencesKey("nasiya_records_json")
        val HEALTH_PREFS_JSON = stringPreferencesKey("health_prefs_json")
        val RECEIPTS_JSON = stringPreferencesKey("scanned_receipts_json")
        val WATCHED_PRODUCTS_JSON = stringPreferencesKey("watched_products_json")
    }

    suspend fun loadOrNull(): CachedAppSnapshot? {
        return try {
            val prefs = context.dokonDataStore.data.first()
            val lastSync = prefs[Keys.LAST_SYNC] ?: return null
            val points = prefs[Keys.USER_POINTS] ?: 1240
            val district = prefs[Keys.DISTRICT] ?: "Toshkent · Yunusobod"
            val spent = prefs[Keys.TOTAL_SPENT] ?: 223_700
            val saved = prefs[Keys.TOTAL_SAVED] ?: 34_800

            val cart = parseCart(prefs[Keys.CART_JSON]) ?: SampleData.initialCart
            val favorites = parseStringSet(prefs[Keys.FAVORITES_JSON]) ?: SampleData.initialFavorites
            val priceAlerts = parsePriceAlerts(prefs[Keys.PRICE_ALERTS_JSON]) ?: SampleData.initialPriceAlerts
            val family = parseFamily(prefs[Keys.FAMILY_JSON]) ?: SampleData.initialFamilyMembers
            val expiryDeals = parseExpiryDeals(prefs[Keys.EXPIRY_DEALS_JSON])
            val reservations = parseDealReservations(prefs[Keys.DEAL_RESERVATIONS_JSON])
            val nasiya = parseNasiyaRecords(prefs[Keys.NASIYA_JSON])
            val healthPrefs = parseHealthPreferences(prefs[Keys.HEALTH_PREFS_JSON])
            val receipts = parseScannedReceipts(prefs[Keys.RECEIPTS_JSON])
            val watched = parseStringSet(prefs[Keys.WATCHED_PRODUCTS_JSON])

            CachedAppSnapshot(
                userPoints = points,
                selectedDistrict = district,
                lastCacheTime = lastSync,
                cartItems = cart,
                favoriteIds = favorites,
                priceAlerts = priceAlerts,
                familyMembers = family,
                totalSpentUzs = spent,
                totalSavedUzs = saved,
                expiryDeals = expiryDeals,
                dealReservations = reservations,
                nasiyaRecords = nasiya,
                healthPreferences = healthPrefs,
                scannedReceipts = receipts,
                watchedProductIds = watched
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
                prefs[Keys.EXPIRY_DEALS_JSON] = serializeExpiryDeals(state.expiryDeals)
                prefs[Keys.DEAL_RESERVATIONS_JSON] = serializeDealReservations(state.dealReservations)
                prefs[Keys.NASIYA_JSON] = serializeNasiyaRecords(state.nasiyaRecords)
                prefs[Keys.HEALTH_PREFS_JSON] = serializeHealthPreferences(state.healthPreferences)
                prefs[Keys.RECEIPTS_JSON] = serializeScannedReceipts(state.scannedReceipts)
                prefs[Keys.WATCHED_PRODUCTS_JSON] = serializeStringSet(state.watchedProductIds)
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

    private fun serializeExpiryDeals(deals: List<ExpiryDeal>): String {
        val arr = JSONArray()
        deals.forEach { d ->
            arr.put(
                JSONObject()
                    .put("id", d.id)
                    .put("storeId", d.storeId)
                    .put("storeName", d.storeName)
                    .put("productId", d.productId)
                    .put("productName", d.productName)
                    .put("category", d.category.name)
                    .put("visual", d.visualType.name)
                    .put("unit", d.unit)
                    .put("orig", d.originalPrice)
                    .put("disc", d.discountPrice)
                    .put("pct", d.discountPercent)
                    .put("days", d.daysLeft)
                    .put("expLabel", d.expiryDateLabel)
                    .put("totalQty", d.totalQty)
                    .put("remQty", d.remainingQty)
                    .put("views", d.viewsCount)
                    .put("resCount", d.reservedCount)
                    .put("active", d.isActive)
                    .put("expSoon", d.isExpirySoon)
                    .put("notify", d.notifyNearbyRadius)
            )
        }
        return arr.toString()
    }

    private fun parseExpiryDeals(raw: String?): List<ExpiryDeal>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        if (arr.length() == 0) return null
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val cat = runCatching { ProductCategory.valueOf(o.optString("category", "ASOSIY")) }
                .getOrDefault(ProductCategory.ASOSIY)
            val vis = runCatching { ProductVisualType.valueOf(o.optString("visual", "MILK")) }
                .getOrDefault(ProductVisualType.MILK)
            ExpiryDeal(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                storeName = o.getString("storeName"),
                productId = o.getString("productId"),
                productName = o.getString("productName"),
                category = cat,
                visualType = vis,
                unit = o.optString("unit", "1 dona"),
                originalPrice = o.optInt("orig", 12_000),
                discountPrice = o.optInt("disc", 8_000),
                discountPercent = o.optInt("pct", 30),
                daysLeft = o.optInt("days", 3),
                expiryDateLabel = o.optString("expLabel", "9-dekabrgacha"),
                totalQty = o.optInt("totalQty", 10),
                remainingQty = o.optInt("remQty", 5),
                viewsCount = o.optInt("views", 60),
                reservedCount = o.optInt("resCount", 3),
                isActive = o.optBoolean("active", true),
                isExpirySoon = o.optBoolean("expSoon", true),
                notifyNearbyRadius = o.optBoolean("notify", true)
            )
        }
    }

    private fun serializeDealReservations(reservations: List<DealReservation>): String {
        val arr = JSONArray()
        reservations.forEach { r ->
            arr.put(
                JSONObject()
                    .put("code", r.code)
                    .put("dealId", r.dealId)
                    .put("storeId", r.storeId)
                    .put("storeName", r.storeName)
                    .put("productName", r.productName)
                    .put("visual", r.visualType.name)
                    .put("unit", r.unit)
                    .put("expLabel", r.expiryDateLabel)
                    .put("qty", r.quantity)
                    .put("total", r.totalPrice)
                    .put("saved", r.savedAmount)
                    .put("ts", r.timestamp)
                    .put("status", r.status)
            )
        }
        return arr.toString()
    }

    private fun parseDealReservations(raw: String?): List<DealReservation>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val vis = runCatching { ProductVisualType.valueOf(o.optString("visual", "MILK")) }
                .getOrDefault(ProductVisualType.MILK)
            DealReservation(
                code = o.getString("code"),
                dealId = o.getString("dealId"),
                storeId = o.getString("storeId"),
                storeName = o.getString("storeName"),
                productName = o.getString("productName"),
                visualType = vis,
                unit = o.optString("unit", "1 dona"),
                expiryDateLabel = o.optString("expLabel", "9-dekabrgacha"),
                quantity = o.optInt("qty", 1),
                totalPrice = o.optInt("total", 10_000),
                savedAmount = o.optInt("saved", 4_000),
                timestamp = o.optLong("ts", System.currentTimeMillis() / 1000L),
                status = o.optString("status", "Kutilmoqda")
            )
        }
    }

    private fun serializeNasiyaRecords(records: List<NasiyaRecord>): String {
        val arr = JSONArray()
        records.forEach { n ->
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("storeId", n.storeId)
                    .put("storeName", n.storeName)
                    .put("customerName", n.customerName)
                    .put("customerPhone", n.customerPhone)
                    .put("isShopper", n.isCurrentShopper)
                    .put("items", n.itemsSummary)
                    .put("amount", n.amount)
                    .put("created", n.createdDateLabel)
                    .put("due", n.dueDateLabel)
                    .put("days", n.daysUntilDue)
                    .put("status", n.status.name)
                    .put("remSent", n.reminderSent)
                    .put("trust", n.trustScore)
                    .put("dispute", n.disputeNote ?: "")
            )
        }
        return arr.toString()
    }

    private fun parseNasiyaRecords(raw: String?): List<NasiyaRecord>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        if (arr.length() == 0) return null
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val status = runCatching { NasiyaStatus.valueOf(o.optString("status", "ACTIVE")) }
                .getOrDefault(NasiyaStatus.ACTIVE)
            val dispute = o.optString("dispute", "").ifBlank { null }
            NasiyaRecord(
                id = o.getString("id"),
                storeId = o.getString("storeId"),
                storeName = o.getString("storeName"),
                customerName = o.getString("customerName"),
                customerPhone = o.optString("customerPhone", ""),
                isCurrentShopper = o.optBoolean("isShopper", false),
                itemsSummary = o.optString("items", ""),
                amount = o.optInt("amount", 0),
                createdDateLabel = o.optString("created", "Bugun"),
                dueDateLabel = o.optString("due", "3 kun qoldi"),
                daysUntilDue = o.optInt("days", 3),
                status = status,
                reminderSent = o.optBoolean("remSent", false),
                trustScore = o.optInt("trust", 94),
                disputeNote = dispute
            )
        }
    }

    private fun serializeHealthPreferences(p: HealthPreferences): String {
        return JSONObject()
            .put("diabetes", p.diabetesControl)
            .put("children", p.hasYoungChildren)
            .put("gmo", p.avoidGmoAndECodes)
            .put("lactose", p.lactoseAllergy)
            .toString()
    }

    private fun parseHealthPreferences(raw: String?): HealthPreferences? {
        if (raw.isNullOrBlank()) return null
        val o = JSONObject(raw)
        return HealthPreferences(
            diabetesControl = o.optBoolean("diabetes", true),
            hasYoungChildren = o.optBoolean("children", true),
            avoidGmoAndECodes = o.optBoolean("gmo", true),
            lactoseAllergy = o.optBoolean("lactose", false)
        )
    }

    private fun serializeScannedReceipts(receipts: List<ScannedReceipt>): String {
        val arr = JSONArray()
        receipts.forEach { r ->
            val itemsArr = JSONArray()
            r.items.forEach { item ->
                itemsArr.put(
                    JSONObject()
                        .put("pid", item.productId ?: "")
                        .put("name", item.name)
                        .put("cat", item.category.name)
                        .put("qty", item.qty)
                        .put("price", item.price)
                )
            }
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("fiscalId", r.fiscalId)
                    .put("storeId", r.storeId)
                    .put("storeName", r.storeName)
                    .put("date", r.dateLabel)
                    .put("total", r.totalAmount)
                    .put("saved", r.savedAmount)
                    .put("warnings", r.healthWarningCount)
                    .put("items", itemsArr)
            )
        }
        return arr.toString()
    }

    private fun parseScannedReceipts(raw: String?): List<ScannedReceipt>? {
        if (raw.isNullOrBlank()) return null
        val arr = JSONArray(raw)
        if (arr.length() == 0) return null
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val itemsArr = o.optJSONArray("items") ?: JSONArray()
            val items = List(itemsArr.length()) { j ->
                val io = itemsArr.getJSONObject(j)
                val cat = runCatching { ProductCategory.valueOf(io.optString("cat", "ASOSIY")) }
                    .getOrDefault(ProductCategory.ASOSIY)
                ReceiptLineItem(
                    productId = io.optString("pid", "").ifBlank { null },
                    name = io.optString("name", "Mahsulot"),
                    category = cat,
                    qty = io.optInt("qty", 1),
                    price = io.optInt("price", 0)
                )
            }
            ScannedReceipt(
                id = o.getString("id"),
                fiscalId = o.optString("fiscalId", "FM-2026-0001"),
                storeId = o.optString("storeId", "havas_yunusobod"),
                storeName = o.optString("storeName", "Do'kon"),
                dateLabel = o.optString("date", "Bugun"),
                totalAmount = o.optInt("total", 0),
                items = items,
                healthWarningCount = o.optInt("warnings", 0),
                savedAmount = o.optInt("saved", 0)
            )
        }
    }
}
