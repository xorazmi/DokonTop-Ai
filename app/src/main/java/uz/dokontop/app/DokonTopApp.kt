package uz.dokontop.app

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
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import uz.dokontop.app.data.DokonTopViewModel
import uz.dokontop.app.data.MapFilter
import uz.dokontop.app.data.ScannerMode
import uz.dokontop.app.ui.screens.BusinessCabinetScreen
import uz.dokontop.app.ui.screens.HomeScreen
import uz.dokontop.app.ui.screens.MarketTrendsScreen
import uz.dokontop.app.ui.screens.ProductDetailScreen
import uz.dokontop.app.ui.screens.ProfileScreen
import uz.dokontop.app.ui.screens.ScannerScreen
import uz.dokontop.app.ui.screens.SmartCartScreen
import uz.dokontop.app.ui.screens.SmartMapScreen
import uz.dokontop.app.ui.screens.StoreProfileScreen
import uz.dokontop.app.ui.theme.DokonColors

private enum class ShopperTab(
    val titleUz: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Asosiy", Icons.Rounded.Home, Icons.Outlined.Home),
    MAP("Xarita", Icons.Rounded.Map, Icons.Outlined.Map),
    CART("Savat", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag),
    PROFILE("Profil", Icons.Rounded.Person, Icons.Outlined.Person)
}

private sealed interface OverlayRoute {
    data class ProductDetail(val productId: String) : OverlayRoute
    data class StoreProfile(val storeId: String) : OverlayRoute
    data object MarketTrends : OverlayRoute
    data class Scanner(val mode: ScannerMode = ScannerMode.EXPIRED, val storeId: String? = null) : OverlayRoute
}

