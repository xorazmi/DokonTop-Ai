package uz.dokontop.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.theme.formatSom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class DokonTopViewModel(application: Application) : AndroidViewModel(application) {

    private val cacheStore = OfflineCacheStore(application.applicationContext)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<DokonTopUiState> = _uiState.asStateFlow()

    init {
        loadCachedState()
        startCountdownTicker()
    }

    private fun createInitialState(): DokonTopUiState {
        val now = System.currentTimeMillis() / 1000L
        val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        return DokonTopUiState(
            lastCacheTime = hhmm,
            nowEpochSec = now,
            stores = SampleData.initialStores,
            products = SampleData.initialProducts,
            alerts = SampleData.initialAlerts(now),
            promotions = SampleData.initialPromotions,
            dehqonMarkets = SampleData.dehqonMarkets,
            cartItems = SampleData.initialCart,
            favoriteProductIds = SampleData.initialFavorites,
            priceAlerts = SampleData.initialPriceAlerts,
            familyMembers = SampleData.initialFamilyMembers,
            silentPrompt = SilentShopperPrompt(
                storeId = "havas_yunusobod",
                storeName = "Havas · Yunusobod",
                visitText = "Kecha Havas'da bo'ldingiz — mahsulotlar sifati qanday edi?",
                isQrVerified = true
            )
        )
    }

    private fun loadCachedState() {
        viewModelScope.launch {
            val cached = cacheStore.loadOrNull() ?: return@launch
            _uiState.update { current ->
                current.copy(
                    userPoints = cached.userPoints,
                    selectedDistrict = cached.selectedDistrict,
                    lastCacheTime = cached.lastCacheTime,
                    cartItems = cached.cartItems,
                    favoriteProductIds = cached.favoriteIds,
                    priceAlerts = cached.priceAlerts,
                    familyMembers = cached.familyMembers,
                    monthlyExpense = current.monthlyExpense.copy(
                        totalSpentUzs = cached.totalSpentUzs,
                        totalSavedUzs = cached.totalSavedUzs
                    )
                )
            }
        }
    }

    private fun persistAsync() {
        viewModelScope.launch {
            val syncedTime = cacheStore.save(_uiState.value)
            _uiState.update { it.copy(lastCacheTime = syncedTime) }
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val now = System.currentTimeMillis() / 1000L
                _uiState.update { state ->
                    var anyBecameOverdue = false
                    val updatedAlerts = state.alerts.map { alert ->
                        if (alert.status == AlertStatus.PRIVATE_24H && now >= alert.deadlineEpochSec) {
                            anyBecameOverdue = true
                            alert.copy(
                                status = AlertStatus.PUBLIC_OVERDUE,
                                penaltyApplied = 1.0
                            )
                        } else {
                            alert
                        }
                    }
                    state.copy(
                        nowEpochSec = now,
                        alerts = if (anyBecameOverdue) updatedAlerts else state.alerts
                    )
                }
            }
        }
    }

    // ---------- COMPUTED METRICS (Unified Reactive Calculations) ----------

    fun computeStoreMetrics(state: DokonTopUiState = _uiState.value): List<StoreComputedMetrics> {
        val checkedCart = state.cartItems.filter { it.isChecked }
        val productMap = state.products.associateBy { it.id }

        val rawMetrics = state.stores.map { store ->
            val storeAlerts = state.alerts.filter { it.storeId == store.id }
            val overdueCount = storeAlerts.count { it.status == AlertStatus.PUBLIC_OVERDUE }
            val resolvedRecentCount = storeAlerts.count {
                it.status == AlertStatus.RESOLVED_IN_24H || it.status == AlertStatus.RESOLVED_AFTER_24H
            }
            val totalPenalty = storeAlerts.sumOf { it.penaltyApplied }
            val effectiveQuality = (store.baseQualityRating - totalPenalty).coerceIn(1.0, 5.0)
            val effectivePrice = store.basePriceRating.coerceIn(1.0, 5.0)
            val distance = haversineMeters(state.userLat, state.userLng, store.lat, store.lng)

            val cartTotal = if (checkedCart.isEmpty()) {
                // Default reference basket of 5 core items
                state.products.take(5).sumOf { it.priceByStore[store.id] ?: it.minPriceUzs }
            } else {
                checkedCart.sumOf { item ->
                    val prod = productMap[item.productId]
                    val unitPrice = prod?.priceByStore?.get(store.id) ?: prod?.minPriceUzs ?: 0
                    unitPrice * item.quantity
                }
            }

            val tier = when {
                overdueCount > 0 || effectiveQuality < 3.5 -> StoreTier.RED
                effectiveQuality >= 4.5 -> StoreTier.GREEN
                else -> StoreTier.AMBER
            }

            StoreComputedMetrics(
                store = store,
                effectiveQualityRating = (effectiveQuality * 10.0).roundToInt() / 10.0,
                effectivePriceRating = (effectivePrice * 10.0).roundToInt() / 10.0,
                distanceMeters = distance,
                overdueAlertsCount = overdueCount,
                resolvedRecentCount = resolvedRecentCount,
                nominations = emptyList(),
                tier = tier,
                cartTotalUzs = cartTotal
            )
        }

        // Compute dynamic 3 Nominations across all stores
        val bestQualityId = rawMetrics
            .filter { it.overdueAlertsCount == 0 }
            .maxByOrNull { it.effectiveQualityRating * 10 + it.store.fastControlCount * 0.1 }
            ?.store?.id

        val cheapestId = rawMetrics
            .filter { !it.store.hasFakeDiscountFlag }
            .minByOrNull { it.cartTotalUzs }
            ?.store?.id

        val bestOverallId = rawMetrics
            .filter { it.overdueAlertsCount == 0 }
            .maxByOrNull { it.effectiveQualityRating + it.effectivePriceRating }
            ?.store?.id

        return rawMetrics.map { m ->
            val noms = buildList {
                if (m.store.id == bestQualityId || (m.effectiveQualityRating >= 4.7 && m.overdueAlertsCount == 0)) {
                    add(StoreNomination.ENG_SIFATLI)
                }
                if (m.store.id == cheapestId || (m.effectivePriceRating >= 4.7 && !m.store.hasFakeDiscountFlag)) {
                    add(StoreNomination.ENG_ARZON)
                }
                if (m.store.id == bestOverallId || (m.effectiveQualityRating >= 4.6 && m.effectivePriceRating >= 4.6 && m.overdueAlertsCount == 0)) {
                    add(StoreNomination.ENG_YAXSHI)
                }
            }.distinct()
            m.copy(nominations = noms)
        }.sortedBy { it.distanceMeters }
    }

    fun getStoreMetrics(storeId: String, state: DokonTopUiState = _uiState.value): StoreComputedMetrics? {
        return computeStoreMetrics(state).firstOrNull { it.store.id == storeId }
    }

    fun getAreaCleanShelfPercent(state: DokonTopUiState = _uiState.value): Int {
        val totalStores = state.stores.size.coerceAtLeast(1)
        val storesWithOverdue = state.alerts
            .filter { it.status == AlertStatus.PUBLIC_OVERDUE }
            .map { it.storeId }
            .toSet()
            .size
        val ratio = ((totalStores - storesWithOverdue).toDouble() / totalStores.toDouble()) * 100.0
        return ratio.roundToInt().coerceIn(60, 100)
    }

    fun getNeighborhoodBenchmarks(storeId: String, state: DokonTopUiState = _uiState.value): List<NeighborhoodBenchmark> {
        return state.products.take(5).map { product ->
            val storePrice = product.priceByStore[storeId] ?: product.avgPriceUzs
            NeighborhoodBenchmark(
                productName = "${product.name} · ${product.unitLabel}",
                yourPriceUzs = storePrice,
                areaAvgPriceUzs = product.avgPriceUzs
            )
        }.sortedByDescending { it.differenceUzs }
    }

    // ---------- LOCATION & MODE ----------

    fun updateUserLocation(lat: Double, lng: Double, isLiveGps: Boolean) {
        _uiState.update { it.copy(userLat = lat, userLng = lng, hasLiveGps = isLiveGps) }
    }

    fun selectDistrict(district: String) {
        val coords = when {
            district.contains("Chilonzor") -> 41.2875 to 69.2145
            district.contains("Mirzo") -> 41.3260 to 69.3180
            district.contains("Shayxontohur") -> 41.3190 to 69.2460
            district.contains("Yakkasaroy") -> 41.2910 to 69.2610
            district.contains("Mirobod") -> 41.2980 to 69.2750
            else -> 41.3485 to 69.2860
        }
        _uiState.update {
            it.copy(
                selectedDistrict = district,
                userLat = coords.first,
                userLng = coords.second
            )
        }
        persistAsync()
    }

    fun setBusinessMode(enabled: Boolean) {
        _uiState.update { it.copy(isBusinessMode = enabled) }
    }

    fun selectBusinessStore(storeId: String) {
        _uiState.update { it.copy(activeBusinessStoreId = storeId) }
    }

    fun setMapFilter(filter: MapFilter) {
        _uiState.update { it.copy(activeMapFilter = filter) }
    }

    fun selectMapStore(storeId: String?) {
        _uiState.update { it.copy(selectedMapStoreId = storeId) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // ---------- TIER 1: QUALITY ALERTS & 24-HOUR PRIVATE WARNING SYSTEM ----------

    fun submitQualityReport(
        storeId: String,
        productName: String,
        visualType: ProductVisualType,
        alertType: AlertType,
        note: String
    ) {
        val now = System.currentTimeMillis() / 1000L
        val rewardPoints = if (alertType == AlertType.EXPIRED_PRODUCT) 20 else 10
        val newAlert = QualityAlert(
            id = "alert_${now}_${(100..999).random()}",
            storeId = storeId,
            productName = productName,
            visualType = visualType,
            alertType = alertType,
            note = note.ifBlank {
                if (alertType == AlertType.EXPIRED_PRODUCT) {
                    "Jonli kamera orqali muddati o'tgan tovar aniqlandi."
                } else {
                    "Rastadagi narx o'rtacha bozor narxidan yuqori."
                }
            },
            createdEpochSec = now,
            deadlineEpochSec = now + 24 * 3600L,
            status = AlertStatus.PRIVATE_24H,
            submittedByCurrentUser = true
        )

        val storeTitle = _uiState.value.stores.firstOrNull { it.id == storeId }?.fullTitle ?: "Do'kon"
        _uiState.update { state ->
            state.copy(
                alerts = listOf(newAlert) + state.alerts,
                userPoints = state.userPoints + rewardPoints,
                activeBusinessStoreId = storeId,
                snackbarMessage = "$storeTitle uchun 24 soatlik yopiq ogohlantirish yuborildi (+$rewardPoints ball)"
            )
        }
        persistAsync()
    }

    fun resolveAlertAsOwner(alertId: String, explanation: String) {
        val now = System.currentTimeMillis() / 1000L
        _uiState.update { state ->
            var targetStoreId: String? = null
            var wasWithin24h = false

            val updatedAlerts = state.alerts.map { alert ->
                if (alert.id == alertId) {
                    targetStoreId = alert.storeId
                    wasWithin24h = alert.status == AlertStatus.PRIVATE_24H
                    if (wasWithin24h) {
                        alert.copy(
                            status = AlertStatus.RESOLVED_IN_24H,
                            ownerExplanation = explanation.ifBlank {
                                "Muddati o'tgan mahsulot darhol olib tashlandi va yangi partiya joylandi."
                            },
                            resolvedEpochSec = now,
                            penaltyApplied = 0.0
                        )
                    } else {
                        // Resolved AFTER 24h -> partial recovery (-1.0 -> -0.4), stays public with Oldin -> Keyin proof
                        alert.copy(
                            status = AlertStatus.RESOLVED_AFTER_24H,
                            ownerExplanation = explanation.ifBlank {
                                "Muammo bartaraf etildi, yangi mahsulot qo'yildi va isbot rasmi yuklandi."
                            },
                            resolvedEpochSec = now,
                            penaltyApplied = 0.4
                        )
                    }
                } else {
                    alert
                }
            }

            val updatedStores = state.stores.map { store ->
                if (store.id == targetStoreId && wasWithin24h) {
                    store.copy(fastControlCount = store.fastControlCount + 1)
                } else {
                    store
                }
            }

            val msg = if (wasWithin24h) {
                "24 soat ichida hal qilindi! Reyting saqlab qolindi · Tezkor nazorat +1"
            } else {
                "Hal qilindi ✓ · Oldin → Keyin isboti joylandi (jarima -1.0 dan -0.4 ga yumshatildi)"
            }

            state.copy(
                alerts = updatedAlerts,
                stores = updatedStores,
                snackbarMessage = msg
            )
        }
    }

    /** Demo helper inside Business Cabinet to watch a 24h private warning expire live */
    fun simulateExpireAlertTimer(alertId: String) {
        val now = System.currentTimeMillis() / 1000L
        _uiState.update { state ->
            val updatedAlerts = state.alerts.map { alert ->
                if (alert.id == alertId && alert.status == AlertStatus.PRIVATE_24H) {
                    alert.copy(
                        deadlineEpochSec = now - 1,
                        status = AlertStatus.PUBLIC_OVERDUE,
                        penaltyApplied = 1.0
                    )
                } else {
                    alert
                }
            }
            state.copy(
                alerts = updatedAlerts,
                snackbarMessage = "24 soat tugadi: ogohlantirish xaritada ommaviy bo'ldi (-1.0 sifat reytingi)"
            )
        }
    }

    // ---------- SILENT SHOPPER & FAIR RATING RECOVERY (7-day Anti-Fraud + 3x QR weight) ----------

    fun dismissSilentPrompt() {
        _uiState.update { it.copy(silentPrompt = null) }
    }

    fun submitStoreRating(
        storeId: String,
        qualityPositive: Boolean,
        pricePerception: PricePerception,
        isQrVerified: Boolean
    ): Boolean {
        val now = System.currentTimeMillis() / 1000L
        val sevenDaysSec = 7 * 24 * 3600L
        val lastRated = _uiState.value.lastRatedStoreEpochSec[storeId]
        if (lastRated != null && (now - lastRated) < sevenDaysSec) {
            _uiState.update {
                it.copy(
                    snackbarMessage = "Himoya qoidasi: bir do'konni 7 kunda faqat 1 marta baholash mumkin"
                )
            }
            return false
        }

        val weight = if (isQrVerified) 3 else 1
        val qualityScore = if (qualityPositive) 5.0 else 2.2
        val priceScore = pricePerception.score

        _uiState.update { state ->
            val updatedStores = state.stores.map { store ->
                if (store.id == storeId) {
                    val newQCount = store.qualityVotesCount + weight
                    val newQ = ((store.baseQualityRating * store.qualityVotesCount) + qualityScore * weight) / newQCount
                    val newPCount = store.priceVotesCount + weight
                    val newP = ((store.basePriceRating * store.priceVotesCount) + priceScore * weight) / newPCount
                    store.copy(
                        baseQualityRating = (newQ * 100.0).roundToInt() / 100.0,
                        basePriceRating = (newP * 100.0).roundToInt() / 100.0,
                        qualityVotesCount = newQCount,
                        priceVotesCount = newPCount,
                        qualityRatingDelta = if (qualityPositive) 0.1 else -0.1
                    )
                } else {
                    store
                }
            }
            val weightText = if (isQrVerified) " (QR chek · 3x ta'sir)" else ""
            state.copy(
                stores = updatedStores,
                userPoints = state.userPoints + 5,
                silentPrompt = if (state.silentPrompt?.storeId == storeId) null else state.silentPrompt,
                lastRatedStoreEpochSec = state.lastRatedStoreEpochSec + (storeId to now),
                snackbarMessage = "Rahmat! Do'kon reytingi yangilandi (+5 ball)$weightText"
            )
        }
        persistAsync()
        return true
    }

    fun logSoliqQrReceipt(storeId: String, receiptTotalUzs: Int, estimatedSavingsUzs: Int) {
        val storeName = _uiState.value.stores.firstOrNull { it.id == storeId }?.fullTitle ?: "Havas · Yunusobod"
        _uiState.update { state ->
            state.copy(
                userPoints = state.userPoints + 15,
                monthlyExpense = state.monthlyExpense.copy(
                    totalSpentUzs = state.monthlyExpense.totalSpentUzs + receiptTotalUzs,
                    totalSavedUzs = state.monthlyExpense.totalSavedUzs + estimatedSavingsUzs,
                    receiptsScanned = state.monthlyExpense.receiptsScanned + 1
                ),
                silentPrompt = SilentShopperPrompt(
                    storeId = storeId,
                    storeName = storeName,
                    visitText = "Hozirgina $storeName chekini skaner qildingiz — sifat va narx qanday edi?",
                    isQrVerified = true
                ),
                snackbarMessage = "Soliq QR chek saqlandi: ${formatSom(receiptTotalUzs)} (+15 ball)"
            )
        }
        persistAsync()
    }

    // ---------- CART, FAVORITES, PRICE ALERTS, OILAM & B2B PROMOS ----------

    fun addToCart(productId: String) {
        _uiState.update { state ->
            val existing = state.cartItems.firstOrNull { it.productId == productId }
            val updated = if (existing != null) {
                state.cartItems.map {
                    if (it.productId == productId) it.copy(quantity = it.quantity + 1, isChecked = true)
                    else it
                }
            } else {
                state.cartItems + CartItem(productId = productId, quantity = 1, isChecked = true)
            }
            val prodName = state.products.firstOrNull { it.id == productId }?.name ?: "Mahsulot"
            state.copy(
                cartItems = updated,
                snackbarMessage = "$prodName savatga qo'shildi"
            )
        }
        persistAsync()
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        _uiState.update { state ->
            val updated = state.cartItems.mapNotNull { item ->
                if (item.productId == productId) {
                    val newQty = item.quantity + delta
                    if (newQty <= 0) null else item.copy(quantity = newQty)
                } else {
                    item
                }
            }
            state.copy(cartItems = updated)
        }
        persistAsync()
    }

    fun toggleCartItemChecked(productId: String) {
        _uiState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.productId == productId) item.copy(isChecked = !item.isChecked) else item
                }
            )
        }
        persistAsync()
    }

    fun toggleFavoriteProduct(productId: String) {
        _uiState.update { state ->
            val next = if (productId in state.favoriteProductIds) {
                state.favoriteProductIds - productId
            } else {
                state.favoriteProductIds + productId
            }
            state.copy(favoriteProductIds = next)
        }
        persistAsync()
    }

    fun upsertPriceAlert(productId: String, targetPriceUzs: Int) {
        _uiState.update { state ->
            val others = state.priceAlerts.filterNot { it.productId == productId }
            val prodName = state.products.firstOrNull { it.id == productId }?.name ?: "Mahsulot"
            state.copy(
                priceAlerts = listOf(PriceAlertRule(productId, targetPriceUzs, true)) + others,
                snackbarMessage = "$prodName uchun ${formatSom(targetPriceUzs)} narx eslatmasi yoqildi"
            )
        }
        persistAsync()
    }

    fun removePriceAlert(productId: String) {
        _uiState.update { state ->
            state.copy(
                priceAlerts = state.priceAlerts.filterNot { it.productId == productId },
                snackbarMessage = "Narx kuzatuvi o'chirildi"
            )
        }
        persistAsync()
    }

    fun addFamilyMember(name: String, role: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                familyMembers = state.familyMembers + FamilyMember(
                    id = "fam_${System.currentTimeMillis()}",
                    name = cleanName,
                    role = role.ifBlank { "Oila a'zosi" }
                ),
                snackbarMessage = "$cleanName \"Oilam\" guruhiga qo'shildi"
            )
        }
        persistAsync()
    }

    fun removeFamilyMember(memberId: String) {
        _uiState.update { state ->
            state.copy(familyMembers = state.familyMembers.filterNot { it.id == memberId })
        }
        persistAsync()
    }

    fun createHonestPromotion(storeId: String, title: String, subtitle: String, discountTag: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val promo = StorePromotion(
            id = "promo_${System.currentTimeMillis()}",
            storeId = storeId,
            title = cleanTitle,
            subtitle = subtitle.ifBlank { "Yaqin xaridorlar uchun halol aksiya." },
            discountTag = discountTag.ifBlank { "-10%" },
            validUntil = "7 kun davomida"
        )
        _uiState.update { state ->
            state.copy(
                promotions = listOf(promo) + state.promotions,
                snackbarMessage = "Halol aksiya e'lon qilindi (reytingga ta'sir qilmaydi)"
            )
        }
    }

    fun buildShareableCartText(): String {
        val state = _uiState.value
        val productMap = state.products.associateBy { it.id }
        val metrics = computeStoreMetrics(state)
        val bestStore = metrics.minByOrNull { it.cartTotalUzs }
        return buildString {
            appendLine("DokonTop — Oilam aqlli savati:")
            state.cartItems.filter { it.isChecked }.forEach { item ->
                val p = productMap[item.productId]
                if (p != null) {
                    appendLine("• ${p.name} (${p.unitLabel}) x${item.quantity} — ${formatSom(p.minPriceUzs * item.quantity)}")
                }
            }
            if (bestStore != null) {
                appendLine()
                appendLine("Eng foydali do'kon: ${bestStore.store.fullTitle} (${formatSom(bestStore.cartTotalUzs)})")
            }
        }
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt().coerceAtLeast(18)
    }
}
