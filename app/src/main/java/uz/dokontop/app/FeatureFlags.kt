package uz.dokontop.app

object FeatureFlags {
    const val ENABLE_REAL_AI_MAP = true
    const val ENABLE_REAL_DEALS = true
    const val ENABLE_SCANNER = false
    const val ENABLE_SMART_BASKET = false
    const val ENABLE_BUDGET_AND_RECEIPTS = false
    const val ENABLE_NASIYA = false
    const val ENABLE_FAMILY_BASKET = false
    const val ENABLE_BUSINESS_DASHBOARD = false
    const val ENABLE_COMPLAINTS = false

    val hasAnyLegacyShopperExtras: Boolean
        get() = ENABLE_BUDGET_AND_RECEIPTS ||
            ENABLE_NASIYA ||
            ENABLE_FAMILY_BASKET ||
            ENABLE_BUSINESS_DASHBOARD ||
            ENABLE_COMPLAINTS
}
