package uz.dokontop.app

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import uz.dokontop.app.data.DokonTopViewModel
import uz.dokontop.app.data.MapFilter
import uz.dokontop.app.data.PricePerception
import uz.dokontop.app.data.ScannerMode
import uz.dokontop.app.ui.components.MinimalScanViewfinderIcon
import uz.dokontop.app.ui.screens.BusinessCabinetScreen
import uz.dokontop.app.ui.screens.HomeScreen
import uz.dokontop.app.ui.screens.ProductDetailScreen
import uz.dokontop.app.ui.screens.ProfileScreen
import uz.dokontop.app.ui.screens.RealBusinessDashboardScreen
import uz.dokontop.app.ui.screens.RealDealsScreen
import uz.dokontop.app.ui.screens.RealProfileScreen
import uz.dokontop.app.ui.screens.ScannerScreen
import uz.dokontop.app.ui.screens.SmartCartScreen
import uz.dokontop.app.ui.screens.SmartMapScreen
import uz.dokontop.app.ui.screens.MarketTrendsScreen
import uz.dokontop.app.ui.screens.StoreProfileScreen
import uz.dokontop.app.ui.theme.DokonColors

enum class ShopperTab(
    val titleUz: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Asosiy", Icons.Rounded.Home, Icons.Outlined.Home),
    MAP("Xarita", Icons.Rounded.Map, Icons.Outlined.Map),
    DEALS("Chegirmalar", Icons.Rounded.LocalOffer, Icons.Outlined.LocalOffer),
    BUSINESS("Biznes", Icons.Rounded.Storefront, Icons.Outlined.Storefront),
    CART("Savat", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    PROFILE("Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

sealed class ShopperOverlay {
    data class ProductDetail(val productId: String) : ShopperOverlay()
    data class StoreProfile(val storeId: String) : ShopperOverlay()
    data object Trends : ShopperOverlay()
    data class Scanner(
        val initialMode: ScannerMode = ScannerMode.EXPIRED,
        val preselectedStoreId: String? = null
    ) : ShopperOverlay()
}

@Composable
fun DokonTopApp(
    viewModel: DokonTopViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val storeMetrics = remember(
        uiState.stores,
        uiState.alerts,
        uiState.cartItems,
        uiState.products,
        uiState.userLat,
        uiState.userLng,
        uiState.searchCenterLat,
        uiState.searchCenterLng
    ) {
        viewModel.computeStoreMetrics(uiState)
    }

    val cleanShelfPercent = remember(uiState.stores, uiState.alerts) {
        viewModel.getAreaCleanShelfPercent(uiState)
    }

    val isSellerSignedIn = uiState.authProfile?.isSeller == true
    val hasActiveBusinessAccess = uiState.activeStoreMembership?.isActive == true
    val showBusinessTab = FeatureFlags.ENABLE_BUSINESS_DASHBOARD && (isSellerSignedIn || hasActiveBusinessAccess)
    val visibleTabs = remember(showBusinessTab) {
        buildList {
            if (FeatureFlags.hasAnyLegacyShopperExtras) add(ShopperTab.HOME)
            if (FeatureFlags.ENABLE_REAL_AI_MAP) add(ShopperTab.MAP)
            if (FeatureFlags.ENABLE_REAL_DEALS) add(ShopperTab.DEALS)
            if (showBusinessTab) add(ShopperTab.BUSINESS)
            if (FeatureFlags.ENABLE_SMART_BASKET) add(ShopperTab.CART)
            if (FeatureFlags.ENABLE_PROFILE_AUTH || FeatureFlags.hasAnyLegacyShopperExtras) add(ShopperTab.PROFILE)
        }
    }

    var currentTab by remember {
        mutableStateOf(
            when {
                FeatureFlags.ENABLE_REAL_AI_MAP && !FeatureFlags.hasAnyLegacyShopperExtras -> ShopperTab.MAP
                visibleTabs.isNotEmpty() -> visibleTabs.first()
                else -> ShopperTab.MAP
            }
        )
    }

    LaunchedEffect(visibleTabs) {
        if (visibleTabs.isNotEmpty() && currentTab !in visibleTabs) {
            currentTab = if (ShopperTab.PROFILE in visibleTabs) ShopperTab.PROFILE else visibleTabs.first()
        }
    }

    val overlayStack = remember { mutableStateListOf<ShopperOverlay>() }

    // Dynamically adjust status bar icon brightness for legacy dark headers (Legacy Business Cabinet & Scanner)
    val isLegacyBusinessActive = FeatureFlags.hasAnyLegacyShopperExtras &&
        FeatureFlags.ENABLE_BUSINESS_DASHBOARD &&
        uiState.isBusinessMode
    val view = LocalView.current
    val isDarkHeaderActive = isLegacyBusinessActive ||
        (FeatureFlags.ENABLE_SCANNER && overlayStack.lastOrNull() is ShopperOverlay.Scanner)
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDarkHeaderActive
        }
    }

    // Auto-dismiss sleek snackbar
    LaunchedEffect(uiState.snackbarMessage) {
        if (uiState.snackbarMessage != null) {
            delay(3200L)
            viewModel.consumeSnackbar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (isLegacyBusinessActive) {
            val activeMetric = storeMetrics.firstOrNull { it.store.id == uiState.activeBusinessStoreId }
                ?: storeMetrics.firstOrNull()
            if (activeMetric != null) {
                val benchmarks = remember(uiState.products, activeMetric.store.id) {
                    viewModel.getNeighborhoodBenchmarks(activeMetric.store.id, uiState)
                }
                val storeRoiStats = remember(uiState.expiryDeals, uiState.dealReservations, activeMetric.store.id) {
                    viewModel.computeStoreRoiStats(activeMetric.store.id, uiState)
                }
                val neighborhoodDemand = remember(
                    uiState.products,
                    uiState.recoveredBasketsByStore,
                    activeMetric.store.id
                ) {
                    viewModel.computeNeighborhoodDemand(activeMetric.store.id, uiState)
                }
                val expiringBatches = remember(activeMetric.store.id) {
                    viewModel.getExpiringBatchReminders(activeMetric.store.id)
                }
                BusinessCabinetScreen(
                    uiState = uiState,
                    activeStoreMetric = activeMetric,
                    allStoreMetrics = storeMetrics,
                    benchmarks = benchmarks,
                    storeRoiStats = storeRoiStats,
                    neighborhoodDemand = neighborhoodDemand,
                    expiringBatches = expiringBatches,
                    onSwitchToShopperMode = { viewModel.setBusinessMode(false) },
                    onSelectBusinessStore = { viewModel.selectBusinessStore(it) },
                    onResolveAlert = { alertId, explanation, photoPath ->
                        viewModel.resolveAlertAsOwner(alertId, explanation, photoPath)
                    },
                    onSimulateExpireTimer = { alertId ->
                        viewModel.simulateExpireAlertTimer(alertId)
                    },
                    onUpdateProductPrice = { storeId, productId, newPrice ->
                        viewModel.updateStoreProductPrice(storeId, productId, newPrice)
                    },
                    onUpdateStoreInfo = { storeId, hours, phone, isOpen ->
                        viewModel.updateStoreInfo(storeId, hours, phone, isOpen)
                    },
                    onCreatePromotion = { storeId, productId, title, subtitle, promoPrice, days ->
                        viewModel.createHonestPromotion(storeId, productId, title, subtitle, promoPrice, days)
                    },
                    onTogglePromotionActive = { promoId ->
                        viewModel.togglePromotionActive(promoId)
                    },
                    onDeletePromotion = { promoId ->
                        viewModel.deletePromotion(promoId)
                    },
                    onCreateExpiryDeal = { storeId, productId, discountPrice, daysLeft, totalQty, notifyNearby ->
                        viewModel.createExpiryDeal(storeId, productId, discountPrice, daysLeft, totalQty, notifyNearby)
                    },
                    onToggleExpiryDealActive = { dealId ->
                        viewModel.toggleExpiryDealActive(dealId)
                    },
                    onDeleteExpiryDeal = { dealId ->
                        viewModel.deleteExpiryDeal(dealId)
                    },
                    onCompleteDealReservation = { code ->
                        viewModel.completeDealReservation(code)
                    },
                    onAddNasiyaRecord = { storeId, customerName, customerPhone, isCurrentShopper, itemsSummary, amount, dueDays ->
                        viewModel.addNasiyaRecord(storeId, customerName, customerPhone, isCurrentShopper, itemsSummary, amount, dueDays)
                    },
                    onSendNasiyaReminder = { recordId ->
                        viewModel.sendPoliteNasiyaReminder(recordId)
                    },
                    onMarkNasiyaPaid = { recordId ->
                        viewModel.markNasiyaPaid(recordId)
                    }
                )
            }
        } else {
            // Shopper Mode Base Tabs
            when (currentTab) {
                ShopperTab.HOME -> {
                    HomeScreen(
                        uiState = uiState,
                        storeMetrics = storeMetrics,
                        cleanShelfPercent = cleanShelfPercent,
                        onSelectDistrict = { viewModel.selectDistrict(it) },
                        onSubmitSilentRating = { storeId, isGood, price, isQr ->
                            viewModel.submitStoreRating(storeId, isGood, price, isQr)
                        },
                        onDismissSilentPrompt = { viewModel.dismissSilentPrompt() },
                        onOpenTrends = { overlayStack.add(ShopperOverlay.Trends) },
                        onOpenProduct = { productId ->
                            overlayStack.add(ShopperOverlay.ProductDetail(productId))
                        },
                        onOpenStore = { storeId ->
                            overlayStack.add(ShopperOverlay.StoreProfile(storeId))
                        },
                        onOpenMapWithExpiryDeals = {
                            viewModel.setMapFilter(MapFilter.YAROQLI_CHEGIRMA)
                            val firstDealStoreId = uiState.expiryDeals
                                .firstOrNull { it.isActive && it.remainingQty > 0 }
                                ?.storeId
                            if (firstDealStoreId != null) {
                                viewModel.selectMapStore(firstDealStoreId)
                            }
                            currentTab = ShopperTab.MAP
                        },
                        onReserveExpiryDeal = { dealId, quantity ->
                            viewModel.reserveExpiryDeal(dealId, quantity)
                        },
                        onMarkAllNotificationsRead = { viewModel.markAllNotificationsRead() },
                        onConfirmNasiya = { viewModel.confirmNasiyaByShopper(it) },
                        onDisputeNasiya = { id, reason -> viewModel.disputeNasiyaByShopper(id, reason) }
                    )
                }

                ShopperTab.MAP -> {
                    SmartMapScreen(
                        uiState = uiState,
                        storeMetrics = storeMetrics,
                        onSelectFilter = { viewModel.setMapFilter(it) },
                        onSelectLens = { viewModel.setMapLens(it) },
                        onSelectRadius = { viewModel.setMapRadius(it) },
                        onToggleStoreType = { viewModel.toggleStoreTypeFilter(it) },
                        onClearStoreTypes = { viewModel.clearStoreTypeFilters() },
                        onSelectStore = { viewModel.selectMapStore(it) },
                        onOpenStoreProfile = { storeId ->
                            overlayStack.add(ShopperOverlay.StoreProfile(storeId))
                        },
                        onReportStoreIssue = { storeId ->
                            if (FeatureFlags.ENABLE_SCANNER || FeatureFlags.ENABLE_COMPLAINTS) {
                                overlayStack.add(
                                    ShopperOverlay.Scanner(
                                        initialMode = ScannerMode.EXPIRED,
                                        preselectedStoreId = storeId
                                    )
                                )
                            }
                        },
                        onLocationDetected = { lat, lng, isLive, forceRecenter, isMocked ->
                            viewModel.updateUserLocation(lat, lng, isLive, forceRecenter, isMocked)
                        },
                        onRefreshNearbyStores = { lat, lng ->
                            viewModel.refreshNearbyStores(lat, lng, silent = false)
                        },
                        onSelectSearchCenter = { lat, lng, label ->
                            viewModel.selectCustomSearchCenter(lat, lng, label)
                        },
                        onShowNotice = { msg -> viewModel.showNotice(msg) },
                        onSubmitNewStore = { name, typeCode, lat, lng, address, landmark, photoBytes, onProgressStage, onResult ->
                            viewModel.submitNewStore(
                                name = name,
                                storeTypeCode = typeCode,
                                lat = lat,
                                lng = lng,
                                address = address,
                                landmark = landmark,
                                photoBytes = photoBytes,
                                onProgressStage = onProgressStage,
                                onResult = onResult
                            )
                        },
                        onAiSearch = { query -> viewModel.runAiMapSearch(query) },
                        onClearAiSearch = { viewModel.clearAiSearchResult() }
                    )
                }

                ShopperTab.DEALS -> {
                    val defaultBuyerPhone = remember(uiState.authProfile?.phone, uiState.buyerReservations, uiState.realDealReservations) {
                        viewModel.getDefaultBuyerPhone()
                    }
                    val verifiedManagedStoreId = uiState.activeStoreMembership
                        ?.takeIf { it.isActive }
                        ?.storeId
                        ?: uiState.managedStore
                            ?.takeIf { it.ownerUserId == uiState.authProfile?.userId && it.isOwnerVerified }
                            ?.id
                    RealDealsScreen(
                        realDeals = uiState.realDeals,
                        reservations = uiState.realDealReservations,
                        storeMetrics = storeMetrics,
                        isLoading = uiState.isFetchingRealDeals,
                        onRefresh = { viewModel.refreshRealDeals(silent = false) },
                        onOpenStore = { storeId ->
                            overlayStack.add(ShopperOverlay.StoreProfile(storeId))
                        },
                        onReserveDeal = { deal, buyerPhone, quantity, onResult ->
                            viewModel.reserveRealDeal(deal, buyerPhone, quantity, onResult)
                        },
                        managedStoreId = verifiedManagedStoreId,
                        defaultBuyerPhone = defaultBuyerPhone,
                        onManageOwnStore = if (ShopperTab.BUSINESS in visibleTabs) {
                            { currentTab = ShopperTab.BUSINESS }
                        } else null
                    )
                }

                ShopperTab.BUSINESS -> {
                    if (showBusinessTab) {
                        RealBusinessDashboardScreen(
                            authProfile = uiState.authProfile,
                            managedStore = uiState.managedStore,
                            activeStoreMembership = uiState.activeStoreMembership,
                            storeMembers = uiState.storeMembers,
                            storeAuditLogs = uiState.storeAuditLogs,
                            storeClaimRequests = uiState.storeClaimRequests,
                            sellerStoreDeals = uiState.sellerStoreDeals,
                            sellerStoreReservations = uiState.sellerStoreReservations,
                            isFetchingBusinessData = uiState.isFetchingBusinessData,
                            isFetchingTeamData = uiState.isFetchingTeamData,
                            isSavingTeamAction = uiState.isSavingTeamAction,
                            isFetchingClaimStatus = uiState.isFetchingClaimStatus,
                            isSubmittingStoreClaim = uiState.isSubmittingStoreClaim,
                            isSavingSellerDeal = uiState.isSavingSellerDeal,
                            isRunningSellerAiRadar = uiState.isRunningSellerAiRadar,
                            isMockLocationDetected = uiState.isMockLocationDetected,
                            sellerAiRadarReport = uiState.sellerAiRadarReport,
                            nowEpochSec = uiState.nowEpochSec,
                            onSearchApprovedStores = { query, onResult ->
                                viewModel.searchApprovedStoresForLinking(query, onResult)
                            },
                            onSubmitStoreClaim = { store, ownerPhone, ownerTgChatId, proofPhotoBytes, proofNote, onResult ->
                                viewModel.submitStoreClaimRequest(
                                    store = store,
                                    ownerPhone = ownerPhone,
                                    ownerTelegramChatId = ownerTgChatId,
                                    proofPhotoBytes = proofPhotoBytes,
                                    proofNote = proofNote,
                                    onResult = onResult
                                )
                            },
                            onRefreshOwnershipStatus = { viewModel.refreshSellerOwnershipStatus(silent = false) },
                            onRefreshBusinessData = { viewModel.refreshSellerBusinessData(silent = false) },
                            onRefreshTeamAndAudit = { viewModel.refreshStoreTeamAndAudit(silent = false) },
                            onCreateDeal = { title, oldPrice, dealPrice, qty, unit, durationHours, onResult ->
                                viewModel.createSellerRealDeal(
                                    title = title,
                                    originalPriceUzs = oldPrice,
                                    dealPriceUzs = dealPrice,
                                    quantity = qty,
                                    unit = unit,
                                    durationHours = durationHours,
                                    onResult = onResult
                                )
                            },
                            onDeactivateDeal = { dealId -> viewModel.deactivateSellerRealDeal(dealId) },
                            onReviewPendingDeal = { dealId, approve -> viewModel.reviewPendingDeal(dealId, approve) },
                            onUpdateReservationStatus = { reservationId, status ->
                                viewModel.updateSellerReservationStatus(reservationId, status)
                            },
                            onBulkUpdateReservationStatus = { reservationIds, status ->
                                viewModel.bulkUpdateSellerReservationsStatus(reservationIds, status)
                            },
                            onRunAiRadar = { viewModel.runSellerAiDemandRadar() },
                            onUpsertAdmin = { targetId, title, canPost, canRes, canComp, canAnalytics, maxDisc, dailyLim, onResult ->
                                viewModel.upsertStoreAdmin(
                                    targetIdentifier = targetId,
                                    memberTitle = title,
                                    canPostDeals = canPost,
                                    canManageReservations = canRes,
                                    canReplyComplaints = canComp,
                                    canViewAnalytics = canAnalytics,
                                    maxDiscountPercent = maxDisc,
                                    dailyDealLimit = dailyLim,
                                    onResult = onResult
                                )
                            },
                            onRevokeAdmin = { targetUserId, deactivateRecent24h ->
                                viewModel.revokeStoreAdmin(targetUserId, deactivateRecent24h)
                            },
                            onUpdateStoreContacts = { phone, tgChatId, onResult ->
                                viewModel.updateStoreContacts(phone, tgChatId, onResult)
                            },
                            onTransferOwnership = { newOwnerId, keepAsAdmin, onResult ->
                                viewModel.transferStoreOwnership(newOwnerId, keepAsAdmin, onResult)
                            }
                        )
                    }
                }

                ShopperTab.CART -> {
                    if (FeatureFlags.ENABLE_SMART_BASKET) {
                        val shareText = remember(uiState.cartItems, storeMetrics) {
                            viewModel.buildShareableCartText()
                        }
                        SmartCartScreen(
                            uiState = uiState,
                            storeMetrics = storeMetrics,
                            shareableCartText = shareText,
                            onToggleChecked = { viewModel.toggleCartItemChecked(it) },
                            onUpdateQuantity = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                            onAddToCart = { viewModel.addToCart(it) },
                            onToggleFavorite = { viewModel.toggleFavoriteProduct(it) },
                            onAddFamilyMember = { name, role -> viewModel.addFamilyMember(name, role) },
                            onRemoveFamilyMember = { viewModel.removeFamilyMember(it) },
                            onShowOnMapWithCart = {
                                viewModel.setMapFilter(MapFilter.MENING_SAVATIM)
                                val cheapest = storeMetrics.minByOrNull { it.cartTotalUzs }
                                if (cheapest != null) {
                                    viewModel.selectMapStore(cheapest.store.id)
                                }
                                currentTab = ShopperTab.MAP
                            }
                        )
                    }
                }

                ShopperTab.PROFILE -> {
                    if (FeatureFlags.ENABLE_PROFILE_AUTH && !FeatureFlags.hasAnyLegacyShopperExtras) {
                        RealProfileScreen(
                            authProfile = uiState.authProfile,
                            isAuthLoading = uiState.isAuthLoading,
                            isUpdatingRole = uiState.isUpdatingRole,
                            isUpdatingPhone = uiState.isUpdatingProfilePhone,
                            hasActiveBusinessAccess = hasActiveBusinessAccess,
                            buyerReservations = uiState.buyerReservations,
                            isFetchingBuyerReservations = uiState.isFetchingBuyerReservations,
                            nowEpochSec = uiState.nowEpochSec,
                            onSignIn = { email, password, onResult ->
                                viewModel.signIn(email, password, onResult)
                            },
                            onSignUp = { fullName, phone, email, password, role, onResult ->
                                viewModel.signUp(fullName, phone, email, password, role, onResult)
                            },
                            onSwitchRole = { role -> viewModel.switchUserRole(role) },
                            onUpdatePhone = { phone, onResult -> viewModel.updateProfilePhone(phone, onResult) },
                            onRefreshReservations = { viewModel.refreshBuyerReservations(silent = false) },
                            onCompleteBuyerReservation = { res -> viewModel.completeBuyerReservation(res) },
                            onOpenBusinessTab = {
                                if (ShopperTab.BUSINESS in visibleTabs) {
                                    currentTab = ShopperTab.BUSINESS
                                }
                            },
                            onSignOut = { viewModel.signOut() }
                        )
                    } else if (FeatureFlags.hasAnyLegacyShopperExtras) {
                        ProfileScreen(
                            uiState = uiState,
                            onRemovePriceAlert = { viewModel.removePriceAlert(it) },
                            onOpenCartOilam = {
                                if (FeatureFlags.ENABLE_SMART_BASKET) currentTab = ShopperTab.CART
                            },
                            onOpenBusinessCabinet = {
                                if (FeatureFlags.ENABLE_BUSINESS_DASHBOARD) viewModel.setBusinessMode(true)
                            },
                            onUpdateHealthPreferences = { viewModel.updateHealthPreferences(it) },
                            onConfirmNasiya = { viewModel.confirmNasiyaByShopper(it) },
                            onDisputeNasiya = { id, reason -> viewModel.disputeNasiyaByShopper(id, reason) }
                        )
                    }
                }
            }

            // Floating White Rounded-Pill Bottom Dock (strictly driven by FeatureFlags)
            if (overlayStack.isEmpty() && visibleTabs.isNotEmpty()) {
                val activeRealDealsCount = remember(uiState.realDeals) {
                    uiState.realDeals.count { it.isActive && it.quantityLeft > 0 }
                }
                val hasVerifiedStoreForBadge = uiState.activeStoreMembership?.isActive == true &&
                    uiState.activeStoreMembership?.canManageReservations == true
                val pendingBusinessResCount = remember(
                    hasVerifiedStoreForBadge,
                    uiState.sellerStoreReservations,
                    uiState.nowEpochSec
                ) {
                    if (hasVerifiedStoreForBadge) {
                        uiState.sellerStoreReservations.count { it.isActivePending(uiState.nowEpochSec) }
                    } else 0
                }
                ShopperFloatingBottomDock(
                    visibleTabs = visibleTabs,
                    currentTab = currentTab,
                    cartBadgeCount = if (FeatureFlags.ENABLE_SMART_BASKET) uiState.cartItems.count { it.isChecked } else 0,
                    dealsBadgeCount = activeRealDealsCount,
                    businessBadgeCount = pendingBusinessResCount,
                    showScannerFab = FeatureFlags.ENABLE_SCANNER,
                    onSelectTab = { currentTab = it },
                    onOpenScanner = {
                        if (FeatureFlags.ENABLE_SCANNER) {
                            overlayStack.add(ShopperOverlay.Scanner(initialMode = ScannerMode.EXPIRED))
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Full-Screen Overlays (with native BackHandler inside each screen)
            when (val topOverlay = overlayStack.lastOrNull()) {
                is ShopperOverlay.ProductDetail -> {
                    if (FeatureFlags.ENABLE_SMART_BASKET) {
                        val product = uiState.products.firstOrNull { it.id == topOverlay.productId }
                        if (product != null) {
                            ProductDetailScreen(
                                product = product,
                                storeMetrics = storeMetrics,
                                isFavorite = product.id in uiState.favoriteProductIds,
                                isWatched = product.id in uiState.watchedProductIds,
                                healthPreferences = uiState.healthPreferences,
                                activePriceAlert = uiState.priceAlerts.firstOrNull { it.productId == product.id },
                                onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                                onToggleFavorite = { viewModel.toggleFavoriteProduct(product.id) },
                                onToggleWatch = { viewModel.toggleWatchProduct(product.id) },
                                onAddToCart = { viewModel.addToCart(product.id) },
                                onSavePriceAlert = { target -> viewModel.upsertPriceAlert(product.id, target) },
                                onRemovePriceAlert = { viewModel.removePriceAlert(product.id) },
                                onOpenStore = { storeId ->
                                    overlayStack.add(ShopperOverlay.StoreProfile(storeId))
                                },
                                onLaunchReport = {
                                    if (FeatureFlags.ENABLE_SCANNER) {
                                        overlayStack.add(ShopperOverlay.Scanner(initialMode = ScannerMode.OVERPRICED))
                                    }
                                }
                            )
                        }
                    }
                }

                is ShopperOverlay.StoreProfile -> {
                    val metric = storeMetrics.firstOrNull { it.store.id == topOverlay.storeId }
                    if (metric != null) {
                        LaunchedEffect(metric.store.id) {
                            if (FeatureFlags.ENABLE_REAL_DEALS) {
                                viewModel.refreshRealDeals(storeId = metric.store.id, silent = true)
                            }
                        }
                        StoreProfileScreen(
                            metric = metric,
                            storeAlerts = if (FeatureFlags.ENABLE_COMPLAINTS) {
                                uiState.alerts.filter { it.storeId == metric.store.id }
                            } else emptyList(),
                            promotions = if (FeatureFlags.hasAnyLegacyShopperExtras) {
                                uiState.promotions.filter { it.storeId == metric.store.id && it.isActive }
                            } else emptyList(),
                            expiryDeals = if (FeatureFlags.hasAnyLegacyShopperExtras) {
                                uiState.expiryDeals.filter {
                                    it.storeId == metric.store.id && it.isActive && it.remainingQty > 0
                                }
                            } else emptyList(),
                            products = if (FeatureFlags.ENABLE_SMART_BASKET) uiState.products else emptyList(),
                            onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                            onRateStore = { isGood, price ->
                                viewModel.submitStoreRating(metric.store.id, isGood, price, isQrVerified = false)
                            },
                            onReportIssue = {
                                if (FeatureFlags.ENABLE_SCANNER) {
                                    overlayStack.add(
                                        ShopperOverlay.Scanner(
                                            initialMode = ScannerMode.EXPIRED,
                                            preselectedStoreId = metric.store.id
                                        )
                                    )
                                }
                            },
                            onOpenProduct = { productId ->
                                if (FeatureFlags.ENABLE_SMART_BASKET) {
                                    overlayStack.add(ShopperOverlay.ProductDetail(productId))
                                }
                            },
                            onReserveExpiryDeal = { dealId, quantity ->
                                viewModel.reserveExpiryDeal(dealId, quantity)
                            },
                            onReportNoReceipt = { note ->
                                viewModel.reportNoReceipt(metric.store.id, note)
                            },
                            realDeals = uiState.realDeals.filter {
                                it.storeId == metric.store.id && it.isActive && it.quantityLeft > 0
                            },
                            managedStoreId = uiState.activeStoreMembership
                                ?.takeIf { it.isActive }
                                ?.storeId
                                ?: uiState.managedStore
                                    ?.takeIf { it.ownerUserId == uiState.authProfile?.userId && it.isOwnerVerified }
                                    ?.id,
                            defaultBuyerPhone = viewModel.getDefaultBuyerPhone(),
                            onManageOwnStore = if (ShopperTab.BUSINESS in visibleTabs) {
                                {
                                    overlayStack.clear()
                                    currentTab = ShopperTab.BUSINESS
                                }
                            } else null,
                            onReserveRealDeal = { deal, buyerPhone, quantity, onResult ->
                                viewModel.reserveRealDeal(deal, buyerPhone, quantity, onResult)
                            }
                        )
                    }
                }

                is ShopperOverlay.Trends -> {
                    if (FeatureFlags.hasAnyLegacyShopperExtras) {
                        MarketTrendsScreen(
                            district = uiState.selectedDistrict,
                            cleanShelfPercent = cleanShelfPercent,
                            storeMetrics = storeMetrics,
                            onBack = { overlayStack.removeAt(overlayStack.lastIndex) },
                            onOpenStore = { storeId ->
                                overlayStack.add(ShopperOverlay.StoreProfile(storeId))
                            }
                        )
                    }
                }

                is ShopperOverlay.Scanner -> {
                    if (FeatureFlags.ENABLE_SCANNER) {
                        ScannerScreen(
                            initialMode = topOverlay.initialMode,
                            preselectedStoreId = topOverlay.preselectedStoreId,
                            storeMetrics = storeMetrics,
                            products = uiState.products,
                            healthPreferences = uiState.healthPreferences,
                            onClose = { overlayStack.removeAt(overlayStack.lastIndex) },
                            onSubmitReport = { storeId, productName, visual, alertType, note, photoPath ->
                                viewModel.submitQualityReport(storeId, productName, visual, alertType, note, photoPath)
                            },
                            onLogSoliqReceipt = { storeId, total, saved ->
                                viewModel.logSoliqQrReceipt(storeId, total, saved)
                            },
                            onLogDetailedReceipt = { storeId, fiscalId, items, saved ->
                                viewModel.logDetailedSoliqReceipt(storeId, fiscalId, items, saved)
                            },
                            onSilentRateStore = { storeId, isGood ->
                                viewModel.submitStoreRating(storeId, isGood, PricePerception.ORTACHA, isQrVerified = true)
                            },
                            onReportNoReceipt = { storeId, note ->
                                viewModel.reportNoReceipt(storeId, note)
                            },
                            onOpenProduct = { productId ->
                                overlayStack.removeAt(overlayStack.lastIndex)
                                overlayStack.add(ShopperOverlay.ProductDetail(productId))
                            }
                        )
                    }
                }

                null -> Unit
            }
        }

        // Global Sleek Jet Black Snackbar Banner (positioned above bottom navigation dock)
        val isBottomDockVisible = !isLegacyBusinessActive &&
            overlayStack.isEmpty() &&
            visibleTabs.isNotEmpty()
        AnimatedVisibility(
            visible = uiState.snackbarMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (isBottomDockVisible) 92.dp else 20.dp
                )
        ) {
            uiState.snackbarMessage?.let { message ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DokonColors.JetBlack,
                    border = BorderStroke(1.dp, DokonColors.SoftCoral.copy(alpha = 0.45f)),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(DokonColors.BrandRose)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopperFloatingBottomDock(
    visibleTabs: List<ShopperTab>,
    currentTab: ShopperTab,
    cartBadgeCount: Int,
    dealsBadgeCount: Int,
    businessBadgeCount: Int,
    showScannerFab: Boolean,
    onSelectTab: (ShopperTab) -> Unit,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    val splitIndex = visibleTabs.size / 2
    val leftTabs = if (showScannerFab) visibleTabs.take(splitIndex) else visibleTabs
    val rightTabs = if (showScannerFab) visibleTabs.drop(splitIndex) else emptyList()

    // Solid soft-faded backdrop extending down to system navigation bar so scrolled cards NEVER bleed under dock
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Transparent,
                        0.28f to DokonColors.CanvasBackground.copy(alpha = 0.94f),
                        0.55f to DokonColors.CanvasBackground,
                        1.0f to DokonColors.CanvasBackground
                    )
                )
            )
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = if (showScannerFab) 16.dp else 8.dp, bottom = 10.dp)
    ) {
        // Floating White Rounded-Pill Dock
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = DokonColors.CardSurface,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, DokonColors.CardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leftTabs.forEach { tab ->
                    val badge = when (tab) {
                        ShopperTab.CART -> cartBadgeCount
                        ShopperTab.DEALS -> dealsBadgeCount
                        ShopperTab.BUSINESS -> businessBadgeCount
                        else -> 0
                    }
                    DockTabItem(
                        tab = tab,
                        selected = currentTab == tab,
                        badgeCount = badge,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (showScannerFab) {
                    // Center Spacer for Controlled Elevated Rose Scanner FAB
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .clickable(onClick = onOpenScanner),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Spacer(modifier = Modifier.height(38.dp))
                        Text(
                            text = "Skaner",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.BrandRose,
                            maxLines = 1
                        )
                    }
                }

                rightTabs.forEach { tab ->
                    val badge = when (tab) {
                        ShopperTab.CART -> cartBadgeCount
                        ShopperTab.DEALS -> dealsBadgeCount
                        ShopperTab.BUSINESS -> businessBadgeCount
                        else -> 0
                    }
                    DockTabItem(
                        tab = tab,
                        selected = currentTab == tab,
                        badgeCount = badge,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (showScannerFab) {
            // Controlled 56.dp Central Rose (#E11D48) Scanner FAB protruding cleanly 12.dp above the bar
            Surface(
                onClick = onOpenScanner,
                shape = CircleShape,
                color = DokonColors.BrandRose,
                border = BorderStroke(2.5.dp, DokonColors.CardSurface),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-12).dp)
                    .size(56.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        ambientColor = DokonColors.BrandRose,
                        spotColor = DokonColors.BrandRose.copy(alpha = 0.42f)
                    )
                    .testTag("central_scanner_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    MinimalScanViewfinderIcon(
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockTabItem(
    tab: ShopperTab,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.titleUz,
                tint = if (selected) DokonColors.BrandRose else DokonColors.TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(DokonColors.BrandRose),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(9).toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tab.titleUz,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
            ),
            color = if (selected) DokonColors.BrandRose else DokonColors.TextSecondary,
            maxLines = 1
        )
    }
}
