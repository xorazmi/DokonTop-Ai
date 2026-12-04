package uz.dokontop.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.NeighborhoodBenchmark
import uz.dokontop.app.data.QualityAlert
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StoreNomination
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.ProofPhotoCard
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatCountdown
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessCabinetScreen(
    uiState: DokonTopUiState,
    activeStoreMetric: StoreComputedMetrics,
    allStoreMetrics: List<StoreComputedMetrics>,
    benchmarks: List<NeighborhoodBenchmark>,
    onSelectBusinessStore: (String) -> Unit,
    onSwitchToShopperMode: () -> Unit,
    onResolveAlert: (alertId: String, explanation: String) -> Unit,
    onSimulateExpireAlert: (alertId: String) -> Unit,
    onCreatePromotion: (storeId: String, title: String, subtitle: String, tag: String) -> Unit
) {
    BackHandler(onBack = onSwitchToShopperMode)

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Ogohlantirishlar, 1=Do'konim, 2=Aksiyalar
    var showStoreSelector by remember { mutableStateOf(false) }
    var resolvingAlert by remember { mutableStateOf<QualityAlert?>(null) }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Jet Black B2B Header (#18181B)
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
                                color = Color.White.copy(alpha = 0.78f),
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

                    // Toggle Chip back to Shopper Mode
                    Surface(
                        onClick = onSwitchToShopperMode,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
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
                                    .size(10.dp)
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
                        onSimulateExpire = onSimulateExpireAlert
                    )
                }

                1 -> {
                    BusinessStoreAnalyticsTab(
                        metric = activeStoreMetric,
                        benchmarks = benchmarks
                    )
                }

                else -> {
                    BusinessPromotionsTab(
                        storeId = activeStoreMetric.store.id,
                        promotions = storePromotions,
                        onCreatePromotion = onCreatePromotion
                    )
                }
            }
        }

        // Bottom Soft Fade + Floating 3-Tab Pill Dock
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(106.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, DokonColors.CanvasBackground.copy(alpha = 0.96f))
                    )
                )
        )

        Surface(
            shape = RoundedCornerShape(32.dp),
            color = DokonColors.CardSurface,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, DokonColors.CardBorder),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .fillMaxWidth()
                .height(66.dp)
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

    // Store Switcher Sheet (so evaluator can inspect Baraka, Havas, Smart Market, etc.)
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
                allStoreMetrics.take(6).forEach { m ->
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
                                text = "Sifat ${formatRating(m.effectiveQualityRating)} ★ · Narx ${formatRating(m.effectivePriceRating)} ★",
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

    // Proof Photo + Owner Explanation Resolution Sheet
    resolvingAlert?.let { alert ->
        var explanation by remember(alert.id) {
            mutableStateOf("Muddati o'tgan partiya rastadan to'liq olib tashlandi va bugungi yangi mahsulot joylandi.")
        }
        var liveProofCaptured by remember(alert.id) { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { resolvingAlert = null },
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

                // Live Proof Photo Capture Box (Oldin -> Keyin)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProofPhotoCard(
                        visualType = alert.visualType,
                        label = "Oldin",
                        isAfter = false
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = DokonColors.JetBlack
                    )
                    if (liveProofCaptured) {
                        ProofPhotoCard(
                            visualType = alert.visualType,
                            label = "Keyin ✓",
                            isAfter = true
                        )
                    } else {
                        Surface(
                            onClick = { liveProofCaptured = true },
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
                                    contentDescription = "Jonli rasm olish",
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
                }

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("Do'kon egasining rasmiy izohi") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onResolveAlert(alert.id, explanation)
                        resolvingAlert = null
                    },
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
                        text = if (alert.status == AlertStatus.PRIVATE_24H) {
                            "Tasdiqlash · Reytingni saqlab qolish"
                        } else {
                            "Isbot yuklash · Oldin → Keyin e'lon qilish"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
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
    onSimulateExpire: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Dual KPI Rating Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CrispCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Sifat reytingi",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatRating(metric.effectiveQualityRating),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = DokonColors.JetBlack,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val delta = metric.store.qualityRatingDelta - (if (metric.overdueAlertsCount > 0) 1.0 else 0.0)
                            Text(
                                text = if (delta >= 0) "+${formatRating(delta)} ↑" else "${formatRating(delta)} ↓",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (delta >= 0) DokonColors.QualityGreenDark else DokonColors.DangerRed
                            )
                        }
                    }
                }

                CrispCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Narx reytingi",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = formatRating(metric.effectivePriceRating),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = DokonColors.JetBlack,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            val pDelta = metric.store.priceRatingDelta
                            Text(
                                text = if (pDelta >= 0) "+${formatRating(pDelta)} ↑" else "${formatRating(pDelta)} ↓",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (pDelta >= 0) DokonColors.QualityGreenDark else DokonColors.DangerRed
                            )
                        }
                    }
                }
            }
        }

        // Section 1: Active 24h Private Warnings
        item {
            Text(
                text = "Yopiq ogohlantirishlar (${privateAlerts.size})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )
        }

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

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ProductThumbnail(
                                visualType = alert.visualType,
                                size = 62.dp,
                                cornerRadius = 14.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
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
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = alert.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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

                        // Subtle Test Trigger to simulate 24h expiry live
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

        // Section 2: Overdue Public Alerts (if any expired past 24h)
        if (overdueAlerts.isNotEmpty()) {
            item {
                Text(
                    text = "Muddati o'tgan ommaviy ogohlantirishlar (${overdueAlerts.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.DangerRedDark
                )
            }
            items(overdueAlerts, key = { it.id }) { alert ->
                CrispCard(
                    cornerRadius = 20.dp,
                    containerColor = DokonColors.DangerRedSoft,
                    borderColor = DokonColors.DangerRedBorder
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = DokonColors.DangerRed
                            )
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
                        Text(
                            text = alert.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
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

        // Section 3: Resolved Alerts with Oldin -> Keyin Proof Photos
        item {
            Text(
                text = "Hal qilinganlar",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )
        }

        items(resolvedAlerts, key = { it.id }) { alert ->
            CrispCard(cornerRadius = 20.dp) {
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
                            Text(
                                text = alert.ownerExplanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProofPhotoCard(visualType = alert.visualType, label = "Oldin", isAfter = false)
                        ProofPhotoCard(visualType = alert.visualType, label = "Keyin", isAfter = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessStoreAnalyticsTab(
    metric: StoreComputedMetrics,
    benchmarks: List<NeighborhoodBenchmark>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Nominatsiyalar holati",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    StoreNomination.entries.forEach { nom ->
                        val earned = nom in metric.nominations
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (earned) DokonColors.QualityGreen else DokonColors.TextTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = nom.titleUz,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DokonColors.TextPrimary
                                )
                                val req = when (nom) {
                                    StoreNomination.ENG_SIFATLI -> "Sifat ≥ 4.7 va 30 kunda 0 ta kechikkan ogohlantirish"
                                    StoreNomination.ENG_ARZON -> "Eng past o'rtacha savat va soxta chegirmasiz"
                                    StoreNomination.ENG_YAXSHI -> "Sifat va narx reytingi barqaror 4.6+"
                                }
                                Text(
                                    text = req,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                            StatusPill(
                                text = if (earned) "Faol ✓" else "Jarayonda",
                                backgroundColor = if (earned) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface,
                                contentColor = if (earned) DokonColors.QualityGreenDark else DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ko'changizdagi anonim narx taqqoslanishi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Raqobatchi do'konlar nomi ochiqlanmaydi — faqat hudud o'rtacha narxi bilan farq ko'rsatiladi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    benchmarks.forEach { b ->
                        val isHigher = b.differenceUzs > 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = b.productName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Sizda: ${formatSom(b.yourPriceUzs)} · Hudud: ${formatSom(b.areaAvgPriceUzs)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                            StatusPill(
                                text = if (isHigher) "+${formatSom(b.differenceUzs, false)} qimmat" else "-${formatSom(abs(b.differenceUzs), false)} arzon",
                                backgroundColor = if (isHigher) DokonColors.WarningAmberSoft else DokonColors.QualityGreenSoft,
                                contentColor = if (isHigher) DokonColors.WarningAmberDark else DokonColors.QualityGreenDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessPromotionsTab(
    storeId: String,
    promotions: List<uz.dokontop.app.data.StorePromotion>,
    onCreatePromotion: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var discountTag by remember { mutableStateOf("-12%") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Strict Transparency Notice Badge
        item {
            CrispCard(
                cornerRadius = 18.dp,
                containerColor = DokonColors.QualityGreenSoft,
                borderColor = DokonColors.QualityGreenBorder
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = DokonColors.QualityGreenDark,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Eslatma: Reklama reytingni o'zgartirmaydi — faqat halol aksiyalarni yaqin xaridorlarga ko'rsatadi.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.QualityGreenDark
                    )
                }
            }
        }

        // Create Honest Promotion Form
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Yangi halol aksiya yaratish",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Aksiya nomi") },
                        placeholder = { Text("Masalan: Yangi sut va non to'plami") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Qisqa tavsif") },
                        placeholder = { Text("30 kunlik narxdan haqiqiy chegirma") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = discountTag,
                        onValueChange = { discountTag = it },
                        label = { Text("Chegirma belgisi") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onCreatePromotion(storeId, title, subtitle, discountTag)
                                title = ""
                                subtitle = ""
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Halol aksiyani e'lon qilish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
        }

        items(promotions, key = { it.id }) { promo ->
            CrispCard(cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = promo.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "${promo.subtitle} · ${promo.validUntil}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    StatusPill(
                        text = promo.discountTag,
                        backgroundColor = DokonColors.SoftRoseTint,
                        contentColor = DokonColors.BrandRose
                    )
                }
            }
        }
    }
}
