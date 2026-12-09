package uz.dokontop.app.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.SubcomposeAsyncImage
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.ExpiryDeal
import uz.dokontop.app.data.MapFilter
import uz.dokontop.app.data.MapLens
import uz.dokontop.app.data.QualityAlert
import uz.dokontop.app.data.Store
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StoreTier
import uz.dokontop.app.data.StoreType
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom
import kotlin.math.roundToInt

data class MapLensVisual(
    val tier: StoreTier,
    val isNeutral: Boolean,
    val pinBadgeText: String,
    val cardLabelText: String,
    val containerColor: Color,
    val contentColor: Color
)

fun resolveQualityLens(metric: StoreComputedMetrics): MapLensVisual {
    val tier = when {
        metric.overdueAlertsCount > 0 || metric.effectiveQualityRating < 3.5 -> StoreTier.RED
        metric.effectiveQualityRating >= 4.5 -> StoreTier.GREEN
        else -> StoreTier.AMBER
    }
    val ratingText = "${formatRating(metric.effectiveQualityRating)} ★"
    val (bg, fg) = when (tier) {
        StoreTier.GREEN -> DokonColors.QualityGreenSoft to DokonColors.QualityGreenDark
        StoreTier.AMBER -> DokonColors.WarningAmberSoft to DokonColors.WarningAmberDark
        StoreTier.RED -> DokonColors.DangerRedSoft to DokonColors.DangerRedDark
    }
    return MapLensVisual(
        tier = tier,
        isNeutral = false,
        pinBadgeText = if (metric.overdueAlertsCount > 0) "Shikoyat · ${formatRating(metric.effectiveQualityRating)}" else ratingText,
        cardLabelText = if (metric.overdueAlertsCount > 0) "$ratingText · Shikoyat" else ratingText,
        containerColor = bg,
        contentColor = fg
    )
}

fun resolvePriceLens(metric: StoreComputedMetrics, cheapestBasketPrice: Int): MapLensVisual {
    val tier = when {
        metric.store.hasFakeDiscountFlag -> StoreTier.RED
        metric.effectivePriceRating >= 4.5 || metric.cartTotalUzs <= cheapestBasketPrice + 5_000 -> StoreTier.GREEN
        metric.effectivePriceRating >= 3.5 || metric.cartTotalUzs <= cheapestBasketPrice + 18_000 -> StoreTier.AMBER
        else -> StoreTier.RED
    }
    val label = when (tier) {
        StoreTier.GREEN -> "Arzon"
        StoreTier.AMBER -> "O'rtacha"
        StoreTier.RED -> "Qimmat"
    }
    val (bg, fg) = when (tier) {
        StoreTier.GREEN -> DokonColors.QualityGreenSoft to DokonColors.QualityGreenDark
        StoreTier.AMBER -> DokonColors.WarningAmberSoft to DokonColors.WarningAmberDark
        StoreTier.RED -> DokonColors.DangerRedSoft to DokonColors.DangerRedDark
    }
    return MapLensVisual(
        tier = tier,
        isNeutral = false,
        pinBadgeText = label,
        cardLabelText = "$label · ${formatRating(metric.effectivePriceRating)} ★",
        containerColor = bg,
        contentColor = fg
    )
}

fun resolveCommunicationLens(store: Store): MapLensVisual {
    val isConnected = store.isOwnerVerified || store.isFromSupabase || store.fastControlCount >= 5
    if (!isConnected) {
        return MapLensVisual(
            tier = StoreTier.AMBER,
            isNeutral = true,
            pinBadgeText = "Ulanmagan",
            cardLabelText = "Ulanmagan",
            containerColor = DokonColors.SubtleSurface,
            contentColor = DokonColors.TextSecondary
        )
    }

    val responseHours = store.avgResponseHours.roundToInt().coerceAtLeast(1)
    return when {
        store.avgResponseHours > 0.0 && store.avgResponseHours <= 3.0 -> {
            MapLensVisual(
                tier = StoreTier.GREEN,
                isNeutral = false,
                pinBadgeText = "Tez javob · ${responseHours}s",
                cardLabelText = "Tez javob · $responseHours soat",
                containerColor = DokonColors.QualityGreenSoft,
                contentColor = DokonColors.QualityGreenDark
            )
        }
        store.isOwnerVerified || store.fastControlCount >= 3 -> {
            MapLensVisual(
                tier = StoreTier.GREEN,
                isNeutral = false,
                pinBadgeText = "Faol hamkor ✓",
                cardLabelText = "Faol hamkor ✓",
                containerColor = DokonColors.QualityGreenSoft,
                contentColor = DokonColors.QualityGreenDark
            )
        }
        else -> {
            MapLensVisual(
                tier = StoreTier.AMBER,
                isNeutral = false,
                pinBadgeText = "${responseHours}s javob",
                cardLabelText = "Javob · $responseHours soat",
                containerColor = DokonColors.WarningAmberSoft,
                contentColor = DokonColors.WarningAmberDark
            )
        }
    }
}

