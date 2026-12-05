package uz.dokontop.app.data

import uz.dokontop.app.ui.components.ProductVisualType

enum class StoreNomination(val titleUz: String, val shortTitleUz: String) {
    ENG_SIFATLI("Eng sifatli do'kon", "Eng sifatli"),
    ENG_ARZON("Eng arzon do'kon", "Eng arzon"),
    ENG_YAXSHI("Eng yaxshi do'kon", "Xalq tanlovi")
}

enum class StoreTier {
    GREEN,
    AMBER,
    RED
}

enum class ProductCategory(val titleUz: String) {
    BARCHASI("Barchasi"),
    SUT("Sut"),
    YOG("Yog'"),
    ICHIMLIK("Ichimlik"),
    GOSHT("Go'sht"),
    SHIRINLIK("Shirinlik"),
    ASOSIY("Asosiy")
}

enum class DiscountStatus {
    REAL_DISCOUNT,
    FAKE_DISCOUNT,
    NORMAL
}

enum class AlertType(val titleUz: String) {
    EXPIRED_PRODUCT("Muddati o'tgan tovar"),
    OVERPRICED("Qimmat narx")
}

enum class AlertStatus {
    PRIVATE_24H,
    RESOLVED_IN_24H,
    PUBLIC_OVERDUE,
    RESOLVED_AFTER_24H
}

enum class MapFilter(val titleUz: String) {
    BARCHASI("Barchasi"),
    YAROQLI_CHEGIRMA("Yaroqli chegirma"),
    ENG_SIFATLI("Eng sifatli"),
    ENG_ARZON("Eng arzon"),
    ENG_YAXSHI("Eng yaxshi"),
    MENING_SAVATIM("Mening savatim")
}

enum class ScannerMode(val titleUz: String) {
    EXPIRED("Muddati o'tgan"),
    SCANNER("Skaner"),
    OVERPRICED("Qimmat narx")
}

enum class TimeRange(val labelUz: String) {
    DAYS_7("7k"),
    DAYS_30("30k"),
    SEASONAL("Mavsum")
}

enum class PricePerception(val labelUz: String, val score: Double) {
    ARZON("Arzon", 5.0),
    ORTACHA("O'rtacha", 3.8),
    QIMMAT("Qimmat", 2.4)
}

data class SizeVariant(
    val label: String,
    val volumeInBaseUnit: Double,
    val baseUnitLabel: String,
    val priceUzs: Int,
    val isDecoy: Boolean = false
) {
    val pricePerBaseUnit: Int
        get() = if (volumeInBaseUnit > 0.0) (priceUzs / volumeInBaseUnit).toInt() else priceUzs
}

data class Product(
    val id: String,
    val name: String,
    val unitLabel: String,
    val category: ProductCategory,
    val visualType: ProductVisualType,
    val barcode: String,
    val discountStatus: DiscountStatus,
    val discountPercent: Int,
    val discountExplanation: String,
    val sizeVariants: List<SizeVariant>,
    val priceByStore: Map<String, Int>,
    val history7d: List<Float>,
    val history30d: List<Float>,
    val historySeasonal: List<Float>,
    val isDefaultStaple: Boolean = false,
    val hasActiveHonestPromo: Boolean = false
) {
    val minPriceUzs: Int
        get() = priceByStore.values.minOrNull() ?: 0

    val avgPriceUzs: Int
        get() = if (priceByStore.isEmpty()) 0 else priceByStore.values.average().toInt()

    val avg30dPriceUzs: Int
        get() = if (history30d.isNotEmpty()) history30d.average().toInt() else avgPriceUzs

    val cheapestStoreId: String
        get() = priceByStore.minByOrNull { it.value }?.key ?: ""

    val bestValueVariant: SizeVariant?
        get() = sizeVariants.minByOrNull { it.pricePerBaseUnit }
}

data class StorePromotion(
    val id: String,
    val storeId: String,
    val title: String,
    val subtitle: String,
    val discountTag: String,
    val validUntil: String,
    val productId: String? = null,
    val promoPriceUzs: Int? = null,
    val durationDays: Int = 7,
    val viewsCount: Int = 148,
    val cartAddsCount: Int = 24,
    val isActive: Boolean = true
)

data class Store(
    val id: String,
    val name: String,
    val branch: String,
    val district: String,
    val lat: Double,
    val lng: Double,
    val baseQualityRating: Double,
    val basePriceRating: Double,
    val qualityVotesCount: Int,
    val priceVotesCount: Int,
    val fastControlCount: Int,
    val hasFakeDiscountFlag: Boolean = false,
    val qualityRatingDelta: Double = 0.0,
    val priceRatingDelta: Double = 0.0,
    val storeType: String = "Supermarket",
    val workingHours: String = "08:00 – 23:00",
    val phone: String = "+998 71 200-14-14",
    val isOpen: Boolean = true,
    val avgResponseHours: Double = 2.4
) {
    val fullTitle: String
        get() = "$name · $branch"
}

data class QualityAlert(
    val id: String,
    val storeId: String,
    val productName: String,
    val visualType: ProductVisualType,
    val alertType: AlertType,
    val note: String,
    val createdEpochSec: Long,
    val deadlineEpochSec: Long,
    val status: AlertStatus,
    val ownerExplanation: String? = null,
    val resolvedEpochSec: Long? = null,
    val penaltyApplied: Double = 0.0,
    val submittedByCurrentUser: Boolean = false,
    val shopperPhotoPath: String? = null,
    val ownerProofPhotoPath: String? = null
) {
    fun remainingSeconds(nowEpochSec: Long): Long = (deadlineEpochSec - nowEpochSec).coerceAtLeast(0L)
}