@Composable
fun DokonTopApp(
    viewModel: DokonTopViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val storeMetrics = remember(uiState.stores, uiState.alerts, uiState.cartItems, uiState.userLat, uiState.userLng) {
        viewModel.computeStoreMetrics(uiState)
    }
    val cleanShelfPercent = remember(uiState.stores, uiState.alerts) {
        viewModel.getAreaCleanShelfPercent(uiState)
    }

    var currentTab by remember { mutableStateOf(ShopperTab.HOME) }
    var overlayStack by remember { mutableStateOf<List<OverlayRoute>>(emptyList()) }

    fun pushOverlay(route: OverlayRoute) {
        overlayStack = overlayStack + route
    }

    fun popOverlay() {
        if (overlayStack.isNotEmpty()) {
            overlayStack = overlayStack.dropLast(1)
        }
    }

    // Auto-dismiss snackbar toast after 3.2 seconds
    LaunchedEffect(uiState.snackbarMessage) {
        if (uiState.snackbarMessage != null) {
            delay(3200L)
            viewModel.consumeSnackbar()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (uiState.isBusinessMode) {
            val activeMetric = storeMetrics.firstOrNull { it.store.id == uiState.activeBusinessStoreId }
                ?: storeMetrics.first()
            val benchmarks = remember(uiState.products, activeMetric.store.id) {
                viewModel.getNeighborhoodBenchmarks(activeMetric.store.id, uiState)
            }
            BusinessCabinetScreen(
                uiState = uiState,
                activeStoreMetric = activeMetric,
                allStoreMetrics = storeMetrics,
                benchmarks = benchmarks,
                onSelectBusinessStore = viewModel::selectBusinessStore,
                onSwitchToShopperMode = { viewModel.setBusinessMode(false) },
                onResolveAlert = viewModel::resolveAlertAsOwner,
                onSimulateExpireAlert = viewModel::simulateExpireAlertTimer,
                onCreatePromotion = viewModel::createHonestPromotion
            )
        } else {
            // Shopper Mode Primary Tabs
            when (currentTab) {
                ShopperTab.HOME -> {
                    HomeScreen(
                        uiState = uiState,
                        storeMetrics = storeMetrics,
                        cleanShelfPercent = cleanShelfPercent,
                        onSelectDistrict = viewModel::selectDistrict,
                        onSubmitSilentRating = { storeId, isGood, price, isQr ->
                            viewModel.submitStoreRating(storeId, isGood, price, isQr)
                        },
                        onDismissSilentPrompt = viewModel::dismissSilentPrompt,
                        onOpenTrends = { pushOverlay(OverlayRoute.MarketTrends) },
                        onOpenProduct = { pushOverlay(OverlayRoute.ProductDetail(it)) },
                        onOpenStore = { pushOverlay(OverlayRoute.StoreProfile(it)) }
                    )
                }

                ShopperTab.MAP -> {
                    SmartMapScreen(
                        uiState = uiState,
                        storeMetrics = storeMetrics,
                        onSelectFilter = viewModel::setMapFilter,
                        onSelectStore = viewModel::selectMapStore,
                        onOpenStoreProfile = { pushOverlay(OverlayRoute.StoreProfile(it)) },
                        onLocationDetected = viewModel::updateUserLocation
                    )
                }

                ShopperTab.CART -> {
                    SmartCartScreen(
                        uiState = uiState,
                        storeMetrics = storeMetrics,
                        shareableCartText = viewModel.buildShareableCartText(),
                        onToggleChecked = viewModel::toggleCartItemChecked,
                        onUpdateQuantity = viewModel::updateCartQuantity,
                        onAddToCart = viewModel::addToCart,
                        onToggleFavorite = viewModel::toggleFavoriteProduct,
                        onAddFamilyMember = viewModel::addFamilyMember,
                        onRemoveFamilyMember = viewModel::removeFamilyMember,
                        onShowOnMapWithCart = {
                            viewModel.setMapFilter(MapFilter.MENING_SAVATIM)
                            val cheapest = storeMetrics.minByOrNull { it.cartTotalUzs }
                            viewModel.selectMapStore(cheapest?.store?.id)
                            currentTab = ShopperTab.MAP
                        }
                    )
                }

                ShopperTab.PROFILE -> {
                    ProfileScreen(
                        uiState = uiState,
                        onRemovePriceAlert = viewModel::removePriceAlert,
                        onOpenCartOilam = { currentTab = ShopperTab.CART },
                        onOpenBusinessCabinet = { viewModel.setBusinessMode(true) }
                    )
                }
            }

            // Floating White Rounded-Pill Bottom Dock + Central Rose Scanner FAB
            if (overlayStack.isEmpty()) {
                ShopperFloatingBottomDock(
                    currentTab = currentTab,
                    cartBadgeCount = uiState.cartItems.count { it.isChecked },
                    onSelectTab = { currentTab = it },
                    onOpenScanner = { pushOverlay(OverlayRoute.Scanner(ScannerMode.EXPIRED, null)) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Overlay Sub-Screens (Product Detail, Store Profile, Market Trends, Live CameraX Scanner)
            when (val topOverlay = overlayStack.lastOrNull()) {
                is OverlayRoute.ProductDetail -> {
                    val product = uiState.products.firstOrNull { it.id == topOverlay.productId }
                    if (product != null) {
                        ProductDetailScreen(
                            product = product,
                            storeMetrics = storeMetrics,
                            isFavorite = product.id in uiState.favoriteProductIds,
                            activePriceAlert = uiState.priceAlerts.firstOrNull { it.productId == product.id },
                            onBack = ::popOverlay,
                            onToggleFavorite = { viewModel.toggleFavoriteProduct(product.id) },
                            onAddToCart = { viewModel.addToCart(product.id) },
                            onSavePriceAlert = { target -> viewModel.upsertPriceAlert(product.id, target) },
                            onRemovePriceAlert = { viewModel.removePriceAlert(product.id) },
                            onOpenStore = { storeId -> pushOverlay(OverlayRoute.StoreProfile(storeId)) },
                            onLaunchReport = { pushOverlay(OverlayRoute.Scanner(ScannerMode.OVERPRICED, null)) }
                        )
                    }
                }

                is OverlayRoute.StoreProfile -> {
                    val metric = storeMetrics.firstOrNull { it.store.id == topOverlay.storeId }
                    if (metric != null) {
                        StoreProfileScreen(
                            metric = metric,
                            storeAlerts = uiState.alerts.filter { it.storeId == metric.store.id },
                            promotions = uiState.promotions.filter { it.storeId == metric.store.id },
                            products = uiState.products,
                            onBack = ::popOverlay,
                            onRateStore = { good, price ->
                                viewModel.submitStoreRating(metric.store.id, good, price, isQrVerified = false)
                            },
                            onReportIssue = {
                                pushOverlay(OverlayRoute.Scanner(ScannerMode.EXPIRED, metric.store.id))
                            },
                            onOpenProduct = { prodId -> pushOverlay(OverlayRoute.ProductDetail(prodId)) }
                        )
                    }
                }

                is OverlayRoute.MarketTrends -> {
                    MarketTrendsScreen(
                        district = uiState.selectedDistrict,
                        cleanShelfPercent = cleanShelfPercent,
                        storeMetrics = storeMetrics,
                        onBack = ::popOverlay,
                        onOpenStore = { storeId -> pushOverlay(OverlayRoute.StoreProfile(storeId)) }
                    )
                }

                is OverlayRoute.Scanner -> {
                    ScannerScreen(
                        initialMode = topOverlay.mode,
                        preselectedStoreId = topOverlay.storeId,
                        storeMetrics = storeMetrics,
                        products = uiState.products,
                        onClose = ::popOverlay,
                        onSubmitReport = viewModel::submitQualityReport,
                        onLogSoliqReceipt = viewModel::logSoliqQrReceipt,
                        onOpenProduct = { prodId ->
                            popOverlay()
                            pushOverlay(OverlayRoute.ProductDetail(prodId))
                        }
                    )
                }

                null -> Unit
            }
        }

        // Global Sleek Jet Black Snackbar Banner
        AnimatedVisibility(
            visible = uiState.snackbarMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 56.dp, start = 16.dp, end = 16.dp)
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
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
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
    currentTab: ShopperTab,
    cartBadgeCount: Int,
    onSelectTab: (ShopperTab) -> Unit,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Soft #F6F7F9 vertical fade mask behind floating dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            DokonColors.CanvasBackground.copy(alpha = 0.92f),
                            DokonColors.CanvasBackground
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Floating White Rounded-Pill Dock (32.dp)
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = DokonColors.CardSurface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DockTabItem(
                        tab = ShopperTab.HOME,
                        selected = currentTab == ShopperTab.HOME,
                        badgeCount = 0,
                        onClick = { onSelectTab(ShopperTab.HOME) },
                        modifier = Modifier.weight(1f)
                    )
                    DockTabItem(
                        tab = ShopperTab.MAP,
                        selected = currentTab == ShopperTab.MAP,
                        badgeCount = 0,
                        onClick = { onSelectTab(ShopperTab.MAP) },
                        modifier = Modifier.weight(1f)
                    )

                    // Center Spacer for Elevated Rose Scanner FAB
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .clickable(onClick = onOpenScanner),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Spacer(modifier = Modifier.height(34.dp))
                        Text(
                            text = "Skaner",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.BrandRose,
                            maxLines = 1
                        )
                    }

                    DockTabItem(
                        tab = ShopperTab.CART,
                        selected = currentTab == ShopperTab.CART,
                        badgeCount = cartBadgeCount,
                        onClick = { onSelectTab(ShopperTab.CART) },
                        modifier = Modifier.weight(1f)
                    )
                    DockTabItem(
                        tab = ShopperTab.PROFILE,
                        selected = currentTab == ShopperTab.PROFILE,
                        badgeCount = 0,
                        onClick = { onSelectTab(ShopperTab.PROFILE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Elevated Central Primary Brand Rose (#E11D48) Scanner / Control FAB
            Surface(
                onClick = onOpenScanner,
                shape = CircleShape,
                color = DokonColors.BrandRose,
                border = BorderStroke(3.dp, DokonColors.CardSurface),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-22).dp)
                    .size(62.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = DokonColors.BrandRose,
                        spotColor = DokonColors.BrandRose.copy(alpha = 0.45f)
                    )
                    .testTag("central_scanner_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = "Skaner va sifat nazorati",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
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
            .height(54.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.titleUz,
                tint = if (selected) DokonColors.BrandRose else DokonColors.TextSecondary,
                modifier = Modifier.size(23.dp)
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
