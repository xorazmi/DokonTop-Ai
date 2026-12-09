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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
    val ratingText = "★ ${formatRating(metric.effectiveQualityRating)}"
    val (bg, fg) = when (tier) {
        StoreTier.GREEN -> DokonColors.QualityGreenSoft to DokonColors.QualityGreenDark
        StoreTier.AMBER -> DokonColors.WarningAmberSoft to DokonColors.WarningAmberDark
        StoreTier.RED -> DokonColors.DangerRedSoft to DokonColors.DangerRedDark
    }
    return MapLensVisual(
        tier = tier,
        isNeutral = false,
        pinBadgeText = if (metric.overdueAlertsCount > 0) "Shikoyat · ${formatRating(metric.effectiveQualityRating)}" else ratingText,
        cardLabelText = if (metric.overdueAlertsCount > 0) "$ratingText · Shikoyat" else "Sifat $ratingText",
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
        cardLabelText = "Narx: $label",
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SmartMapFiltersBottomSheet(
    radiusMeters: Int,
    selectedStoreTypes: Set<String>,
    activeLens: MapLens,
    activeMapFilter: MapFilter,
    isFetchingNearby: Boolean,
    onSelectRadius: (Int) -> Unit,
    onToggleStoreType: (String) -> Unit,
    onClearStoreTypes: () -> Unit,
    onSelectLens: (MapLens) -> Unit,
    onSelectMapFilter: (MapFilter) -> Unit,
    onRefreshNearby: () -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val radiusOptions = listOf(500, 1000, 2000, 5000)
    val hasCustomFilters = radiusMeters != 1000 ||
        selectedStoreTypes.isNotEmpty() ||
        activeLens != MapLens.QUALITY ||
        activeMapFilter != MapFilter.BARCHASI

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DokonColors.CardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .testTag("map_filters_bottom_sheet"),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Filtrlar va ko'rinish",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                if (hasCustomFilters) {
                    TextButton(
                        onClick = onResetAll,
                        modifier = Modifier.testTag("map_filters_reset_button")
                    ) {
                        Text(
                            text = "Tozalash",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.BrandRose
                        )
                    }
                }
            }

            // 1. Radius section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Radius",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    radiusOptions.forEach { meters ->
                        val selected = radiusMeters == meters
                        FilterSheetPill(
                            label = formatRadiusLabel(meters),
                            selected = selected,
                            selectedColor = DokonColors.JetBlack,
                            onClick = { onSelectRadius(meters) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_radius_$meters")
                        )
                    }
                }
            }

            HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.7f))

            // 2. Do'kon turi section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Do'kon turi",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterSheetPill(
                        label = "Barchasi",
                        selected = selectedStoreTypes.isEmpty(),
                        selectedColor = DokonColors.JetBlack,
                        onClick = onClearStoreTypes,
                        modifier = Modifier.testTag("sheet_store_type_all")
                    )
                    StoreType.entries.forEach { type ->
                        val label = if (type == StoreType.SMALL_SHOP) "Kichik do'kon" else type.labelUz
                        FilterSheetPill(
                            label = label,
                            selected = type.code in selectedStoreTypes,
                            selectedColor = DokonColors.JetBlack,
                            onClick = { onToggleStoreType(type.code) },
                            modifier = Modifier.testTag("sheet_store_type_${type.code}")
                        )
                    }
                }
            }

            HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.7f))

            // 3. Ko'rinish linzasi section
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Ko'rinish linzasi",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = activeLens.subtitleUz,
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MapLens.entries.forEach { lens ->
                        FilterSheetPill(
                            label = lens.titleUz,
                            selected = activeLens == lens,
                            selectedColor = DokonColors.BrandRose,
                            onClick = { onSelectLens(lens) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_lens_${lens.name.lowercase()}")
                        )
                    }
                }
            }

            HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.7f))

            // Compact quick-mode toggles (preserving Yaroqli chegirma & Mening savatim cleanly)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val dealActive = activeMapFilter == MapFilter.YAROQLI_CHEGIRMA
                Surface(
                    onClick = {
                        onSelectMapFilter(if (dealActive) MapFilter.BARCHASI else MapFilter.YAROQLI_CHEGIRMA)
                    },
                    shape = CircleShape,
                    color = if (dealActive) DokonColors.BrandRose else DokonColors.CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (dealActive) DokonColors.BrandRose else DokonColors.CardBorder
                    ),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("map_filter_yaroqli_chegirma")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (dealActive) Color.White else DokonColors.BrandRose,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Yaroqli chegirma",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (dealActive) Color.White else DokonColors.TextPrimary
                        )
                    }
                }

                val cartActive = activeMapFilter == MapFilter.MENING_SAVATIM
                Surface(
                    onClick = {
                        onSelectMapFilter(if (cartActive) MapFilter.BARCHASI else MapFilter.MENING_SAVATIM)
                    },
                    shape = CircleShape,
                    color = if (cartActive) DokonColors.JetBlack else DokonColors.CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (cartActive) DokonColors.JetBlack else DokonColors.CardBorder
                    ),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("map_filter_mening_savatim")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = if (cartActive) Color.White else DokonColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Mening savatim",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (cartActive) Color.White else DokonColors.TextPrimary
                        )
                    }
                }
            }

            // Bottom Actions: Refresh nearby + Apply
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onRefreshNearby()
                        onDismiss()
                    },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("map_nearby_stores_button")
                ) {
                    if (isFetchingNearby) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = DokonColors.TextPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = DokonColors.TextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hududni yangilash",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.JetBlack,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("map_filters_apply_button")
                ) {
                    Text(
                        text = "Ko'rsatish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterSheetPill(
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) selectedColor else DokonColors.CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) selectedColor else DokonColors.CardBorder
        ),
        modifier = modifier.height(40.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else DokonColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
                        Color(0xFFF4F4F5),
                        Color(0xFFE4E4E7)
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
                            color = DokonColors.TextSecondary,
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
    Icon(
        imageVector = Icons.Rounded.Storefront,
        contentDescription = null,
        tint = DokonColors.TextTertiary,
        modifier = Modifier.size(24.dp)
    )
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
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DokonColors.CardSurface,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, DokonColors.CardBorder.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_cluster_bottom_strip")
    ) {
        Column(
            modifier = Modifier.padding(top = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bir binodagi do'konlar (${clusterStores.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("map_cluster_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yopish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(clusterStores, key = { it.store.id }) { metric ->
                    Surface(
                        onClick = { onSelectStoreFromCluster(metric) },
                        shape = RoundedCornerShape(18.dp),
                        color = DokonColors.CardSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier
                            .width(168.dp)
                            .testTag("cluster_store_card_${metric.store.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            StorefrontThumb(
                                photoUrl = metric.store.effectiveStorefrontPhotoUrl,
                                contentDescription = "${metric.store.name} viveskasi",
                                width = 148.dp,
                                height = 90.dp,
                                cornerRadius = 12.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = metric.store.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "★ ${formatRating(metric.effectiveQualityRating)} · ${metric.store.storeType}",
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
    activeLens: MapLens,
    cheapestBasketPrice: Int,
    activeMapFilter: MapFilter,
    onOpenStoreProfile: () -> Unit,
    onReportIssue: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLensVisual = resolveLensVisual(activeLens, metric, cheapestBasketPrice)
    val hasOverdue = storeAlerts.any { it.status == AlertStatus.PUBLIC_OVERDUE }

    val statusLineText = when {
        hasOverdue -> "${metric.overdueAlertsCount} ta ochiq shikoyat bor"
        activeMapFilter == MapFilter.MENING_SAVATIM -> "Savatingiz: ${formatSom(metric.cartTotalUzs)} · ${metric.store.storeType}"
        activeDeals.isNotEmpty() -> "${metric.store.storeType} · ${activeDeals.size} ta chegirma (-${activeDeals.maxOf { it.discountPercent }}%)"
        else -> "${metric.store.storeType} · ${activeLensVisual.cardLabelText}"
    }
    val statusLineColor = when {
        hasOverdue -> DokonColors.DangerRedDark
        activeDeals.isNotEmpty() -> DokonColors.BrandRose
        else -> DokonColors.TextSecondary
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = DokonColors.CardSurface,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, DokonColors.CardBorder.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_store_preview_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StorefrontThumb(
                    photoUrl = metric.store.effectiveStorefrontPhotoUrl,
                    contentDescription = "${metric.store.fullTitle} rasmi",
                    width = 72.dp,
                    height = 72.dp,
                    cornerRadius = 16.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = metric.store.fullTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("map_store_card_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Yopish",
                                tint = DokonColors.TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Single Hero Metric: ★ 4.8 · 180 m (+ verified checkmark if confirmed)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${formatRating(metric.effectiveQualityRating)} · ${formatDistance(metric.distanceMeters)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1
                        )
                        if (metric.store.isLocationVerified) {
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Joylashuv tasdiqlangan",
                                tint = DokonColors.QualityGreen,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Single concise status / lens line
                    Text(
                        text = statusLineText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (hasOverdue || activeDeals.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = statusLineColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Primary Pill + Compact Secondary Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenStoreProfile,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("open_store_profile_button")
                ) {
                    Text(
                        text = "Profil / Chegirmalar",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onReportIssue,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .weight(0.95f)
                        .height(48.dp)
                        .testTag("map_report_store_button")
                ) {
                    Text(
                        text = "Ariza yuborish",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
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

                Box(
                    modifier = Modifier.align(Alignment.Center),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (within100m) DokonColors.JetBlack.copy(alpha = 0.45f)
                                else DokonColors.DangerRed.copy(alpha = 0.55f)
                            )
                    )
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Eshik pini",
                        tint = if (within100m) DokonColors.BrandRose else DokonColors.DangerRed,
                        modifier = Modifier
                            .size(38.dp)
                            .offset(y = (-17).dp)
                    )
                }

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