data class StoreComputedMetrics(
    val store: Store,
    val effectiveQualityRating: Double,
    val effectivePriceRating: Double,
    val distanceMeters: Int,
    val overdueAlertsCount: Int,
    val resolvedRecentCount: Int,
    val nominations: List<StoreNomination>,
    val tier: StoreTier,
    val cartTotalUzs: Int
)

data class SilentShopperPrompt(
    val storeId: String,
    val storeName: String,
    val visitText: String,
    val isQrVerified: Boolean
)

data class CartItem(
    val productId: String,
    val quantity: Int,
    val isChecked: Boolean = true
)

data class PriceAlertRule(
    val productId: String,
    val targetPriceUzs: Int,
    val isActive: Boolean = true
)

data class FamilyMember(
    val id: String,
    val name: String,
    val role: String
)

data class BazaarItemPrice(
    val name: String,
    val unit: String,
    val minPrice: Int,
    val maxPrice: Int,
    val weeklyChangePercent: Double
)

data class DehqonMarketStat(
    val id: String,
    val name: String,
    val district: String,
    val updatedLabel: String,
    val items: List<BazaarItemPrice>
)

data class MonthlyExpenseSummary(
    val monthLabel: String = "May",
    val totalSpentUzs: Int = 1_420_000,
    val totalSavedUzs: Int = 145_000,
    val receiptsScanned: Int = 14,
    val categoryLabels: List<String> = listOf("Sut", "Yog'", "Go'sht", "Ichimlik", "Asosiy"),
    val spentRatios: List<Float> = listOf(0.76f, 0.88f, 0.96f, 0.72f, 0.65f),
    val savedRatios: List<Float> = listOf(0.45f, 0.56f, 0.74f, 0.52f, 0.40f)
)

data class ExpiryDeal(
    val id: String,
    val storeId: String,
    val storeName: String,
    val productId: String,
    val productName: String,
    val category: ProductCategory,
    val visualType: ProductVisualType,
    val unit: String,
    val originalPrice: Int,
    val discountPrice: Int,
    val discountPercent: Int,
    val daysLeft: Int,
    val expiryDateLabel: String,
    val totalQty: Int,
    val remainingQty: Int,
    val viewsCount: Int,
    val reservedCount: Int,
    val isActive: Boolean = true,
    val isExpirySoon: Boolean = true,
    val notifyNearbyRadius: Boolean = true
)

data class DealReservation(
    val code: String,
    val dealId: String,
    val storeId: String,
    val storeName: String,
    val productName: String,
    val visualType: ProductVisualType,
    val unit: String,
    val expiryDateLabel: String,
    val quantity: Int,
    val totalPrice: Int,
    val savedAmount: Int,
    val timestamp: Long,
    val status: String = "Kutilmoqda"
) {
    val isCompleted: Boolean get() = status.contains("Olib ketildi", ignoreCase = true)
}

data class StoreRoiStats(
    val savedSpoilageRevenueUzs: Int,
    val activeDealsCount: Int,
    val totalReservedUnits: Int,
    val nearbyViews1Km: Int
)

data class TopSearchedItem(
    val rank: Int,
    val productName: String,
    val searchCount: Int
)

data class NeighborhoodDemandStats(
    val weeklySearches500m: Int,
    val lostBasketsCount: Int,
    val lostOpportunityUzs: Int,
    val recoveredBasketsCount: Int,
    val topSearched: List<TopSearchedItem>
)

data class NeighborhoodBenchmark(
    val productId: String,
    val productName: String,
    val yourPriceUzs: Int,
    val areaAvgPriceUzs: Int,
    val cheapestAreaPriceUzs: Int,
    val lostBasketsCount: Int = 0
) {
    val differenceUzs: Int get() = yourPriceUzs - areaAvgPriceUzs
}

data class DokonTopUiState(
    val userName: String = "Eldor",
    val userInitials: String = "EM",
    val userPoints: Int = 1240,
    val selectedDistrict: String = "Toshkent · Yunusobod",
    val userLat: Double = 41.3485,
    val userLng: Double = 69.2860,
    val hasLiveGps: Boolean = false,
    val isFetchingNearbyStores: Boolean = false,
    val lastCacheTime: String = "14:20",
    val nowEpochSec: Long = System.currentTimeMillis() / 1000L,
    val isBusinessMode: Boolean = false,
    val activeBusinessStoreId: String = "baraka_chilonzor",
    val stores: List<Store> = emptyList(),
    val products: List<Product> = emptyList(),
    val alerts: List<QualityAlert> = emptyList(),
    val promotions: List<StorePromotion> = emptyList(),
    val expiryDeals: List<ExpiryDeal> = emptyList(),
    val dealReservations: List<DealReservation> = emptyList(),
    val recoveredBasketsByStore: Map<String, Int> = emptyMap(),
    val dehqonMarkets: List<DehqonMarketStat> = emptyList(),
    val cartItems: List<CartItem> = emptyList(),
    val favoriteProductIds: Set<String> = emptySet(),
    val priceAlerts: List<PriceAlertRule> = emptyList(),
    val familyMembers: List<FamilyMember> = emptyList(),
    val silentPrompt: SilentShopperPrompt? = null,
    val lastRatedStoreEpochSec: Map<String, Long> = emptyMap(),
    val monthlyExpense: MonthlyExpenseSummary = MonthlyExpenseSummary(),
    val activeMapFilter: MapFilter = MapFilter.BARCHASI,
    val selectedMapStoreId: String? = "havas_yunusobod",
    val snackbarMessage: String? = null
)
