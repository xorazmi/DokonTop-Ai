package uz.dokontop.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.AlertType
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.ExpiringBatchReminder
import uz.dokontop.app.data.NeighborhoodBenchmark
import uz.dokontop.app.data.NeighborhoodDemandStats
import uz.dokontop.app.data.QualityAlert
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StoreRoiStats
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.ExpandableText
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.components.ProofPhotoCard
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.components.rememberCapturedBitmap
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatCountdown
import uz.dokontop.app.ui.theme.formatRating
import java.io.File

private enum class AlertFilterTab(val labelUz: String) {
    ACTIVE("Faol (24s)"),
    RESOLVED("Hal qilingan"),
    OVERDUE("Kechikkan")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessCabinetScreen(
    uiState: DokonTopUiState,
    activeStoreMetric: StoreComputedMetrics,
    allStoreMetrics: List<StoreComputedMetrics>,
    benchmarks: List<NeighborhoodBenchmark>,
    storeRoiStats: StoreRoiStats,
    neighborhoodDemand: NeighborhoodDemandStats,
    expiringBatches: List<ExpiringBatchReminder>,
    onSwitchToShopperMode: () -> Unit,
    onSelectBusinessStore: (String) -> Unit,
    onResolveAlert: (alertId: String, explanation: String, photoPath: String?) -> Unit,
    onSimulateExpireTimer: (alertId: String) -> Unit,
    onUpdateProductPrice: (storeId: String, productId: String, newPriceUzs: Int) -> Unit,
    onUpdateStoreInfo: (storeId: String, workingHours: String, phone: String, isOpen: Boolean) -> Unit,
    onCreatePromotion: (
        storeId: String,
        productId: String,
        title: String,
        subtitle: String,
        promoPriceUzs: Int,
        durationDays: Int
    ) -> Boolean,
    onTogglePromotionActive: (promoId: String) -> Unit,
    onDeletePromotion: (promoId: String) -> Unit,
    onCreateExpiryDeal: (
        storeId: String,
        productId: String,
        discountPriceUzs: Int,
        daysLeft: Int,
        totalQty: Int,
        notifyNearbyRadius: Boolean
    ) -> Boolean,
    onToggleExpiryDealActive: (dealId: String) -> Unit,
    onDeleteExpiryDeal: (dealId: String) -> Unit,
    onCompleteDealReservation: (code: String) -> Unit,
    onAddNasiyaRecord: (
        storeId: String,
        customerName: String,
        customerPhone: String,
        isCurrentShopper: Boolean,
        itemsSummary: String,
        amount: Int,
        dueDays: Int
    ) -> Boolean,
    onSendNasiyaReminder: (String) -> Unit,
    onMarkNasiyaPaid: (String) -> Unit
) {
    BackHandler(onBack = onSwitchToShopperMode)

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Ogohlantirishlar, 1=Do'konim, 2=Aksiyalar
    var showStoreSelector by remember { mutableStateOf(false) }
    var resolvingAlert by remember { mutableStateOf<QualityAlert?>(null) }
    var comparingAlert by remember { mutableStateOf<QualityAlert?>(null) }
    var zoomedPhoto by remember { mutableStateOf<Triple<String, ProductVisualType, String?>?>(null) }

    val storeAlerts = remember(uiState.alerts, activeStoreMetric.store.id) {
        uiState.alerts.filter { it.storeId == activeStoreMetric.store.id }
    }
    val privateAlerts = remember(storeAlerts) {
        storeAlerts.filter { it.status == AlertStatus.PRIVATE_24H }
    }
    val overdueAlerts = remember(storeAlerts) {
        storeAlerts.filter { it.status == AlertStatus.PUBLIC_OVERDUE }
    }
    val resolvedAlerts = remember(storeAlerts) {
        storeAlerts.filter { it.status == AlertStatus.RESOLVED_IN_24H || it.status == AlertStatus.RESOLVED_AFTER_24H }
    }
    val storePromotions = remember(uiState.promotions, activeStoreMetric.store.id) {
        uiState.promotions.filter { it.storeId == activeStoreMetric.store.id }
    }
    val storeExpiryDeals = remember(uiState.expiryDeals, activeStoreMetric.store.id) {
        uiState.expiryDeals.filter { it.storeId == activeStoreMetric.store.id }
    }
    val storeReservations = remember(uiState.dealReservations, activeStoreMetric.store.id) {
        uiState.dealReservations.filter { it.storeId == activeStoreMetric.store.id }
    }
    val storeNasiyaRecords = remember(uiState.nasiyaRecords, activeStoreMetric.store.id) {
        val exact = uiState.nasiyaRecords.filter { it.storeId == activeStoreMetric.store.id }
        if (exact.isNotEmpty()) exact else uiState.nasiyaRecords
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Jet Black B2B Header (#18181B) with crisp white status bar icons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DokonColors.JetBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showStoreSelector = true }
                            .padding(vertical = 2.dp)
                            .testTag("b2b_store_selector")
                    ) {
                        Text(
                            text = "Biznes kabinet",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = activeStoreMetric.store.fullTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Do'konni almashtirish",
                                tint = DokonColors.SoftCoral,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = onSwitchToShopperMode,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("switch_to_shopper_mode")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Xaridor rejimi",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    BusinessAlertsTab(
                        metric = activeStoreMetric,
                        nowEpochSec = uiState.nowEpochSec,
                        privateAlerts = privateAlerts,
                        overdueAlerts = overdueAlerts,
                        resolvedAlerts = resolvedAlerts,
                        onOpenResolveSheet = { resolvingAlert = it },
                        onSimulateExpire = onSimulateExpireTimer,
                        onOpenComparison = { comparingAlert = it },
                        onZoomPhoto = { label, visual, path -> zoomedPhoto = Triple(label, visual, path) }
                    )
                }

                1 -> {
                    BusinessStoreAnalyticsTab(
                        metric = activeStoreMetric,
                        benchmarks = benchmarks,
                        demandStats = neighborhoodDemand,
                        roiStats = storeRoiStats,
                        nasiyaRecords = storeNasiyaRecords,
                        onUpdateProductPrice = { productId, newPrice ->
                            onUpdateProductPrice(activeStoreMetric.store.id, productId, newPrice)
                        },
                        onUpdateStoreInfo = { hours, phone, isOpen ->
                            onUpdateStoreInfo(activeStoreMetric.store.id, hours, phone, isOpen)
                        },
                        onAddNasiyaRecord = onAddNasiyaRecord,
                        onSendNasiyaReminder = onSendNasiyaReminder,
                        onMarkNasiyaPaid = onMarkNasiyaPaid
                    )
                }

                else -> {
                    BusinessDealsAndPromotionsTab(
                        storeId = activeStoreMetric.store.id,
                        products = uiState.products,
                        roiStats = storeRoiStats,
                        expiryDeals = storeExpiryDeals,
                        incomingReservations = storeReservations,
                        promotions = storePromotions,
                        expiringBatches = expiringBatches,
                        onCreateExpiryDeal = onCreateExpiryDeal,
                        onToggleExpiryDealActive = onToggleExpiryDealActive,
                        onDeleteExpiryDeal = onDeleteExpiryDeal,
                        onCompleteReservation = onCompleteDealReservation,
                        onCreatePromotion = onCreatePromotion,
                        onTogglePromotionActive = onTogglePromotionActive,
                        onDeletePromotion = onDeletePromotion
                    )
                }
            }
        }

