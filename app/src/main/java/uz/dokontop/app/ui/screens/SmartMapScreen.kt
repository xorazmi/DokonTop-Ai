package uz.dokontop.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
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
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableDoubleStateOf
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
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import uz.dokontop.app.FeatureFlags
import uz.dokontop.app.data.AiMapSearchResult
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.MapFilter
import uz.dokontop.app.data.MapLens
import uz.dokontop.app.data.RealDeal
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StoreNomination
import uz.dokontop.app.data.StoreTier
import uz.dokontop.app.data.StoreType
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
    onSelectLens: (MapLens) -> Unit = {},
    onSelectStore: (String?) -> Unit,
    onOpenStoreProfile: (String) -> Unit,
    onReportStoreIssue: (String) -> Unit = {},
    onLocationDetected: (Double, Double, Boolean, Boolean, Boolean) -> Unit,
    onRefreshNearbyStores: (Double, Double) -> Unit,
    onSelectSearchCenter: (Double, Double, String?) -> Unit = { lat, lng, _ -> onRefreshNearbyStores(lat, lng) },
    onShowNotice: (String) -> Unit = {},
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
    onAiSearch: (String) -> Unit = {},
    onClearAiSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var searchQuery by remember { mutableStateOf("") }
    var isListMode by remember { mutableStateOf(false) }
    var showFiltersSheet by remember { mutableStateOf(false) }
    var activeClusterStores by remember { mutableStateOf<List<StoreComputedMetrics>>(emptyList()) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var showAddStoreDialog by remember { mutableStateOf(false) }
    var addStoreTargetLat by remember { mutableStateOf(uiState.userLat) }
    var addStoreTargetLng by remember { mutableStateOf(uiState.userLng) }
    var cameraCenterLat by remember { mutableDoubleStateOf(uiState.searchCenterLat) }
    var cameraCenterLng by remember { mutableDoubleStateOf(uiState.searchCenterLng) }
    var currentMapZoom by remember { mutableDoubleStateOf(15.0) }
    val isCloseZoom = currentMapZoom >= 17.0
    val clusterRadiusMeters = when {
        currentMapZoom >= 17.0 -> 15f
        currentMapZoom >= 15.5 -> 40f
        currentMapZoom >= 14.0 -> 85f
        else -> 160f
    }
    val compactAreaLabel = remember(uiState.searchCenterLabel, uiState.selectedDistrict) {
        val raw = uiState.searchCenterLabel.ifBlank { uiState.selectedDistrict }
            .removePrefix("Mening GPS · ")
            .trim()
        val parts = raw.split("·").map { it.trim() }.filter { it.isNotBlank() }
        when {
            parts.isEmpty() -> "Yaqin hudud"
            parts.size >= 2 && parts[1].equals("Markaz", ignoreCase = true) -> parts[0]
            else -> parts.first()
        }
    }
    val hasActiveMapFilters = uiState.selectedStoreTypes.isNotEmpty() ||
        uiState.activeMapLens != MapLens.QUALITY ||
        uiState.mapRadiusMeters != 1000 ||
        uiState.activeMapFilter != MapFilter.BARCHASI

    LaunchedEffect(uiState.searchCenterLat, uiState.searchCenterLng) {
        cameraCenterLat = uiState.searchCenterLat
        cameraCenterLng = uiState.searchCenterLng
        val mv = mapViewRef
        if (mv != null) {
            val cur = mv.mapCenter
            val dist = FloatArray(1)
            if (cur != null) {
                android.location.Location.distanceBetween(
                    cur.latitude,
                    cur.longitude,
                    uiState.searchCenterLat,
                    uiState.searchCenterLng,
                    dist
                )
            }
            if (cur == null || dist[0] > 30f) {
                mv.controller.animateTo(GeoPoint(uiState.searchCenterLat, uiState.searchCenterLng))
            }
        }
    }

    val hasPannedToNewArea = remember(
        cameraCenterLat,
        cameraCenterLng,
        uiState.searchCenterLat,
        uiState.searchCenterLng,
        uiState.mapRadiusMeters
    ) {
        val dist = FloatArray(1)
        android.location.Location.distanceBetween(
            uiState.searchCenterLat,
            uiState.searchCenterLng,
            cameraCenterLat,
            cameraCenterLng,
            dist
        )
        val thresholdMeters = (uiState.mapRadiusMeters * 0.35f).coerceIn(250f, 900f)
        dist[0] >= thresholdMeters
    }

    remember(context) {
        Configuration.getInstance().userAgentValue = context.packageName
        true
    }

    fun handleGpsUnavailable(fromUserRecenter: Boolean) {
        if (fromUserRecenter) {
            if (uiState.hasLiveGps && !uiState.isMockLocationDetected) {
                cameraCenterLat = uiState.userLat
                cameraCenterLng = uiState.userLng
                onLocationDetected(uiState.userLat, uiState.userLng, true, true, false)
                mapViewRef?.controller?.setZoom(15.6)
                mapViewRef?.controller?.animateTo(GeoPoint(uiState.userLat, uiState.userLng))
            } else if (uiState.isMockLocationDetected) {
                onShowNotice("Soxta GPS (Mock Location) aniqlandi! Haqiqiy joylashuvni yoqing.")
            } else {
                onShowNotice("GPS joylashuvi aniqlanmadi. Hududni filtrdan yoki xaritadan tanlang.")
            }
        }
    }

    fun isLocationMocked(location: Location): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            location.isMock
        } else {
            @Suppress("DEPRECATION")
            location.isFromMockProvider
        }
    }

    fun fetchLocation(fromUserRecenter: Boolean) {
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
                    if (loc != null && isLocationMocked(loc)) {
                        onLocationDetected(loc.latitude, loc.longitude, false, false, true)
                    } else if (loc != null && loc.latitude in 37.0..46.0 && loc.longitude in 55.0..74.0) {
                        val shouldMoveMap = fromUserRecenter || !uiState.isCustomSearchCenter
                        if (shouldMoveMap) {
                            cameraCenterLat = loc.latitude
                            cameraCenterLng = loc.longitude
                            mapViewRef?.controller?.setZoom(15.6)
                            mapViewRef?.controller?.animateTo(GeoPoint(loc.latitude, loc.longitude))
                        }
                        onLocationDetected(loc.latitude, loc.longitude, true, fromUserRecenter, false)
                    } else {
                        handleGpsUnavailable(fromUserRecenter)
                    }
                }
            } catch (_: SecurityException) {
                handleGpsUnavailable(fromUserRecenter)
            }
        } else if (fromUserRecenter) {
            handleGpsUnavailable(true)
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchLocation(fromUserRecenter = true)
        } else {
            handleGpsUnavailable(fromUserRecenter = true)
        }
    }

    LaunchedEffect(Unit) {
        fetchLocation(fromUserRecenter = false)
    }

    LaunchedEffect(uiState.mapRadiusMeters, mapViewRef) {
        val mapView = mapViewRef ?: return@LaunchedEffect
        val targetZoom = when (uiState.mapRadiusMeters) {
            500 -> 16.0
            1000 -> 15.0
            2000 -> 14.0
            else -> 12.8
        }
        currentMapZoom = targetZoom
        mapView.controller.setZoom(targetZoom)
        mapView.controller.animateTo(GeoPoint(uiState.searchCenterLat, uiState.searchCenterLng))
    }

    val activeDealsByStore = remember(uiState.expiryDeals) {
        uiState.expiryDeals
            .filter { it.isActive && it.remainingQty > 0 }
            .groupBy { it.storeId }
    }

    val activeRealDealsByStore = remember(uiState.realDeals) {
        uiState.realDeals
            .filter { it.isActive && it.quantityLeft > 0 }
            .groupBy { it.storeId }
    }

    val aiMatchByStoreId = remember(uiState.aiSearchResult) {
        uiState.aiSearchResult
            ?.takeIf { it.isSuccess }
            ?.matches
            ?.associateBy { it.storeId }
            .orEmpty()
    }

    LaunchedEffect(uiState.aiSearchResult) {
        val topId = uiState.aiSearchResult?.takeIf { it.isSuccess }?.matches?.firstOrNull()?.storeId
            ?: return@LaunchedEffect
        val target = storeMetrics.firstOrNull { it.store.id == topId } ?: return@LaunchedEffect
        mapViewRef?.controller?.animateTo(GeoPoint(target.store.displayLat, target.store.displayLng))
    }

    val filteredStores = remember(
        storeMetrics,
        uiState.activeMapFilter,
        uiState.activeMapLens,
        uiState.mapRadiusMeters,
        uiState.selectedStoreTypes,
        searchQuery,
        activeDealsByStore,
        activeRealDealsByStore,
        aiMatchByStoreId
    ) {
        fun normalizeUz(text: String): String =
            text.trim().lowercase().replace(Regex("['’‘ʻʼ`]"), "")

        val normQuery = normalizeUz(searchQuery)
        val isGenericStoreQuery = normQuery in setOf("market", "dokon", "dukon", "magazin")

        val inRadius = storeMetrics.filter { it.distanceMeters <= uiState.mapRadiusMeters }

        val byType = if (uiState.selectedStoreTypes.isEmpty()) {
            inRadius
        } else {
            inRadius.filter { it.store.normalizedTypeCode in uiState.selectedStoreTypes }
        }

        // When AI search matched specific stores, prioritize showing those exact 1–5 real stores!
        if (aiMatchByStoreId.isNotEmpty()) {
            val aiMatched = byType.filter { it.store.id in aiMatchByStoreId }
                .sortedBy { aiMatchByStoreId[it.store.id]?.rank ?: Int.MAX_VALUE }
            if (aiMatched.isNotEmpty()) return@remember aiMatched
        }

        val byQuery = if (normQuery.isEmpty() || isGenericStoreQuery) {
            byType
        } else {
            byType.filter {
                normalizeUz(it.store.name).contains(normQuery) ||
                    normalizeUz(it.store.branch).contains(normQuery) ||
                    normalizeUz(it.store.address).contains(normQuery) ||
                    normalizeUz(it.store.effectiveLandmarkNote).contains(normQuery) ||
                    normalizeUz(it.store.district).contains(normQuery) ||
                    normalizeUz(it.store.storeType).contains(normQuery)
            }
        }

        when (uiState.activeMapFilter) {
            MapFilter.BARCHASI -> when (uiState.activeMapLens) {
                MapLens.QUALITY -> byQuery
                MapLens.PRICE -> byQuery.sortedByDescending { it.effectivePriceRating }
                MapLens.COMMUNICATION -> byQuery.sortedBy {
                    if (it.store.isPartner || it.store.isOwnerVerified || it.store.isFromSupabase) {
                        if (it.store.avgResponseHours > 0.0) it.store.avgResponseHours else 10.0
                    } else {
                        999.0
                    }
                }
            }
            MapFilter.YAROQLI_CHEGIRMA -> {
                val withDeals = byQuery.filter {
                    activeRealDealsByStore.containsKey(it.store.id) || activeDealsByStore.containsKey(it.store.id)
                }
                withDeals.sortedByDescending { m ->
                    val realMax = activeRealDealsByStore[m.store.id]?.maxOfOrNull { it.effectiveDiscountPercent } ?: 0
                    val legacyMax = activeDealsByStore[m.store.id]?.maxOfOrNull { it.discountPercent } ?: 0
                    maxOf(realMax, legacyMax)
                }
            }
            MapFilter.ENG_SIFATLI -> byQuery.sortedByDescending { it.effectiveQualityRating }
            MapFilter.ENG_ARZON -> byQuery.sortedBy { it.cartTotalUzs }
            MapFilter.ENG_YAXSHI -> byQuery.sortedByDescending { it.effectiveQualityRating + it.effectivePriceRating }
            MapFilter.MENING_SAVATIM -> byQuery.sortedBy { it.cartTotalUzs }
        }
    }

    val cheapestBasketPrice = remember(storeMetrics) {
        if (FeatureFlags.ENABLE_SMART_BASKET) {
            storeMetrics.filter { it.cartTotalUzs > 0 }.minOfOrNull { it.cartTotalUzs } ?: 0
        } else {
            0
        }
    }

    val selectedMetric = remember(filteredStores, storeMetrics, uiState.selectedMapStoreId) {
        val selectedId = uiState.selectedMapStoreId ?: return@remember null
        filteredStores.firstOrNull { it.store.id == selectedId }
            ?: storeMetrics.firstOrNull { it.store.id == selectedId }
    }

    val storeClusters = remember(
        filteredStores,
        clusterRadiusMeters,
        uiState.selectedMapStoreId,
        aiMatchByStoreId
    ) {
        val visited = BooleanArray(filteredStores.size)
        val clusters = mutableListOf<List<StoreComputedMetrics>>()
        val distResult = FloatArray(1)

        fun isPinnedIndividual(m: StoreComputedMetrics): Boolean =
            m.store.id == uiState.selectedMapStoreId || aiMatchByStoreId.containsKey(m.store.id)

        for (i in filteredStores.indices) {
            if (visited[i]) continue
            visited[i] = true
            val anchor = filteredStores[i]
            if (isPinnedIndividual(anchor)) {
                clusters.add(listOf(anchor))
                continue
            }
            val group = mutableListOf(anchor)
            for (j in i + 1 until filteredStores.size) {
                if (visited[j]) continue
                val candidate = filteredStores[j]
                if (isPinnedIndividual(candidate)) continue
                android.location.Location.distanceBetween(
                    anchor.store.displayLat, anchor.store.displayLng,
                    candidate.store.displayLat, candidate.store.displayLng,
                    distResult
                )
                if (distResult[0] <= clusterRadiusMeters) {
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
                        isFlingEnabled = true
                        minZoomLevel = 5.0
                        maxZoomLevel = 20.5
                        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                        controller.setZoom(15.0)
                        controller.setCenter(GeoPoint(uiState.searchCenterLat, uiState.searchCenterLng))
                        addMapListener(object : MapListener {
                            override fun onScroll(event: ScrollEvent?): Boolean {
                                val center = mapCenter
                                if (center != null) {
                                    cameraCenterLat = center.latitude
                                    cameraCenterLng = center.longitude
                                }
                                return false
                            }

                            override fun onZoom(event: ZoomEvent?): Boolean {
                                currentMapZoom = event?.zoomLevel ?: zoomLevelDouble
                                val center = mapCenter
                                if (center != null) {
                                    cameraCenterLat = center.latitude
                                    cameraCenterLng = center.longitude
                                }
                                return false
                            }
                        })
                        mapViewRef = this
                    }
                },
                update = { mapView ->
                    mapView.overlays.clear()

                    // Long-press anywhere on the map to set custom search center (does not block double-tap zoom)
                    val mapEventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false

                        override fun longPressHelper(p: GeoPoint?): Boolean {
                            if (p != null) {
                                activeClusterStores = emptyList()
                                cameraCenterLat = p.latitude
                                cameraCenterLng = p.longitude
                                onSelectSearchCenter(p.latitude, p.longitude, null)
                                mapView.controller.animateTo(p)
                                return true
                            }
                            return false
                        }
                    })
                    mapView.overlays.add(mapEventsOverlay)

                    val searchCenterGeoPoint = GeoPoint(uiState.searchCenterLat, uiState.searchCenterLng)
                    val density = context.resources.displayMetrics.density

                    // Soft stroked radius circle around active search center
                    val radiusCircle = Polygon(mapView).apply {
                        points = Polygon.pointsAsCircle(searchCenterGeoPoint, uiState.mapRadiusMeters.toDouble())
                        fillPaint.color = android.graphics.Color.parseColor("#14E11D48")
                        outlinePaint.color = android.graphics.Color.parseColor("#99E11D48")
                        outlinePaint.strokeWidth = 2.2f * density
                        outlinePaint.pathEffect = DashPathEffect(
                            floatArrayOf(10f * density, 7f * density),
                            0f
                        )
                        setOnClickListener { _, _, _ -> false }
                    }
                    mapView.overlays.add(radiusCircle)

                    // Show real GPS blue dot only when real GPS is active
                    if (uiState.hasLiveGps) {
                        val gpsMarker = Marker(mapView).apply {
                            position = GeoPoint(uiState.userLat, uiState.userLng)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            title = "Sizning GPS joylashuvingiz"
                            icon = createLiveGpsDotDrawable(context)
                        }
                        mapView.overlays.add(gpsMarker)
                    }

                    // Show search center target dot when using a custom/non-GPS center
                    if (uiState.isCustomSearchCenter || !uiState.hasLiveGps) {
                        val centerMarker = Marker(mapView).apply {
                            position = searchCenterGeoPoint
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            title = "Qidiruv markazi: ${uiState.searchCenterLabel}"
                            icon = createUserDotDrawable(context)
                        }
                        mapView.overlays.add(centerMarker)
                    }

                    val regularPinMarkers = mutableListOf<Marker>()
                    val clusterMarkers = mutableListOf<Marker>()
                    val highlightedPillMarkers = mutableListOf<Marker>()

                    storeClusters.forEach { cluster ->
                        val isCartMode = uiState.activeMapFilter == MapFilter.MENING_SAVATIM
                        val isDealMode = uiState.activeMapFilter == MapFilter.YAROQLI_CHEGIRMA

                        if (cluster.size > 1) {
                            val avgLat = cluster.map { it.store.displayLat }.average()
                            val avgLng = cluster.map { it.store.displayLng }.average()
                            val clusterVisuals = cluster.map {
                                resolveLensVisual(uiState.activeMapLens, it, cheapestBasketPrice)
                            }
                            val bestTier = when {
                                clusterVisuals.any { !it.isNeutral && it.tier == StoreTier.GREEN } -> StoreTier.GREEN
                                clusterVisuals.any { !it.isNeutral && it.tier == StoreTier.AMBER } -> StoreTier.AMBER
                                clusterVisuals.any { !it.isNeutral && it.tier == StoreTier.RED } -> StoreTier.RED
                                else -> StoreTier.AMBER
                            }
                            val isSelected = activeClusterStores.isNotEmpty() &&
                                activeClusterStores.any { active -> cluster.any { it.store.id == active.store.id } }
                            val clusterMarker = Marker(mapView).apply {
                                position = GeoPoint(avgLat, avgLng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                                title = "${cluster.size} ta yonma-yon do'kon"
                                icon = createClusterBadgeDrawable(
                                    context = context,
                                    count = cluster.size,
                                    tier = bestTier,
                                    isSelected = isSelected
                                )
                                setOnMarkerClickListener { _, _ ->
                                    activeClusterStores = cluster
                                    onSelectStore(null)
                                    mapView.controller.animateTo(GeoPoint(avgLat, avgLng))
                                    true
                                }
                            }
                            clusterMarkers.add(clusterMarker)
                        } else {
                            val metric = cluster.first()
                            val isSelected = metric.store.id == selectedMetric?.store?.id
                            val storeRealDeals = activeRealDealsByStore[metric.store.id].orEmpty()
                            val storeLegacyDeals = activeDealsByStore[metric.store.id].orEmpty()
                            val bestRealPct = storeRealDeals.maxOfOrNull { it.effectiveDiscountPercent } ?: 0
                            val bestLegacyPct = storeLegacyDeals.maxOfOrNull { it.discountPercent } ?: 0
                            val bestDiscountPct = maxOf(bestRealPct, bestLegacyPct)
                            val hasAnyDeal = storeRealDeals.isNotEmpty() || storeLegacyDeals.isNotEmpty()
                            val aiMatch = aiMatchByStoreId[metric.store.id]
                            val shortName = metric.store.name.take(13)
                            val lensVisual = resolveLensVisual(uiState.activeMapLens, metric, cheapestBasketPrice)

                            val markerTier = if (FeatureFlags.ENABLE_SMART_BASKET && isCartMode && metric.cartTotalUzs > 0) {
                                when {
                                    metric.cartTotalUzs <= cheapestBasketPrice + 4_000 -> StoreTier.GREEN
                                    metric.cartTotalUzs <= cheapestBasketPrice + 15_000 -> StoreTier.AMBER
                                    else -> StoreTier.RED
                                }
                            } else {
                                lensVisual.tier
                            }

                            val hasNominationRing = (aiMatch != null) || (metric.nominations.isNotEmpty() &&
                                uiState.activeMapLens == MapLens.QUALITY && when (uiState.activeMapFilter) {
                                    MapFilter.ENG_SIFATLI -> StoreNomination.ENG_SIFATLI in metric.nominations
                                    MapFilter.ENG_ARZON -> StoreNomination.ENG_ARZON in metric.nominations
                                    MapFilter.ENG_YAXSHI -> StoreNomination.ENG_YAXSHI in metric.nominations
                                    else -> true
                                })

                            val isDealHighlightPin = (isDealMode && hasAnyDeal) || (hasAnyDeal && bestDiscountPct > 0) || aiMatch != null
                            val isNeutralPin = !isCartMode && !isDealHighlightPin && lensVisual.isNeutral

                            // Show full text pill ONLY for selected store, AI-recommended store, or very close zoom (17+)
                            val showFullLabelPill = isSelected || aiMatch != null || isCloseZoom

                            val marker = Marker(mapView).apply {
                                position = GeoPoint(metric.store.displayLat, metric.store.displayLng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                title = metric.store.fullTitle
                                icon = if (showFullLabelPill) {
                                    val label = when {
                                        aiMatch != null -> "AI #${aiMatch.rank} · $shortName"
                                        hasAnyDeal && bestDiscountPct > 0 -> "-$bestDiscountPct% · $shortName"
                                        hasAnyDeal -> "Chegirma · $shortName"
                                        FeatureFlags.ENABLE_SMART_BASKET && isCartMode && metric.cartTotalUzs > 0 ->
                                            "${formatShortSom(metric.cartTotalUzs)} · $shortName"
                                        else -> "${lensVisual.pinBadgeText} · $shortName"
                                    }
                                    createStorePillDrawable(
                                        context = context,
                                        label = label,
                                        tier = markerTier,
                                        hasNominationRing = hasNominationRing,
                                        isSelected = isSelected,
                                        isDealHighlight = isDealHighlightPin,
                                        isNeutral = isNeutralPin
                                    )
                                } else {
                                    createCompactStorePinDrawable(
                                        context = context,
                                        tier = markerTier,
                                        isDealHighlight = isDealHighlightPin,
                                        isNeutral = isNeutralPin
                                    )
                                }
                                setOnMarkerClickListener { _, _ ->
                                    activeClusterStores = emptyList()
                                    onSelectStore(metric.store.id)
                                    mapView.controller.animateTo(GeoPoint(metric.store.displayLat, metric.store.displayLng))
                                    true
                                }
                            }
                            if (isSelected || aiMatch != null) {
                                highlightedPillMarkers.add(marker)
                            } else {
                                regularPinMarkers.add(marker)
                            }
                        }
                    }
                    // Render order: compact pins -> cluster badges -> AI/selected full-label pills on top
                    regularPinMarkers.forEach { mapView.overlays.add(it) }
                    clusterMarkers.forEach { mapView.overlays.add(it) }
                    highlightedPillMarkers.forEach { mapView.overlays.add(it) }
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
                    .background(DokonColors.CanvasBackground)
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (uiState.aiSearchResult != null) 216.dp else 84.dp,
                    bottom = 128.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredStores.isEmpty()) {
                    item {
                        CrispCard(cornerRadius = 18.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = DokonColors.TextSecondary,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "${formatRadiusLabel(uiState.mapRadiusMeters)} radiusda do'kon topilmadi",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                if (uiState.mapRadiusMeters < 5000) {
                                    Button(
                                        onClick = { onSelectRadius(5000) },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = DokonColors.BrandRose)
                                    ) {
                                        Text("5 km gacha kengaytirish")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredStores, key = { it.store.id }) { metric ->
                        StoreListRowCard(
                            metric = metric,
                            activeLens = uiState.activeMapLens,
                            cheapestBasketPrice = cheapestBasketPrice,
                            isCartFilter = FeatureFlags.ENABLE_SMART_BASKET && uiState.activeMapFilter == MapFilter.MENING_SAVATIM,
                            realDeals = activeRealDealsByStore[metric.store.id].orEmpty(),
                            aiMatchReason = aiMatchByStoreId[metric.store.id]?.reason,
                            onClick = { onOpenStoreProfile(metric.store.id) }
                        )
                    }
                }
            }
        }

        // Top Floating Stack: Single Floating Search Pill (+ AI Sparkle) + Optional AI Results Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = DokonColors.CardSurface,
                shadowElevation = 6.dp,
                border = BorderStroke(
                    1.dp,
                    if (uiState.aiSearchResult?.isSuccess == true) {
                        DokonColors.BrandRose.copy(alpha = 0.55f)
                    } else {
                        DokonColors.CardBorder.copy(alpha = 0.75f)
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 6.dp),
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
                                text = "$compactAreaLabel · ${formatRadiusLabel(uiState.mapRadiusMeters)} — AI qidiruv...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DokonColors.TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                if (uiState.aiSearchResult != null) {
                                    onClearAiSearch()
                                }
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = DokonColors.TextPrimary),
                            cursorBrush = SolidColor(DokonColors.BrandRose),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    keyboardController?.hide()
                                    if (searchQuery.isNotBlank()) {
                                        activeClusterStores = emptyList()
                                        onClearAiSearch()
                                        val firstLocalMatch = filteredStores.firstOrNull()
                                        if (firstLocalMatch != null) {
                                            onSelectStore(firstLocalMatch.store.id)
                                            mapViewRef?.controller?.animateTo(
                                                GeoPoint(
                                                    firstLocalMatch.store.displayLat,
                                                    firstLocalMatch.store.displayLng
                                                )
                                            )
                                        } else {
                                            onShowNotice("Bu nomdagi do'kon topilmadi. AI tugmasini bosib ko'ring.")
                                        }
                                    }
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("map_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                onClearAiSearch()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tozalash",
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // Sparkle AI Search Button (Gemini 2.5 Flash)
                    Surface(
                        onClick = {
                            keyboardController?.hide()
                            if (searchQuery.isNotBlank() && !uiState.isAiSearching) {
                                activeClusterStores = emptyList()
                                onAiSearch(searchQuery)
                            }
                        },
                        shape = CircleShape,
                        color = if (searchQuery.isNotBlank() || uiState.isAiSearching) {
                            DokonColors.SoftRoseTint
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("map_ai_search_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (uiState.isAiSearching) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = DokonColors.BrandRose,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "AI aqlli qidiruv",
                                    tint = if (searchQuery.isNotBlank()) DokonColors.BrandRose else DokonColors.TextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(1.dp, 22.dp)
                            .background(DokonColors.CardBorder)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = { showFiltersSheet = true },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("map_filters_sheet_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filtrlar va ko'rinish",
                                tint = if (hasActiveMapFilters) DokonColors.BrandRose else DokonColors.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (hasActiveMapFilters) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 7.dp, end = 7.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(DokonColors.BrandRose)
                            )
                        }
                    }
                }
            }

            // Compact Floating "Shu hududda qidirish" Button (shown only when user pans map to a new area)
            if (!isListMode && hasPannedToNewArea) {
                Surface(
                    onClick = {
                        val center = mapViewRef?.mapCenter
                        val targetLat = center?.latitude ?: cameraCenterLat
                        val targetLng = center?.longitude ?: cameraCenterLng
                        cameraCenterLat = targetLat
                        cameraCenterLng = targetLng
                        activeClusterStores = emptyList()
                        onSelectSearchCenter(targetLat, targetLng, null)
                    },
                    shape = CircleShape,
                    color = DokonColors.CardSurface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, DokonColors.BrandRose.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .height(42.dp)
                        .testTag("map_search_this_area_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (uiState.isFetchingNearbyStores) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = DokonColors.BrandRose,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = "Shu hududda qidirish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Compact Floating AI Results Strip (1–5 real stores + 1-line AI Moslik Izohi)
            AnimatedVisibility(
                visible = uiState.aiSearchResult != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.aiSearchResult?.let { aiRes ->
                    AiSearchResultsOverlayCard(
                        result = aiRes,
                        storeMetricsById = storeMetrics.associateBy { it.store.id },
                        selectedStoreId = uiState.selectedMapStoreId,
                        onSelectStore = { metric ->
                            activeClusterStores = emptyList()
                            onSelectStore(metric.store.id)
                            mapViewRef?.controller?.animateTo(
                                GeoPoint(metric.store.displayLat, metric.store.displayLng)
                            )
                        },
                        onDismiss = onClearAiSearch
                    )
                }
            }
        }

        if (showFiltersSheet) {
            SmartMapFiltersBottomSheet(
                radiusMeters = uiState.mapRadiusMeters,
                selectedStoreTypes = uiState.selectedStoreTypes,
                activeLens = uiState.activeMapLens,
                activeMapFilter = uiState.activeMapFilter,
                isFetchingNearby = uiState.isFetchingNearbyStores,
                searchCenterLabel = uiState.searchCenterLabel.ifBlank { uiState.selectedDistrict },
                hasLiveGps = uiState.hasLiveGps,
                isCustomSearchCenter = uiState.isCustomSearchCenter,
                onUseMyGpsCenter = {
                    activeClusterStores = emptyList()
                    locationPermLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                },
                onSelectSearchArea = { lat, lng, label ->
                    activeClusterStores = emptyList()
                    cameraCenterLat = lat
                    cameraCenterLng = lng
                    onSelectSearchCenter(lat, lng, label)
                    mapViewRef?.controller?.animateTo(GeoPoint(lat, lng))
                },
                onSelectRadius = { meters ->
                    activeClusterStores = emptyList()
                    onSelectRadius(meters)
                },
                onToggleStoreType = { code ->
                    activeClusterStores = emptyList()
                    onToggleStoreType(code)
                },
                onClearStoreTypes = {
                    activeClusterStores = emptyList()
                    onClearStoreTypes()
                },
                onSelectLens = { lens -> onSelectLens(lens) },
                onSelectMapFilter = { filter -> onSelectFilter(filter) },
                onRefreshNearby = {
                    val center = mapViewRef?.mapCenter
                    val queryLat = center?.latitude ?: uiState.searchCenterLat
                    val queryLng = center?.longitude ?: uiState.searchCenterLng
                    onRefreshNearbyStores(queryLat, queryLng)
                },
                onResetAll = {
                    activeClusterStores = emptyList()
                    onSelectRadius(1000)
                    onClearStoreTypes()
                    onSelectLens(MapLens.QUALITY)
                    onSelectFilter(MapFilter.BARCHASI)
                },
                onDismiss = { showFiltersSheet = false }
            )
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

            Dialog(
                onDismissRequest = { if (!isSubmitting) showAddStoreDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Yangi do'kon qo'shish",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                            IconButton(
                                onClick = { if (!isSubmitting) showAddStoreDialog = false },
                                enabled = !isSubmitting,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Yopish",
                                    tint = DokonColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Drag-to-Pin: Interactive Zoom 19.5 Entrance Picker Map
                        EntrancePinPickerMap(
                            userLat = uiState.userLat,
                            userLng = uiState.userLng,
                            entranceLat = addStoreTargetLat,
                            entranceLng = addStoreTargetLng,
                            distMeters = distMeters,
                            within100m = within100m,
                            enabled = !isSubmitting,
                            onEntranceMoved = { newLat, newLng ->
                                addStoreTargetLat = newLat
                                addStoreTargetLng = newLng
                            }
                        )

                        if (uiState.isMockLocationDetected) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DokonColors.DangerRedSoft,
                                border = BorderStroke(1.dp, DokonColors.DangerRedBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_store_mock_gps_warning")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = DokonColors.DangerRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Soxta GPS (Mock Location) aniqlandi! Yangi do'kon qo'shish uchun soxta joylashuvni o'chiring va haqiqiy GPS ni yoqing.",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.DangerRedDark
                                    )
                                }
                            }
                        } else if (!within100m) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DokonColors.DangerRedSoft,
                                border = BorderStroke(1.dp, DokonColors.DangerRedBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("add_store_distance_warning")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = DokonColors.DangerRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Eshik pini GPS nuqtangizdan $distMeters m uzoqda. 100 m radius ichiga qaytarmaguncha yuborib bo'lmaydi.",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.DangerRedDark
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Pinni aynan do'kon kirish eshigi ustiga qo'ying ($distMeters m). Moderatsiyadan so'ng xaritada ko'rinadi.",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                        }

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

                        val types = StoreType.entries.map { it.code to it.shortLabelUz }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(types) { (code, title) ->
                                val selected = newType == code
                                Surface(
                                    onClick = { if (!isSubmitting) newType = code },
                                    shape = CircleShape,
                                    color = if (selected) DokonColors.JetBlack else DokonColors.CanvasBackground,
                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
                            label = { Text("Mo'ljal (ixtiyoriy)") },
                            placeholder = { Text("Masalan: 1-qavat, o'ngdagi eshik yoki Dorixona yonida") },
                            singleLine = true,
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("add_store_landmark_input")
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
                                enabled = !uiState.isMockLocationDetected && !isSubmitting && !isProcessingPhoto && within100m && newName.isNotBlank() && capturedPhotoBytes != null,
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

        // Left Floating Vertical Zoom (+ / −) Capsule
        if (!isListMode) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DokonColors.CardSurface,
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, DokonColors.CardBorder.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp, bottom = 148.dp)
                    .width(48.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = { mapViewRef?.controller?.zoomIn() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_zoom_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Xaritani kattalashtirish",
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(1.dp)
                            .background(DokonColors.CardBorder)
                    )
                    IconButton(
                        onClick = { mapViewRef?.controller?.zoomOut() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_zoom_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Xaritani kichiklashtirish",
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Right Floating Circular Controls: GPS Recenter + List/Map Toggle + Add Business
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    shape = CircleShape,
                    color = DokonColors.CardSurface,
                    shadowElevation = 5.dp,
                    border = BorderStroke(
                        1.dp,
                        if (uiState.hasLiveGps && !uiState.isCustomSearchCenter) {
                            DokonColors.BrandRose.copy(alpha = 0.55f)
                        } else {
                            DokonColors.CardBorder.copy(alpha = 0.7f)
                        }
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("map_recenter_fab")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "Mening GPS joylashuvim",
                            tint = if (uiState.hasLiveGps && !uiState.isCustomSearchCenter) {
                                DokonColors.BrandRose
                            } else {
                                DokonColors.JetBlack
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Surface(
                onClick = { isListMode = !isListMode },
                shape = CircleShape,
                color = if (isListMode) DokonColors.JetBlack else DokonColors.CardSurface,
                shadowElevation = 5.dp,
                border = BorderStroke(
                    1.dp,
                    if (isListMode) DokonColors.JetBlack else DokonColors.CardBorder.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("map_list_toggle_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isListMode) Icons.Rounded.Map else Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = if (isListMode) "Xarita ko'rinishi" else "Ro'yxat ko'rinishi",
                        tint = if (isListMode) Color.White else DokonColors.JetBlack,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Surface(
                onClick = {
                    val center = mapViewRef?.mapCenter
                    val initLat = center?.latitude ?: uiState.userLat
                    val initLng = center?.longitude ?: uiState.userLng
                    val initDist = FloatArray(1)
                    android.location.Location.distanceBetween(
                        uiState.userLat, uiState.userLng,
                        initLat, initLng,
                        initDist
                    )
                    if (initDist[0] <= 100f) {
                        addStoreTargetLat = initLat
                        addStoreTargetLng = initLng
                    } else {
                        addStoreTargetLat = uiState.userLat
                        addStoreTargetLng = uiState.userLng
                    }
                    showAddStoreDialog = true
                },
                shape = CircleShape,
                color = DokonColors.CardSurface,
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, DokonColors.CardBorder.copy(alpha = 0.7f)),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("map_add_store_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AddBusiness,
                        contentDescription = "Yangi do'kon qo'shish",
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Building Cluster Horizontal Bottom Strip (for stores within 15m of each other)
        AnimatedVisibility(
            visible = !isListMode && activeClusterStores.isNotEmpty(),
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 112.dp)
        ) {
            BuildingClusterBottomStrip(
                clusterStores = activeClusterStores,
                activeLens = uiState.activeMapLens,
                cheapestBasketPrice = cheapestBasketPrice,
                onSelectStoreFromCluster = { metric ->
                    activeClusterStores = emptyList()
                    onSelectStore(metric.store.id)
                    mapViewRef?.controller?.animateTo(
                        GeoPoint(metric.store.displayLat, metric.store.displayLng)
                    )
                },
                onDismiss = { activeClusterStores = emptyList() }
            )
        }

        // Floating Bottom Store Card with guaranteed 112.dp + navigationBarsPadding() clearance above Scanner FAB
        AnimatedVisibility(
            visible = !isListMode && activeClusterStores.isEmpty() && selectedMetric != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 112.dp)
        ) {
            selectedMetric?.let { metric ->
                SmartMapBottomStoreCard(
                    metric = metric,
                    storeAlerts = uiState.alerts.filter { it.storeId == metric.store.id },
                    activeDeals = activeDealsByStore[metric.store.id].orEmpty(),
                    activeLens = uiState.activeMapLens,
                    cheapestBasketPrice = cheapestBasketPrice,
                    activeMapFilter = uiState.activeMapFilter,
                    onOpenStoreProfile = { onOpenStoreProfile(metric.store.id) },
                    onReportIssue = { onReportStoreIssue(metric.store.id) },
                    onDismiss = { onSelectStore(null) },
                    realDeals = activeRealDealsByStore[metric.store.id].orEmpty(),
                    aiMatchReason = aiMatchByStoreId[metric.store.id]?.reason
                )
            }
        }

        // Empty-radius hint pill on map when no store falls inside selected radius
        AnimatedVisibility(
            visible = !isListMode && filteredStores.isEmpty() && activeClusterStores.isEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 118.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = DokonColors.JetBlack.copy(alpha = 0.92f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${formatRadiusLabel(uiState.mapRadiusMeters)} ichida do'kon topilmadi",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1
                    )
                    if (uiState.mapRadiusMeters < 5000) {
                        Surface(
                            onClick = { onSelectRadius(5000) },
                            shape = CircleShape,
                            color = DokonColors.BrandRose
                        ) {
                            Text(
                                text = "5 km",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiSearchResultsOverlayCard(
    result: AiMapSearchResult,
    storeMetricsById: Map<String, StoreComputedMetrics>,
    selectedStoreId: String?,
    onSelectStore: (StoreComputedMetrics) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DokonColors.CardSurface.copy(alpha = 0.97f),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_ai_results_card")
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (result.isSuccess && result.matches.isNotEmpty()) {
                            "AI Tavsiya · ${result.matches.size} ta mos do'kon"
                        } else if (result.isSuccess) {
                            "AI Qidiruv"
                        } else {
                            "AI Qidiruv xatosi"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("map_ai_results_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "AI natijasini yopish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            val summaryText = if (result.isSuccess) result.summary else result.errorMessage.orEmpty()
            if (summaryText.isNotBlank()) {
                Text(
                    text = summaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (result.isSuccess) DokonColors.TextSecondary else DokonColors.DangerRedDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            if (result.isSuccess && result.matches.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(result.matches, key = { it.storeId }) { match ->
                        val metric = storeMetricsById[match.storeId] ?: return@items
                        val isSelected = selectedStoreId == match.storeId
                        Surface(
                            onClick = { onSelectStore(metric) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) DokonColors.JetBlack else DokonColors.CanvasBackground,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) DokonColors.BrandRose else DokonColors.CardBorder
                            ),
                            modifier = Modifier
                                .width(228.dp)
                                .testTag("ai_match_card_${match.storeId}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "#${match.rank} ${metric.store.name}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (isSelected) Color.White else DokonColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatDistance(metric.distanceMeters),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) DokonColors.SoftCoral else DokonColors.TextSecondary
                                    )
                                }
                                Text(
                                    text = match.reason,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White.copy(alpha = 0.88f) else DokonColors.TextSecondary,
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
}

@Composable
private fun StoreListRowCard(
    metric: StoreComputedMetrics,
    activeLens: MapLens,
    cheapestBasketPrice: Int,
    isCartFilter: Boolean,
    realDeals: List<RealDeal> = emptyList(),
    aiMatchReason: String? = null,
    onClick: () -> Unit
) {
    val lensVisual = resolveLensVisual(activeLens, metric, cheapestBasketPrice)
    val bestRealPct = realDeals.maxOfOrNull { it.effectiveDiscountPercent } ?: 0
    CrispCard(
        cornerRadius = 18.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StorefrontThumb(
                photoUrl = metric.store.effectiveStorefrontPhotoUrl,
                contentDescription = metric.store.fullTitle,
                width = 52.dp,
                height = 52.dp,
                cornerRadius = 12.dp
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
                    text = "${metric.store.storeType} · ${formatDistance(metric.distanceMeters)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!aiMatchReason.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = aiMatchReason,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.BrandRose,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (!lensVisual.cardLabelText.equals(metric.store.storeType, ignoreCase = true)) {
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusPill(
                        text = lensVisual.cardLabelText,
                        backgroundColor = lensVisual.containerColor,
                        contentColor = lensVisual.contentColor
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                if (realDeals.isNotEmpty()) {
                    StatusPill(
                        text = if (bestRealPct > 0) "-$bestRealPct%" else "${realDeals.size} chegirma",
                        backgroundColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    )
                } else if (FeatureFlags.ENABLE_SMART_BASKET && metric.cartTotalUzs > 0) {
                    Text(
                        text = if (isCartFilter) formatSom(metric.cartTotalUzs) else formatShortSom(metric.cartTotalUzs),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (FeatureFlags.ENABLE_COMPLAINTS && metric.overdueAlertsCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusPill(
                        text = "${metric.overdueAlertsCount} shikoyat",
                        backgroundColor = DokonColors.DangerRedSoft,
                        contentColor = DokonColors.DangerRedDark
                    )
                }
            }
        }
    }
}

private fun createClusterBadgeDrawable(
    context: Context,
    count: Int,
    tier: StoreTier,
    isSelected: Boolean
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val outerSize = (46f * density).toInt()
    val bitmap = Bitmap.createBitmap(outerSize, outerSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val c = outerSize / 2f

    val accentHex = when (tier) {
        StoreTier.GREEN -> "#10B981"
        StoreTier.AMBER -> "#F59E0B"
        StoreTier.RED -> "#991B1B"
    }

    // Translucent outer halo
    canvas.drawCircle(
        c,
        c,
        c - 1f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor(if (isSelected) "#44E11D48" else "#3318181B")
        }
    )

    // Solid inner circle
    canvas.drawCircle(
        c,
        c,
        16.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor(if (isSelected) "#E11D48" else "#18181B")
        }
    )

    // Crisp status border ring
    canvas.drawCircle(
        c,
        c,
        16.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.4f * density
            color = android.graphics.Color.parseColor(if (isSelected) "#FFFFFF" else accentHex)
        }
    )

    // Count label
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 13.5f * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        color = android.graphics.Color.WHITE
        textAlign = Paint.Align.CENTER
    }
    val fm = textPaint.fontMetrics
    val textY = c - (fm.ascent + fm.descent) / 2f
    canvas.drawText(count.toString(), c, textY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createStorePillDrawable(
    context: Context,
    label: String,
    tier: StoreTier,
    hasNominationRing: Boolean,
    isSelected: Boolean,
    isDealHighlight: Boolean = false,
    isNeutral: Boolean = false
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = (if (isSelected) 12.8f else 11.8f) * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        color = when {
            isSelected -> android.graphics.Color.WHITE
            isDealHighlight -> android.graphics.Color.parseColor("#9F1239")
            isNeutral -> android.graphics.Color.parseColor("#475569")
            else -> android.graphics.Color.parseColor("#18181B")
        }
    }

    val dotRadius = 4.2f * density
    val padH = 10.5f * density
    val padV = 6.2f * density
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
        isNeutral -> "#64748B"
        tier == StoreTier.GREEN -> "#10B981"
        tier == StoreTier.AMBER -> "#F59E0B"
        else -> "#991B1B"
    }
    val softFillHex = when {
        isDealHighlight -> "#FFF1F2"
        isNeutral -> "#F1F5F9"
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

private fun createCompactStorePinDrawable(
    context: Context,
    tier: StoreTier,
    isDealHighlight: Boolean = false,
    isNeutral: Boolean = false
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val circleRadius = (if (isDealHighlight) 11.5f else 9.5f) * density
    val pointerH = 5.5f * density
    val pad = 3.5f * density
    val bmpW = ((circleRadius + pad) * 2).toInt()
    val bmpH = (circleRadius * 2 + pointerH + pad * 2).toInt()
    val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val cx = bmpW / 2f
    val cy = pad + circleRadius

    val fillHex = when {
        isDealHighlight -> "#E11D48"
        isNeutral -> "#475569"
        tier == StoreTier.GREEN -> "#10B981"
        tier == StoreTier.AMBER -> "#F59E0B"
        else -> "#991B1B"
    }

    // Soft outer halo for crisp legibility over OSM map tiles
    canvas.drawCircle(
        cx,
        cy,
        circleRadius + 2.2f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#2E18181B")
        }
    )

    // Bottom pin pointer triangle
    val pointerPath = android.graphics.Path().apply {
        moveTo(cx - 4.8f * density, cy + circleRadius - 2f * density)
        lineTo(cx + 4.8f * density, cy + circleRadius - 2f * density)
        lineTo(cx, cy + circleRadius + pointerH)
        close()
    }
    canvas.drawPath(
        pointerPath,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.WHITE
        }
    )

    // Crisp white outer ring
    canvas.drawCircle(
        cx,
        cy,
        circleRadius,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.WHITE
        }
    )

    // Colored inner pin core
    canvas.drawCircle(
        cx,
        cy,
        circleRadius - 2.2f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.parseColor(fillHex)
        }
    )

    if (isDealHighlight) {
        // Crisp white '%' glyph for deal pins
        val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10.5f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
        }
        val fm = pctPaint.fontMetrics
        canvas.drawText("%", cx, cy - (fm.ascent + fm.descent) / 2f, pctPaint)
    } else {
        // Clean white center dot
        canvas.drawCircle(
            cx,
            cy,
            3.0f * density,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                color = android.graphics.Color.WHITE
            }
        )
    }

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

private fun createLiveGpsDotDrawable(context: Context): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val size = (28f * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val c = size / 2f

    canvas.drawCircle(
        c, c, c,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#332563EB") }
    )
    canvas.drawCircle(
        c, c, 8f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    )
    canvas.drawCircle(
        c, c, 5.5f * density,
        Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.parseColor("#2563EB") }
    )
    return BitmapDrawable(context.resources, bitmap)
}

internal fun processCapturedStorePhoto(file: File): Pair<ByteArray, Bitmap>? {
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
