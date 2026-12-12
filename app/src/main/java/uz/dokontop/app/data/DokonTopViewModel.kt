package uz.dokontop.app.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import uz.dokontop.app.FeatureFlags
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.theme.formatSom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

class DokonTopViewModel(application: Application) : AndroidViewModel(application) {

    private val cacheStore = OfflineCacheStore(application.applicationContext)

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<DokonTopUiState> = _uiState.asStateFlow()

    private var lastFetchedLat: Double? = null
    private var lastFetchedLng: Double? = null
    private var aiSearchJob: Job? = null

    private val isPureRealMode: Boolean
        get() = !FeatureFlags.ENABLE_SMART_BASKET &&
            !FeatureFlags.ENABLE_BUDGET_AND_RECEIPTS &&
            !FeatureFlags.ENABLE_NASIYA &&
            !FeatureFlags.ENABLE_FAMILY_BASKET &&
            !FeatureFlags.ENABLE_COMPLAINTS

    init {
        SupabaseAuthService.init(getApplication())
        val cachedProfile = SupabaseAuthService.getCachedProfile()
        if (cachedProfile != null) {
            _uiState.update { it.copy(authProfile = cachedProfile) }
        }
        if (isPureRealMode) {
            refreshNearbyStores(silent = true)
            refreshRealDeals(silent = true)
            startCountdownTicker()
            if (FeatureFlags.ENABLE_PROFILE_AUTH) {
                restoreAuthSessionAsync()
            }
        } else {
            loadCachedState()
            startCountdownTicker()
        }
    }

    private fun createInitialState(): DokonTopUiState {
        val now = System.currentTimeMillis() / 1000L
        val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        if (isPureRealMode) {
            return DokonTopUiState(
                lastCacheTime = hhmm,
                nowEpochSec = now,
                stores = emptyList(),
                products = emptyList(),
                alerts = emptyList(),
                promotions = emptyList(),
                expiryDeals = emptyList(),
                dealReservations = emptyList(),
                nasiyaRecords = emptyList(),
                scannedReceipts = emptyList(),
                watchedProductIds = emptySet(),
                smartNotifications = emptyList(),
                dehqonMarkets = emptyList(),
                cartItems = emptyList(),
                favoriteProductIds = emptySet(),
                priceAlerts = emptyList(),
                familyMembers = emptyList(),
                silentPrompt = null,
                selectedMapStoreId = null,
                realDeals = emptyList(),
                realDealReservations = emptyList()
            )
        }
        val initialReceipts = SampleData.initialScannedReceipts
        val totalSpent = initialReceipts.sumOf { it.totalAmount }
        val totalSaved = initialReceipts.sumOf { it.savedAmount }
        return DokonTopUiState(
            lastCacheTime = hhmm,
            nowEpochSec = now,
            stores = SampleData.initialStores,
            products = SampleData.initialProducts,
            alerts = SampleData.initialAlerts(now),
            promotions = SampleData.initialPromotions,
            expiryDeals = SampleData.initialExpiryDeals,
            dealReservations = SampleData.initialDealReservations(now),
            nasiyaRecords = SampleData.initialNasiyaRecords,
            healthPreferences = HealthPreferences(),
            scannedReceipts = initialReceipts,
            watchedProductIds = SampleData.initialWatchedProducts,
            smartNotifications = SampleData.initialSmartNotifications,
            dehqonMarkets = SampleData.dehqonMarkets,
            cartItems = SampleData.initialCart,
            favoriteProductIds = SampleData.initialFavorites,
            priceAlerts = SampleData.initialPriceAlerts,
            familyMembers = SampleData.initialFamilyMembers,
            monthlyExpense = MonthlyExpenseSummary(
                monthLabel = "Dekabr",
                totalSpentUzs = totalSpent,
                totalSavedUzs = totalSaved,
                receiptsScanned = initialReceipts.size
            ),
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
                val restoredReceipts = cached.scannedReceipts ?: current.scannedReceipts
                val restoredSpent = restoredReceipts.sumOf { it.totalAmount }.takeIf { it > 0 } ?: cached.totalSpentUzs
                val restoredSaved = restoredReceipts.sumOf { it.savedAmount }.takeIf { it > 0 } ?: cached.totalSavedUzs
                current.copy(
                    userPoints = cached.userPoints,
                    selectedDistrict = cached.selectedDistrict,
                    lastCacheTime = cached.lastCacheTime,
                    cartItems = cached.cartItems,
                    favoriteProductIds = cached.favoriteIds,
                    priceAlerts = cached.priceAlerts,
                    familyMembers = cached.familyMembers,
                    expiryDeals = cached.expiryDeals ?: current.expiryDeals,
                    dealReservations = cached.dealReservations ?: current.dealReservations,
                    nasiyaRecords = cached.nasiyaRecords ?: current.nasiyaRecords,
                    healthPreferences = cached.healthPreferences ?: current.healthPreferences,
                    scannedReceipts = restoredReceipts,
                    watchedProductIds = cached.watchedProductIds ?: current.watchedProductIds,
                    monthlyExpense = current.monthlyExpense.copy(
                        totalSpentUzs = restoredSpent,
                        totalSavedUzs = restoredSaved,
                        receiptsScanned = restoredReceipts.size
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
            val storeAlerts = if (FeatureFlags.ENABLE_COMPLAINTS) {
                state.alerts.filter { it.storeId == store.id }
            } else {
                emptyList()
            }
            val overdueCount = storeAlerts.count { it.status == AlertStatus.PUBLIC_OVERDUE }
            val resolvedRecentCount = storeAlerts.count {
                it.status == AlertStatus.RESOLVED_IN_24H || it.status == AlertStatus.RESOLVED_AFTER_24H
            }
            val totalPenalty = storeAlerts.sumOf { it.penaltyApplied }
            val hasRealQuality = store.baseQualityRating > 0.0
            val hasRealPrice = store.basePriceRating > 0.0
            val effectiveQuality = if (hasRealQuality) {
                (store.baseQualityRating - totalPenalty).coerceIn(1.0, 5.0)
            } else {
                0.0
            }
            val effectivePrice = if (hasRealPrice) {
                store.basePriceRating.coerceIn(1.0, 5.0)
            } else {
                0.0
            }
            val distance = haversineMeters(
                state.searchCenterLat,
                state.searchCenterLng,
                store.displayLat,
                store.displayLng
            )

            val cartTotal = if (!FeatureFlags.ENABLE_SMART_BASKET || state.products.isEmpty()) {
                0
            } else if (checkedCart.isEmpty()) {
                state.products.take(5).sumOf { it.priceByStore[store.id] ?: it.avgPriceUzs }
            } else {
                checkedCart.sumOf { item ->
                    val prod = productMap[item.productId]
                    val unitPrice = prod?.priceByStore?.get(store.id) ?: prod?.avgPriceUzs ?: 0
                    unitPrice * item.quantity
                }
            }

            val tier = when {
                overdueCount > 0 || (hasRealQuality && effectiveQuality < 3.5) -> StoreTier.RED
                (hasRealQuality && effectiveQuality >= 4.5) || store.isPartner -> StoreTier.GREEN
                else -> StoreTier.AMBER
            }

            val noReceiptViolations = storeAlerts.count {
                it.alertType == AlertType.NO_RECEIPT &&
                    (it.status == AlertStatus.PUBLIC_OVERDUE || it.status == AlertStatus.PRIVATE_24H)
            }
            val honestReceiptCompliant = if (isPureRealMode) {
                store.hasVerifiedReceiptBadge
            } else {
                overdueCount == 0 && noReceiptViolations == 0 && effectiveQuality >= 4.4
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
                cartTotalUzs = cartTotal,
                hasHonestReceiptBadge = honestReceiptCompliant
            )
        }

        val ratedMetrics = rawMetrics.filter { it.effectiveQualityRating > 0.0 && it.store.qualityVotesCount > 0 }
        val bestQualityId = ratedMetrics
            .filter { it.overdueAlertsCount == 0 }
            .maxByOrNull { it.effectiveQualityRating * 10 + it.store.fastControlCount * 0.1 }
            ?.store?.id

        val cheapestId = if (FeatureFlags.ENABLE_SMART_BASKET) {
            rawMetrics
                .filter { !it.store.hasFakeDiscountFlag && it.cartTotalUzs > 0 }
                .minByOrNull { it.cartTotalUzs }
                ?.store?.id
        } else {
            null
        }

        val bestOverallId = ratedMetrics
            .filter { it.overdueAlertsCount == 0 && it.effectivePriceRating > 0.0 }
            .maxByOrNull { it.effectiveQualityRating + it.effectivePriceRating }
            ?.store?.id

        return rawMetrics.map { m ->
            val noms = buildList {
                if (m.effectiveQualityRating > 0.0 && m.store.qualityVotesCount > 0) {
                    if (m.store.id == bestQualityId || (m.effectiveQualityRating >= 4.7 && m.overdueAlertsCount == 0)) {
                        add(StoreNomination.ENG_SIFATLI)
                    }
                    if (m.store.id == bestOverallId || (m.effectiveQualityRating >= 4.6 && m.effectivePriceRating >= 4.6 && m.overdueAlertsCount == 0)) {
                        add(StoreNomination.ENG_YAXSHI)
                    }
                }
                if (cheapestId != null && (m.store.id == cheapestId || (m.effectivePriceRating >= 4.7 && !m.store.hasFakeDiscountFlag))) {
                    add(StoreNomination.ENG_ARZON)
                }
            }.distinct()
            m.copy(nominations = noms)
        }.sortedWith(
            compareBy<StoreComputedMetrics> { it.distanceMeters }
                .thenByDescending { it.store.isFromSupabase }
        )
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
        return state.products.take(8).map { product ->
            val storePrice = product.priceByStore[storeId] ?: product.avgPriceUzs
            val cheapest = product.minPriceUzs
            val diffFromCheapest = (storePrice - cheapest).coerceAtLeast(0)
            val lostForItem = when {
                diffFromCheapest <= 200 -> 0
                diffFromCheapest <= 700 -> 2
                diffFromCheapest <= 1_500 -> 4
                diffFromCheapest <= 2_500 -> 6
                else -> 8
            }
            NeighborhoodBenchmark(
                productId = product.id,
                productName = "${product.name} · ${product.unitLabel}",
                yourPriceUzs = storePrice,
                areaAvgPriceUzs = product.avgPriceUzs,
                cheapestAreaPriceUzs = cheapest,
                lostBasketsCount = lostForItem
            )
        }.sortedByDescending { it.lostBasketsCount * 1000 + it.differenceUzs }
    }

    fun computeStoreRoiStats(storeId: String, state: DokonTopUiState = _uiState.value): StoreRoiStats {
        val storeDeals = state.expiryDeals.filter { it.storeId == storeId }
        val activeDeals = storeDeals.filter { it.isActive && it.remainingQty > 0 }
        val realizedRevenue = storeDeals.sumOf { it.reservedCount * it.discountPrice }
        val projectedRemaining = activeDeals.sumOf { (it.remainingQty * it.discountPrice * 0.65).roundToInt() }
        val totalReserved = storeDeals.sumOf { it.reservedCount }
        val totalViews = storeDeals.sumOf { it.viewsCount }
        return StoreRoiStats(
            savedSpoilageRevenueUzs = realizedRevenue + projectedRemaining,
            activeDealsCount = activeDeals.size,
            totalReservedUnits = totalReserved,
            nearbyViews1Km = totalViews
        )
    }

    fun computeNeighborhoodDemand(storeId: String, state: DokonTopUiState = _uiState.value): NeighborhoodDemandStats {
        val benchmarks = getNeighborhoodBenchmarks(storeId, state)
        val lostTotal = benchmarks.take(4).sumOf { it.lostBasketsCount }
        val recovered = state.recoveredBasketsByStore[storeId] ?: 0
        val seed = abs(storeId.hashCode())
        val weeklySearches = 168 + (seed % 42)
        return NeighborhoodDemandStats(
            weeklySearches500m = weeklySearches,
            lostBasketsCount = lostTotal,
            lostOpportunityUzs = lostTotal * 150_000,
            recoveredBasketsCount = recovered,
            topSearched = listOf(
                TopSearchedItem(1, "Kungaboqar yog'i", 62),
                TopSearchedItem(2, "Sut 3.2%", 48),
                TopSearchedItem(3, "Shakar", 39)
            )
        )
    }

    // ---------- LOCATION, OVERPASS NEARBY STORES & MODE ----------

    fun updateUserLocation(
        lat: Double,
        lng: Double,
        isLiveGps: Boolean,
        forceRecenterToGps: Boolean = false,
        isMockLocation: Boolean = false
    ) {
        if (isMockLocation) {
            _uiState.update { current ->
                current.copy(
                    isMockLocationDetected = true,
                    snackbarMessage = "Soxta GPS (Mock Location) aniqlandi! Haqiqiy joylashuvni yoqing."
                )
            }
            return
        }

        val areaLabel = inferUzbekistanAreaLabel(lat, lng)
        val shouldFollowGps = forceRecenterToGps || !_uiState.value.isCustomSearchCenter
        val shouldFetch = forceRecenterToGps || lastFetchedLat == null || lastFetchedLng == null ||
            haversineMeters(lastFetchedLat!!, lastFetchedLng!!, lat, lng) > 1200

        _uiState.update { current ->
            current.copy(
                userLat = lat,
                userLng = lng,
                hasLiveGps = isLiveGps,
                isMockLocationDetected = false,
                searchCenterLat = if (shouldFollowGps) lat else current.searchCenterLat,
                searchCenterLng = if (shouldFollowGps) lng else current.searchCenterLng,
                searchCenterLabel = if (shouldFollowGps) {
                    if (isLiveGps) "Mening GPS · $areaLabel" else areaLabel
                } else {
                    current.searchCenterLabel
                },
                isCustomSearchCenter = if (shouldFollowGps) false else current.isCustomSearchCenter,
                selectedDistrict = if (shouldFollowGps && isLiveGps) areaLabel else current.selectedDistrict
            )
        }
        if (isLiveGps && shouldFollowGps && shouldFetch) {
            refreshNearbyStores(
                lat = lat,
                lng = lng,
                silent = !forceRecenterToGps,
                customLabel = "Mening GPS · $areaLabel",
                isCustomCenter = false
            )
        }
    }

    fun reportMockLocationDetected(isMock: Boolean) {
        _uiState.update { state ->
            state.copy(
                isMockLocationDetected = isMock,
                snackbarMessage = if (isMock) {
                    "Soxta GPS (Mock Location) aniqlandi! Do'kon qo'shish va egalik tasdig'i vaqtincha bloklandi."
                } else {
                    state.snackbarMessage
                }
            )
        }
    }

    fun selectCustomSearchCenter(lat: Double, lng: Double, label: String? = null) {
        val resolvedLabel = label?.trim()?.takeIf { it.isNotBlank() } ?: inferUzbekistanAreaLabel(lat, lng)
        refreshNearbyStores(
            lat = lat,
            lng = lng,
            silent = false,
            customLabel = resolvedLabel,
            isCustomCenter = true
        )
    }

    fun showNotice(message: String) {
        if (message.isBlank()) return
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    private var nearbyStoresJob: Job? = null

    fun refreshNearbyStores(
        lat: Double = _uiState.value.searchCenterLat,
        lng: Double = _uiState.value.searchCenterLng,
        silent: Boolean = false,
        radiusMeters: Int = _uiState.value.mapRadiusMeters,
        searchQuery: String? = null,
        customLabel: String? = null,
        isCustomCenter: Boolean? = null
    ) {
        nearbyStoresJob?.cancel()
        val prevCenterLat = _uiState.value.searchCenterLat
        val prevCenterLng = _uiState.value.searchCenterLng
        val movedToNewArea = exactDistanceMeters(prevCenterLat, prevCenterLng, lat, lng) > 50
        lastFetchedLat = lat
        lastFetchedLng = lng
        val areaLabel = inferUzbekistanAreaLabel(lat, lng)
        val displayLabel = customLabel?.trim()?.takeIf { it.isNotBlank() }
            ?: if (movedToNewArea) areaLabel else _uiState.value.searchCenterLabel.ifBlank { areaLabel }
        val filterTypes = _uiState.value.selectedStoreTypes.takeIf { it.isNotEmpty() }?.toList()
        val sortBy = when (_uiState.value.activeMapFilter) {
            MapFilter.ENG_SIFATLI -> "quality"
            MapFilter.ENG_ARZON -> "price"
            else -> "distance"
        }

        nearbyStoresJob = viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    isFetchingNearbyStores = true,
                    searchCenterLat = lat,
                    searchCenterLng = lng,
                    searchCenterLabel = displayLabel,
                    isCustomSearchCenter = isCustomCenter ?: (current.isCustomSearchCenter || movedToNewArea),
                    selectedDistrict = displayLabel,
                    aiSearchResult = if (movedToNewArea) null else current.aiSearchResult,
                    selectedMapStoreId = if (movedToNewArea) null else current.selectedMapStoreId
                )
            }

            val (approvedSupabaseStores, overpassResult, realDealsResult) = coroutineScope {
                val supabaseDeferred = async {
                    val primarySupabase = SupabaseStoreService.searchNearbyStores(
                        lat = lat,
                        lng = lng,
                        areaLabel = displayLabel,
                        radiusMeters = radiusMeters,
                        searchQuery = searchQuery,
                        filterTypes = filterTypes,
                        sortBy = sortBy
                    )
                    val supabaseResult = if (primarySupabase.isSuccess) {
                        primarySupabase
                    } else {
                        SupabaseStoreService.getNearbyStores(
                            lat = lat,
                            lng = lng,
                            areaLabel = displayLabel,
                            radiusMeters = radiusMeters
                        )
                    }
                    if (supabaseResult.isSuccess) {
                        supabaseResult.stores.filter { it.isApproved }
                    } else {
                        emptyList()
                    }
                }
                val overpassDeferred = async {
                    OverpassStoreService.fetchNearbyStores(
                        lat = lat,
                        lng = lng,
                        areaLabel = displayLabel,
                        radiusMeters = radiusMeters
                    )
                }
                val dealsDeferred = async {
                    if (FeatureFlags.ENABLE_REAL_DEALS) {
                        SupabaseStoreService.fetchActiveRealDeals()
                    } else {
                        SupabaseDealsFetchResult(emptyList(), true)
                    }
                }
                Triple(supabaseDeferred.await(), overpassDeferred.await(), dealsDeferred.await())
            }

            val supabaseStores = approvedSupabaseStores
            val uniqueOsmStores = overpassResult.stores.filter { osm ->
                supabaseStores.none { sb -> isDuplicateStore(sb, osm) }
            }
            val fetchedStores = supabaseStores + uniqueOsmStores

            _uiState.update { state ->
                val mergedStores = if (isPureRealMode) {
                    fetchedStores
                } else {
                    val activeAlertStoreIds = state.alerts.map { it.storeId }.toSet() +
                        state.expiryDeals.map { it.storeId }.toSet() +
                        state.activeBusinessStoreId
                    val preservedCore = state.stores.filter { it.id in activeAlertStoreIds }
                    val fetchedIds = fetchedStores.map { it.id }.toSet()
                    fetchedStores + preservedCore.filter { core ->
                        core.id !in fetchedIds && fetchedStores.none { fetched -> isDuplicateStore(fetched, core) }
                    }
                }

                val hydratedProducts = if (isPureRealMode) {
                    emptyList()
                } else {
                    hydrateProductsForStores(state.products, fetchedStores)
                }

                val selectedStillExists = state.selectedMapStoreId != null &&
                    mergedStores.any { it.id == state.selectedMapStoreId }
                val nextSelectedId = if (selectedStillExists) state.selectedMapStoreId else null

                val updatedRealDeals = if (realDealsResult.isSuccess) {
                    enrichRealDealsWithStoreNames(realDealsResult.deals, mergedStores)
                } else {
                    state.realDeals
                }

                val notice = when {
                    silent -> null
                    fetchedStores.isEmpty() -> "Tanlangan radiusda real do'kon topilmadi ($displayLabel)"
                    supabaseStores.isNotEmpty() -> "Bazadan ${supabaseStores.size} ta, jami ${fetchedStores.size} ta do'kon topildi ($displayLabel)"
                    overpassResult.isFromLiveOsm -> "Yaqin atrofda ${fetchedStores.size} ta real do'kon topildi ($displayLabel)"
                    else -> "Tarmoq orqali do'konlarni yuklab bo'lmadi"
                }

                state.copy(
                    isFetchingNearbyStores = false,
                    selectedDistrict = displayLabel,
                    searchCenterLabel = displayLabel,
                    stores = mergedStores,
                    products = hydratedProducts,
                    realDeals = updatedRealDeals,
                    selectedMapStoreId = nextSelectedId,
                    snackbarMessage = notice ?: state.snackbarMessage
                )
            }
        }
    }