fun resolveLensVisual(
    lens: MapLens,
    metric: StoreComputedMetrics,
    cheapestBasketPrice: Int
): MapLensVisual = when (lens) {
    MapLens.QUALITY -> resolveQualityLens(metric)
    MapLens.PRICE -> resolvePriceLens(metric, cheapestBasketPrice)
    MapLens.COMMUNICATION -> resolveCommunicationLens(metric.store)
}

fun formatRadiusLabel(radiusMeters: Int): String = when {
    radiusMeters < 1000 -> "$radiusMeters m"
    radiusMeters % 1000 == 0 -> "${radiusMeters / 1000} km"
    else -> "${radiusMeters / 1000.0} km"
}

@Composable
fun SmartMapTopFilterBar(
    radiusMeters: Int,
    selectedStoreTypes: Set<String>,
    activeLens: MapLens,
    onSelectRadius: (Int) -> Unit,
    onToggleStoreType: (String) -> Unit,
    onClearStoreTypes: () -> Unit,
    onSelectLens: (MapLens) -> Unit,
    modifier: Modifier = Modifier
) {
    var showRadiusMenu by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    var showLensMenu by remember { mutableStateOf(false) }

    val radiusOptions = listOf(500, 1000, 2000, 5000)

    val typeButtonLabel = when {
        selectedStoreTypes.isEmpty() -> "Do'kon turi"
        selectedStoreTypes.size == 1 -> StoreType.fromCodeOrLabel(selectedStoreTypes.first()).shortLabelUz
        else -> "${selectedStoreTypes.size} ta tur"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Radius dropdown button
        Box(modifier = Modifier.weight(1f)) {
            FilterDropdownChip(
                label = formatRadiusLabel(radiusMeters),
                icon = Icons.Rounded.Radar,
                isActive = true,
                accentColor = DokonColors.BrandRose,
                onClick = { showRadiusMenu = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_dropdown_radius")
            )
            DropdownMenu(
                expanded = showRadiusMenu,
                onDismissRequest = { showRadiusMenu = false },
                containerColor = DokonColors.CardSurface
            ) {
                radiusOptions.forEach { meters ->
                    val selected = radiusMeters == meters
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = formatRadiusLabel(meters),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) DokonColors.BrandRose else DokonColors.TextPrimary
                            )
                        },
                        trailingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = DokonColors.BrandRose,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            onSelectRadius(meters)
                            showRadiusMenu = false
                        }
                    )
                }
            }
        }

        // 2. Do'kon turi dropdown button
        Box(modifier = Modifier.weight(1.15f)) {
            FilterDropdownChip(
                label = typeButtonLabel,
                icon = Icons.Rounded.Tune,
                isActive = selectedStoreTypes.isNotEmpty(),
                accentColor = DokonColors.JetBlack,
                onClick = { showTypeMenu = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_dropdown_store_type")
            )
            DropdownMenu(
                expanded = showTypeMenu,
                onDismissRequest = { showTypeMenu = false },
                containerColor = DokonColors.CardSurface
            ) {
                val allSelected = selectedStoreTypes.isEmpty()
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Barchasi",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (allSelected) DokonColors.BrandRose else DokonColors.TextPrimary
                        )
                    },
                    trailingIcon = if (allSelected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    onClick = {
                        onClearStoreTypes()
                        showTypeMenu = false
                    }
                )
                HorizontalDivider(color = DokonColors.CardBorder)
                StoreType.entries.forEach { type ->
                    val selected = type.code in selectedStoreTypes
                    val displayLabel = if (type == StoreType.SMALL_SHOP) {
                        "Kichik do'kon (Mahalla do'koni)"
                    } else {
                        type.labelUz
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) DokonColors.JetBlack else DokonColors.TextPrimary
                            )
                        },
                        trailingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = DokonColors.JetBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            onToggleStoreType(type.code)
                            showTypeMenu = false
                        }
                    )
                }
            }
        }

        // 3. Ko'rinish (Lens) dropdown button
        Box(modifier = Modifier.weight(1f)) {
            FilterDropdownChip(
                label = activeLens.titleUz,
                icon = Icons.Rounded.Visibility,
                isActive = true,
                accentColor = DokonColors.JetBlack,
                onClick = { showLensMenu = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_dropdown_lens")
            )
            DropdownMenu(
                expanded = showLensMenu,
                onDismissRequest = { showLensMenu = false },
                containerColor = DokonColors.CardSurface
            ) {
                MapLens.entries.forEach { lens ->
                    val selected = activeLens == lens
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = lens.titleUz,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (selected) DokonColors.BrandRose else DokonColors.TextPrimary
                                )
                                Text(
                                    text = lens.subtitleUz,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        trailingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = DokonColors.BrandRose,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else null,
                        onClick = {
                            onSelectLens(lens)
                            showLensMenu = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    icon: ImageVector,
    isActive: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) DokonColors.CardSurface else DokonColors.CardSurface.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = if (isActive) 1.2.dp else 1.dp,
            color = if (isActive) accentColor.copy(alpha = 0.45f) else DokonColors.CardBorder
        ),
        modifier = modifier.height(40.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) accentColor else DokonColors.TextSecondary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = DokonColors.TextSecondary,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
fun StorefrontThumb(
    photoUrl: String?,
    contentDescription: String,
    width: Dp,
    height: Dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        DokonColors.SubtleSurface,
                        DokonColors.SoftRoseTint
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!photoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = photoUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = DokonColors.BrandRose,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                error = {
                    StorefrontPlaceholderContent()
                }
            )
        } else {
            StorefrontPlaceholderContent()
        }
    }
}

