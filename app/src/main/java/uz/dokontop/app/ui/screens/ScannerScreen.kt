package uz.dokontop.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import uz.dokontop.app.data.AlertType
import uz.dokontop.app.data.DiscountStatus
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.ScannerMode
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatSom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    initialMode: ScannerMode = ScannerMode.EXPIRED,
    preselectedStoreId: String? = null,
    storeMetrics: List<StoreComputedMetrics>,
    products: List<Product>,
    onClose: () -> Unit,
    onSubmitReport: (storeId: String, productName: String, visual: ProductVisualType, alertType: AlertType, note: String) -> Unit,
    onLogSoliqReceipt: (storeId: String, totalUzs: Int, savedUzs: Int) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedMode by remember { mutableStateOf(initialMode) }
    var flashEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraBindFailed by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Selected GPS Store (defaults to preselected or nearest store)
    var selectedStoreId by remember(preselectedStoreId, storeMetrics) {
        val defaultId = preselectedStoreId
            ?: storeMetrics.firstOrNull { it.store.id == "baraka_chilonzor" }?.store?.id
            ?: storeMetrics.firstOrNull()?.store?.id
            ?: "baraka_chilonzor"
        mutableStateOf(defaultId)
    }
    val activeStore = remember(selectedStoreId, storeMetrics) {
        storeMetrics.firstOrNull { it.store.id == selectedStoreId } ?: storeMetrics.firstOrNull()
    }

    // Interactive Overlays & Sheets
    var showStorePicker by remember { mutableStateOf(false) }
    var showDemoSheet by remember { mutableStateOf(false) }
    var showReportConfirmSheet by remember { mutableStateOf(false) }
    var scannedBarcodeProduct by remember { mutableStateOf<Product?>(null) }
    var scannedReceiptStoreId by remember { mutableStateOf<String?>(null) }

    // Pre-selected product in confirmation sheet
    var reportProductName by remember { mutableStateOf("Sut Musaffo 3.2% · 1L") }
    var reportVisual by remember { mutableStateOf(ProductVisualType.MILK) }
    var reportNote by remember { mutableStateOf("") }

    // Subtle scan line animation
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanProgress by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121214))
    ) {
        // 1. Live CameraX Preview OR Stylized Retail Shelf Fallback
        if (hasCameraPermission && !cameraBindFailed) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                    val providerFuture = ProcessCameraProvider.getInstance(ctx)
                    providerFuture.addListener(
                        {
                            try {
                                val provider = providerFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                provider.unbindAll()
                                val cam = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview
                                )
                                boundCamera = cam
                            } catch (_: Exception) {
                                cameraBindFailed = true
                            }
                        },
                        ContextCompat.getMainExecutor(ctx)
                    )
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
            DisposableEffect(Unit) {
                onDispose {
                    boundCamera = null
                }
            }
        } else {
            // Graceful fallback preview (e.g. emulator without camera or permission declined)
            SimulatedShelfCameraBackdrop(
                hasPermission = hasCameraPermission,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) }
            )
        }

        // Subtle dark vignette at top & bottom for legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.65f),
                            0.22f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // 2. Top Translucent Bar: Close, Live GPS Store Pill, Demo Test, Flash
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onClose,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("scanner_close_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Yopish",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Live GPS Store Pill
                Surface(
                    onClick = { showStorePicker = true },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.62f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                        .height(44.dp)
                        .testTag("scanner_gps_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(DokonColors.QualityGreen)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val storeLabel = activeStore?.let {
                            "GPS: ${it.store.fullTitle} (${formatDistance(it.distanceMeters.coerceAtMost(180))})"
                        } ?: "GPS: Baraka Market · Chilonzor"
                        Text(
                            text = storeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = {
                        flashEnabled = !flashEnabled
                        boundCamera?.cameraControl?.enableTorch(flashEnabled)
                    },
                    shape = CircleShape,
                    color = if (flashEnabled) DokonColors.BrandRose else Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (flashEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                            contentDescription = "Chiroq",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Subtle Demo Test Pill for instant indoor MVP testing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = { showDemoSheet = true },
                    shape = CircleShape,
                    color = DokonColors.JetBlack.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, DokonColors.SoftCoral.copy(alpha = 0.7f)),
                    modifier = Modifier.testTag("scanner_demo_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = DokonColors.SoftCoral,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Demo test",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 3. Center Crisp White & Rose (#E11D48) Scanning Brackets
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 110.dp)
                .size(252.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 4.dp.toPx()
                val corner = 34.dp.toPx()
                val w = size.width
                val h = size.height
                val leftAccent = Color.White
                val rightAccent = DokonColors.BrandRose

                // Top-left (White)
                drawLine(leftAccent, Offset(0f, corner), Offset(0f, 0f), stroke, StrokeCap.Round)
                drawLine(leftAccent, Offset(0f, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)
                // Top-right (Brand Rose)
                drawLine(rightAccent, Offset(w - corner, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                drawLine(rightAccent, Offset(w, 0f), Offset(w, corner), stroke, StrokeCap.Round)
                // Bottom-left (White)
                drawLine(leftAccent, Offset(0f, h - corner), Offset(0f, h), stroke, StrokeCap.Round)
                drawLine(leftAccent, Offset(0f, h), Offset(corner, h), stroke, StrokeCap.Round)
                // Bottom-right (Brand Rose)
                drawLine(rightAccent, Offset(w - corner, h), Offset(w, h), stroke, StrokeCap.Round)
                drawLine(rightAccent, Offset(w, h - corner), Offset(w, h), stroke, StrokeCap.Round)

                // Subtle live scan line in Brand Rose
                val y = h * scanProgress
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, DokonColors.BrandRose.copy(alpha = 0.85f), Color.Transparent)
                    ),
                    start = Offset(12.dp.toPx(), y),
                    end = Offset(w - 12.dp.toPx(), y),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // 4. Floating Instant Scan Result Card (for Barcode or Soliq QR in Skaner mode)
        AnimatedVisibility(
            visible = scannedBarcodeProduct != null && selectedMode == ScannerMode.SCANNER,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 224.dp)
        ) {
            scannedBarcodeProduct?.let { prod ->
                val activePrice = activeStore?.let { prod.priceByStore[it.store.id] } ?: (prod.minPriceUzs + 2700)
                val diff = (activePrice - prod.minPriceUzs).coerceAtLeast(0)
                Surface(
                    onClick = { onOpenProduct(prod.id) },
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${prod.name} · ${prod.unitLabel}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Yopish",
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { scannedBarcodeProduct = null }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatSom(activePrice),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                            if (prod.discountStatus == DiscountStatus.FAKE_DISCOUNT || diff > 2000) {
                                StatusPill(
                                    text = if (prod.discountStatus == DiscountStatus.FAKE_DISCOUNT) "Soxta chegirma!" else "Bozordan qimmat",
                                    backgroundColor = DokonColors.DangerRed,
                                    contentColor = Color.White
                                )
                            } else {
                                StatusPill(
                                    text = "Haqiqiy narx ✓",
                                    backgroundColor = DokonColors.QualityGreenSoft,
                                    contentColor = DokonColors.QualityGreenDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val bestUnit = prod.bestValueVariant
                        Text(
                            text = if (diff > 0) {
                                "Havas'da ${formatSom(diff)} arzonroq (1${bestUnit?.baseUnitLabel ?: "L"}: ${formatSom(prod.minPriceUzs, false)}) →"
                            } else {
                                "Eng foydali narx! Batafsil tahlilni ochish →"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.QualityGreenDark
                        )
                    }
                }
            }
        }

        // Soliq QR Receipt Scanned Card
        AnimatedVisibility(
            visible = scannedReceiptStoreId != null && selectedMode == ScannerMode.SCANNER,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 224.dp)
        ) {
            scannedReceiptStoreId?.let { storeId ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DokonColors.JetBlack,
                    border = BorderStroke(1.dp, DokonColors.SoftCoral.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = DokonColors.SoftCoral
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Soliq QR chek aniqlandi",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Jami: 128 400 so'm · Taxminiy tejash: 14 200 so'm (+15 ball)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onLogSoliqReceipt(storeId, 128_400, 14_200)
                                scannedReceiptStoreId = null
                                onClose()
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.BrandRose,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Text(
                                text = "Chekni saqlash va baholash",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
            }
        }

        // 5. Bottom Dark Glass Control Dock (3 Modes + Live Shutter)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color(0xEB141417))
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 3-Mode Pill Switcher (Active mode pill in #FFFFFF with #18181B text)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.09f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ScannerMode.entries.forEach { mode ->
                    val active = selectedMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(if (active) Color.White else Color.Transparent)
                            .clickable {
                                selectedMode = mode
                                scannedBarcodeProduct = null
                                scannedReceiptStoreId = null
                            }
                            .testTag("scanner_mode_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.titleUz,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (active) DokonColors.JetBlack else Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Live Shutter / Scan Trigger
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .border(3.dp, DokonColors.BrandRose, CircleShape)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable {
                        when (selectedMode) {
                            ScannerMode.EXPIRED -> {
                                reportProductName = "Sut Musaffo 3.2% · 1L"
                                reportVisual = ProductVisualType.MILK
                                showReportConfirmSheet = true
                            }
                            ScannerMode.OVERPRICED -> {
                                reportProductName = "Kungaboqar yog'i Oleyna · 1L"
                                reportVisual = ProductVisualType.OIL
                                showReportConfirmSheet = true
                            }
                            ScannerMode.SCANNER -> {
                                scannedReceiptStoreId = null
                                scannedBarcodeProduct = products.firstOrNull { it.id == "oleyna_oil" } ?: products.firstOrNull()
                            }
                        }
                    }
                    .testTag("scanner_shutter_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (selectedMode == ScannerMode.SCANNER) Icons.Rounded.QrCodeScanner else Icons.Rounded.CameraAlt,
                    contentDescription = "Jonli rasmga olish",
                    tint = DokonColors.JetBlack,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Faqat jonli kamera · GPS avtomatik ulanadi",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1
            )
        }
    }

    // Store GPS Picker Sheet
    if (showStorePicker) {
        ModalBottomSheet(
            onDismissRequest = { showStorePicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Yaqin do'konni aniqlashtiring",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "GPS bo'yicha 200 m radiusdagi do'konlar",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
                storeMetrics.take(6).forEach { m ->
                    val chosen = m.store.id == selectedStoreId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (chosen) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface)
                            .clickable {
                                selectedStoreId = m.store.id
                                showStorePicker = false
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
                                text = formatDistance(m.distanceMeters),
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                        if (chosen) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DokonColors.QualityGreen
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Demo Test Quick-Action Sheet
    if (showDemoSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDemoSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Tezkor sinov (Demo test)",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Bino ichida barcha oqimlarni 1 bosishda sinab ko'ring:",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )

                DemoActionRow(
                    title = "1. Muddati o'tgan sut rasmini olish",
                    subtitle = "24 soatlik yopiq ogohlantirish + Biznes kabinet taymeri (+20 ball)",
                    icon = Icons.Rounded.ReportProblem,
                    onClick = {
                        selectedMode = ScannerMode.EXPIRED
                        reportProductName = "Sut Musaffo 3.2% · 1L"
                        reportVisual = ProductVisualType.MILK
                        reportNote = "Qutida yaroqlilik muddati kecha tugagan."
                        showDemoSheet = false
                        showReportConfirmSheet = true
                    }
                )
                DemoActionRow(
                    title = "2. Shtrix-kod skanerlash (Oleyna 1L)",
                    subtitle = "Yaqin do'konlar bilan narx taqqoslash va soxta chegirma tekshiruvi",
                    icon = Icons.Rounded.QrCodeScanner,
                    onClick = {
                        selectedMode = ScannerMode.SCANNER
                        scannedReceiptStoreId = null
                        scannedBarcodeProduct = products.firstOrNull { it.id == "oleyna_oil" }
                        showDemoSheet = false
                    }
                )
                DemoActionRow(
                    title = "3. Soliq QR chek skanerlash (Havas)",
                    subtitle = "Xarajatlarni saqlash (+15 ball) + 3x ta'sirli tezkor baholash",
                    icon = Icons.Rounded.ReceiptLong,
                    onClick = {
                        selectedMode = ScannerMode.SCANNER
                        scannedBarcodeProduct = null
                        scannedReceiptStoreId = "havas_yunusobod"
                        showDemoSheet = false
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Live Photo Confirmation Sheet (Expired / Overpriced)
    if (showReportConfirmSheet) {
        val isExpired = selectedMode == ScannerMode.EXPIRED
        val quickItems = listOf(
            "Sut Musaffo 3.2% · 1L" to ProductVisualType.MILK,
            "Saryog' President · 200g" to ProductVisualType.BUTTER,
            "Tuxum 10 dona · C1" to ProductVisualType.EGGS,
            "Kungaboqar yog'i Oleyna · 1L" to ProductVisualType.OIL,
            "Mol go'shti · 1 kg" to ProductVisualType.MEAT
        )

        ModalBottomSheet(
            onDismissRequest = { showReportConfirmSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProductThumbnail(visualType = reportVisual, size = 56.dp, cornerRadius = 14.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = if (isExpired) "Jonli rasm · 24 soatlik yopiq ogohlantirish" else "Jonli rasm · Qimmat narx",
                            backgroundColor = if (isExpired) DokonColors.WarningAmberSoft else DokonColors.SubtleSurface,
                            contentColor = if (isExpired) DokonColors.WarningAmberDark else DokonColors.JetBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeStore?.store?.fullTitle ?: "Baraka Market · Chilonzor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                    }
                }

                Text(
                    text = "Mahsulotni tanlang",
                    style = MaterialTheme.typography.labelLarge,
                    color = DokonColors.TextPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(quickItems) { (title, visual) ->
                        val active = reportProductName == title
                        Surface(
                            onClick = {
                                reportProductName = title
                                reportVisual = visual
                            },
                            shape = CircleShape,
                            color = if (active) DokonColors.JetBlack else DokonColors.SubtleSurface
                        ) {
                            Text(
                                text = title.substringBefore(" ·"),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else DokonColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reportNote,
                    onValueChange = { reportNote = it },
                    label = {
                        Text(
                            if (isExpired) "Yaroqlilik muddati izohi (ixtiyoriy)"
                            else "Rastadagi narx (ixtiyoriy)"
                        )
                    },
                    placeholder = {
                        Text(if (isExpired) "Masalan: Muddati 2 kun oldin tugagan" else "Masalan: 23 500 so'm yozilgan")
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (isExpired) {
                        "Xabar darhol ommaviy bo'lmaydi. Do'kon egasiga muammoni hal qilish uchun 24 soat vaqt beriladi."
                    } else {
                        "Narx hudud bo'yicha o'rtacha qiymat bilan taqqoslanadi."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )

                Button(
                    onClick = {
                        val storeId = activeStore?.store?.id ?: "baraka_chilonzor"
                        onSubmitReport(
                            storeId,
                            reportProductName,
                            reportVisual,
                            if (isExpired) AlertType.EXPIRED_PRODUCT else AlertType.OVERPRICED,
                            reportNote
                        )
                        showReportConfirmSheet = false
                        onClose()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_submit_report_button")
                ) {
                    Text(
                        text = if (isExpired) "Yuborish (+20 ball)" else "Yuborish (+10 ball)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DemoActionRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = DokonColors.SubtleSurface,
        border = BorderStroke(1.dp, DokonColors.CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DokonColors.SoftRoseTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DokonColors.BrandRose,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SimulatedShelfCameraBackdrop(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF18181B), Color(0xFF27272A), Color(0xFF121214))
                )
            )
    ) {
        // Stylized supermarket shelves canvas for clean emulator preview
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shelfRows = listOf(0.28f, 0.46f, 0.64f)
            shelfRows.forEach { yFrac ->
                val y = size.height * yFrac
                drawRect(
                    color = Color.White.copy(alpha = 0.08f),
                    topLeft = Offset(0f, y),
                    size = Size(size.width, 10.dp.toPx())
                )
                for (i in 0..6) {
                    val x = size.width * (0.06f + i * 0.135f)
                    val isOil = i < 4
                    drawRoundRect(
                        color = if (isOil) Color(0xFFD97706).copy(alpha = 0.35f) else Color(0xFF3B82F6).copy(alpha = 0.30f),
                        topLeft = Offset(x, y - 62.dp.toPx()),
                        size = Size(38.dp.toPx(), 60.dp.toPx()),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }
        }

        if (!hasPermission) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 190.dp, start = 32.dp, end = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    onClick = onRequestPermission,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = DokonColors.SoftCoral,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Kameraga ruxsat berish",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