    // ---------- REAL SUPABASE DEALS, RESERVATIONS & GEMINI AI SEARCH ----------

    private fun enrichRealDealsWithStoreNames(deals: List<RealDeal>, stores: List<Store>): List<RealDeal> {
        if (deals.isEmpty()) return emptyList()
        val storeMap = stores.associateBy { it.id }
        return deals.map { deal ->
            val storeName = deal.storeName.ifBlank { storeMap[deal.storeId]?.fullTitle.orEmpty() }
            if (storeName != deal.storeName) deal.copy(storeName = storeName) else deal
        }
    }

    fun refreshRealDeals(storeId: String? = null, silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingRealDeals = true) }
            val result = SupabaseStoreService.fetchActiveRealDeals(storeId = storeId)
            _uiState.update { state ->
                if (result.isSuccess) {
                    val enriched = enrichRealDealsWithStoreNames(result.deals, state.stores)
                    val merged = if (storeId == null) {
                        enriched
                    } else {
                        state.realDeals.filterNot { it.storeId == storeId } + enriched
                    }
                    state.copy(
                        isFetchingRealDeals = false,
                        realDeals = merged,
                        snackbarMessage = if (!silent && merged.isEmpty()) {
                            "Hozircha faol chegirma yo'q"
                        } else {
                            state.snackbarMessage
                        }
                    )
                } else {
                    state.copy(
                        isFetchingRealDeals = false,
                        snackbarMessage = if (!silent) {
                            result.errorMessage ?: "Chegirmalarni yuklashda xatolik"
                        } else {
                            state.snackbarMessage
                        }
                    )
                }
            }
        }
    }

    fun reserveRealDeal(
        deal: RealDeal,
        buyerPhone: String,
        quantity: Int,
        onResult: (SupabaseReservationResult) -> Unit
    ) {
        val stateNow = _uiState.value
        val managedStoreId = verifiedManagedStoreId(stateNow).orEmpty()
        if (managedStoreId.isNotBlank() && deal.storeId == managedStoreId) {
            val blocked = SupabaseReservationResult(
                isSuccess = false,
                errorMessage = "O'z do'koningiz chegirmasini band qila olmaysiz."
            )
            _uiState.update { it.copy(snackbarMessage = blocked.errorMessage) }
            onResult(blocked)
            return
        }

        val normalizedPhone = normalizeUzPhoneNumber(buyerPhone)
        viewModelScope.launch {
            val currentStore = _uiState.value.stores.firstOrNull { it.id == deal.storeId }
            val res = SupabaseStoreService.reserveRealDeal(
                deal = deal,
                store = currentStore,
                buyerPhone = normalizedPhone,
                quantity = quantity
            )
            if (res.isSuccess && res.reservation != null) {
                val created = res.reservation
                val updatedProfile = SupabaseAuthService.saveBuyerPhoneToLocalAndProfile(normalizedPhone)
                _uiState.update { state ->
                    val updatedDeals = state.realDeals.mapNotNull { d ->
                        if (d.id == deal.id) {
                            val nextQty = (d.quantityLeft - created.quantity).coerceAtLeast(0)
                            if (nextQty <= 0) null else d.copy(quantityLeft = nextQty)
                        } else {
                            d
                        }
                    }
                    val notifSuffix = when (res.notificationChannel) {
                        "telegram" -> " · Do'konga Telegram xabar yuborildi"
                        "sms" -> " · Do'konga SMS xabar yuborildi"
                        else -> ""
                    }
                    state.copy(
                        authProfile = updatedProfile ?: state.authProfile,
                        realDeals = updatedDeals,
                        realDealReservations = listOf(created) + state.realDealReservations.filterNot {
                            it.reservationCode == created.reservationCode
                        },
                        buyerReservations = if (state.authProfile != null) {
                            listOf(created) + state.buyerReservations.filterNot {
                                it.reservationCode == created.reservationCode
                            }
                        } else {
                            state.buyerReservations
                        },
                        snackbarMessage = "Band qilindi! Kod: ${created.reservationCode}$notifSuffix"
                    )
                }
            } else {
                _uiState.update { state ->
                    state.copy(snackbarMessage = res.errorMessage ?: "Band qilishda xatolik yuz berdi")
                }
            }
            onResult(res)
        }
    }

    fun runAiMapSearch(query: String) {
        val clean = query.trim()
        if (clean.isBlank()) {
            clearAiSearchResult()
            return
        }
        aiSearchJob?.cancel()
        aiSearchJob = viewModelScope.launch {
            _uiState.update { it.copy(isAiSearching = true) }

            val state = _uiState.value
            val allMetrics = computeStoreMetrics(state)
            val inRadius = allMetrics.filter { it.distanceMeters <= state.mapRadiusMeters }
            val candidates = if (state.selectedStoreTypes.isEmpty()) {
                inRadius
            } else {
                inRadius.filter { it.store.normalizedTypeCode in state.selectedStoreTypes }
            }

            val aiResult = GeminiAiService.searchNearbyStoresWithAi(
                userQuery = clean,
                storesInRadius = candidates,
                activeRealDeals = state.realDeals,
                radiusMeters = state.mapRadiusMeters,
                areaLabel = state.selectedDistrict
            )

            _uiState.update { current ->
                val topStoreId = aiResult.matches.firstOrNull()?.storeId
                current.copy(
                    isAiSearching = false,
                    aiSearchResult = aiResult,
                    selectedMapStoreId = if (aiResult.isSuccess && topStoreId != null) {
                        topStoreId
                    } else {
                        current.selectedMapStoreId
                    },
                    snackbarMessage = if (!aiResult.isSuccess) {
                        aiResult.errorMessage ?: "AI qidiruvda xatolik"
                    } else {
                        current.snackbarMessage
                    }
                )
            }

            // Persist real AI search signal to Supabase `ai_search_signals` (source_platform = "android")
            if (aiResult.isSuccess) {
                SupabaseStoreService.logAiSearchSignal(
                    query = clean,
                    userLat = state.searchCenterLat,
                    userLng = state.searchCenterLng,
                    radiusMeters = state.mapRadiusMeters,
                    areaLabel = state.selectedDistrict,
                    matchedStoreIds = aiResult.matches.map { it.storeId },
                    aiSummary = aiResult.summary
                )
            }
        }
    }

    fun clearAiSearchResult() {
        aiSearchJob?.cancel()
        _uiState.update { it.copy(isAiSearching = false, aiSearchResult = null) }
    }

    private fun isDuplicateStore(primary: Store, candidate: Store): Boolean {
        if (primary.id == candidate.id) return true
        val primaryOsmId = canonicalOsmId(primary.osmId ?: primary.id.takeIf { it.startsWith("osm_") })
        val candidateOsmId = canonicalOsmId(candidate.osmId ?: candidate.id.takeIf { it.startsWith("osm_") })
        if (primaryOsmId != null && candidateOsmId != null && primaryOsmId == candidateOsmId) {
            return true
        }
        val distanceMeters = haversineMeters(
            primary.displayLat,
            primary.displayLng,
            candidate.displayLat,
            candidate.displayLng
        )
        return distanceMeters <= 20 && areStoreNamesMatching(primary.name, candidate.name)
    }

    private fun canonicalOsmId(raw: String?): String? {
        val cleaned = raw?.trim()?.lowercase().orEmpty()
        if (cleaned.isBlank()) return null
        return cleaned
            .removePrefix("osm_")
            .removePrefix("node/")
            .removePrefix("way/")
            .removePrefix("relation/")
            .trim()
            .ifBlank { null }
    }

    private fun areStoreNamesMatching(nameA: String, nameB: String): Boolean {
        val a = normalizeStoreNameForDedup(nameA)
        val b = normalizeStoreNameForDedup(nameB)
        if (a.isBlank() || b.isBlank()) return false
        if (a == b) return true
        return (a.length >= 3 && b.contains(a)) || (b.length >= 3 && a.contains(b))
    }

    private fun normalizeStoreNameForDedup(raw: String): String =
        raw.lowercase()
            .replace("'", "")
            .replace("’", "")
            .replace("`", "")
            .replace("ʻ", "")
            .replace(Regex("[^a-z0-9а-яё\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun hydrateProductsForStores(products: List<Product>, newStores: List<Store>): List<Product> {
        if (newStores.isEmpty()) return products
        return products.map { product ->
            val updatedPrices = product.priceByStore.toMutableMap()
            val baseMin = product.minPriceUzs.coerceAtLeast(1_000)
            newStores.forEach { store ->
                if (!updatedPrices.containsKey(store.id)) {
                    val seed = abs((store.id + "_" + product.id).hashCode())
                    // Deterministic +/- realistic neighborhood variance (-2% to +12% rounded to 100 so'm)
                    val factor = when {
                        store.name.contains("havas", true) || store.name.contains("bi1", true) -> 0.99 + (seed % 5) * 0.01
                        store.name.contains("baraka", true) || store.name.contains("makro", true) -> 0.99 + (seed % 6) * 0.01
                        store.name.contains("korzinka", true) -> 1.02 + (seed % 8) * 0.01
                        else -> 0.98 + (seed % 14) * 0.01
                    }
                    val raw = (baseMin * factor).roundToInt()
                    val rounded = ((raw + 50) / 100) * 100
                    updatedPrices[store.id] = rounded.coerceAtLeast(1_000)
                }
            }
            product.copy(priceByStore = updatedPrices)
        }
    }

    private fun inferUzbekistanAreaLabel(lat: Double, lng: Double): String {
        return when {
            lat in 41.15..41.45 && lng in 69.05..69.45 -> when {
                lat > 41.345 -> "Toshkent · Yunusobod"
                lng < 69.235 -> "Toshkent · Chilonzor"
                lng > 69.310 -> "Toshkent · Mirzo Ulug'bek"
                lat < 41.300 -> "Toshkent · Mirobod"
                else -> "Toshkent · Markaz"
            }
            lat in 39.55..39.75 && lng in 66.85..67.10 -> "Samarqand · Markaz"
            lat in 39.68..39.85 && lng in 64.32..64.55 -> "Buxoro · Markaz"
            lat in 40.30..40.46 && lng in 71.70..71.90 -> "Farg'ona · Markaz"
            lat in 40.70..40.86 && lng in 72.25..72.45 -> "Andijon · Markaz"
            lat in 40.94..41.08 && lng in 71.55..71.76 -> "Namangan · Markaz"
            lat in 41.48..41.62 && lng in 60.55..60.72 -> "Urganch · Markaz"
            lat in 42.40..42.54 && lng in 59.52..59.70 -> "Nukus · Markaz"
            lat in 38.78..38.94 && lng in 65.72..65.88 -> "Qarshi · Markaz"
            lat in 37.18..37.30 && lng in 67.20..67.38 -> "Termiz · Markaz"
            lat in 40.04..40.18 && lng in 65.30..65.45 -> "Navoiy · Markaz"
            lat in 40.06..40.18 && lng in 67.78..67.92 -> "Jizzax · Markaz"
            else -> "O'zbekiston · Yaqin hudud"
        }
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
                userLng = coords.second,
                searchCenterLat = coords.first,
                searchCenterLng = coords.second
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

    fun setMapLens(lens: MapLens) {
        _uiState.update { it.copy(activeMapLens = lens) }
    }

    fun setMapRadius(radiusMeters: Int) {
        _uiState.update { it.copy(mapRadiusMeters = radiusMeters) }
        refreshNearbyStores(radiusMeters = radiusMeters, silent = true)
    }

    fun toggleStoreTypeFilter(typeCode: String) {
        _uiState.update { state ->
            val updated = if (typeCode in state.selectedStoreTypes) {
                state.selectedStoreTypes - typeCode
            } else {
                state.selectedStoreTypes + typeCode
            }
            state.copy(selectedStoreTypes = updated)
        }
        refreshNearbyStores(silent = true)
    }

    fun clearStoreTypeFilters() {
        _uiState.update { it.copy(selectedStoreTypes = emptySet()) }
        refreshNearbyStores(silent = true)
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
        note: String,
        photoPath: String? = null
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
            submittedByCurrentUser = true,
            shopperPhotoPath = photoPath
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

    fun resolveAlertAsOwner(alertId: String, explanation: String, photoPath: String? = null) {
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
                            penaltyApplied = 0.0,
                            ownerProofPhotoPath = photoPath ?: alert.ownerProofPhotoPath
                        )
                    } else {
                        alert.copy(
                            status = AlertStatus.RESOLVED_AFTER_24H,
                            ownerExplanation = explanation.ifBlank {
                                "Muammo bartaraf etildi, yangi mahsulot qo'yildi va isbot rasmi yuklandi."
                            },
                            resolvedEpochSec = now,
                            penaltyApplied = 0.4,
                            ownerProofPhotoPath = photoPath ?: alert.ownerProofPhotoPath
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

    // ---------- B2B STORE MANAGEMENT, LIVE PRICE UPDATES & HONEST PROMOTIONS ----------

    fun updateStoreProductPrice(storeId: String, productId: String, newPriceUzs: Int) {
        if (newPriceUzs < 500) return
        _uiState.update { state ->
            val oldLost = getNeighborhoodBenchmarks(storeId, state)
                .firstOrNull { it.productId == productId }?.lostBasketsCount ?: 0

            val updatedProducts = state.products.map { product ->
                if (product.id == productId) {
                    val newPrices = product.priceByStore + (storeId to newPriceUzs)
                    product.copy(priceByStore = newPrices)
                } else {
                    product
                }
            }
            val tempState = state.copy(products = updatedProducts)
            val newLost = getNeighborhoodBenchmarks(storeId, tempState)
                .firstOrNull { it.productId == productId }?.lostBasketsCount ?: 0
            val recoveredDelta = (oldLost - newLost).coerceAtLeast(0)
            val updatedRecoveredMap = if (recoveredDelta > 0) {
                state.recoveredBasketsByStore + (storeId to ((state.recoveredBasketsByStore[storeId] ?: 0) + recoveredDelta))
            } else {
                state.recoveredBasketsByStore
            }

            val prodName = state.products.firstOrNull { it.id == productId }?.name ?: "Mahsulot"
            val storeName = state.stores.firstOrNull { it.id == storeId }?.fullTitle ?: "Do'kon"
            val updatedNotifs = if (productId in state.watchedProductIds) {
                listOf(
                    SmartNotification(
                        id = "notif_price_${System.currentTimeMillis()}",
                        type = SmartNotifType.PRICE_WATCH,
                        title = "Narx yangilandi · $prodName",
                        body = "$storeName narxni ${formatSom(newPriceUzs)} ga tushirdi.",
                        timeLabel = "Hozirgina",
                        isUnread = true,
                        relatedId = productId
                    )
                ) + state.smartNotifications
            } else {
                state.smartNotifications
            }
            val msg = if (recoveredDelta > 0) {
                "$prodName narxi ${formatSom(newPriceUzs)} ga tushirildi · $recoveredDelta ta savat qaytarildi ✓"
            } else {
                "$prodName narxi ${formatSom(newPriceUzs)} ga yangilandi (Asosiy va Savatda aks etdi)"
            }
            state.copy(
                products = updatedProducts,
                recoveredBasketsByStore = updatedRecoveredMap,
                smartNotifications = updatedNotifs,
                snackbarMessage = msg
            )
        }
    }

    // ---------- B2B2C YAROQLI CHEGIRMA (EXPIRY-SOON DEALS & RESERVATIONS) ----------

    fun reserveExpiryDeal(dealId: String, quantity: Int): DealReservation? {
        val state = _uiState.value
        val deal = state.expiryDeals.firstOrNull { it.id == dealId && it.isActive } ?: return null
        val safeQty = quantity.coerceIn(1, deal.remainingQty.coerceAtLeast(1))
        if (deal.remainingQty < safeQty) return null

        val code = "DT-${(100..999).random()}"
        val totalPrice = deal.discountPrice * safeQty
        val savedAmount = ((deal.originalPrice - deal.discountPrice) * safeQty).coerceAtLeast(0)
        val now = System.currentTimeMillis() / 1000L

        val reservation = DealReservation(
            code = code,
            dealId = deal.id,
            storeId = deal.storeId,
            storeName = deal.storeName,
            productName = deal.productName,
            visualType = deal.visualType,
            unit = deal.unit,
            expiryDateLabel = deal.expiryDateLabel,
            quantity = safeQty,
            totalPrice = totalPrice,
            savedAmount = savedAmount,
            timestamp = now,
            status = "Kutilmoqda"
        )

        _uiState.update { current ->
            val updatedDeals = current.expiryDeals.map { d ->
                if (d.id == dealId) {
                    val nextRem = (d.remainingQty - safeQty).coerceAtLeast(0)
                    d.copy(
                        remainingQty = nextRem,
                        reservedCount = d.reservedCount + safeQty,
                        viewsCount = d.viewsCount + 1
                    )
                } else {
                    d
                }
            }
            current.copy(
                expiryDeals = updatedDeals,
                dealReservations = listOf(reservation) + current.dealReservations,
                userPoints = current.userPoints + 10,
                monthlyExpense = current.monthlyExpense.copy(
                    totalSavedUzs = current.monthlyExpense.totalSavedUzs + savedAmount
                ),
                snackbarMessage = "Band qilindi! Kod: $code · ${formatSom(savedAmount)} tejadingiz (+10 ball)"
            )
        }
        persistAsync()
        return reservation
    }

    fun completeDealReservation(code: String) {
        _uiState.update { state ->
            val updated = state.dealReservations.map { r ->
                if (r.code == code) r.copy(status = "Olib ketildi ✓") else r
            }
            state.copy(
                dealReservations = updated,
                snackbarMessage = "Kod $code topshirildi ✓ · Tushum tasdiqlandi"
            )
        }
        persistAsync()
    }

    fun createExpiryDeal(
        storeId: String,
        productId: String,
        discountPriceUzs: Int,
        daysLeft: Int,
        totalQty: Int,
        notifyNearbyRadius: Boolean
    ): Boolean {
        val state = _uiState.value
        val product = state.products.firstOrNull { it.id == productId } ?: return false
        val store = state.stores.firstOrNull { it.id == storeId } ?: return false
        val originalPrice = product.priceByStore[storeId] ?: product.avgPriceUzs
        if (originalPrice <= 0 || discountPriceUzs <= 0) return false

        val pct = (((originalPrice - discountPriceUzs).toDouble() / originalPrice.toDouble()) * 100.0).roundToInt()
        if (pct < 20) {
            _uiState.update {
                it.copy(
                    snackbarMessage = "Yaroqli chegirma kamida -20% haqiqiy arzonlashtirish bo'lishi shart"
                )
            }
            return false
        }

        val safeDays = daysLeft.coerceIn(1, 5)
        val safeQty = totalQty.coerceIn(1, 50)
        val newDeal = ExpiryDeal(
            id = "deal_${System.currentTimeMillis()}",
            storeId = store.id,
            storeName = store.fullTitle,
            productId = product.id,
            productName = product.name,
            category = product.category,
            visualType = product.visualType,
            unit = product.unitLabel,
            originalPrice = originalPrice,
            discountPrice = discountPriceUzs,
            discountPercent = pct.coerceIn(20, 75),
            daysLeft = safeDays,
            expiryDateLabel = computeExpiryDateLabel(safeDays),
            totalQty = safeQty,
            remainingQty = safeQty,
            viewsCount = if (notifyNearbyRadius) 42 else 12,
            reservedCount = 0,
            isActive = true,
            isExpirySoon = true,
            notifyNearbyRadius = notifyNearbyRadius
        )

        _uiState.update { current ->
            val reachText = if (notifyNearbyRadius) " · ~420 yaqin xaridorga xabar yuborildi" else ""
            val updatedNotifs = if (notifyNearbyRadius || product.id in current.watchedProductIds) {
                listOf(
                    SmartNotification(
                        id = "notif_deal_${System.currentTimeMillis()}",
                        type = SmartNotifType.EXPIRY_DEAL,
                        title = "Yaroqli chegirma -$pct% · ${store.name}",
                        body = "${product.name} ${product.unitLabel} — ${formatSom(discountPriceUzs)} ($safeDays kun muddati bor, $safeQty dona).",
                        timeLabel = "Hozirgina",
                        isUnread = true,
                        relatedId = newDeal.id
                    )
                ) + current.smartNotifications
            } else {
                current.smartNotifications
            }
            current.copy(
                expiryDeals = listOf(newDeal) + current.expiryDeals,
                smartNotifications = updatedNotifs,
                snackbarMessage = "Yaroqli chegirma (-$pct%) e'lon qilindi$reachText"
            )
        }
        persistAsync()
        return true
    }

    fun toggleExpiryDealActive(dealId: String) {
        _uiState.update { state ->
            var nextActive = false
            val updated = state.expiryDeals.map { d ->
                if (d.id == dealId) {
                    nextActive = !d.isActive
                    d.copy(isActive = nextActive)
                } else d
            }
            state.copy(
                expiryDeals = updated,
                snackbarMessage = if (nextActive) "Yaroqli chegirma faollashtirildi" else "Yaroqli chegirma to'xtatildi"
            )
        }
        persistAsync()
    }

    fun deleteExpiryDeal(dealId: String) {
        _uiState.update { state ->
            state.copy(
                expiryDeals = state.expiryDeals.filterNot { it.id == dealId },
                snackbarMessage = "Yaroqli chegirma o'chirildi"
            )
        }
        persistAsync()
    }

    private fun computeExpiryDateLabel(daysLeft: Int): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_MONTH, daysLeft)
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val monthsUz = listOf(
            "yanvar", "fevral", "mart", "aprel", "may", "iyun",
            "iyul", "avgust", "sentabr", "oktabr", "noyabr", "dekabr"
        )
        val monthName = monthsUz[cal.get(java.util.Calendar.MONTH).coerceIn(0, 11)]
        return "$day-${monthName}gacha"
    }

    fun updateStoreInfo(storeId: String, workingHours: String, phone: String, isOpen: Boolean) {
        _uiState.update { state ->
            val updatedStores = state.stores.map { store ->
                if (store.id == storeId) {
                    store.copy(
                        workingHours = workingHours.trim().ifBlank { store.workingHours },
                        phone = phone.trim().ifBlank { store.phone },
                        isOpen = isOpen
                    )
                } else {
                    store
                }
            }
            state.copy(
                stores = updatedStores,
                snackbarMessage = "Do'kon ma'lumotlari saqlandi ✓"
            )
        }
    }

    fun createHonestPromotion(
        storeId: String,
        productId: String,
        title: String,
        subtitle: String,
        promoPriceUzs: Int,
        durationDays: Int
    ): Boolean {
        val state = _uiState.value
        val product = state.products.firstOrNull { it.id == productId } ?: return false
        val avg30d = product.avg30dPriceUzs
        if (promoPriceUzs <= 0 || promoPriceUzs >= avg30d) {
            _uiState.update {
                it.copy(
                    snackbarMessage = "Soxta chegirma bloklandi: narx 30 kunlik o'rtachadan (${formatSom(avg30d)}) past bo'lishi shart"
                )
            }
            return false
        }

        val discountPct = (((avg30d - promoPriceUzs).toDouble() / avg30d.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(1, 70)

        val promo = StorePromotion(
            id = "promo_${System.currentTimeMillis()}",
            storeId = storeId,
            title = title.trim().ifBlank { "${product.name} — Halol aksiya" },
            subtitle = subtitle.trim().ifBlank {
                "30 kunlik o'rtacha ${formatSom(avg30d)} dan haqiqiy -$discountPct% arzonlashtirildi."
            },
            discountTag = "-$discountPct%",
            validUntil = "$durationDays kun davomida",
            productId = product.id,
            promoPriceUzs = promoPriceUzs,
            durationDays = durationDays,
            viewsCount = 18,
            cartAddsCount = 3,
            isActive = true
        )

        val storeName = state.stores.firstOrNull { it.id == storeId }?.name ?: "Do'kon"
        _uiState.update { current ->
            val updatedProducts = current.products.map { p ->
                if (p.id == product.id) {
                    p.copy(
                        priceByStore = p.priceByStore + (storeId to promoPriceUzs),
                        discountStatus = DiscountStatus.REAL_DISCOUNT,
                        discountPercent = discountPct,
                        hasActiveHonestPromo = true,
                        discountExplanation = "Halol aksiya ($storeName): 30 kunlik o'rtacha ${formatSom(avg30d)} o'rniga ${formatSom(promoPriceUzs)} (-$discountPct%)."
                    )
                } else {
                    p
                }
            }
            current.copy(
                promotions = listOf(promo) + current.promotions,
                products = updatedProducts,
                snackbarMessage = "Halol aksiya ishga tushdi! Asosiy ekranda -$discountPct% ko'rinadi"
            )
        }
        return true
    }

    fun togglePromotionActive(promoId: String) {
        _uiState.update { state ->
            val target = state.promotions.firstOrNull { it.id == promoId } ?: return@update state
            val nextActive = !target.isActive
            val updatedPromos = state.promotions.map { p ->
                if (p.id == promoId) p.copy(isActive = nextActive) else p
            }
            val updatedProducts = if (target.productId != null) {
                val stillHasActive = updatedPromos.any { it.productId == target.productId && it.isActive }
                state.products.map { prod ->
                    if (prod.id == target.productId) prod.copy(hasActiveHonestPromo = stillHasActive)
                    else prod
                }
            } else {
                state.products
            }
            state.copy(
                promotions = updatedPromos,
                products = updatedProducts,
                snackbarMessage = if (nextActive) "Aksiya qayta faollashtirildi" else "Aksiya vaqtincha to'xtatildi"
            )
        }
    }

    fun deletePromotion(promoId: String) {
        _uiState.update { state ->
            val target = state.promotions.firstOrNull { it.id == promoId }
            val updatedPromos = state.promotions.filterNot { it.id == promoId }
            val updatedProducts = if (target?.productId != null) {
                val stillHasActive = updatedPromos.any { it.productId == target.productId && it.isActive }
                state.products.map { prod ->
                    if (prod.id == target.productId) prod.copy(hasActiveHonestPromo = stillHasActive)
                    else prod
                }
            } else {
                state.products
            }
            state.copy(
                promotions = updatedPromos,
                products = updatedProducts,
                snackbarMessage = "Aksiya o'chirildi"
            )
        }
    }

    // ---------- SILENT SHOPPER & FAIR RATING RECOVERY ----------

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
        val sampleItems = listOf(
            ReceiptLineItem("oleyna_oil", "Kungaboqar yog'i Oleyna 1L", ProductCategory.YOG, 1, 18_600),
            ReceiptLineItem("musaffo_milk", "Sut Musaffo 3.2% 1L", ProductCategory.SUT, 1, 11_500),
            ReceiptLineItem("flash_energy", "Energetik ichimlik Flash 0.5L", ProductCategory.ICHIMLIK, 1, 9_700),
            ReceiptLineItem("tandir_non", "Issiq Tandir non", ProductCategory.ASOSIY, 1, (receiptTotalUzs - 39_800).coerceAtLeast(4_500))
        )
        logDetailedSoliqReceipt(
            storeId = storeId,
            fiscalId = "FM-2026-${(10000..99999).random()}",
            items = sampleItems,
            estimatedSavingsUzs = estimatedSavingsUzs
        )
    }

    fun logDetailedSoliqReceipt(
        storeId: String,
        fiscalId: String,
        items: List<ReceiptLineItem>,
        estimatedSavingsUzs: Int
    ): ScannedReceipt {
        val state = _uiState.value
        val storeName = state.stores.firstOrNull { it.id == storeId }?.fullTitle ?: "Havas · Yunusobod"
        val totalAmount = items.sumOf { it.price }.coerceAtLeast(1_000)
        val productMap = state.products.associateBy { it.id }
        val warningCount = items.count { line ->
            val p = line.productId?.let { productMap[it] }
            p != null && evaluateHealthWarnings(p, state.healthPreferences).severity != HealthSeverity.SAFE
        }
        val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val receipt = ScannedReceipt(
            id = "rcpt_${System.currentTimeMillis()}",
            fiscalId = fiscalId,
            storeId = storeId,
            storeName = storeName,
            dateLabel = "Bugun · $hhmm",
            totalAmount = totalAmount,
            items = items,
            healthWarningCount = warningCount,
            savedAmount = estimatedSavingsUzs
        )

        _uiState.update { current ->
            val updatedReceipts = listOf(receipt) + current.scannedReceipts
            val nextSpent = updatedReceipts.sumOf { it.totalAmount }
            val nextSaved = updatedReceipts.sumOf { it.savedAmount }
            current.copy(
                scannedReceipts = updatedReceipts,
                userPoints = current.userPoints + 15,
                monthlyExpense = current.monthlyExpense.copy(
                    totalSpentUzs = nextSpent,
                    totalSavedUzs = nextSaved,
                    receiptsScanned = updatedReceipts.size
                ),
                silentPrompt = SilentShopperPrompt(
                    storeId = storeId,
                    storeName = storeName,
                    visitText = "Hozirgina $storeName chekini skaner qildingiz — sifat va narx qanday edi?",
                    isQrVerified = true
                ),
                snackbarMessage = "QR-chek arxivga saqlandi: ${formatSom(totalAmount)} (+15 ball)"
            )
        }
        persistAsync()
        return receipt
    }

    fun reportNoReceipt(storeId: String, note: String = "") {
        val now = System.currentTimeMillis() / 1000L
        val storeTitle = _uiState.value.stores.firstOrNull { it.id == storeId }?.fullTitle ?: "Do'kon"
        val alert = QualityAlert(
            id = "alert_noreceipt_${now}_${(100..999).random()}",
            storeId = storeId,
            productName = "Kassir nazorati: QR-chek berilmadi",
            visualType = ProductVisualType.BREAD,
            alertType = AlertType.NO_RECEIPT,
            note = note.trim().ifBlank {
                "Xaridor to'lovdan so'ng fiskal QR-chek berilmaganini bildirdi. Kassa intizomini tekshiring."
            },
            createdEpochSec = now,
            deadlineEpochSec = now + 24 * 3600L,
            status = AlertStatus.PRIVATE_24H,
            submittedByCurrentUser = true
        )
        _uiState.update { state ->
            state.copy(
                alerts = listOf(alert) + state.alerts,
                userPoints = state.userPoints + 10,
                activeBusinessStoreId = storeId,
                snackbarMessage = "$storeTitle egasiga \"QR-chek berilmadi\" yopiq xabari yuborildi (+10 ball)"
            )
        }
        persistAsync()
    }

    // ---------- STAGE 1: AQLLI NASIYA DAFTARI (2-WAY B2B <-> B2C) ----------

    fun addNasiyaRecord(
        storeId: String,
        customerName: String,
        customerPhone: String,
        isCurrentShopper: Boolean,
        itemsSummary: String,
        amount: Int,
        dueDays: Int
    ): Boolean {
        val cleanName = customerName.trim()
        val cleanItems = itemsSummary.trim()
        if (cleanName.isEmpty() || amount < 500) return false
        val state = _uiState.value
        val storeName = state.stores.firstOrNull { it.id == storeId }?.fullTitle ?: "Baraka Market · Chilonzor"
        val dueLabel = when (dueDays) {
            1 -> "Ertaga"
            else -> "$dueDays kun qoldi"
        }
        val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val record = NasiyaRecord(
            id = "nasiya_${System.currentTimeMillis()}",
            storeId = storeId,
            storeName = storeName,
            customerName = cleanName,
            customerPhone = customerPhone.ifBlank { "+998 90 123-45-67" },
            isCurrentShopper = isCurrentShopper,
            itemsSummary = cleanItems.ifBlank { "Kundalik oziq-ovqat" },
            amount = amount,
            createdDateLabel = "Bugun $hhmm",
            dueDateLabel = dueLabel,
            daysUntilDue = dueDays,
            status = NasiyaStatus.PENDING_CONFIRMATION,
            reminderSent = false,
            trustScore = if (isCurrentShopper) 94 else 90
        )

        _uiState.update { current ->
            val updatedNotifs = if (isCurrentShopper) {
                listOf(
                    SmartNotification(
                        id = "notif_nasiya_${System.currentTimeMillis()}",
                        type = SmartNotifType.NASIYA_CONFIRM,
                        title = "Yangi nasiya yozuvi · Tasdiqlang",
                        body = "$storeName: ${record.itemsSummary} — ${formatSom(amount)} ($dueLabel).",
                        timeLabel = "Hozirgina",
                        isUnread = true,
                        relatedId = record.id
                    )
                ) + current.smartNotifications
            } else {
                current.smartNotifications
            }
            current.copy(
                nasiyaRecords = listOf(record) + current.nasiyaRecords,
                smartNotifications = updatedNotifs,
                snackbarMessage = if (isCurrentShopper) {
                    "Nasiya saqlandi · Xaridorga tasdiqlash xabari yuborildi"
                } else {
                    "$cleanName uchun ${formatSom(amount)} nasiya yozildi"
                }
            )
        }
        persistAsync()
        return true
    }

    fun confirmNasiyaByShopper(recordId: String) {
        _uiState.update { state ->
            val updated = state.nasiyaRecords.map { r ->
                if (r.id == recordId) r.copy(status = NasiyaStatus.ACTIVE, disputeNote = null) else r
            }
            state.copy(
                nasiyaRecords = updated,
                userPoints = state.userPoints + 5,
                snackbarMessage = "Nasiya tasdiqlandi ✓ · Do'kon daftarida yangilandi (+5 ball)"
            )
        }
        persistAsync()
    }

    fun disputeNasiyaByShopper(recordId: String, reason: String) {
        val cleanReason = reason.trim().ifBlank { "Summa yoki mahsulotlar ro'yxatida tafovut bor" }
        _uiState.update { state ->
            val updated = state.nasiyaRecords.map { r ->
                if (r.id == recordId) r.copy(disputeNote = cleanReason) else r
            }
            state.copy(
                nasiyaRecords = updated,
                snackbarMessage = "Xatolik belgilandi · Do'kon egasiga ko'rinadi"
            )
        }
        persistAsync()
    }

    fun sendPoliteNasiyaReminder(recordId: String) {
        _uiState.update { state ->
            val target = state.nasiyaRecords.firstOrNull { it.id == recordId } ?: return@update state
            val updated = state.nasiyaRecords.map { r ->
                if (r.id == recordId) r.copy(reminderSent = true) else r
            }
            val newNotif = SmartNotification(
                id = "notif_rem_${System.currentTimeMillis()}",
                type = SmartNotifType.NASIYA_REMINDER,
                title = "Muloyim eslatma · ${target.storeName}",
                body = "Assalomu alaykum! ${target.itemsSummary} (${formatSom(target.amount)}) bo'yicha nasiya muddati (${target.dueDateLabel}) eslatilmoqda.",
                timeLabel = "Hozirgina",
                isUnread = true,
                relatedId = target.id
            )
            state.copy(
                nasiyaRecords = updated,
                smartNotifications = listOf(newNotif) + state.smartNotifications,
                snackbarMessage = "${target.customerName}ga muloyim DokonTop eslatmasi yuborildi ✓"
            )
        }
        persistAsync()
    }

    fun markNasiyaPaid(recordId: String) {
        _uiState.update { state ->
            val target = state.nasiyaRecords.firstOrNull { it.id == recordId }
            val updated = state.nasiyaRecords.map { r ->
                if (r.id == recordId) {
                    r.copy(
                        status = NasiyaStatus.PAID,
                        trustScore = (r.trustScore + 2).coerceAtMost(100),
                        disputeNote = null
                    )
                } else r
            }
            state.copy(
                nasiyaRecords = updated,
                snackbarMessage = "${target?.customerName ?: "Mijoz"} nasiyasi to'landi ✓ · Ishonch bali +2"
            )
        }
        persistAsync()
    }

    // ---------- STAGE 1: SOG'LIQ PASPORTI & AQLLI BILDIRISHNOMALAR ----------

    fun updateHealthPreferences(updated: HealthPreferences) {
        _uiState.update { state ->
            state.copy(
                healthPreferences = updated,
                snackbarMessage = "Sog'liq pasporti mezonlari yangilandi ✓"
            )
        }
        persistAsync()
    }

    fun toggleWatchProduct(productId: String) {
        _uiState.update { state ->
            val prodName = state.products.firstOrNull { it.id == productId }?.name ?: "Mahsulot"
            val isWatched = productId in state.watchedProductIds
            val nextSet = if (isWatched) state.watchedProductIds - productId else state.watchedProductIds + productId
            val nextNotifs = if (!isWatched) {
                listOf(
                    SmartNotification(
                        id = "notif_watch_${System.currentTimeMillis()}",
                        type = SmartNotifType.PRICE_WATCH,
                        title = "Narx kuzatuvi yoqildi",
                        body = "$prodName arzonlashsa yoki Yaroqli chegirma chiqsa darhol xabar beramiz.",
                        timeLabel = "Hozirgina",
                        isUnread = true,
                        relatedId = productId
                    )
                ) + state.smartNotifications
            } else {
                state.smartNotifications
            }
            state.copy(
                watchedProductIds = nextSet,
                smartNotifications = nextNotifs,
                snackbarMessage = if (isWatched) "$prodName kuzatuvdan olindi" else "$prodName narx kuzatuviga qo'shildi ✓"
            )
        }
        persistAsync()
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            state.copy(
                smartNotifications = state.smartNotifications.map { it.copy(isUnread = false) }
            )
        }
    }

    fun getExpiringBatchReminders(storeId: String): List<ExpiringBatchReminder> {
        return listOf(
            ExpiringBatchReminder(
                id = "batch_milk_$storeId",
                storeId = storeId,
                productId = "musaffo_milk",
                productName = "Sut Musaffo 3.2% · 1L",
                daysLeft = 4,
                qty = 12
            ),
            ExpiringBatchReminder(
                id = "batch_butter_$storeId",
                storeId = storeId,
                productId = "president_butter",
                productName = "Saryog' President 82% · 200g",
                daysLeft = 5,
                qty = 6
            )
        )
    }

    // ---------- CART, FAVORITES, PRICE ALERTS & OILAM ----------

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

    private fun exactDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }

    fun submitNewStore(
        name: String,
        storeTypeCode: String,
        lat: Double,
        lng: Double,
        address: String,
        landmark: String,
        photoBytes: ByteArray,
        onProgressStage: (String) -> Unit = {},
        onResult: (Boolean, String) -> Unit
    ) {
        val state = _uiState.value
        if (state.isMockLocationDetected) {
            onResult(false, "Soxta GPS (Mock Location) aniqlandi! Yangi do'kon qo'shish uchun soxta lokatsiyani o'chiring.")
            return
        }
        val distMeters = exactDistanceMeters(state.userLat, state.userLng, lat, lng)
        if (distMeters > 100) {
            onResult(false, "Eshik pini sizning GPS nuqtangizdan $distMeters m uzoqda. 100 m radius ichida belgilang.")
            return
        }
        if (photoBytes.isEmpty()) {
            onResult(false, "Iltimos, do'kon kirish qismini kameradan rasmga oling.")
            return
        }
        val areaLabel = inferUzbekistanAreaLabel(lat, lng)
        viewModelScope.launch {
            onProgressStage("Rasm yuklanmoqda...")
            val uploadRes = SupabaseStoreService.uploadStorePhoto(photoBytes)
            val uploadedPhotoUrl = uploadRes.getOrElse { err ->
                onResult(false, err.message ?: "Rasmni yuklashda xatolik yuz berdi")
                return@launch
            }

            onProgressStage("Do'kon saqlanmoqda...")
            val res = SupabaseStoreService.createStore(
                name = name,
                storeTypeCode = storeTypeCode,
                lat = lat,
                lng = lng,
                entranceLat = lat,
                entranceLng = lng,
                address = address,
                landmark = landmark,
                landmarkNote = landmark,
                areaLabel = areaLabel,
                photoUrl = uploadedPhotoUrl
            )
            if (res.isSuccess) {
                onResult(true, "Do'kon tekshiruvga yuborildi! Tasdiqlangach xaritada ko'rinadi.")
            } else {
                onResult(false, res.errorMessage ?: "Saqlashda xatolik yuz berdi")
            }
        }
    }

    // ---------- PHASE 2: REAL SUPABASE AUTH, PROFILE, BUSINESS CABINET & AI RADAR ----------

    private fun verifiedManagedStoreId(state: DokonTopUiState): String? {
        val membership = state.activeStoreMembership
        if (membership != null && membership.isActive && membership.storeId.isNotBlank()) {
            return membership.storeId
        }
        val uid = state.authProfile?.userId?.trim().orEmpty()
        val store = state.managedStore
        if (uid.isNotBlank() && store != null && store.ownerUserId == uid && store.isOwnerVerified) {
            return store.id
        }
        return null
    }

    private fun restoreAuthSessionAsync() {
        viewModelScope.launch {
            val synced = SupabaseAuthService.restoreAndSyncSession()
            _uiState.update { it.copy(authProfile = synced) }
            if (synced != null) {
                refreshBuyerReservations(silent = true)
                refreshSellerOwnershipStatus(silent = true)
            }
        }
    }

    fun signIn(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true) }
            val result = SupabaseAuthService.signIn(email, password)
            _uiState.update { state ->
                state.copy(
                    isAuthLoading = false,
                    authProfile = if (result.isSuccess && result.profile != null) result.profile else state.authProfile,
                    managedStore = if (result.isSuccess) null else state.managedStore,
                    activeStoreMembership = if (result.isSuccess) null else state.activeStoreMembership,
                    storeMembers = if (result.isSuccess) emptyList() else state.storeMembers,
                    storeAuditLogs = if (result.isSuccess) emptyList() else state.storeAuditLogs,
                    storeClaimRequests = if (result.isSuccess) emptyList() else state.storeClaimRequests,
                    snackbarMessage = if (result.isSuccess) result.message ?: "Tizimga kirdingiz!" else state.snackbarMessage
                )
            }
            if (result.isSuccess && result.profile != null) {
                refreshBuyerReservations(silent = true)
                refreshSellerOwnershipStatus(silent = true)
            }
            onResult(result.isSuccess, result.message)
        }
    }

    fun signUp(
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: String,
        onResult: (Boolean, Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true) }
            val result = SupabaseAuthService.signUp(
                fullName = fullName,
                phone = phone,
                email = email,
                password = password,
                role = role
            )
            _uiState.update { state ->
                state.copy(
                    isAuthLoading = false,
                    authProfile = if (result.isSuccess && result.profile != null) result.profile else state.authProfile,
                    managedStore = if (result.isSuccess && !result.requiresEmailConfirmation) null else state.managedStore,
                    activeStoreMembership = if (result.isSuccess && !result.requiresEmailConfirmation) null else state.activeStoreMembership,
                    storeMembers = if (result.isSuccess && !result.requiresEmailConfirmation) emptyList() else state.storeMembers,
                    storeAuditLogs = if (result.isSuccess && !result.requiresEmailConfirmation) emptyList() else state.storeAuditLogs,
                    storeClaimRequests = if (result.isSuccess && !result.requiresEmailConfirmation) emptyList() else state.storeClaimRequests,
                    snackbarMessage = if (result.isSuccess && !result.requiresEmailConfirmation) {
                        result.message ?: "Hisob yaratildi!"
                    } else {
                        state.snackbarMessage
                    }
                )
            }
            if (result.isSuccess && result.profile != null) {
                if (result.profile.phone.isNotBlank()) {
                    refreshBuyerReservations(silent = true)
                }
                refreshSellerOwnershipStatus(silent = true)
            }
            onResult(result.isSuccess, result.requiresEmailConfirmation, result.message)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            SupabaseAuthService.signOut()
            _uiState.update { state ->
                state.copy(
                    authProfile = null,
                    buyerReservations = emptyList(),
                    managedStore = null,
                    activeStoreMembership = null,
                    storeMembers = emptyList(),
                    storeAuditLogs = emptyList(),
                    isFetchingTeamData = false,
                    isSavingTeamAction = false,
                    storeClaimRequests = emptyList(),
                    isFetchingClaimStatus = false,
                    isSubmittingStoreClaim = false,
                    sellerStoreDeals = emptyList(),
                    sellerStoreReservations = emptyList(),
                    sellerAiRadarReport = null,
                    snackbarMessage = "Tizimdan chiqdingiz."
                )
            }
        }
    }

    fun switchUserRole(newRole: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingRole = true) }
            val result = SupabaseAuthService.updateUserRole(newRole)
            _uiState.update { state ->
                state.copy(
                    isUpdatingRole = false,
                    authProfile = if (result.isSuccess && result.profile != null) result.profile else state.authProfile,
                    snackbarMessage = result.message ?: state.snackbarMessage
                )
            }
            val updated = result.profile
            if (result.isSuccess && updated != null && updated.isSeller) {
                refreshSellerOwnershipStatus(silent = true)
            }
        }
    }

    fun updateProfilePhone(
        rawPhone: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingProfilePhone = true) }
            val result = SupabaseAuthService.updateUserPhone(rawPhone)
            _uiState.update { state ->
                state.copy(
                    isUpdatingProfilePhone = false,
                    authProfile = if (result.isSuccess && result.profile != null) result.profile else state.authProfile,
                    snackbarMessage = result.message ?: state.snackbarMessage
                )
            }
            if (result.isSuccess) {
                refreshBuyerReservations(silent = true)
            }
            onResult(result.isSuccess, result.message)
        }
    }

    fun getDefaultBuyerPhone(): String {
        val state = _uiState.value
        val profilePhone = normalizeUzPhoneNumber(state.authProfile?.phone.orEmpty())
        if (profilePhone.filter { it.isDigit() }.length >= 7) return profilePhone
        val cachedPhone = SupabaseAuthService.getLastBuyerPhone()
        if (cachedPhone.filter { it.isDigit() }.length >= 7) return cachedPhone
        val fromRes = state.buyerReservations.firstOrNull()?.buyerPhone
            ?: state.realDealReservations.firstOrNull()?.buyerPhone
        return normalizeUzPhoneNumber(fromRes.orEmpty())
    }

    fun refreshBuyerReservations(silent: Boolean = false) {
        val phone = getDefaultBuyerPhone()
        if (phone.filter { it.isDigit() }.length < 7) {
            _uiState.update { state ->
                state.copy(
                    isFetchingBuyerReservations = false,
                    snackbarMessage = if (!silent && state.buyerReservations.isEmpty()) {
                        "Bandlovlarni yuklash uchun telefon raqami topilmadi"
                    } else {
                        state.snackbarMessage
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingBuyerReservations = true) }
            val result = SupabaseStoreService.fetchReservationsByBuyerPhone(phone)
            _uiState.update { state ->
                if (!result.isSuccess) {
                    state.copy(
                        isFetchingBuyerReservations = false,
                        snackbarMessage = if (!silent) {
                            result.errorMessage ?: "Bandlovlarni yangilab bo'lmadi."
                        } else {
                            state.snackbarMessage
                        }
                    )
                } else {
                    val storeNames = state.stores.associate { it.id to it.fullTitle }
                    val enriched = result.reservations.map { res ->
                        if (res.storeName.isBlank()) {
                            res.copy(storeName = storeNames[res.storeId].orEmpty())
                        } else {
                            res
                        }
                    }
                    state.copy(
                        isFetchingBuyerReservations = false,
                        buyerReservations = enriched,
                        snackbarMessage = if (!silent && enriched.isEmpty()) {
                            "Hozircha bandlov topilmadi"
                        } else {
                            state.snackbarMessage
                        }
                    )
                }
            }
        }
    }

    fun completeBuyerReservation(reservation: RealDealReservation) {
        if (reservation.id.isBlank()) return
        viewModelScope.launch {
            val (ok, err) = SupabaseStoreService.updateReservationStatus(reservation.id, "completed")
            _uiState.update { state ->
                if (ok) {
                    state.copy(
                        buyerReservations = state.buyerReservations.map { r ->
                            if (r.id == reservation.id) r.copy(status = "completed") else r
                        },
                        realDealReservations = state.realDealReservations.map { r ->
                            if (r.id == reservation.id || r.reservationCode == reservation.reservationCode) {
                                r.copy(status = "completed")
                            } else {
                                r
                            }
                        },
                        sellerStoreReservations = state.sellerStoreReservations.map { r ->
                            if (r.id == reservation.id) r.copy(status = "completed") else r
                        },
                        snackbarMessage = "Mahsulot olindi deb belgilandi ✓"
                    )
                } else {
                    state.copy(snackbarMessage = err ?: "Bandlov holatini yangilab bo'lmadi.")
                }
            }
        }
    }

    fun searchApprovedStoresForLinking(
        query: String,
        onResult: (List<Store>) -> Unit
    ) {
        viewModelScope.launch {
            val results = SupabaseStoreService.searchApprovedStores(query = query, limit = 30)
            onResult(results)
        }
    }

    fun refreshSellerOwnershipStatus(silent: Boolean = false) {
        val profile = _uiState.value.authProfile ?: return
        val userId = profile.userId.trim()
        if (userId.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingClaimStatus = true) }
            val (membershipPair, claimsResult) = coroutineScope {
                val membershipDeferred = async { SupabaseStoreService.fetchMyActiveStoreMembership(userId) }
                val claimsDeferred = async { SupabaseStoreService.fetchMyStoreClaimRequests(userId) }
                membershipDeferred.await() to claimsDeferred.await()
            }

            val storeNameMap = _uiState.value.stores.associate { it.id to it.name }
            val enrichedClaims = claimsResult.claims.map { claim ->
                if (claim.storeName.isBlank()) {
                    claim.copy(storeName = storeNameMap[claim.storeId].orEmpty())
                } else {
                    claim
                }
            }

            if (membershipPair != null) {
                val (membership, store) = membershipPair
                val resolvedStore = store
                    ?: _uiState.value.stores.firstOrNull { it.id == membership.storeId }
                    ?: _uiState.value.managedStore?.takeIf { it.id == membership.storeId }

                if (membership.isOwner && profile.managedStoreId != membership.storeId) {
                    SupabaseAuthService.updateManagedStoreId(membership.storeId)
                }

                _uiState.update { state ->
                    val syncedProfile = state.authProfile?.copy(
                        managedStoreId = membership.storeId
                    )
                    state.copy(
                        isFetchingClaimStatus = false,
                        authProfile = syncedProfile,
                        activeStoreMembership = membership,
                        managedStore = resolvedStore,
                        storeClaimRequests = if (claimsResult.isSuccess) enrichedClaims else state.storeClaimRequests,
                        stores = if (resolvedStore != null) {
                            state.stores.map { if (it.id == resolvedStore.id) resolvedStore else it }
                        } else {
                            state.stores
                        },
                        snackbarMessage = if (!silent) {
                            val roleLabel = if (membership.isOwner) "tasdiqlangan" else "admin sifatida ulandi"
                            "${resolvedStore?.name ?: "Do'kon"} $roleLabel!"
                        } else {
                            state.snackbarMessage
                        }
                    )
                }
                refreshSellerBusinessData(silent = true)
                if (membership.isOwner) {
                    refreshStoreTeamAndAudit(silent = true)
                }
            } else {
                _uiState.update { state ->
                    val notice = when {
                        silent -> null
                        !claimsResult.isSuccess -> claimsResult.errorMessage ?: "Holatni yangilab bo'lmadi."
                        enrichedClaims.any { it.isPending } -> "Arizangiz hali tekshiruvda."
                        enrichedClaims.any { it.isRejected } -> "Oldingi arizangiz rad etilgan. Qayta ariza topshirishingiz mumkin."
                        else -> "Holat yangilandi."
                    }
                    state.copy(
                        isFetchingClaimStatus = false,
                        activeStoreMembership = null,
                        managedStore = null,
                        storeMembers = emptyList(),
                        storeAuditLogs = emptyList(),
                        storeClaimRequests = if (claimsResult.isSuccess) enrichedClaims else state.storeClaimRequests,
                        snackbarMessage = notice ?: state.snackbarMessage
                    )
                }
            }
        }
    }

    fun submitStoreClaimRequest(
        store: Store,
        ownerPhone: String,
        ownerTelegramChatId: String?,
        proofPhotoBytes: ByteArray,
        proofNote: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        if (_uiState.value.isMockLocationDetected) {
            onResult(false, "Soxta GPS (Mock Location) aniqlandi! Egalik tasdig'ini yuborish uchun soxta lokatsiyani o'chiring.")
            return
        }
        val profile = _uiState.value.authProfile
        if (profile == null) {
            onResult(false, "Avval tizimga kiring.")
            return
        }
        if (!store.ownerUserId.isNullOrBlank()) {
            onResult(false, "Bu do'kon allaqachon tasdiqlangan egasiga biriktirilgan.")
            return
        }
        val normalizedPhone = normalizeUzPhoneNumber(ownerPhone)
        if (normalizedPhone.filter { it.isDigit() }.length < 7) {
            onResult(false, "To'g'ri telefon raqamini kiriting.")
            return
        }
        if (proofPhotoBytes.isEmpty()) {
            onResult(false, "Iltimos, jonli kameradan isbot rasmini oling.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingStoreClaim = true) }
            val result = SupabaseStoreService.submitStoreClaimRequest(
                storeId = store.id,
                storeName = store.name,
                userId = profile.userId,
                ownerPhone = normalizedPhone,
                ownerTelegramChatId = ownerTelegramChatId,
                proofPhotoBytes = proofPhotoBytes,
                proofNote = proofNote
            )
            if (result.isSuccess && result.claim != null) {
                val createdClaim = result.claim
                _uiState.update { state ->
                    state.copy(
                        isSubmittingStoreClaim = false,
                        storeClaimRequests = listOf(createdClaim) + state.storeClaimRequests.filterNot {
                            it.id == createdClaim.id || (it.storeId == createdClaim.storeId && it.isPending)
                        },
                        snackbarMessage = "Egalik arizangiz tekshiruvga yuborildi!"
                    )
                }
                onResult(true, null)
            } else {
                _uiState.update { it.copy(isSubmittingStoreClaim = false) }
                onResult(false, result.errorMessage ?: "Arizani yuborishda xatolik yuz berdi.")
            }
        }
    }

    fun refreshStoreTeamAndAudit(silent: Boolean = false) {
        val stateNow = _uiState.value
        val membership = stateNow.activeStoreMembership
        val storeId = verifiedManagedStoreId(stateNow).orEmpty()
        if (storeId.isBlank() || membership == null || !membership.isOwner) return

        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingTeamData = true) }
            val (members, logs) = coroutineScope {
                val membersDeferred = async { SupabaseStoreService.fetchStoreMembers(storeId) }
                val logsDeferred = async { SupabaseStoreService.fetchStoreAuditLogs(storeId) }
                membersDeferred.await() to logsDeferred.await()
            }
            _uiState.update { state ->
                state.copy(
                    isFetchingTeamData = false,
                    storeMembers = members,
                    storeAuditLogs = logs,
                    snackbarMessage = if (!silent) "Jamoa va tarix yangilandi ✓" else state.snackbarMessage
                )
            }
        }
    }

    fun upsertStoreAdmin(
        targetIdentifier: String,
        memberTitle: String,
        canPostDeals: Boolean,
        canManageReservations: Boolean,
        canReplyComplaints: Boolean,
        canViewAnalytics: Boolean,
        maxDiscountPercent: Int,
        dailyDealLimit: Int,
        onResult: (Boolean, String?) -> Unit
    ) {
        val stateNow = _uiState.value
        val storeId = verifiedManagedStoreId(stateNow).orEmpty()
        if (storeId.isBlank() || stateNow.activeStoreMembership?.isOwner != true) {
            onResult(false, "Faqat do'kon egasi admin qo'shishi yoki tahrirlashi mumkin.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTeamAction = true) }
            val (ok, err) = SupabaseStoreService.upsertStoreAdmin(
                storeId = storeId,
                targetIdentifier = targetIdentifier,
                memberTitle = memberTitle,
                canPostDeals = canPostDeals,
                canManageReservations = canManageReservations,
                canReplyComplaints = canReplyComplaints,
                canViewAnalytics = canViewAnalytics,
                maxDiscountPercent = maxDiscountPercent,
                dailyDealLimit = dailyDealLimit
            )
            _uiState.update { state ->
                state.copy(
                    isSavingTeamAction = false,
                    snackbarMessage = if (ok) "Admin huquqlari saqlandi ✓" else (err ?: state.snackbarMessage)
                )
            }
            if (ok) {
                refreshStoreTeamAndAudit(silent = true)
            }
            onResult(ok, err)
        }
    }

    fun revokeStoreAdmin(
        targetUserId: String,
        deactivateRecentDeals24h: Boolean
    ) {
        val stateNow = _uiState.value
        val storeId = verifiedManagedStoreId(stateNow).orEmpty()
        if (storeId.isBlank() || stateNow.activeStoreMembership?.isOwner != true) {
            showNotice("Faqat do'kon egasi adminni chetlata oladi.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTeamAction = true) }
            val (ok, err) = SupabaseStoreService.revokeStoreAdmin(
                storeId = storeId,
                targetUserId = targetUserId,
                deactivateRecentDeals24h = deactivateRecentDeals24h
            )
            _uiState.update { state ->
                state.copy(
                    isSavingTeamAction = false,
                    storeMembers = if (ok) state.storeMembers.filterNot { it.userId == targetUserId } else state.storeMembers,
                    snackbarMessage = if (ok) {
                        if (deactivateRecentDeals24h) {
                            "Admin chetlatildi va oxirgi 24 soatdagi e'lonlari to'xtatildi."
                        } else {
                            "Admin chetlatildi."
                        }
                    } else {
                        err ?: "Adminni chetlatib bo'lmadi."
                    }
                )
            }
            if (ok) {
                refreshStoreTeamAndAudit(silent = true)
                refreshSellerBusinessData(silent = true)
                refreshRealDeals(silent = true)
            }
        }
    }

    fun updateStoreContacts(
        ownerPhone: String,
        ownerTelegramChatId: String?,
        onResult: (Boolean, String?) -> Unit
    ) {
        val stateNow = _uiState.value
        val storeId = verifiedManagedStoreId(stateNow).orEmpty()
        if (storeId.isBlank() || stateNow.activeStoreMembership?.isOwner != true) {
            onResult(false, "Faqat do'kon egasi aloqa ma'lumotlarini o'zgartira oladi.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTeamAction = true) }
            val (ok, err) = SupabaseStoreService.updateStoreContacts(
                storeId = storeId,
                ownerPhone = ownerPhone,
                ownerTelegramChatId = ownerTelegramChatId
            )
            val normalizedPhone = normalizeUzPhoneNumber(ownerPhone)
            val cleanTg = ownerTelegramChatId?.trim()?.takeIf { it.isNotBlank() }
            _uiState.update { state ->
                val updatedStore = if (ok) {
                    state.managedStore?.copy(
                        ownerPhone = normalizedPhone,
                        ownerTelegramChatId = cleanTg
                    )
                } else state.managedStore
                state.copy(
                    isSavingTeamAction = false,
                    managedStore = updatedStore,
                    stores = if (ok && updatedStore != null) {
                        state.stores.map { if (it.id == updatedStore.id) updatedStore else it }
                    } else state.stores,
                    snackbarMessage = if (ok) "Do'kon aloqa ma'lumotlari saqlandi ✓" else (err ?: state.snackbarMessage)
                )
            }
            if (ok) {
                refreshStoreTeamAndAudit(silent = true)
            }
            onResult(ok, err)
        }
    }

    fun transferStoreOwnership(
        newOwnerIdentifier: String,
        keepOldOwnerAsAdmin: Boolean,
        onResult: (Boolean, String?) -> Unit
    ) {
        val stateNow = _uiState.value
        val storeId = verifiedManagedStoreId(stateNow).orEmpty()
        if (storeId.isBlank() || stateNow.activeStoreMembership?.isOwner != true) {
            onResult(false, "Faqat do'kon egasi egalikni boshqa kishiga o'tkaza oladi.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingTeamAction = true) }
            val (ok, err) = SupabaseStoreService.transferStoreOwnership(
                storeId = storeId,
                newOwnerIdentifier = newOwnerIdentifier,
                keepOldOwnerAsAdmin = keepOldOwnerAsAdmin
            )
            _uiState.update { state ->
                state.copy(
                    isSavingTeamAction = false,
                    snackbarMessage = if (ok) {
                        if (keepOldOwnerAsAdmin) {
                            "Egalik o'tkazildi! Siz do'konda Admin bo'lib qoldingiz."
                        } else {
                            "Do'kon egaligi muvaffaqiyatli o'tkazildi."
                        }
                    } else {
                        err ?: "Egalikni o'tkazib bo'lmadi."
                    }
                )
            }
            if (ok) {
                refreshSellerOwnershipStatus(silent = true)
            }
            onResult(ok, err)
        }
    }

    fun reviewPendingDeal(dealId: String, approve: Boolean) {
        val stateNow = _uiState.value
        if (stateNow.activeStoreMembership?.isOwner != true) {
            showNotice("Faqat do'kon egasi kutilayotgan e'lonlarni tasdiqlay oladi.")
            return
        }
        viewModelScope.launch {
            val (ok, err) = SupabaseStoreService.reviewPendingDeal(dealId, approve)
            _uiState.update { state ->
                if (ok) {
                    val newStatus = if (approve) "published" else "rejected"
                    val updatedSellerDeals = state.sellerStoreDeals.map { d ->
                        if (d.id == dealId) d.copy(approvalStatus = newStatus, isActive = approve) else d
                    }
                    val approvedDeal = updatedSellerDeals.firstOrNull { it.id == dealId && approve }
                    val updatedPublicDeals = if (approvedDeal != null) {
                        listOf(approvedDeal) + state.realDeals.filterNot { it.id == dealId }
                    } else {
                        state.realDeals.filterNot { it.id == dealId }
                    }
                    state.copy(
                        sellerStoreDeals = updatedSellerDeals,
                        realDeals = updatedPublicDeals,
                        snackbarMessage = if (approve) "E'lon tasdiqlandi va xaridorlarga chiqdi ✓" else "E'lon rad etildi."
                    )
                } else {
                    state.copy(snackbarMessage = err ?: "E'lon holatini yangilab bo'lmadi.")
                }
            }
            if (ok) {
                refreshStoreTeamAndAudit(silent = true)
                refreshRealDeals(silent = true)
            }
        }
    }

    fun refreshSellerBusinessData(silent: Boolean = false) {
        val storeId = verifiedManagedStoreId(_uiState.value).orEmpty()
        if (storeId.isBlank()) {
            refreshSellerOwnershipStatus(silent = silent)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isFetchingBusinessData = true) }
            val (store, dealsResult, reservationsResult) = coroutineScope {
                val storeDeferred = async {
                    SupabaseStoreService.fetchStoreById(storeId)
                        ?: _uiState.value.stores.firstOrNull { it.id == storeId }
                        ?: _uiState.value.managedStore
                }
                val dealsDeferred = async { SupabaseStoreService.fetchAllDealsForStore(storeId) }
                val resDeferred = async { SupabaseStoreService.fetchReservationsByStore(storeId) }
                Triple(storeDeferred.await(), dealsDeferred.await(), resDeferred.await())
            }

            val resolvedStoreName = store?.name.orEmpty()
            val enrichedDeals = dealsResult.deals.map { d ->
                if (d.storeName.isBlank() && resolvedStoreName.isNotBlank()) d.copy(storeName = resolvedStoreName) else d
            }
            val enrichedReservations = reservationsResult.reservations.map { r ->
                if (r.storeName.isBlank() && resolvedStoreName.isNotBlank()) r.copy(storeName = resolvedStoreName) else r
            }

            _uiState.update { state ->
                val errorNotice = when {
                    silent -> null
                    !dealsResult.isSuccess -> dealsResult.errorMessage ?: "Ma'lumotlarni yangilab bo'lmadi."
                    !reservationsResult.isSuccess -> reservationsResult.errorMessage ?: "Bandlovlarni yangilab bo'lmadi."
                    else -> null
                }
                state.copy(
                    isFetchingBusinessData = false,
                    managedStore = store ?: state.managedStore,
                    sellerStoreDeals = if (dealsResult.isSuccess) enrichedDeals else state.sellerStoreDeals,
                    sellerStoreReservations = if (reservationsResult.isSuccess) enrichedReservations else state.sellerStoreReservations,
                    snackbarMessage = errorNotice ?: state.snackbarMessage
                )
            }
        }
    }

    fun createSellerRealDeal(
        title: String,
        originalPriceUzs: Int,
        dealPriceUzs: Int,
        quantity: Int,
        unit: String,
        durationHours: Int,
        onResult: (Boolean, String?) -> Unit
    ) {
        val stateNow = _uiState.value
        val storeId = verifiedManagedStoreId(stateNow).orEmpty()
        val storeName = stateNow.managedStore?.name.orEmpty()
        val membership = stateNow.activeStoreMembership
        val profile = stateNow.authProfile
        if (storeId.isBlank() || membership == null) {
            onResult(false, "Do'koningiz egaligi hali tasdiqlanmagan.")
            return
        }
        if (!membership.canPostDeals) {
            onResult(false, "Sizda chegirma joylash ruxsati yo'q.")
            return
        }

        val discountPct = if (originalPriceUzs > dealPriceUzs && originalPriceUzs > 0) {
            (((originalPriceUzs - dealPriceUzs).toDouble() / originalPriceUzs.toDouble()) * 100.0).toInt()
        } else 0

        val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
        val todayDealsCount = stateNow.sellerStoreDeals.count { deal ->
            deal.createdAt?.startsWith(todayPrefix) == true
        }
        val needsOwnerApproval = membership.isAdmin &&
            (discountPct > membership.maxDiscountPercent || todayDealsCount >= membership.dailyDealLimit)
        val approvalStatus = if (needsOwnerApproval) "pending_owner_approval" else "published"

        val actorPrefix = if (membership.isOwner) "Ega" else "Admin"
        val actorName = profile?.fullName?.ifBlank { membership.memberTitle }?.ifBlank { "Xodim" } ?: "Xodim"
        val actorPhone = profile?.phone?.takeIf { it.isNotBlank() }
        val createdByLabel = if (actorPhone != null) {
            "$actorPrefix: $actorName ($actorPhone)"
        } else {
            "$actorPrefix: $actorName"
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingSellerDeal = true) }
            val (created, err) = SupabaseStoreService.createRealDeal(
                storeId = storeId,
                storeName = storeName,
                title = title,
                originalPriceUzs = originalPriceUzs,
                dealPriceUzs = dealPriceUzs,
                quantityTotal = quantity,
                unit = unit,
                durationHours = durationHours,
                createdByLabel = createdByLabel,
                approvalStatus = approvalStatus
            )
            if (created != null) {
                _uiState.update { state ->
                    val nextPublicDeals = if (created.isPublished && created.isActive) {
                        listOf(created) + state.realDeals.filterNot { it.id == created.id }
                    } else {
                        state.realDeals
                    }
                    val msg = if (created.isPendingOwnerApproval) {
                        "E'lon do'kon egasining tasdig'iga yuborildi (limitdan oshgan)."
                    } else {
                        "Chegirma joylandi! Xaridorlarga darhol ko'rinadi."
                    }
                    state.copy(
                        isSavingSellerDeal = false,
                        sellerStoreDeals = listOf(created) + state.sellerStoreDeals.filterNot { it.id == created.id },
                        realDeals = nextPublicDeals,
                        snackbarMessage = msg
                    )
                }
                if (created.isPublished) {
                    refreshRealDeals(silent = true)
                }
                onResult(true, null)
            } else {
                _uiState.update { it.copy(isSavingSellerDeal = false) }
                onResult(false, err ?: "Chegirmani saqlab bo'lmadi.")
            }
        }
    }

    fun deactivateSellerRealDeal(dealId: String) {
        if (_uiState.value.activeStoreMembership?.canPostDeals != true) {
            showNotice("Sizda chegirmani to'xtatish ruxsati yo'q.")
            return
        }
        viewModelScope.launch {
            val (ok, err) = SupabaseStoreService.deactivateRealDeal(dealId)
            _uiState.update { state ->
                if (ok) {
                    state.copy(
                        sellerStoreDeals = state.sellerStoreDeals.map { d ->
                            if (d.id == dealId) d.copy(isActive = false) else d
                        },
                        realDeals = state.realDeals.filterNot { it.id == dealId },
                        snackbarMessage = "Chegirma to'xtatildi."
                    )
                } else {
                    state.copy(snackbarMessage = err ?: "Chegirmani to'xtatib bo'lmadi.")
                }
            }
        }
    }

    fun updateSellerReservationStatus(reservationId: String, newStatus: String) {
        if (_uiState.value.activeStoreMembership?.canManageReservations != true) {
            showNotice("Sizda bandlovlarni boshqarish ruxsati yo'q.")
            return
        }
        if (reservationId.isBlank()) return
        val target = _uiState.value.sellerStoreReservations.firstOrNull { it.id == reservationId }
        viewModelScope.launch {
            val (ok, err) = if (newStatus == "cancelled" && target != null) {
                SupabaseStoreService.cancelReservationAndRestoreQuantity(target)
            } else {
                SupabaseStoreService.updateReservationStatus(reservationId, newStatus)
            }
            _uiState.update { state ->
                if (ok) {
                    val isCancelled = newStatus == "cancelled"
                    val restoredDealId = if (isCancelled) target?.dealId else null
                    val restoredQty = if (isCancelled) (target?.quantity ?: 0) else 0
                    val updatedSellerDeals = if (!restoredDealId.isNullOrBlank() && restoredQty > 0) {
                        state.sellerStoreDeals.map { d ->
                            if (d.id == restoredDealId) d.copy(quantityLeft = d.quantityLeft + restoredQty) else d
                        }
                    } else {
                        state.sellerStoreDeals
                    }
                    val updatedRealDeals = if (!restoredDealId.isNullOrBlank() && restoredQty > 0) {
                        state.realDeals.map { d ->
                            if (d.id == restoredDealId) d.copy(quantityLeft = d.quantityLeft + restoredQty) else d
                        }
                    } else {
                        state.realDeals
                    }
                    val label = if (newStatus == "completed") {
                        "Bandlov topshirildi ✓"
                    } else {
                        "Bandlov bekor qilindi va qoldiq qaytarildi."
                    }
                    state.copy(
                        sellerStoreDeals = updatedSellerDeals,
                        realDeals = updatedRealDeals,
                        sellerStoreReservations = state.sellerStoreReservations.map { r ->
                            if (r.id == reservationId) r.copy(status = newStatus) else r
                        },
                        buyerReservations = state.buyerReservations.map { r ->
                            if (r.id == reservationId) r.copy(status = newStatus) else r
                        },
                        realDealReservations = state.realDealReservations.map { r ->
                            if (r.id == reservationId) r.copy(status = newStatus) else r
                        },
                        snackbarMessage = label
                    )
                } else {
                    state.copy(snackbarMessage = err ?: "Holatni yangilab bo'lmadi.")
                }
            }
        }
    }

    fun bulkUpdateSellerReservationsStatus(reservationIds: Set<String>, newStatus: String) {
        if (_uiState.value.activeStoreMembership?.canManageReservations != true) {
            showNotice("Sizda bandlovlarni boshqarish ruxsati yo'q.")
            return
        }
        if (reservationIds.isEmpty()) return
        val now = _uiState.value.nowEpochSec
        val targets = _uiState.value.sellerStoreReservations.filter {
            it.id in reservationIds && it.id.isNotBlank() && it.isActivePending(now)
        }
        if (targets.isEmpty()) return

        viewModelScope.launch {
            val succeededIds = mutableSetOf<String>()
            val restoredQtyByDeal = mutableMapOf<String, Int>()
            targets.forEach { res ->
                val (ok, _) = if (newStatus == "cancelled") {
                    SupabaseStoreService.cancelReservationAndRestoreQuantity(res)
                } else {
                    SupabaseStoreService.updateReservationStatus(res.id, newStatus)
                }
                if (ok) {
                    succeededIds.add(res.id)
                    if (newStatus == "cancelled" && res.dealId.isNotBlank() && res.quantity > 0) {
                        restoredQtyByDeal[res.dealId] = (restoredQtyByDeal[res.dealId] ?: 0) + res.quantity
                    }
                }
            }
            _uiState.update { state ->
                if (succeededIds.isEmpty()) {
                    state.copy(snackbarMessage = "Tanlangan bandlovlarni yangilab bo'lmadi.")
                } else {
                    val updatedSellerDeals = if (restoredQtyByDeal.isNotEmpty()) {
                        state.sellerStoreDeals.map { d ->
                            val add = restoredQtyByDeal[d.id] ?: 0
                            if (add > 0) d.copy(quantityLeft = d.quantityLeft + add) else d
                        }
                    } else {
                        state.sellerStoreDeals
                    }
                    val updatedRealDeals = if (restoredQtyByDeal.isNotEmpty()) {
                        state.realDeals.map { d ->
                            val add = restoredQtyByDeal[d.id] ?: 0
                            if (add > 0) d.copy(quantityLeft = d.quantityLeft + add) else d
                        }
                    } else {
                        state.realDeals
                    }
                    val msg = if (newStatus == "completed") {
                        "${succeededIds.size} ta bandlov topshirildi ✓"
                    } else {
                        "${succeededIds.size} ta bandlov bekor qilindi."
                    }
                    state.copy(
                        sellerStoreDeals = updatedSellerDeals,
                        realDeals = updatedRealDeals,
                        sellerStoreReservations = state.sellerStoreReservations.map { r ->
                            if (r.id in succeededIds) r.copy(status = newStatus) else r
                        },
                        buyerReservations = state.buyerReservations.map { r ->
                            if (r.id in succeededIds) r.copy(status = newStatus) else r
                        },
                        realDealReservations = state.realDealReservations.map { r ->
                            if (r.id in succeededIds) r.copy(status = newStatus) else r
                        },
                        snackbarMessage = msg
                    )
                }
            }
        }
    }

    fun runSellerAiDemandRadar() {
        val state = _uiState.value
        if (state.activeStoreMembership?.canViewAnalytics != true) {
            showNotice("Sizda AI Radar va statistika ruxsati yo'q.")
            return
        }
        val storeId = verifiedManagedStoreId(state).orEmpty()
        if (storeId.isBlank()) {
            showNotice("Do'koningiz egaligi hali tasdiqlanmagan.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRunningSellerAiRadar = true) }

            val (store, dealsResult, reservationsResult, signals) = coroutineScope {
                val storeDeferred = async {
                    state.managedStore
                        ?: SupabaseStoreService.fetchStoreById(storeId)
                        ?: state.stores.firstOrNull { it.id == storeId }
                }
                val dealsDeferred = async { SupabaseStoreService.fetchAllDealsForStore(storeId) }
                val resDeferred = async { SupabaseStoreService.fetchReservationsByStore(storeId) }
                val sigDeferred = async { SupabaseStoreService.fetchRecentAiSearchSignals(limit = 35) }
                Quad(storeDeferred.await(), dealsDeferred.await(), resDeferred.await(), sigDeferred.await())
            }

            val resolvedStore = store ?: Store(
                id = storeId,
                name = "Mening do'konim",
                branch = "",
                district = state.selectedDistrict,
                lat = state.searchCenterLat,
                lng = state.searchCenterLng,
                baseQualityRating = 0.0,
                basePriceRating = 0.0,
                qualityVotesCount = 0,
                priceVotesCount = 0,
                fastControlCount = 0,
                storeType = "Market",
                workingHours = "",
                phone = state.authProfile?.phone.orEmpty(),
                isOpen = true,
                avgResponseHours = 0.0,
                isPartner = true
            )

            val freshDeals = if (dealsResult.isSuccess) dealsResult.deals else state.sellerStoreDeals
            val freshReservations = if (reservationsResult.isSuccess) {
                reservationsResult.reservations
            } else {
                state.sellerStoreReservations
            }
            val report = GeminiAiService.analyzeSellerDemandRadar(
                store = resolvedStore,
                storeDeals = freshDeals,
                storeReservations = freshReservations,
                recentSearchSignals = signals
            )

            _uiState.update { current ->
                current.copy(
                    isRunningSellerAiRadar = false,
                    managedStore = resolvedStore,
                    sellerStoreDeals = freshDeals,
                    sellerStoreReservations = freshReservations,
                    sellerAiRadarReport = report,
                    snackbarMessage = if (!report.isSuccess) {
                        report.errorMessage ?: "AI tahlilini yaratib bo'lmadi."
                    } else {
                        "AI Talab Radari yangilandi!"
                    }
                )
            }
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
