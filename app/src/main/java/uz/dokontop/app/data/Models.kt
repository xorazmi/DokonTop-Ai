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

enum class StoreType(
    val code: String,
    val labelUz: String,
    val shortLabelUz: String
) {
    SMALL_SHOP("market", "Kichik do'kon", "Do'kon"),
    MINIMARKET("minimarket", "Minimarket", "Mini"),
    SUPERMARKET("supermarket", "Supermarket", "Super"),
    HYPERMARKET("gipermarket", "Gipermarket", "Giper");

    companion object {
        fun fromCodeOrLabel(raw: String?): StoreType {
            val v = raw?.trim()?.lowercase().orEmpty()
            return when (v) {
                "gipermarket", "hypermarket", "department_store", "mall", "wholesale" -> HYPERMARKET
                "supermarket" -> SUPERMARKET
                "minimarket", "grocery" -> MINIMARKET
                "market", "small_shop", "mahalla", "kiosk", "convenience",
                "bakery", "greengrocer", "butcher", "general" -> SMALL_SHOP
                else -> when {
                    "giper" in v || "hyper" in v || "mall" in v || "wholesale" in v || "department" in v -> HYPERMARKET
                    "super" in v -> SUPERMARKET
                    "mini" in v || "grocery" in v -> MINIMARKET
                    else -> SMALL_SHOP
                }
            }
        }

        fun fromOsmShopTag(shopTag: String?, storeName: String = ""): StoreType {
            val tag = shopTag?.trim()?.lowercase().orEmpty()
            val name = storeName.trim().lowercase()
            return when (tag) {
                "department_store", "mall", "wholesale" -> HYPERMARKET
                "supermarket" -> SUPERMARKET
                "grocery" -> MINIMARKET
                "kiosk", "convenience", "bakery", "greengrocer", "butcher", "general" -> SMALL_SHOP
                else -> when {
                    "giper" in name || "hyper" in name || "mall" in name -> HYPERMARKET
                    "supermarket" in name -> SUPERMARKET
                    "mini" in name || "market" in name || "oziq-ovqat" in name -> MINIMARKET
                    else -> SMALL_SHOP
                }
            }
        }
    }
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
    OVERPRICED("Qimmat narx"),
    NO_RECEIPT("QR-chek berilmadi")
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

enum class MapLens(val titleUz: String, val subtitleUz: String) {
    QUALITY("Sifat", "Yashil 4.5+ · Sariq 3.5–4.4 · Qizil shikoyat"),
    PRICE("Narx", "Arzon · O'rtacha · Qimmat"),
    COMMUNICATION("Muloqot", "Tez javob · Faol hamkor · Ulanmagan")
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

enum class NasiyaStatus(val labelUz: String) {
    PENDING_CONFIRMATION("Tasdiq kutilmoqda"),
    ACTIVE("Tasdiqlangan ✓"),
    OVERDUE("Muddati o'tgan"),
    PAID("To'landi ✓")
}

data class NasiyaRecord(
    val id: String,
    val storeId: String,
    val storeName: String,
    val customerName: String,
    val customerPhone: String,
    val isCurrentShopper: Boolean,
    val itemsSummary: String,
    val amount: Int,
    val createdDateLabel: String,
    val dueDateLabel: String,
    val daysUntilDue: Int,
    val status: NasiyaStatus,
    val reminderSent: Boolean = false,
    val trustScore: Int = 94,
    val disputeNote: String? = null
)

data class HealthPreferences(
    val diabetesControl: Boolean = true,
    val hasYoungChildren: Boolean = true,
    val avoidGmoAndECodes: Boolean = true,
    val lactoseAllergy: Boolean = false
)

data class ProductHealthInfo(
    val sugarGramsPerServing: Int = 0,
    val hasHighCaffeine: Boolean = false,
    val eCodes: List<String> = emptyList(),
    val gmoRisk: Boolean = false,
    val containsLactose: Boolean = false,
    val childFriendly: Boolean = true,
    val halalCertified: Boolean = true,
    val ingredientsShort: String = "100% tabiiy tarkib"
)

enum class HealthSeverity {
    DANGER,
    CAUTION,
    SAFE
}

data class HealthEvaluation(
    val severity: HealthSeverity,
    val headline: String,
    val summary: String,
    val bullets: List<String>,
    val triggeredECodes: List<String>,
    val halalCertified: Boolean
)

fun evaluateHealthWarnings(product: Product, prefs: HealthPreferences): HealthEvaluation {
    val info = product.healthInfo
    val bullets = mutableListOf<String>()
    var severity = HealthSeverity.SAFE

    if (prefs.diabetesControl && info.sugarGramsPerServing >= 25) {
        severity = HealthSeverity.DANGER
        bullets.add("Yuqori shakar (${info.sugarGramsPerServing} g) — qand nazorati mezoniga to'g'ri kelmaydi")
    } else if (prefs.diabetesControl && info.sugarGramsPerServing >= 12) {
        if (severity == HealthSeverity.SAFE) severity = HealthSeverity.CAUTION
        bullets.add("O'rtacha shakar (${info.sugarGramsPerServing} g) — me'yorida iste'mol qiling")
    }

    if (prefs.hasYoungChildren && (!info.childFriendly || info.hasHighCaffeine)) {
        severity = HealthSeverity.DANGER
        bullets.add(
            if (info.hasHighCaffeine) "Yuqori kofein va energetik moddalar — 18 yoshgacha bolalar uchun taqiqlanadi"
            else "Yosh bolalar uchun tavsiya etilmaydi (ortiqcha shakar yoki qo'shimchalar)"
        )
    }

    val flaggedECodes = if (prefs.avoidGmoAndECodes) info.eCodes else emptyList()
    if (prefs.avoidGmoAndECodes && (info.eCodes.isNotEmpty() || info.gmoRisk)) {
        if (severity == HealthSeverity.SAFE) severity = HealthSeverity.CAUTION
        if (info.eCodes.isNotEmpty()) {
            bullets.add("E-qo'shimchalar mavjud: ${info.eCodes.joinToString(", ")}")
        }
        if (info.gmoRisk) {
            bullets.add("Qadoqda GMO xavfi belgisi aniqlangan")
        }
    }

    if (prefs.lactoseAllergy && info.containsLactose) {
        severity = HealthSeverity.DANGER
        bullets.add("Tarkibida laktoza (sut oqsili) bor — allergiya filtriga zid")
    }

    val headline = when {
        severity == HealthSeverity.DANGER && info.hasHighCaffeine && info.sugarGramsPerServing >= 25 ->
            "Diqqat · ${info.sugarGramsPerServing} g shakar va yuqori kofein"
        severity == HealthSeverity.DANGER && prefs.lactoseAllergy && info.containsLactose ->
            "Diqqat · Tarkibida laktoza mavjud"
        severity == HealthSeverity.DANGER && info.sugarGramsPerServing >= 25 ->
            "Diqqat · Yuqori shakar (${info.sugarGramsPerServing} g)"
        severity == HealthSeverity.DANGER ->
            "Diqqat · Oilangiz sog'liq mezoniga zid"
        severity == HealthSeverity.CAUTION ->
            "Ehtiyotkorlik · Tarkibda qo'shimchalar bor"
        info.halalCertified ->
            "Oilangiz mezonlariga mos ✓ · Halol"
        else ->
            "Oilangiz mezonlariga mos ✓"
    }

    val summary = when (severity) {
        HealthSeverity.DANGER -> when {
            info.hasHighCaffeine && info.sugarGramsPerServing >= 25 ->
                "Qadoq tarkibi bo'yicha qand nazorati borlar va 18 yoshgacha bolalar uchun tavsiya etilmaydi."
            prefs.lactoseAllergy && info.containsLactose ->
                "Sut laktozasiga sezgirlik yoqilgan. Laktozasiz muqobil mahsulot tanlang."
            else ->
                "Sog'liq pasportingizdagi filtrlar bo'yicha ushbu mahsulot cheklov ostida."
        }
        HealthSeverity.CAUTION ->
            "Qadoq tarkibida ayrim E-qo'shimchalar mavjud — tarkibni tekshirib xarid qiling."
        HealthSeverity.SAFE ->
            info.ingredientsShort
    }

    return HealthEvaluation(
        severity = severity,
        headline = headline,
        summary = summary,
        bullets = bullets,
        triggeredECodes = flaggedECodes,
        halalCertified = info.halalCertified
    )
}

data class ReceiptLineItem(
    val productId: String?,
    val name: String,
    val category: ProductCategory,
    val qty: Int,
    val price: Int
)

data class ScannedReceipt(
    val id: String,
    val fiscalId: String,
    val storeId: String,
    val storeName: String,
    val dateLabel: String,
    val totalAmount: Int,
    val items: List<ReceiptLineItem>,
    val healthWarningCount: Int = 0,
    val savedAmount: Int = 0
)

enum class SmartNotifType {
    NASIYA_CONFIRM,
    NASIYA_REMINDER,
    PRICE_WATCH,
    EXPIRY_DEAL
}

data class SmartNotification(
    val id: String,
    val type: SmartNotifType,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean = true,
    val relatedId: String? = null
)

data class ExpiringBatchReminder(
    val id: String,
    val storeId: String,
    val productId: String,
    val productName: String,
    val daysLeft: Int,
    val qty: Int
)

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
    val hasActiveHonestPromo: Boolean = false,
    val healthInfo: ProductHealthInfo = ProductHealthInfo()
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
    val avgResponseHours: Double = 2.4,
    val storeTypeCode: String = "",
    val address: String = "",
    val landmark: String = "",
    val landmarkNote: String = "",
    val entranceLat: Double? = null,
    val entranceLng: Double? = null,
    val photoUrl: String? = null,
    val storefrontPhotoUrl: String? = null,
    val communicationRating: Double = 0.0,
    val isDoorPinVerified: Boolean = false,
    val locationVerified: Boolean = false,
    val ownerUserId: String? = null,
    val isOwnerVerified: Boolean = false,
    val hasVerifiedReceiptBadge: Boolean = false,
    val qrCodeId: String? = null,
    val osmId: String? = null,
    val status: String = "approved",
    val isFromSupabase: Boolean = false,
    val ownerPhone: String? = null,
    val ownerTelegramChatId: String? = null,
    val isPartner: Boolean = false
) {
    val fullTitle: String
        get() = if (branch.isBlank()) name else "$name · $branch"

    val displayLat: Double
        get() = entranceLat ?: lat

    val displayLng: Double
        get() = entranceLng ?: lng

    val effectiveStorefrontPhotoUrl: String?
        get() = storefrontPhotoUrl?.takeIf { it.isNotBlank() }
            ?: photoUrl?.takeIf { it.isNotBlank() }

    val effectiveLandmarkNote: String
        get() = landmarkNote.ifBlank { landmark }

    val isLocationVerified: Boolean
        get() = locationVerified || isDoorPinVerified

    val isApproved: Boolean
        get() = status.isBlank() || status.equals("approved", ignoreCase = true)

    val storeTypeEnum: StoreType
        get() = StoreType.fromCodeOrLabel(storeTypeCode.ifBlank { storeType })

    val normalizedTypeCode: String
        get() = storeTypeEnum.code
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
    val cartTotalUzs: Int,
    val hasHonestReceiptBadge: Boolean = true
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
    val monthLabel: String = "Dekabr",
    val totalSpentUzs: Int = 223_700,
    val totalSavedUzs: Int = 34_800,
    val receiptsScanned: Int = 3,
    val categoryLabels: List<String> = listOf("Sut", "Yog'", "Go'sht", "Ichimlik", "Asosiy"),
    val spentRatios: List<Float> = listOf(0.56f, 0.72f, 0.96f, 0.44f, 0.68f),
    val savedRatios: List<Float> = listOf(0.32f, 0.46f, 0.64f, 0.28f, 0.42f)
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

data class RealDeal(
    val id: String,
    val storeId: String,
    val storeName: String = "",
    val title: String,
    val description: String = "",
    val category: String = "",
    val originalPriceUzs: Int = 0,
    val dealPriceUzs: Int = 0,
    val discountPercent: Int = 0,
    val quantityLeft: Int = 0,
    val unit: String = "dona",
    val expiresAt: String? = null,
    val imageUrl: String? = null,
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val createdByLabel: String? = null,
    val approvalStatus: String = "published"
) {
    val isPendingOwnerApproval: Boolean
        get() = approvalStatus.equals("pending_owner_approval", ignoreCase = true)

    val isPublished: Boolean
        get() = approvalStatus.isBlank() || approvalStatus.equals("published", ignoreCase = true)

    val effectiveDiscountPercent: Int
        get() = when {
            discountPercent > 0 -> discountPercent
            originalPriceUzs > dealPriceUzs && originalPriceUzs > 0 ->
                (((originalPriceUzs - dealPriceUzs).toDouble() / originalPriceUzs.toDouble()) * 100.0).toInt()
            else -> 0
        }
}

const val RESERVATION_VALIDITY_SECONDS = 2 * 3600L

fun normalizeUzPhoneNumber(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    if (digits.isEmpty()) return ""
    return when {
        digits.length == 9 -> "+998$digits"
        digits.length == 12 && digits.startsWith("998") -> "+$digits"
        else -> "+$digits"
    }
}

fun formatCountdownHms(remainingSeconds: Long): String {
    val safe = remainingSeconds.coerceAtLeast(0L)
    val hrs = safe / 3600L
    val mins = (safe % 3600L) / 60L
    val secs = safe % 60L
    return if (hrs > 0L) {
        "%02d:%02d:%02d".format(hrs, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }
}

data class RealDealReservation(
    val id: String = "",
    val reservationCode: String,
    val dealId: String,
    val storeId: String,
    val storeName: String,
    val dealTitle: String,
    val buyerPhone: String,
    val quantity: Int,
    val totalPriceUzs: Int,
    val savedAmountUzs: Int,
    val status: String = "pending",
    val notificationChannel: String? = null,
    val createdAtEpochSec: Long = System.currentTimeMillis() / 1000L
) {
    fun expiresAtEpochSec(): Long = createdAtEpochSec + RESERVATION_VALIDITY_SECONDS

    fun remainingValiditySeconds(nowEpochSec: Long): Long =
        (expiresAtEpochSec() - nowEpochSec).coerceAtLeast(0L)

    fun effectiveStatus(nowEpochSec: Long): String {
        val lower = status.lowercase()
        return when {
            lower == "completed" -> "completed"
            lower == "cancelled" -> "cancelled"
            lower == "expired" -> "expired"
            createdAtEpochSec > 0L && nowEpochSec >= expiresAtEpochSec() -> "expired"
            else -> "pending"
        }
    }

    fun isActivePending(nowEpochSec: Long): Boolean = effectiveStatus(nowEpochSec) == "pending"
}

data class AiStoreMatch(
    val storeId: String,
    val reason: String,
    val rank: Int
)

data class AiMapSearchResult(
    val query: String,
    val summary: String,
    val matches: List<AiStoreMatch>,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

data class UserProfile(
    val userId: String,
    val email: String,
    val fullName: String,
    val phone: String,
    val role: String = "buyer",
    val managedStoreId: String? = null
) {
    val isSeller: Boolean
        get() = role.equals("seller", ignoreCase = true)

    val initials: String
        get() {
            val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
                parts.size == 1 -> parts[0].take(2).uppercase()
                email.isNotBlank() -> email.take(2).uppercase()
                else -> "DT"
            }
        }
}

data class StoreClaimRequest(
    val id: String = "",
    val storeId: String,
    val storeName: String = "",
    val ownerPhone: String,
    val ownerTelegramChatId: String? = null,
    val proofPhotoUrl: String? = null,
    val proofNote: String = "",
    val status: String = "pending",
    val userId: String = "",
    val createdAt: String? = null,
    val createdAtEpochSec: Long? = null
) {
    val isPending: Boolean
        get() = status.equals("pending", ignoreCase = true)

    val isRejected: Boolean
        get() = status.equals("rejected", ignoreCase = true)

    val isApproved: Boolean
        get() = status.equals("approved", ignoreCase = true)
}

data class StoreMember(
    val id: String = "",
    val storeId: String,
    val userId: String = "",
    val role: String = "admin",
    val memberTitle: String = "",
    val canPostDeals: Boolean = true,
    val canManageReservations: Boolean = true,
    val canReplyComplaints: Boolean = false,
    val canViewAnalytics: Boolean = false,
    val maxDiscountPercent: Int = 30,
    val dailyDealLimit: Int = 5,
    val isActive: Boolean = true,
    val displayName: String = "",
    val phone: String = "",
    val email: String = ""
) {
    val isOwner: Boolean
        get() = role.equals("owner", ignoreCase = true)

    val isAdmin: Boolean
        get() = !isOwner

    val readableLabel: String
        get() {
            val baseName = displayName.ifBlank { memberTitle }.ifBlank { email.substringBefore("@") }.ifBlank { "Xodim" }
            val prefix = if (isOwner) "Ega" else "Admin"
            val contact = phone.ifBlank { email }
            return if (contact.isNotBlank()) "$prefix: $baseName ($contact)" else "$prefix: $baseName"
        }
}

data class StoreAuditLog(
    val id: String = "",
    val actorLabel: String = "",
    val actorRole: String = "",
    val action: String = "",
    val createdAt: String? = null,
    val details: String = "",
    val createdAtEpochSec: Long? = null
)

data class AiSearchSignalRecord(
    val id: String,
    val queryText: String,
    val areaLabel: String,
    val matchedCount: Int,
    val createdAt: String?
)

data class SellerAiRadarReport(
    val demandInsights: List<String>,
    val pricingAdvice: String,
    val actionSteps: List<String>,
    val analyzedDealsCount: Int,
    val analyzedReservationsCount: Int,
    val analyzedSignalsCount: Int,
    val generatedAtLabel: String,
    val isSuccess: Boolean,
    val errorMessage: String? = null
)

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
    val selectedDistrict: String = "Toshkent · Markaz",
    val userLat: Double = 41.3111,
    val userLng: Double = 69.2797,
    val searchCenterLat: Double = 41.3111,
    val searchCenterLng: Double = 69.2797,
    val searchCenterLabel: String = "Toshkent · Markaz",
    val isCustomSearchCenter: Boolean = false,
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
    val nasiyaRecords: List<NasiyaRecord> = emptyList(),
    val healthPreferences: HealthPreferences = HealthPreferences(),
    val scannedReceipts: List<ScannedReceipt> = emptyList(),
    val watchedProductIds: Set<String> = emptySet(),
    val smartNotifications: List<SmartNotification> = emptyList(),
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
    val activeMapLens: MapLens = MapLens.QUALITY,
    val mapRadiusMeters: Int = 1000,
    val selectedStoreTypes: Set<String> = emptySet(),
    val selectedMapStoreId: String? = null,
    val realDeals: List<RealDeal> = emptyList(),
    val isFetchingRealDeals: Boolean = false,
    val realDealReservations: List<RealDealReservation> = emptyList(),
    val isAiSearching: Boolean = false,
    val aiSearchResult: AiMapSearchResult? = null,
    // Phase 2: Real Auth Profile + Real Business Dashboard + AI Demand Radar
    val authProfile: UserProfile? = null,
    val isAuthLoading: Boolean = false,
    val isUpdatingRole: Boolean = false,
    val isUpdatingProfilePhone: Boolean = false,
    val buyerReservations: List<RealDealReservation> = emptyList(),
    val isFetchingBuyerReservations: Boolean = false,
    val managedStore: Store? = null,
    val activeStoreMembership: StoreMember? = null,
    val storeMembers: List<StoreMember> = emptyList(),
    val storeAuditLogs: List<StoreAuditLog> = emptyList(),
    val isFetchingTeamData: Boolean = false,
    val isSavingTeamAction: Boolean = false,
    val storeClaimRequests: List<StoreClaimRequest> = emptyList(),
    val isFetchingClaimStatus: Boolean = false,
    val isSubmittingStoreClaim: Boolean = false,
    val sellerStoreDeals: List<RealDeal> = emptyList(),
    val sellerStoreReservations: List<RealDealReservation> = emptyList(),
    val isFetchingBusinessData: Boolean = false,
    val isLinkingStore: Boolean = false,
    val isSavingSellerDeal: Boolean = false,
    val isRunningSellerAiRadar: Boolean = false,
    val sellerAiRadarReport: SellerAiRadarReport? = null,
    val isMockLocationDetected: Boolean = false,
    val snackbarMessage: String? = null
)