        // Solid Soft-Faded Bottom Backdrop + Floating 3-Tab Pill Dock (zero card bleed)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.30f to DokonColors.CanvasBackground.copy(alpha = 0.95f),
                            0.55f to DokonColors.CanvasBackground,
                            1.0f to DokonColors.CanvasBackground
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = DokonColors.CardSurface,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        Triple(0, "Ogohlantirishlar", Icons.Rounded.Notifications to Icons.Outlined.Notifications),
                        Triple(1, "Do'konim", Icons.Rounded.Storefront to Icons.Outlined.Storefront),
                        Triple(2, "Aksiyalar", Icons.Rounded.LocalOffer to Icons.Outlined.LocalOffer)
                    )
                    tabs.forEach { (idx, label, icons) ->
                        val active = selectedTab == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(CircleShape)
                                .clickable { selectedTab = idx }
                                .testTag("b2b_tab_$idx"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) DokonColors.SoftRoseTint else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (active) icons.first else icons.second,
                                    contentDescription = label,
                                    tint = if (active) DokonColors.BrandRose else DokonColors.TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (active) DokonColors.BrandRose else DokonColors.TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    // Store Switcher Sheet
    if (showStoreSelector) {
        ModalBottomSheet(
            onDismissRequest = { showStoreSelector = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Boshqariladigan filialni tanlang",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                allStoreMetrics.take(8).forEach { m ->
                    val activeCount = uiState.alerts.count {
                        it.storeId == m.store.id && it.status == AlertStatus.PRIVATE_24H
                    }
                    val selected = m.store.id == activeStoreMetric.store.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface)
                            .clickable {
                                onSelectBusinessStore(m.store.id)
                                showStoreSelector = false
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = m.store.fullTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = DokonColors.TextPrimary
                            )
                            Text(
                                text = "${m.store.storeType} · Sifat ${formatRating(m.effectiveQualityRating)} ★ · Narx ${formatRating(m.effectivePriceRating)} ★",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                        if (activeCount > 0) {
                            StatusPill(
                                text = "$activeCount ta yopiq",
                                backgroundColor = DokonColors.WarningAmberSoft,
                                contentColor = DokonColors.WarningAmberDark
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Full Resolution Bottom Sheet with Live CameraX Capture + Quick Reply Templates
    resolvingAlert?.let { alert ->
        AlertResolutionSheet(
            alert = alert,
            onDismiss = { resolvingAlert = null },
            onConfirmResolve = { explanation, proofPath ->
                onResolveAlert(alert.id, explanation, proofPath)
                resolvingAlert = null
            }
        )
    }

    // Interactive "Oldin -> Keyin" Comparison Modal
    comparingAlert?.let { alert ->
        BeforeAfterComparisonDialog(
            alert = alert,
            onDismiss = { comparingAlert = null }
        )
    }

    // Single Photo Zoom Dialog
    zoomedPhoto?.let { (label, visual, path) ->
        Dialog(onDismissRequest = { zoomedPhoto = null }) {
            val bmp = rememberCapturedBitmap(path)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DokonColors.CardSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(onClick = { zoomedPhoto = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Yopish")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(DokonColors.SubtleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            ProductThumbnail(visualType = visual, size = 156.dp, cornerRadius = 24.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessAlertsTab(
    metric: StoreComputedMetrics,
    nowEpochSec: Long,
    privateAlerts: List<QualityAlert>,
    overdueAlerts: List<QualityAlert>,
    resolvedAlerts: List<QualityAlert>,
    onOpenResolveSheet: (QualityAlert) -> Unit,
    onSimulateExpire: (String) -> Unit,
    onOpenComparison: (QualityAlert) -> Unit,
    onZoomPhoto: (label: String, visual: ProductVisualType, photoPath: String?) -> Unit
) {
    var activeFilter by remember { mutableStateOf(AlertFilterTab.ACTIVE) }
    var shiftDisciplineExpanded by remember { mutableStateOf(false) }

    val preventedRisksCount = resolvedAlerts.size + metric.store.fastControlCount
    val shift1Hours = (metric.store.avgResponseHours - 0.3).coerceAtLeast(1.1)
    val shift2Hours = (metric.store.avgResponseHours + 1.0).coerceAtLeast(2.2)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Framing: Sifat va xodim nazorati (protective command center)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sifat va xodim nazorati",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                StatusPill(
                    text = "24s himoya faol",
                    backgroundColor = DokonColors.QualityGreenSoft,
                    contentColor = DokonColors.QualityGreenDark
                )
            }
        }

        // Top 3 Compact KPI Tiles: Sifat reytingi | O'rtacha bartaraf | Yopilgan xavflar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                B2bKpiPill(
                    title = "Sifat reytingi",
                    value = "${formatRating(metric.effectiveQualityRating)} ★",
                    subtitle = run {
                        val delta = metric.store.qualityRatingDelta - (if (metric.overdueAlertsCount > 0) 1.0 else 0.0)
                        if (delta >= 0) "+${formatRating(delta)} ↑" else "${formatRating(delta)} ↓"
                    },
                    subtitleColor = if (metric.overdueAlertsCount > 0) DokonColors.DangerRed else DokonColors.QualityGreenDark,
                    modifier = Modifier.weight(1f)
                )
                B2bKpiPill(
                    title = "O'rtacha bartaraf",
                    value = "${formatRating(metric.store.avgResponseHours)} soat",
                    subtitle = "Smena tezligi",
                    subtitleColor = DokonColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                B2bKpiPill(
                    title = "Yopilgan xavflar",
                    value = "$preventedRisksCount ta",
                    subtitle = "Jarimasiz yopildi",
                    subtitleColor = DokonColors.QualityGreenDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Compact Expandable "Smena intizomi" Card
        item {
            CrispCard(
                cornerRadius = 18.dp,
                onClick = { shiftDisciplineExpanded = !shiftDisciplineExpanded },
                modifier = Modifier.testTag("b2b_shift_discipline_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Smena intizomi",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(
                                text = if (overdueAlerts.isEmpty()) "100% 24s ichida" else "${overdueAlerts.size} kechikkan",
                                backgroundColor = if (overdueAlerts.isEmpty()) DokonColors.QualityGreenSoft else DokonColors.WarningAmberSoft,
                                contentColor = if (overdueAlerts.isEmpty()) DokonColors.QualityGreenDark else DokonColors.WarningAmberDark
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Batafsil",
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Text(
                        text = "1-smena: ${formatRating(shift1Hours)} soat · 2-smena: ${formatRating(shift2Hours)} soat · ${if (overdueAlerts.isEmpty()) "100%" else "86%"} 24 soat ichida yopildi",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary,
                        maxLines = if (shiftDisciplineExpanded) 3 else 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (shiftDisciplineExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.SubtleSurface)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Bo'limlar bo'yicha kunlik tekshiruv tavsiyasi",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Sut mahsulotlari (sovutgich)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextPrimary
                                )
                                Text(
                                    text = "Har kuni 08:30 · Yuqori e'tibor",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.BrandRose
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tuxum / Non rastasi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextPrimary
                                )
                                Text(
                                    text = "Har kuni 14:00 · 2-smena",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.WarningAmberDark
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Qadoqlangan shirinliklar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextPrimary
                                )
                                Text(
                                    text = "Haftada 2 marta · Barqaror ✓",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.QualityGreenDark
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filter Chips: Faol (24s) | Hal qilingan | Kechikkan
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val counts = mapOf(
                    AlertFilterTab.ACTIVE to privateAlerts.size,
                    AlertFilterTab.RESOLVED to resolvedAlerts.size,
                    AlertFilterTab.OVERDUE to overdueAlerts.size
                )
                AlertFilterTab.entries.forEach { tab ->
                    val selected = activeFilter == tab
                    val count = counts[tab] ?: 0
                    Surface(
                        onClick = { activeFilter = tab },
                        shape = CircleShape,
                        color = if (selected) DokonColors.JetBlack else DokonColors.CardSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) DokonColors.JetBlack else DokonColors.CardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("b2b_filter_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${tab.labelUz} ($count)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) Color.White else DokonColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        when (activeFilter) {
            AlertFilterTab.ACTIVE -> {
                if (privateAlerts.isEmpty()) {
                    item {
                        CrispCard(
                            cornerRadius = 18.dp,
                            containerColor = DokonColors.QualityGreenSoft,
                            borderColor = DokonColors.QualityGreenBorder
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = DokonColors.QualityGreen
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Faol yopiq ogohlantirishlar yo'q",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.QualityGreenDark
                                    )
                                    Text(
                                        text = "Barcha rastalar toza! Xaridor sifat xabari yuborganda 24 soatlik taymer shu yerda ochiladi.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(privateAlerts, key = { it.id }) { alert ->
                        val remaining = alert.remainingSeconds(nowEpochSec)
                        CrispCard(
                            cornerRadius = 22.dp,
                            borderColor = DokonColors.WarningAmber.copy(alpha = 0.7f),
                            modifier = Modifier.testTag("b2b_private_alert_${alert.id}")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Ticking 24h Countdown Strip
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DokonColors.WarningAmberSoft)
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = DokonColors.WarningAmberDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Reyting tushishigacha ${formatCountdown(remaining)} qoldi",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.WarningAmberDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(verticalAlignment = Alignment.Top) {
                                    ProofPhotoCard(
                                        visualType = alert.visualType,
                                        label = "Ko'rish",
                                        isAfter = false,
                                        photoPath = alert.shopperPhotoPath,
                                        size = 76.dp,
                                        onClick = {
                                            onZoomPhoto(
                                                "Xaridor rasmi · ${alert.productName}",
                                                alert.visualType,
                                                alert.shopperPhotoPath
                                            )
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (alert.alertType == AlertType.NO_RECEIPT) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(DokonColors.SoftRoseTint)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ReceiptLong,
                                                    contentDescription = null,
                                                    tint = DokonColors.BrandRose,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Kassa nazorati · QR-chek",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = DokonColors.BrandRose
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                        Text(
                                            text = alert.productName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.TextPrimary
                                        )
                                        Text(
                                            text = alert.alertType.titleUz,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DokonColors.DangerRed
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        ExpandableText(
                                            text = alert.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DokonColors.TextSecondary,
                                            collapsedMaxLines = 2
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = { onOpenResolveSheet(alert) },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DokonColors.BrandRose,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("b2b_resolve_cta_${alert.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Izoh yozish va isbot rasmini yuklash",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "24 soat ichida tuzatsangiz reyting tushmaydi · Yopiq holda qoladi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )

                                TextButton(
                                    onClick = { onSimulateExpire(alert.id) },
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .testTag("b2b_simulate_expire_${alert.id}")
                                ) {
                                    Text(
                                        text = "24 soat tugashini sinash (Demo)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = DokonColors.DangerRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AlertFilterTab.RESOLVED -> {
                if (resolvedAlerts.isEmpty()) {
                    item {
                        CrispCard(cornerRadius = 18.dp) {
                            Text(
                                text = "Hozircha hal qilingan ogohlantirishlar yo'q.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DokonColors.TextSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(resolvedAlerts, key = { it.id }) { alert ->
                        CrispCard(
                            cornerRadius = 20.dp,
                            onClick = { onOpenComparison(alert) },
                            modifier = Modifier.testTag("b2b_resolved_alert_${alert.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val statusTag = if (alert.status == AlertStatus.RESOLVED_IN_24H) {
                                        "Hal qilindi ✓ · Reyting saqlandi"
                                    } else {
                                        "Hal qilindi ✓ · Jarima -0.4"
                                    }
                                    Text(
                                        text = statusTag,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.QualityGreenDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = alert.productName,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary
                                    )
                                    if (!alert.ownerExplanation.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(3.dp))
                                        ExpandableText(
                                            text = alert.ownerExplanation,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DokonColors.TextSecondary,
                                            collapsedMaxLines = 2
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Oldin → Keyin solishtirishni ochish →",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.BrandRose
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProofPhotoCard(
                                        visualType = alert.visualType,
                                        label = "Oldin",
                                        isAfter = false,
                                        photoPath = alert.shopperPhotoPath,
                                        size = 72.dp
                                    )
                                    ProofPhotoCard(
                                        visualType = alert.visualType,
                                        label = "Keyin",
                                        isAfter = true,
                                        photoPath = alert.ownerProofPhotoPath,
                                        size = 72.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AlertFilterTab.OVERDUE -> {
                if (overdueAlerts.isEmpty()) {
                    item {
                        CrispCard(
                            cornerRadius = 18.dp,
                            containerColor = DokonColors.QualityGreenSoft,
                            borderColor = DokonColors.QualityGreenBorder
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = DokonColors.QualityGreen)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Kechikkan ommaviy ogohlantirishlar yo'q!",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.QualityGreenDark
                                )
                            }
                        }
                    }
                } else {
                    items(overdueAlerts, key = { it.id }) { alert ->
                        CrispCard(
                            cornerRadius = 20.dp,
                            containerColor = DokonColors.DangerRedSoft,
                            borderColor = DokonColors.DangerRedBorder
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = DokonColors.DangerRed)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Ommaviy e'lon qilindi · Sifat -1.0",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.DangerRedDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = alert.productName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                ExpandableText(
                                    text = alert.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextSecondary,
                                    collapsedMaxLines = 2
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { onOpenResolveSheet(alert) },
                                    shape = CircleShape,
                                    border = BorderStroke(1.2.dp, DokonColors.DangerRed),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                ) {
                                    Text(
                                        text = "Hozir hal qilish (-1.0 → -0.4 tiklash)",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.DangerRedDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun B2bKpiPill(
    title: String,
    value: String,
    subtitle: String,
    subtitleColor: Color,
    modifier: Modifier = Modifier
) {
    CrispCard(cornerRadius = 18.dp, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = DokonColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.JetBlack,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = subtitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlertResolutionSheet(
    alert: QualityAlert,
    onDismiss: () -> Unit,
    onConfirmResolve: (explanation: String, proofPhotoPath: String?) -> Unit
) {
    val templates = listOf(
        "Muddati o'tgan partiya olindi",
        "Yangi mahsulot qo'yildi",
        "Sovutgich qayta tekshirildi"
    )
    var explanation by remember(alert.id) {
        mutableStateOf("Muddati o'tgan partiya rastadan to'liq olib tashlandi va bugungi yangi mahsulot joylandi.")
    }
    var capturedProofPath by remember(alert.id) { mutableStateOf<String?>(null) }
    var demoProofConfirmed by remember(alert.id) { mutableStateOf(false) }
    var showLiveProofCamera by remember { mutableStateOf(false) }

    val proofReady = capturedProofPath != null || demoProofConfirmed

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DokonColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Ogohlantirishni hal qilish",
                style = MaterialTheme.typography.titleLarge,
                color = DokonColors.TextPrimary
            )
            Text(
                text = "${alert.productName} · Jonli kamera orqali yangilangan rastani tasdiqlang.",
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )

            // Oldin -> Keyin live proof photo capture
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProofPhotoCard(
                    visualType = alert.visualType,
                    label = "Oldin",
                    isAfter = false,
                    photoPath = alert.shopperPhotoPath,
                    size = 86.dp
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = DokonColors.JetBlack
                )
                if (proofReady) {
                    ProofPhotoCard(
                        visualType = alert.visualType,
                        label = "Keyin ✓",
                        isAfter = true,
                        photoPath = capturedProofPath,
                        size = 86.dp,
                        onClick = { showLiveProofCamera = true }
                    )
                } else {
                    Surface(
                        onClick = { showLiveProofCamera = true },
                        shape = RoundedCornerShape(14.dp),
                        color = DokonColors.JetBlack,
                        modifier = Modifier
                            .size(86.dp)
                            .testTag("b2b_capture_proof_button")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Jonli kamera orqali isbot olish",
                                tint = DokonColors.SoftCoral,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Jonli rasm",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { showLiveProofCamera = true },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, DokonColors.JetBlack.copy(alpha = 0.3f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (capturedProofPath != null) "Qayta olish" else "Kamerani ochish",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.JetBlack,
                            maxLines = 1
                        )
                    }
                    if (!proofReady) {
                        TextButton(
                            onClick = { demoProofConfirmed = true },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Demo isbot (tez)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = DokonColors.BrandRose,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Quick-reply template chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(templates) { tpl ->
                    Surface(
                        onClick = { explanation = "$tpl. Rasta to'liq tozalandi." },
                        shape = CircleShape,
                        color = DokonColors.SubtleSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder)
                    ) {
                        Text(
                            text = tpl,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DokonColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = explanation,
                onValueChange = { explanation = it },
                label = { Text("Do'kon egasining rasmiy izohi") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onConfirmResolve(explanation, capturedProofPath) },
                enabled = proofReady,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.BrandRose,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("b2b_confirm_resolve_button")
            ) {
                Text(
                    text = if (!proofReady) {
                        "Avval jonli isbot rasmini oling"
                    } else if (alert.status == AlertStatus.PRIVATE_24H) {
                        "Tasdiqlash va yopish · Reyting saqlanadi"
                    } else {
                        "Isbot yuklash · Oldin → Keyin e'lon qilish"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showLiveProofCamera) {
        LiveProofCaptureDialog(
            onCaptured = { path ->
                capturedProofPath = path
                demoProofConfirmed = true
                showLiveProofCamera = false
            },
            onDismiss = { showLiveProofCamera = false }
        )
    }
}

@Composable
private fun LiveProofCaptureDialog(
    onCaptured: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isTaking by remember { mutableStateOf(false) }
    var bindFailed by remember { mutableStateOf(false) }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasCameraPerm = it
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121214))
        ) {
            if (hasCameraPerm && !bindFailed) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val future = ProcessCameraProvider.getInstance(ctx)
                        future.addListener({
                            try {
                                val provider = future.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val cap = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                provider.unbindAll()
                                provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    cap
                                )
                                imageCapture = cap
                            } catch (_: Exception) {
                                bindFailed = true
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (hasCameraPerm) "Kamera qurilmada band" else "Jonli isbot uchun kamera ruxsati kerak",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (!hasCameraPerm) {
                        Button(
                            onClick = { permLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = DokonColors.BrandRose)
                        ) {
                            Text("Ruxsat berish")
                        }
                    }
                    OutlinedButton(
                        onClick = { onCaptured(null) },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                    ) {
                        Text("Demo isbot rasmini tasdiqlash", color = Color.White)
                    }
                }
            }

            // Top close bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, contentDescription = "Yopish", tint = Color.White)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "Yangilangan rastani suratga oling",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.size(44.dp))
            }

            // Bottom shutter button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(3.dp, DokonColors.BrandRose, CircleShape)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(enabled = !isTaking) {
                        val cap = imageCapture
                        if (cap != null) {
                            isTaking = true
                            val file = File(context.cacheDir, "dokontop_proof_${System.currentTimeMillis()}.jpg")
                            val opts = ImageCapture.OutputFileOptions.Builder(file).build()
                            cap.takePicture(
                                opts,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        isTaking = false
                                        onCaptured(file.absolutePath)
                                    }

                                    override fun onError(exc: ImageCaptureException) {
                                        isTaking = false
                                        onCaptured(null)
                                    }
                                }
                            )
                        } else {
                            onCaptured(null)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isTaking) {
                    CircularProgressIndicator(
                        color = DokonColors.BrandRose,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = "Suratga olish", tint = DokonColors.JetBlack)
                }
            }
        }
    }
}

@Composable
private fun BeforeAfterComparisonDialog(
    alert: QualityAlert,
    onDismiss: () -> Unit
) {
    val wasIn24h = alert.status == AlertStatus.RESOLVED_IN_24H
    val durationHours = alert.resolvedEpochSec?.let {
        ((it - alert.createdEpochSec).coerceAtLeast(1800L) / 3600.0)
    } ?: 3.2

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = DokonColors.CardSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Oldin → Keyin isboti",
                            style = MaterialTheme.typography.titleLarge,
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = alert.productName,
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Yopish")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProofPhotoCard(
                        visualType = alert.visualType,
                        label = "Oldin (Xaridor)",
                        isAfter = false,
                        photoPath = alert.shopperPhotoPath,
                        size = 128.dp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = DokonColors.QualityGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    ProofPhotoCard(
                        visualType = alert.visualType,
                        label = "Keyin (Isbot ✓)",
                        isAfter = true,
                        photoPath = alert.ownerProofPhotoPath,
                        size = 128.dp,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = if (wasIn24h) "Reyting ta'siri: 0.0 ✓" else "Reyting ta'siri: -0.4",
                        backgroundColor = if (wasIn24h) DokonColors.QualityGreenSoft else DokonColors.WarningAmberSoft,
                        contentColor = if (wasIn24h) DokonColors.QualityGreenDark else DokonColors.WarningAmberDark
                    )
                    StatusPill(
                        text = "Reaksiya: ${formatRating(durationHours)} soat",
                        backgroundColor = DokonColors.SubtleSurface,
                        contentColor = DokonColors.JetBlack
                    )
                }

                if (!alert.ownerExplanation.isNullOrBlank()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DokonColors.SubtleSurface)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Do'kon egasining rasmiy izohi:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = alert.ownerExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextPrimary
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = DokonColors.JetBlack),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text("Yopish", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