@Composable
private fun StorefrontPlaceholderContent() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Storefront,
            contentDescription = null,
            tint = DokonColors.BrandRose.copy(alpha = 0.72f),
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun BuildingClusterBottomStrip(
    clusterStores: List<StoreComputedMetrics>,
    activeLens: MapLens,
    cheapestBasketPrice: Int,
    onSelectStoreFromCluster: (StoreComputedMetrics) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    CrispCard(
        cornerRadius = 22.dp,
        elevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_cluster_bottom_strip")
    ) {
        Column(
            modifier = Modifier.padding(top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bir binodagi do'konlar (${clusterStores.size} ta)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Yonma-yon do'konlardan birini tanlang",
                        style = MaterialTheme.typography.labelSmall,
                        color = DokonColors.TextSecondary,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("map_cluster_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yopish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(clusterStores, key = { it.store.id }) { metric ->
                    val lensVisual = resolveLensVisual(activeLens, metric, cheapestBasketPrice)
                    Surface(
                        onClick = { onSelectStoreFromCluster(metric) },
                        shape = RoundedCornerShape(16.dp),
                        color = DokonColors.CanvasBackground,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier
                            .width(172.dp)
                            .testTag("cluster_store_card_${metric.store.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(9.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                StorefrontThumb(
                                    photoUrl = metric.store.effectiveStorefrontPhotoUrl,
                                    contentDescription = "${metric.store.name} viveskasi",
                                    width = 154.dp,
                                    height = 88.dp,
                                    cornerRadius = 12.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = lensVisual.containerColor.copy(alpha = 0.95f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = lensVisual.pinBadgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = lensVisual.contentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = metric.store.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${metric.store.storeType} · ${formatDistance(metric.distanceMeters)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartMapBottomStoreCard(
    metric: StoreComputedMetrics,
    storeAlerts: List<QualityAlert>,
    activeDeals: List<ExpiryDeal>,
    cheapestBasketPrice: Int,
    activeMapFilter: MapFilter,
    onOpenStoreProfile: () -> Unit,
    onReportIssue: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val qualityLens = resolveQualityLens(metric)
    val priceLens = resolvePriceLens(metric, cheapestBasketPrice)
    val commLens = resolveCommunicationLens(metric.store)
    val hasOverdue = storeAlerts.any { it.status == AlertStatus.PUBLIC_OVERDUE }
    val hasResolved24h = storeAlerts.any { it.status == AlertStatus.RESOLVED_IN_24H }

    CrispCard(
        cornerRadius = 22.dp,
        elevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_store_preview_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header: Storefront Photo + Name / Type / Distance + Dismiss
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StorefrontThumb(
                    photoUrl = metric.store.effectiveStorefrontPhotoUrl,
                    contentDescription = "${metric.store.fullTitle} rasmi",
                    width = 66.dp,
                    height = 66.dp,
                    cornerRadius = 14.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = metric.store.fullTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (metric.store.isLocationVerified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Joylashuv tasdiqlangan",
                                tint = DokonColors.QualityGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = metric.store.storeType,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = DokonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.labelMedium,
                            color = DokonColors.TextTertiary
                        )
                        Surface(
                            shape = CircleShape,
                            color = DokonColors.SubtleSurface
                        ) {
                            Text(
                                text = formatDistance(metric.distanceMeters),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (activeMapFilter == MapFilter.MENING_SAVATIM) {
                        Text(
                            text = "Savatingiz: ${formatSom(metric.cartTotalUzs)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.BrandRose,
                            maxLines = 1
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("map_store_card_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yopish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 3 Metrics Row: Sifat | Narx | Muloqot/Faollik
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StoreMetricLensTile(
                    title = "Sifat",
                    value = qualityLens.cardLabelText,
                    icon = Icons.Rounded.Star,
                    containerColor = qualityLens.containerColor,
                    contentColor = qualityLens.contentColor,
                    modifier = Modifier.weight(1f)
                )
                StoreMetricLensTile(
                    title = "Narx",
                    value = priceLens.cardLabelText,
                    icon = Icons.Rounded.Payments,
                    containerColor = priceLens.containerColor,
                    contentColor = priceLens.contentColor,
                    modifier = Modifier.weight(1f)
                )
                StoreMetricLensTile(
                    title = "Muloqot",
                    value = commLens.cardLabelText,
                    icon = Icons.Rounded.Forum,
                    containerColor = commLens.containerColor,
                    contentColor = commLens.contentColor,
                    modifier = Modifier.weight(1.15f)
                )
            }

            // Compact trust/deal status strip
            if (hasOverdue) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DokonColors.DangerRedSoft)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = DokonColors.DangerRed,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${metric.overdueAlertsCount} ta hal qilinmagan muddati o'tgan shikoyat",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.DangerRedDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else if (activeDeals.isNotEmpty()) {
                val maxPct = activeDeals.maxOf { it.discountPercent }
                Surface(
                    onClick = onOpenStoreProfile,
                    shape = RoundedCornerShape(10.dp),
                    color = DokonColors.SoftRoseTint,
                    border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_preview_expiry_strip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${activeDeals.size} ta yaroqli chegirma (-$maxPct% gacha)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.BrandRose,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Ko'rish →",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.BrandRose
                        )
                    }
                }
            } else if (hasResolved24h) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DokonColors.QualityGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Oxirgi shikoyat 24 soatda hal qilingan ✓",
                        style = MaterialTheme.typography.labelSmall,
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2 Action Buttons: "Profil / Chegirmalar" + "Ariza yuborish"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenStoreProfile,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("open_store_profile_button")
                ) {
                    Text(
                        text = "Profil / Chegirmalar",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onReportIssue,
                    shape = CircleShape,
                    border = BorderStroke(1.2.dp, DokonColors.JetBlack.copy(alpha = 0.35f)),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("map_report_store_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReportProblem,
                        contentDescription = null,
                        tint = DokonColors.JetBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Ariza yuborish",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.JetBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreMetricLensTile(
    title: String,
    value: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
fun EntrancePinPickerMap(
    userLat: Double,
    userLng: Double,
    entranceLat: Double,
    entranceLng: Double,
    distMeters: Int,
    within100m: Boolean,
    enabled: Boolean,
    onEntranceMoved: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pickerMapRef by remember { mutableStateOf<MapView?>(null) }

    remember(context) {
        Configuration.getInstance().userAgentValue = context.packageName
        true
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Kirish eshigini belgilang (xaritani suring)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = if (within100m) DokonColors.QualityGreenSoft else DokonColors.DangerRedSoft
            ) {
                Text(
                    text = if (within100m) "$distMeters m ✓" else "$distMeters m > 100 m",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (within100m) DokonColors.QualityGreenDark else DokonColors.DangerRedDark,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DokonColors.SubtleSurface,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (within100m) DokonColors.QualityGreenBorder else DokonColors.DangerRed
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
                .testTag("add_store_drag_to_pin_map")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = { ctx ->
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            maxZoomLevel = 21.0
                            minZoomLevel = 16.0
                            controller.setZoom(19.5)
                            controller.setCenter(GeoPoint(entranceLat, entranceLng))

                            // Prevent parent scrollable dialog from stealing vertical map pan gestures
                            setOnTouchListener { v, event ->
                                if (!enabled) return@setOnTouchListener true
                                when (event.actionMasked) {
                                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                                        v.parent?.requestDisallowInterceptTouchEvent(true)
                                    }
                                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                        v.parent?.requestDisallowInterceptTouchEvent(false)
                                    }
                                }
                                false
                            }

                            addMapListener(object : MapListener {
                                override fun onScroll(event: ScrollEvent?): Boolean {
                                    val c = mapCenter
                                    onEntranceMoved(c.latitude, c.longitude)
                                    return false
                                }

                                override fun onZoom(event: ZoomEvent?): Boolean {
                                    val c = mapCenter
                                    onEntranceMoved(c.latitude, c.longitude)
                                    return false
                                }
                            })

                            pickerMapRef = this
                        }
                    },
                    update = { mapView ->
                        mapView.overlays.clear()
                        val density = context.resources.displayMetrics.density
                        val userGeo = GeoPoint(userLat, userLng)

                        // 100m safety boundary circle around user GPS
                        val boundaryCircle = Polygon(mapView).apply {
                            points = Polygon.pointsAsCircle(userGeo, 100.0)
                            fillPaint.color = android.graphics.Color.parseColor("#1410B981")
                            outlinePaint.color = android.graphics.Color.parseColor("#AA10B981")
                            outlinePaint.strokeWidth = 2.0f * density
                            outlinePaint.pathEffect = DashPathEffect(
                                floatArrayOf(8f * density, 6f * density),
                                0f
                            )
                            setOnClickListener { _, _, _ -> false }
                        }
                        mapView.overlays.add(boundaryCircle)

                        // Current GPS dot
                        val gpsDot = Marker(mapView).apply {
                            position = userGeo
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            title = "Sizning GPS nuqtangiz"
                            icon = createPickerGpsDotDrawable(context)
                        }
                        mapView.overlays.add(gpsDot)
                        mapView.invalidate()
                    },
                    modifier = Modifier.fillMaxSize()
                )

                DisposableEffect(Unit) {
                    onDispose {
                        pickerMapRef?.onDetach()
                        pickerMapRef = null
                    }
                }

                // Fixed Center Entrance Pin (tip points directly at exact center pixel)
                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    // Ground target dot at exact center
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (within100m) DokonColors.JetBlack.copy(alpha = 0.45f)
                                else DokonColors.DangerRed.copy(alpha = 0.55f)
                            )
                    )
                    // Pin icon anchored so its bottom tip lands on the center dot
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Eshik pini",
                        tint = if (within100m) DokonColors.BrandRose else DokonColors.DangerRed,
                        modifier = Modifier
                            .size(38.dp)
                            .offset(y = (-17).dp)
                    )
                }

                // Recenter to GPS button
                Surface(
                    onClick = {
                        if (enabled) {
                            pickerMapRef?.controller?.setZoom(19.5)
                            pickerMapRef?.controller?.animateTo(GeoPoint(userLat, userLng))
                            onEntranceMoved(userLat, userLng)
                        }
                    },
                    shape = CircleShape,
                    color = DokonColors.CardSurface.copy(alpha = 0.95f),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(36.dp)
                        .testTag("add_store_pin_recenter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "GPS nuqtaga qaytarish",
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Bottom live entrance hint pill
                Surface(
                    shape = CircleShape,
                    color = if (within100m) DokonColors.JetBlack.copy(alpha = 0.84f) else DokonColors.DangerRed,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = if (within100m) {
                            "Eshik pini · ${"%.5f".format(entranceLat)}, ${"%.5f".format(entranceLng)}"
                        } else {
                            "100 m dan uzoq! Pinni yaqinroq suring"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

private fun createPickerGpsDotDrawable(context: android.content.Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (22f * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val c = size / 2f

    canvas.drawCircle(
        c, c, c,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#3310B981") }
    )
    canvas.drawCircle(
        c, c, 6.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    )
    canvas.drawCircle(
        c, c, 4.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#10B981") }
    )
    return BitmapDrawable(context.resources, bitmap)
}
