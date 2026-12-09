package uz.dokontop.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.media.ExifInterface
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.MapFilter
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StoreNomination
import uz.dokontop.app.data.StoreTier
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.OfflineCacheStrip
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatShortSom
import uz.dokontop.app.ui.theme.formatSom

@Composable
fun SmartMapScreen(
    uiState: DokonTopUiState,
    storeMetrics: List<StoreComputedMetrics>,
    onSelectFilter: (MapFilter) -> Unit,
    onSelectStore: (String?) -> Unit,
    onOpenStoreProfile: (String) -> Unit,
    onLocationDetected: (Double, Double, Boolean) -> Unit,
    onRefreshNearbyStores: (Double, Double) -> Unit,
    onSelectRadius: (Int) -> Unit = {},
    onToggleStoreType: (String) -> Unit = {},
    onClearStoreTypes: () -> Unit = {},
    onSubmitNewStore: (
        name: String,
        storeTypeCode: String,
        lat: Double,
        lng: Double,
        address: String,
        landmark: String,
        photoBytes: ByteArray,
        onProgressStage: (String) -> Unit,
        onResult: (Boolean, String) -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var isListMode by remember { mutableStateOf(false) }
    var activeClusterStores by remember { mutableStateOf<List<StoreComputedMetrics>>(emptyList()) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var showAddStoreDialog by remember { mutableStateOf(false) }
    var addStoreTargetLat by remember { mutableStateOf(uiState.userLat) }
    var addStoreTargetLng by remember { mutableStateOf(uiState.userLng) }

    remember(context) {
        Configuration.getInstance().userAgentValue = context.packageName
        true
    }

    val fetchLocation = remember(context) {
        {
            val hasFine = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (hasFine || hasCoarse) {
                try {
                    val fused = LocationServices.getFusedLocationProviderClient(context)
                    fused.lastLocation.addOnSuccessListener { loc ->
                        if (loc != null && loc.latitude in 37.0..46.0 && loc.longitude in 55.0..74.0) {
                            onLocationDetected(loc.latitude, loc.longitude, true)
                            mapViewRef?.controller?.setZoom(15.8)
                            mapViewRef?.controller?.animateTo(GeoPoint(loc.latitude, loc.longitude))
                        } else {
                            mapViewRef?.controller?.setZoom(15.2)
                            mapViewRef?.controller?.animateTo(GeoPoint(uiState.userLat, uiState.userLng))
                        }
                    }
                } catch (_: SecurityException) {
                    mapViewRef?.controller?.setZoom(15.2)
                    mapViewRef?.controller?.animateTo(GeoPoint(uiState.userLat, uiState.userLng))
                }
            }
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLocation()
        } else {
            mapViewRef?.controller?.setZoom(15.2)
            mapViewRef?.controller?.animateTo(GeoPoint(uiState.userLat, uiState.userLng))
        }
    }

    LaunchedEffect(Unit) {
        fetchLocation()
    }

    val activeDealsByStore = remember(uiState.expiryDeals) {
        uiState.expiryDeals
            .filter { it.isActive && it.remainingQty > 0 }
            .groupBy { it.storeId }
    }

    val filteredStores = remember(
        storeMetrics,
        uiState.activeMapFilter,
        uiState.mapRadiusMeters,
        uiState.selectedStoreTypes,
        searchQuery,
        activeDealsByStore
    ) {
        fun normalizeUz(text: String): String =
            text.trim().lowercase().replace(Regex("['’‘ʻʼ`]"), "")

        val normQuery = normalizeUz(searchQuery)
        val isGenericStoreQuery = normQuery in setOf("market", "dokon", "dukon", "magazin")

        val inRadius = storeMetrics.filter { it.distanceMeters <= uiState.mapRadiusMeters }
            .ifEmpty { storeMetrics }

        val byType = if (uiState.selectedStoreTypes.isEmpty()) {
            inRadius
        } else {
            inRadius.filter { it.store.normalizedTypeCode in uiState.selectedStoreTypes }
        }

        val byQuery = if (normQuery.isEmpty() || isGenericStoreQuery) {
            byType
        } else {
            byType.filter {
                normalizeUz(it.store.name).contains(normQuery) ||
                    normalizeUz(it.store.branch).contains(normQuery) ||
                    normalizeUz(it.store.address).contains(normQuery) ||
                    normalizeUz(it.store.landmark).contains(normQuery) ||
                    normalizeUz(it.store.district).contains(normQuery) ||
                    normalizeUz(it.store.storeType).contains(normQuery)
            }
        }

        when (uiState.activeMapFilter) {
            MapFilter.BARCHASI -> byQuery
            MapFilter.YAROQLI_CHEGIRMA -> {
                val withDeals = byQuery.filter { activeDealsByStore.containsKey(it.store.id) }
                if (withDeals.isNotEmpty()) {
                    withDeals.sortedByDescending { m ->
                        activeDealsByStore[m.store.id]?.maxOfOrNull { it.discountPercent } ?: 0
                    }
                } else byQuery
            }
            MapFilter.ENG_SIFATLI -> byQuery.sortedByDescending { it.effectiveQualityRating }
            MapFilter.ENG_ARZON -> byQuery.sortedBy { it.cartTotalUzs }
            MapFilter.ENG_YAXSHI -> byQuery.sortedByDescending { it.effectiveQualityRating + it.effectivePriceRating }
            MapFilter.MENING_SAVATIM -> byQuery.sortedBy { it.cartTotalUzs }
        }
    }

    val cheapestBasketPrice = remember(storeMetrics) {
        storeMetrics.minOfOrNull { it.cartTotalUzs } ?: 152_400
    }

    val selectedMetric = remember(filteredStores, uiState.selectedMapStoreId) {
        filteredStores.firstOrNull { it.store.id == uiState.selectedMapStoreId }
            ?: filteredStores.firstOrNull()
    }

    val storeClusters = remember(filteredStores) {
        val visited = BooleanArray(filteredStores.size)
        val clusters = mutableListOf<List<StoreComputedMetrics>>()
        val distResult = FloatArray(1)

        for (i in filteredStores.indices) {
            if (visited[i]) continue
            visited[i] = true
            val anchor = filteredStores[i]
            val group = mutableListOf(anchor)
            for (j in i + 1 until filteredStores.size) {
                if (visited[j]) continue
                val candidate = filteredStores[j]
                android.location.Location.distanceBetween(
                    anchor.store.displayLat, anchor.store.displayLng,
                    candidate.store.displayLat, candidate.store.displayLng,
                    distResult
                )
                if (distResult[0] <= 15f) {
                    visited[j] = true
                    group.add(candidate)
                }
            }
            clusters.add(group)
        }
        clusters
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        if (!isListMode) {
            AndroidView(
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(15.8)
                        controller.setCenter(GeoPoint(uiState.userLat, uiState.userLng))
                        mapViewRef = this
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()

                    val userMarker = Marker(mapView).apply {
                        position = GeoPoint(uiState.userLat, uiState.userLng)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        title = "Sizning joylashuvingiz"
                        icon = createUserDotDrawable(context)
                    }
                    mapView.overlays.add(userMarker)

                    storeClusters.forEach { cluster ->
                        val isCartMode = uiState.activeMapFilter == MapFilter.MENING_SAVATIM
                        val isDealMode = uiState.activeMapFilter == MapFilter.YAROQLI_CHEGIRMA

                        if (cluster.size > 1) {
                            val avgLat = cluster.map { it.store.displayLat }.average()
                            val avgLng = cluster.map { it.store.displayLng }.average()
                            val bestTier = when {
                                cluster.any { it.tier == StoreTier.GREEN } -> StoreTier.GREEN
                                cluster.any { it.tier == StoreTier.AMBER } -> StoreTier.AMBER
                                else -> StoreTier.RED
                            }
                            val isSelected = cluster.any { it.store.id == selectedMetric?.store?.id }
                            val clusterMarker = Marker(mapView).apply {
                                position = GeoPoint(avgLat, avgLng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = "${cluster.size} ta yonma-yon do'kon"
                                icon = createStorePillDrawable(
                                    context = context,
                                    label = "${cluster.size} do'kon · ${cluster.first().store.name.take(10)}",
                                    tier = bestTier,
                                    hasNominationRing = true,
                                    isSelected = isSelected,
                                    isDealHighlight = false
                                )
                                setOnMarkerClickListener { _, _ ->
                                    activeClusterStores = cluster
                                    onSelectStore(cluster.first().store.id)
                                    mapView.controller.animateTo(GeoPoint(avgLat, avgLng))
                                    true
                                }
                            }
                            mapView.overlays.add(clusterMarker)
                        } else {
                            val metric = cluster.first()
                            val isSelected = metric.store.id == selectedMetric?.store?.id
                            val storeDeals = activeDealsByStore[metric.store.id].orEmpty()
                            val bestDiscountPct = storeDeals.maxOfOrNull { it.discountPercent } ?: 0
                            val shortName = metric.store.name.take(14)
                            val label = when {
                                isDealMode && bestDiscountPct > 0 -> "-$bestDiscountPct% · $shortName"
                                isCartMode -> "${formatShortSom(metric.cartTotalUzs)} · $shortName"
                                else -> "${formatRating(metric.effectiveQualityRating)} · $shortName"
                            }

                            val markerTier = if (isCartMode) {
                                when {
                                    metric.cartTotalUzs <= cheapestBasketPrice + 4_000 -> StoreTier.GREEN
                                    metric.cartTotalUzs <= cheapestBasketPrice + 15_000 -> StoreTier.AMBER
                                    else -> StoreTier.RED
                                }
                            } else {
                                metric.tier
                            }

                            val hasNominationRing = metric.nominations.isNotEmpty() && when (uiState.activeMapFilter) {
                                MapFilter.ENG_SIFATLI -> StoreNomination.ENG_SIFATLI in metric.nominations
                                MapFilter.ENG_ARZON -> StoreNomination.ENG_ARZON in metric.nominations
                                MapFilter.ENG_YAXSHI -> StoreNomination.ENG_YAXSHI in metric.nominations
                                else -> true
                            }

                            val marker = Marker(mapView).apply {
                                position = GeoPoint(metric.store.displayLat, metric.store.displayLng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = metric.store.fullTitle
                                icon = createStorePillDrawable(
                                    context = context,
                                    label = label,
                                    tier = markerTier,
                                    hasNominationRing = hasNominationRing,
                                    isSelected = isSelected,
                                    isDealHighlight = isDealMode && bestDiscountPct > 0
                                )
                                setOnMarkerClickListener { _, _ ->
                                    activeClusterStores = emptyList()
                                    onSelectStore(metric.store.id)
                                    mapView.controller.animateTo(GeoPoint(metric.store.displayLat, metric.store.displayLng))
                                    true
                                }
                            }
                            mapView.overlays.add(marker)
                        }
                    }
                    mapView.invalidate()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("osmdroid_map_view")
            )

            DisposableEffect(Unit) {
                onDispose {
                    mapViewRef?.onDetach()
                    mapViewRef = null
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DokonColors.CanvasBackground),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 236.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredStores, key = { it.store.id }) { metric ->
                    StoreListRowCard(
                        metric = metric,
                        isCartFilter = uiState.activeMapFilter == MapFilter.MENING_SAVATIM,
                        onClick = { onOpenStoreProfile(metric.store.id) }
                    )
                }
            }
        }

        // Floating Top Controls: Offline strip, Search bar, Filter chips, + Dedicated "Yaqin do'konlar" Overpass Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = DokonColors.CardSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                OfflineCacheStrip(
                    lastUpdatedTime = uiState.lastCacheTime,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }

            // Search Pill
            Surface(
                shape = CircleShape,
                color = DokonColors.CardSurface,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Do'kon qidirish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Do'kon qidirish",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DokonColors.TextTertiary
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = DokonColors.TextPrimary),
                            cursorBrush = SolidColor(DokonColors.BrandRose),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("map_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tozalash",
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Filter Chips Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MapFilter.entries) { filter ->
                    val active = uiState.activeMapFilter == filter
                    val isExpiryChip = filter == MapFilter.YAROQLI_CHEGIRMA
                    Surface(
                        onClick = { onSelectFilter(filter) },
                        shape = CircleShape,
                        color = when {
                            active && isExpiryChip -> DokonColors.BrandRose
                            active -> DokonColors.JetBlack
                            else -> DokonColors.CardSurface
                        },
                        shadowElevation = 2.dp,
                        border = BorderStroke(
                            1.dp,
                            when {
                                active && isExpiryChip -> DokonColors.BrandRose
                                active -> DokonColors.JetBlack
                                isExpiryChip -> DokonColors.BrandRose.copy(alpha = 0.45f)
                                else -> DokonColors.CardBorder
                            }
                        ),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("map_filter_${filter.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isExpiryChip) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = if (active) Color.White else DokonColors.BrandRose,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                            }
                            Text(
                                text = filter.titleUz,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    active -> Color.White
                                    isExpiryChip -> DokonColors.BrandRose
                                    else -> DokonColors.TextPrimary
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Radius (500m - 5km) va 4 xil do'kon turi filtrlari
            val radiusOptions = listOf(500 to "500 m", 1000 to "1 km", 2000 to "2 km", 5000 to "5 km")
            val typeOptions = listOf(
                "market" to "Oddiy do'kon",
                "minimarket" to "Minimarket",
                "supermarket" to "Supermarket",
                "gipermarket" to "Gipermarket"
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(radiusOptions) { (meters, label) ->
                    val active = uiState.mapRadiusMeters == meters
                    Surface(
                        onClick = { onSelectRadius(meters) },
                        shape = CircleShape,
                        color = if (active) DokonColors.BrandRose else DokonColors.CardSurface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(
                            1.dp,
                            if (active) DokonColors.BrandRose else DokonColors.CardBorder
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else DokonColors.TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
                items(typeOptions) { (code, label) ->
                    val active = code in uiState.selectedStoreTypes
                    Surface(
                        onClick = { onToggleStoreType(code) },
                        shape = CircleShape,
                        color = if (active) DokonColors.JetBlack else DokonColors.CardSurface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(
                            1.dp,
                            if (active) DokonColors.JetBlack else DokonColors.CardBorder
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) Color.White else DokonColors.TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (uiState.selectedStoreTypes.isNotEmpty()) {
                    item {
                        Surface(
                            onClick = { onClearStoreTypes() },
                            shape = CircleShape,
                            color = DokonColors.CardSurface,
                            border = BorderStroke(1.dp, DokonColors.BrandRose.copy(alpha = 0.4f)),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tozalash",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.BrandRose,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // "Yaqin do'konlar" va "+ Do'kon" tugmalari
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        val center = mapViewRef?.mapCenter
                        val queryLat = center?.latitude ?: uiState.userLat
                        val queryLng = center?.longitude ?: uiState.userLng
                        onRefreshNearbyStores(queryLat, queryLng)
                    },
                    shape = CircleShape,
                    color = DokonColors.CardSurface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, DokonColors.BrandRose.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("map_nearby_stores_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.isFetchingNearbyStores) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                color = DokonColors.BrandRose,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (uiState.isFetchingNearbyStores) "Qidirilmoqda..." else "Yaqin do'konlar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.BrandRose,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = {
                        val center = mapViewRef?.mapCenter
                        addStoreTargetLat = center?.latitude ?: uiState.userLat
                        addStoreTargetLng = center?.longitude ?: uiState.userLng
                        showAddStoreDialog = true
                    },
                    shape = CircleShape,
                    color = DokonColors.JetBlack,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("map_add_store_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Do'kon qo'shish",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Do'kon",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (showAddStoreDialog) {
            val scope = rememberCoroutineScope()
            var newName by remember { mutableStateOf("") }
            var newType by remember { mutableStateOf("market") }
            var newAddress by remember { mutableStateOf("") }
            var newLandmark by remember { mutableStateOf("") }
            var isSubmitting by remember { mutableStateOf(false) }
            var submissionStage by remember { mutableStateOf<String?>(null) }
            var errorMsg by remember { mutableStateOf<String?>(null) }

            var capturedPhotoBytes by remember { mutableStateOf<ByteArray?>(null) }
            var capturedPreviewBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
            var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
            var isProcessingPhoto by remember { mutableStateOf(false) }
            var cameraPermissionDenied by remember { mutableStateOf(false) }

            DisposableEffect(Unit) {
                onDispose {
                    pendingPhotoFile?.delete()
                }
            }

            val takePictureLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicture()
            ) { success ->
                val photoFile = pendingPhotoFile
                if (success && photoFile != null && photoFile.exists()) {
                    isProcessingPhoto = true
                    errorMsg = null
                    scope.launch {
                        val processed = withContext(Dispatchers.IO) {
                            processCapturedStorePhoto(photoFile).also {
                                photoFile.delete()
                            }
                        }
                        pendingPhotoFile = null
                        isProcessingPhoto = false
                        if (processed != null) {
                            capturedPhotoBytes = processed.first
                            capturedPreviewBitmap = processed.second.asImageBitmap()
                        } else {
                            errorMsg = "Rasmni qayta ishlashda xatolik. Qayta urinib ko'ring."
                        }
                    }
                } else {
                    photoFile?.delete()
                    pendingPhotoFile = null
                }
            }

            val launchCameraCapture = {
                try {
                    val photoDir = File(context.cacheDir, "store_photos").apply { mkdirs() }
                    pendingPhotoFile?.delete()
                    val tempFile = File.createTempFile("store_capture_", ".jpg", photoDir)
                    pendingPhotoFile = tempFile
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        tempFile
                    )
                    cameraPermissionDenied = false
                    errorMsg = null
                    takePictureLauncher.launch(uri)
                } catch (e: Exception) {
                    errorMsg = "Kamerani ochishda xatolik: ${e.message ?: "noma'lum xato"}"
                }
            }

            val cameraPermLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    cameraPermissionDenied = false
                    launchCameraCapture()
                } else {
                    cameraPermissionDenied = true
                }
            }

            val requestCameraAndCapture = {
                val hasCameraPerm = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCameraPerm) {
                    launchCameraCapture()
                } else {
                    cameraPermLauncher.launch(Manifest.permission.CAMERA)
                }
            }

            val distArr = FloatArray(1)
            android.location.Location.distanceBetween(
                uiState.userLat, uiState.userLng,
                addStoreTargetLat, addStoreTargetLng,
                distArr
            )
            val distMeters = distArr[0].toInt()
            val within100m = distMeters <= 100

            Dialog(onDismissRequest = { if (!isSubmitting) showAddStoreDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Yangi do'kon qo'shish",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = if (within100m) {
                                "GPS tasdiqlandi ($distMeters m). Moderatsiyadan so'ng xaritada ko'rinadi."
                            } else {
                                "Diqqat: nuqta sizdan $distMeters m uzoqda. 100 m radius ichida turing."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (within100m) DokonColors.TextSecondary else DokonColors.BrandRose
                        )

                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            label = { Text("Do'kon nomi *") },
                            singleLine = true,
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_store_name_input")
                        )

                        val types = listOf(
                            "market" to "Do'kon",
                            "minimarket" to "Mini",
                            "supermarket" to "Super",
                            "gipermarket" to "Giper"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(types) { (code, title) ->
                                val selected = newType == code
                                Surface(
                                    onClick = { if (!isSubmitting) newType = code },
                                    shape = CircleShape,
                                    color = if (selected) DokonColors.JetBlack else DokonColors.CanvasBackground,
                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White else DokonColors.TextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = newAddress,
                            onValueChange = { newAddress = it },
                            label = { Text("Manzil (ko'cha, uy)") },
                            singleLine = true,
                            enabled = !isSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newLandmark,
                            onValueChange = { newLandmark = it },
                            label = { Text("Mo'ljal (masalan: maktab yonida)") },
                            singleLine = true,
                            enabled = !isSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Mandatory Live Storefront Photo Section (Camera-only, no gallery)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DokonColors.CanvasBackground,
                            border = BorderStroke(
                                1.dp,
                                if (capturedPhotoBytes != null) DokonColors.QualityGreenBorder else DokonColors.CardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val preview = capturedPreviewBitmap
                                val photoBytes = capturedPhotoBytes
                                when {
                                    isProcessingPhoto -> {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = DokonColors.BrandRose
                                            )
                                            Text(
                                                text = "Rasm siqilmoqda va tayyorlanmoqda...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DokonColors.TextSecondary
                                            )
                                        }
                                    }

                                    preview != null && photoBytes != null -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Image(
                                                bitmap = preview,
                                                contentDescription = "Do'kon old ko'rinishi rasmi",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(72.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = DokonColors.QualityGreenDark,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(
                                                        text = "Jonli rasm olindi",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = DokonColors.QualityGreenDark
                                                    )
                                                }
                                                val sizeKb = (photoBytes.size / 1024).coerceAtLeast(1)
                                                Text(
                                                    text = "Kirish qismi · $sizeKb KB (JPEG)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DokonColors.TextSecondary
                                                )
                                                OutlinedButton(
                                                    onClick = { requestCameraAndCapture() },
                                                    enabled = !isSubmitting,
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .height(36.dp)
                                                        .testTag("add_store_retake_photo_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Refresh,
                                                        contentDescription = null,
                                                        tint = DokonColors.TextPrimary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(
                                                        text = "Qayta rasmga olish",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = DokonColors.TextPrimary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    else -> {
                                        OutlinedButton(
                                            onClick = { requestCameraAndCapture() },
                                            enabled = !isSubmitting,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, DokonColors.JetBlack.copy(alpha = 0.25f)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("add_store_take_photo_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = null,
                                                tint = DokonColors.BrandRose,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Do'kon rasmini olish *",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = DokonColors.TextPrimary
                                            )
                                        }
                                        Text(
                                            text = "Do'kon kirish qismini kameradan jonli rasmga oling (galereyadan tanlab bo'lmaydi).",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DokonColors.TextSecondary
                                        )
                                    }
                                }

                                if (cameraPermissionDenied) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = DokonColors.SoftRoseTint,
                                        border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Kamera ruxsati berilmadi. Do'konni tasdiqlash uchun jonli rasm olish shart.",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = DokonColors.DangerRedDark
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, DokonColors.BrandRose),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp)
                                                        .testTag("add_store_camera_retry_button")
                                                ) {
                                                    Text(
                                                        text = "Ruxsat so'rash",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = DokonColors.BrandRose,
                                                        maxLines = 1
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        val settingsIntent = Intent(
                                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                            Uri.fromParts("package", context.packageName, null)
                                                        )
                                                        context.startActivity(settingsIntent)
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp)
                                                        .testTag("add_store_camera_settings_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Settings,
                                                        contentDescription = null,
                                                        tint = DokonColors.TextPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Sozlamalar",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = DokonColors.TextPrimary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isSubmitting && !submissionStage.isNullOrBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DokonColors.SoftRoseTint)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = DokonColors.BrandRose
                                )
                                Text(
                                    text = submissionStage.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.BrandRose
                                )
                            }
                        }

                        if (errorMsg != null) {
                            Text(
                                text = errorMsg.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.BrandRose
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = { showAddStoreDialog = false },
                                enabled = !isSubmitting
                            ) {
                                Text("Bekor qilish")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val bytesToUpload = capturedPhotoBytes ?: return@Button
                                    isSubmitting = true
                                    submissionStage = "Rasm yuklanmoqda..."
                                    errorMsg = null
                                    onSubmitNewStore(
                                        newName,
                                        newType,
                                        addStoreTargetLat,
                                        addStoreTargetLng,
                                        newAddress,
                                        newLandmark,
                                        bytesToUpload,
                                        { stage -> submissionStage = stage }
                                    ) { ok, msg ->
                                        isSubmitting = false
                                        submissionStage = null
                                        if (ok) {
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                            showAddStoreDialog = false
                                        } else {
                                            errorMsg = msg
                                        }
                                    }
                                },
                                enabled = !isSubmitting && !isProcessingPhoto && within100m && newName.isNotBlank() && capturedPhotoBytes != null,
                                colors = ButtonDefaults.buttonColors(containerColor = DokonColors.BrandRose),
                                modifier = Modifier.testTag("add_store_submit_button")
                            ) {
                                Text(if (isSubmitting) (submissionStage ?: "Yuborilmoqda...") else "Yuborish")
                            }
                        }
                    }
                }
            }
        }

        if (activeClusterStores.isNotEmpty()) {
            Dialog(onDismissRequest = { activeClusterStores = emptyList() }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bir binodagi do'konlar (${activeClusterStores.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                Text(
                                    text = "Yonma-yon do'konlardan keraklisini tanlang",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                            IconButton(
                                onClick = { activeClusterStores = emptyList() },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Yopish",
                                    tint = DokonColors.TextSecondary
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(activeClusterStores, key = { it.store.id }) { metric ->
                                Surface(
                                    onClick = {
                                        onSelectStore(metric.store.id)
                                        activeClusterStores = emptyList()
                                        onOpenStoreProfile(metric.store.id)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = DokonColors.CanvasBackground,
                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = metric.store.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = DokonColors.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${metric.store.storeType} · ${formatDistance(metric.distanceMeters)} · ★ ${formatRating(metric.effectiveQualityRating)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DokonColors.BrandRose
                                            )
                                            val hint = metric.store.landmark.ifBlank {
                                                metric.store.address.ifBlank { metric.store.branch }
                                            }
                                            if (hint.isNotBlank()) {
                                                Text(
                                                    text = hint,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = DokonColors.TextSecondary,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = "Ochish",
                                            tint = DokonColors.TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Right Floating Action Controls: Recenter GPS + Xarita/Ro'yxat Toggle
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!isListMode) {
                Surface(
                    onClick = {
                        locationPermLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.CardSurface,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_recenter_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Mening joylashuvim",
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = { isListMode = !isListMode },
                shape = RoundedCornerShape(14.dp),
                color = if (isListMode) DokonColors.JetBlack else DokonColors.CardSurface,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, if (isListMode) DokonColors.JetBlack else DokonColors.CardBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("map_list_toggle_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isListMode) Icons.Rounded.Map else Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = if (isListMode) "Xarita ko'rinishi" else "Ro'yxat ko'rinishi",
                        tint = if (isListMode) Color.White else DokonColors.JetBlack,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Floating Bottom Store Preview Card with guaranteed 112.dp + navigationBarsPadding() clearance above Scanner FAB
        AnimatedVisibility(
            visible = !isListMode && selectedMetric != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 112.dp)
        ) {
            selectedMetric?.let { metric ->
                val storeAlerts = uiState.alerts.filter { it.storeId == metric.store.id }
                val hasOverdue = storeAlerts.any { it.status == AlertStatus.PUBLIC_OVERDUE }
                val hasResolved24h = storeAlerts.any { it.status == AlertStatus.RESOLVED_IN_24H }

                CrispCard(
                    cornerRadius = 22.dp,
                    elevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_store_preview_card")
                ) {
                    Column(modifier = Modifier.padding(15.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = metric.store.fullTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = metric.store.storeType,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = DokonColors.SubtleSurface
                            ) {
                                Text(
                                    text = formatDistance(metric.distanceMeters),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (metric.hasHonestReceiptBadge) {
                                item {
                                    StatusPill(
                                        text = "Halol Chek ✓",
                                        backgroundColor = DokonColors.QualityGreenSoft,
                                        contentColor = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                            metric.nominations.firstOrNull()?.let { nom ->
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(DokonColors.QualityGreenSoft)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = DokonColors.QualityGreenDark,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = nom.shortTitleUz,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.QualityGreenDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            item {
                                StatusPill(
                                    text = "Sifat: ${formatRating(metric.effectiveQualityRating)} ★",
                                    backgroundColor = DokonColors.SubtleSurface,
                                    contentColor = DokonColors.TextPrimary
                                )
                            }
                            item {
                                StatusPill(
                                    text = "Narx: ${formatRating(metric.effectivePriceRating)} ★",
                                    backgroundColor = DokonColors.SubtleSurface,
                                    contentColor = DokonColors.TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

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
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${metric.overdueAlertsCount} ta hal qilinmagan muddati o'tgan tovar",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.DangerRedDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = DokonColors.QualityGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (hasResolved24h) {
                                        "Oxirgi ogohlantirish: 24 soatda hal qilindi ✓ (Isbot bor)"
                                    } else {
                                        "Tezkor nazorat faol · 0 ta kechikkan ogohlantirish"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        val storeActiveDeals = activeDealsByStore[metric.store.id].orEmpty()
                        if (storeActiveDeals.isNotEmpty()) {
                            val maxPct = storeActiveDeals.maxOf { it.discountPercent }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                onClick = { onOpenStoreProfile(metric.store.id) },
                                shape = RoundedCornerShape(10.dp),
                                color = DokonColors.SoftRoseTint,
                                border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("map_preview_expiry_strip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${storeActiveDeals.size} ta yaroqli chegirma (-$maxPct% gacha)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = DokonColors.BrandRose,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "Ochish →",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.BrandRose
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sizning savatingiz:",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                            Text(
                                text = formatSom(metric.cartTotalUzs),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { onOpenStoreProfile(metric.store.id) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.BrandRose,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("open_store_profile_button")
                        ) {
                            Text(
                                text = "Do'kon profili",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreListRowCard(
    metric: StoreComputedMetrics,
    isCartFilter: Boolean,
    onClick: () -> Unit
) {
    val tierColor = when (metric.tier) {
        StoreTier.GREEN -> DokonColors.QualityGreen
        StoreTier.AMBER -> DokonColors.WarningAmber
        StoreTier.RED -> DokonColors.DangerRed
    }
    CrispCard(
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(tierColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = metric.store.fullTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${metric.store.storeType} · ${formatDistance(metric.distanceMeters)} · Sifat ${formatRating(metric.effectiveQualityRating)} ★",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isCartFilter) formatSom(metric.cartTotalUzs) else formatShortSom(metric.cartTotalUzs),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                if (metric.overdueAlertsCount > 0) {
                    StatusPill(
                        text = "${metric.overdueAlertsCount} muammo",
                        backgroundColor = DokonColors.DangerRedSoft,
                        contentColor = DokonColors.DangerRedDark
                    )
                } else {
                    metric.nominations.firstOrNull()?.let { nom ->
                        StatusPill(
                            text = nom.shortTitleUz,
                            backgroundColor = DokonColors.QualityGreenSoft,
                            contentColor = DokonColors.QualityGreenDark
                        )
                    }
                }
            }
        }
    }
}

private fun createStorePillDrawable(
    context: Context,
    label: String,
    tier: StoreTier,
    hasNominationRing: Boolean,
    isSelected: Boolean,
    isDealHighlight: Boolean = false
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = (if (isSelected) 13.0f else 12.0f) * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        color = when {
            isSelected -> android.graphics.Color.WHITE
            isDealHighlight -> android.graphics.Color.parseColor("#9F1239")
            else -> android.graphics.Color.parseColor("#18181B")
        }
    }

    val dotRadius = 4.2f * density
    val padH = 11f * density
    val padV = 6.5f * density
    val dotGap = 6f * density
    val textWidth = textPaint.measureText(label)
    val pillW = (padH * 2 + dotRadius * 2 + dotGap + textWidth).toInt()
    val pillH = (padV * 2 + textPaint.textSize).toInt()
    val pointerH = (6f * density).toInt()
    val ringPad = (3f * density).toInt()

    val bmpW = pillW + ringPad * 2
    val bmpH = pillH + pointerH + ringPad * 2
    val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val tierHex = when {
        isDealHighlight -> "#E11D48"
        tier == StoreTier.GREEN -> "#10B981"
        tier == StoreTier.AMBER -> "#F59E0B"
        else -> "#991B1B"
    }
    val softFillHex = when {
        isDealHighlight -> "#FFF1F2"
        tier == StoreTier.GREEN -> "#ECFDF5"
        tier == StoreTier.AMBER -> "#FFFBEB"
        else -> "#FEF2F2"
    }

    val pillRect = RectF(
        ringPad.toFloat(),
        ringPad.toFloat(),
        (ringPad + pillW).toFloat(),
        (ringPad + pillH).toFloat()
    )
    val corner = pillH / 2f

    if (hasNominationRing || isDealHighlight) {
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.0f * density
            color = android.graphics.Color.parseColor(if (isDealHighlight) "#F59E0B" else "#E11D48")
        }
        canvas.drawRoundRect(
            RectF(
                pillRect.left - 1.5f * density,
                pillRect.top - 1.5f * density,
                pillRect.right + 1.5f * density,
                pillRect.bottom + 1.5f * density
            ),
            corner + 2f * density,
            corner + 2f * density,
            ringPaint
        )
    }

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = when {
            isSelected && isDealHighlight -> android.graphics.Color.parseColor("#E11D48")
            isSelected -> android.graphics.Color.parseColor("#18181B")
            else -> android.graphics.Color.parseColor(softFillHex)
        }
    }
    canvas.drawRoundRect(pillRect, corner, corner, bgPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = (if (isSelected || isDealHighlight) 2.2f else 1.6f) * density
        color = android.graphics.Color.parseColor(if (isSelected) "#E11D48" else tierHex)
    }
    canvas.drawRoundRect(pillRect, corner, corner, borderPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = android.graphics.Color.parseColor(if (isSelected && isDealHighlight) "#FBBF24" else tierHex)
    }
    val dotCx = pillRect.left + padH + dotRadius
    val centerY = pillRect.centerY()
    canvas.drawCircle(dotCx, centerY, dotRadius, dotPaint)

    val textX = dotCx + dotRadius + dotGap
    val fm = textPaint.fontMetrics
    val textY = centerY - (fm.ascent + fm.descent) / 2f
    canvas.drawText(label, textX, textY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createUserDotDrawable(context: Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (28f * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val c = size / 2f

    canvas.drawCircle(
        c, c, c,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#33E11D48") }
    )
    canvas.drawCircle(
        c, c, 8f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    )
    canvas.drawCircle(
        c, c, 5.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#E11D48") }
    )
    return BitmapDrawable(context.resources, bitmap)
}

private fun processCapturedStorePhoto(file: File): Pair<ByteArray, Bitmap>? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        val maxDim = 1024
        var sampleSize = 1
        while (max(rawW / sampleSize, rawH / sampleSize) > maxDim * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null

        val rotationDegrees = try {
            val exif = ExifInterface(file.absolutePath)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (_: Exception) {
            0f
        }

        val oriented = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val longest = max(oriented.width, oriented.height)
        val scaled = if (longest > maxDim) {
            val ratio = maxDim.toFloat() / longest.toFloat()
            val targetW = (oriented.width * ratio).toInt().coerceAtLeast(1)
            val targetH = (oriented.height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(oriented, targetW, targetH, true).also {
                if (it !== oriented) oriented.recycle()
            }
        } else {
            oriented
        }

        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 75, baos)
        val jpegBytes = baos.toByteArray()
        if (jpegBytes.isEmpty()) {
            scaled.recycle()
            null
        } else {
            jpegBytes to scaled
        }
    } catch (_: Exception) {
        null
    }
}
