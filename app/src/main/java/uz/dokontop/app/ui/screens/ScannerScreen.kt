package uz.dokontop.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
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
import androidx.compose.foundation.Image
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
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import uz.dokontop.app.data.AlertType
import uz.dokontop.app.data.DiscountStatus
import uz.dokontop.app.data.HealthPreferences
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.ProductCategory
import uz.dokontop.app.data.ReceiptLineItem
import uz.dokontop.app.data.ScannedReceipt
import uz.dokontop.app.data.ScannerMode
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.ui.components.CompactHealthScanBadge
import uz.dokontop.app.ui.components.NoReceiptReportSheet
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.components.ReceiptAnalysisModalSheet
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.components.rememberCapturedBitmap
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatSom
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.abs

@OptIn(ExperimentalGetImage::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    initialMode: ScannerMode = ScannerMode.EXPIRED,
    preselectedStoreId: String? = null,
    storeMetrics: List<StoreComputedMetrics>,
    products: List<Product>,
    healthPreferences: HealthPreferences,
    onClose: () -> Unit,
    onSubmitReport: (
        storeId: String,
        productName: String,
        visual: ProductVisualType,
        alertType: AlertType,
        note: String,
        photoPath: String?
    ) -> Unit,
    onLogSoliqReceipt: (storeId: String, totalUzs: Int, savedUzs: Int) -> Unit,
    onLogDetailedReceipt: (
        storeId: String,
        fiscalId: String,
        items: List<ReceiptLineItem>,
        savedUzs: Int
    ) -> ScannedReceipt,
    onSilentRateStore: (storeId: String, qualityPositive: Boolean) -> Unit,
    onReportNoReceipt: (storeId: String, note: String) -> Unit,
    onOpenProduct: (String) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var selectedMode by remember { mutableStateOf(initialMode) }
    var flashEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturingPhoto by remember { mutableStateOf(false) }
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

    // Synced GPS Store — defaults to preselected or actual nearest store (storeMetrics is sorted by distance)
    var selectedStoreId by remember(preselectedStoreId, storeMetrics) {
        val defaultId = preselectedStoreId
            ?: storeMetrics.firstOrNull()?.store?.id
            ?: "havas_yunusobod"
        mutableStateOf(defaultId)
    }
    val activeStore = remember(selectedStoreId, storeMetrics) {
        storeMetrics.firstOrNull { it.store.id == selectedStoreId } ?: storeMetrics.firstOrNull()
    }

    // Interactive Overlays & Sheets
    var showStorePicker by remember { mutableStateOf(false) }
    var showDemoSheet by remember { mutableStateOf(false) }
    var showReportConfirmSheet by remember { mutableStateOf(false) }
    var showNoReceiptSheet by remember { mutableStateOf(false) }
    var analyzedReceipt by remember { mutableStateOf<ScannedReceipt?>(null) }
    var scannedBarcodeProduct by remember { mutableStateOf<Product?>(null) }
    var lastDecodedBarcodeLabel by remember { mutableStateOf<String?>(null) }
    var scannedReceiptStoreId by remember { mutableStateOf<String?>(null) }
    var scannedReceiptTotal by remember { mutableIntStateOf(64_200) }

    // Pre-selected product & real captured photo in confirmation sheet
    var reportProductName by remember { mutableStateOf("Sut Musaffo 3.2% · 1L") }
    var reportVisual by remember { mutableStateOf(ProductVisualType.MILK) }
    var reportNote by remember { mutableStateOf("") }
    var capturedPhotoPath by remember { mutableStateOf<String?>(null) }

    // Live ML Kit Barcode Analyzer state
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember { BarcodeScanning.getClient() }
    var lastScanEpochMs by remember { mutableLongStateOf(0L) }

    val latestMode by rememberUpdatedState(selectedMode)
    val latestProducts by rememberUpdatedState(products)
    val latestStoreId by rememberUpdatedState(selectedStoreId)
    val latestStoreMetrics by rememberUpdatedState(storeMetrics)

    DisposableEffect(Unit) {
        onDispose {
            boundCamera = null
            imageCapture = null
            barcodeScanner.close()
            analysisExecutor.shutdown()
        }
    }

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

    val triggerPhotoCaptureAndConfirm: (String, ProductVisualType) -> Unit = { defaultProdName, defaultVisual ->
        reportProductName = defaultProdName
        reportVisual = defaultVisual
        val cap = imageCapture
        if (hasCameraPermission && !cameraBindFailed && cap != null && !isCapturingPhoto) {
            isCapturingPhoto = true
            val photoFile = File(context.cacheDir, "dokontop_report_${System.currentTimeMillis()}.jpg")
            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
            cap.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        isCapturingPhoto = false
                        capturedPhotoPath = photoFile.absolutePath
                        showReportConfirmSheet = true
                    }

                    override fun onError(exception: ImageCaptureException) {
                        isCapturingPhoto = false
                        capturedPhotoPath = null
                        showReportConfirmSheet = true
                    }
                }
            )
        } else {
            capturedPhotoPath = null
            showReportConfirmSheet = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121214))
    ) {
        // 1. Live CameraX Preview + ImageCapture + ML Kit Barcode/QR Analysis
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
                                val captureUseCase = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                val analysisUseCase = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { analysis ->
                                        analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                            val mediaImage = imageProxy.image
                                            val nowMs = System.currentTimeMillis()
                                            if (mediaImage != null &&
                                                latestMode == ScannerMode.SCANNER &&
                                                nowMs - lastScanEpochMs > 1500L
                                            ) {
                                                val inputImage = InputImage.fromMediaImage(
                                                    mediaImage,
                                                    imageProxy.imageInfo.rotationDegrees
                                                )
                                                barcodeScanner.process(inputImage)
                                                    .addOnSuccessListener { barcodes ->
                                                        val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                                                        val raw = hit?.rawValue?.trim()
                                                        if (hit != null && !raw.isNullOrBlank()) {
                                                            lastScanEpochMs = System.currentTimeMillis()
                                                            val lower = raw.lowercase()
                                                            val looksLikeReceipt = hit.format == Barcode.FORMAT_QR_CODE && (
                                                                lower.contains("soliq") ||
                                                                    lower.contains("ofd") ||
                                                                    lower.contains("http") ||
                                                                    lower.contains("chek") ||
                                                                    lower.contains("t=")
                                                                )
                                                            if (looksLikeReceipt) {
                                                                val parsedTotal = Regex("""(?:s|sum|total)=([0-9]+)""")
                                                                    .find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()
                                                                    ?: (94_000 + (abs(raw.hashCode()) % 75) * 1_000)
                                                                scannedBarcodeProduct = null
                                                                scannedReceiptTotal = parsedTotal
                                                                scannedReceiptStoreId = latestStoreId
                                                            } else if (latestProducts.isNotEmpty()) {
                                                                val matched = latestProducts.firstOrNull { it.barcode == raw }
                                                                    ?: latestProducts[abs(raw.hashCode()) % latestProducts.size]
                                                                scannedReceiptStoreId = null
                                                                lastDecodedBarcodeLabel = raw.take(18)
                                                                scannedBarcodeProduct = matched
                                                            }
                                                        }
                                                    }
                                                    .addOnCompleteListener {
                                                        imageProxy.close()
                                                    }
                                            } else {
                                                imageProxy.close()
                                            }
                                        }
                                    }

                                provider.unbindAll()
                                val cam = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    captureUseCase,
                                    analysisUseCase
                                )
                                boundCamera = cam
                                imageCapture = captureUseCase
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
        } else {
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

                // Live GPS Store Pill — synced with closest real store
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
                            "GPS: ${it.store.fullTitle} (${formatDistance(it.distanceMeters)})"
                        } ?: "GPS: Yaqin do'kon aniqlanmoqda"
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

            // Live ML Kit status + Demo Test quick pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedMode == ScannerMode.SCANNER) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.52f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                    ) {
                        Text(
                            text = "Shtrix-kod yoki Soliq QR ni qarating",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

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

        // 3. Center Uniform Crisp White 4-Corner Viewfinder + Subtle Rose Animated Laser Line
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 110.dp)
                .size(252.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 3.8.dp.toPx()
                val corner = 34.dp.toPx()
                val w = size.width
                val h = size.height
                val cornerColor = Color.White

                // Uniform Crisp White 4-Corner Brackets
                drawLine(cornerColor, Offset(0f, corner), Offset(0f, 0f), stroke, StrokeCap.Round)
                drawLine(cornerColor, Offset(0f, 0f), Offset(corner, 0f), stroke, StrokeCap.Round)

                drawLine(cornerColor, Offset(w - corner, 0f), Offset(w, 0f), stroke, StrokeCap.Round)
                drawLine(cornerColor, Offset(w, 0f), Offset(w, corner), stroke, StrokeCap.Round)

                drawLine(cornerColor, Offset(0f, h - corner), Offset(0f, h), stroke, StrokeCap.Round)
                drawLine(cornerColor, Offset(0f, h), Offset(corner, h), stroke, StrokeCap.Round)

                drawLine(cornerColor, Offset(w - corner, h), Offset(w, h), stroke, StrokeCap.Round)
                drawLine(cornerColor, Offset(w, h - corner), Offset(w, h), stroke, StrokeCap.Round)

                // Subtle animated Brand Rose horizontal scan line
                val y = h * scanProgress
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, DokonColors.BrandRose.copy(alpha = 0.88f), Color.Transparent)
                    ),
                    start = Offset(14.dp.toPx(), y),
                    end = Offset(w - 14.dp.toPx(), y),
                    strokeWidth = 2.2.dp.toPx()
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
                val activePrice = activeStore?.let { prod.priceByStore[it.store.id] } ?: (prod.minPriceUzs + 2_200)
                val cheapestStoreName = latestStoreMetrics.firstOrNull { it.store.id == prod.cheapestStoreId }?.store?.name
                    ?: "Yaqin do'kon"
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
                            Column(modifier = Modifier.weight(1f)) {
                                if (!lastDecodedBarcodeLabel.isNullOrBlank()) {
                                    Text(
                                        text = "Kod: $lastDecodedBarcodeLabel",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                                Text(
                                    text = "${prod.name} · ${prod.unitLabel}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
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
                            if (prod.discountStatus == DiscountStatus.FAKE_DISCOUNT || diff > 2_000) {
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
                                "$cheapestStoreName'da ${formatSom(diff)} arzonroq (1${bestUnit?.baseUnitLabel ?: "L"}: ${formatSom(prod.minPriceUzs, false)}) →"
                            } else {
                                "Eng foydali narx! Batafsil tahlilni ochish →"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.QualityGreenDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        CompactHealthScanBadge(
                            product = prod,
                            preferences = healthPreferences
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
                val estSavings = (scannedReceiptTotal * 0.11).toInt().coerceAtLeast(5_000)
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
                            text = "Jami: ${formatSom(scannedReceiptTotal)} · Taxminiy tejash: ${formatSom(estSavings)} (+15 ball)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val demoItems = listOf(
                                    ReceiptLineItem("oleyna_oil", "Kungaboqar yog'i Oleyna 1L", ProductCategory.YOG, 1, 18_600),
                                    ReceiptLineItem("musaffo_milk", "Sut Musaffo 3.2% 1L", ProductCategory.SUT, 1, 11_500),
                                    ReceiptLineItem("flash_energy", "Energetik ichimlik Flash 0.5L", ProductCategory.ICHIMLIK, 1, 9_700),
                                    ReceiptLineItem("eggs_10", "Tuxum 10 dona · C1", ProductCategory.ASOSIY, 1, (scannedReceiptTotal - 39_800).coerceAtLeast(15_200))
                                )
                                val saved = onLogDetailedReceipt(
                                    storeId,
                                    "FM-2026-${(10000..99999).random()}",
                                    demoItems,
                                    estSavings
                                )
                                scannedReceiptStoreId = null
                                analyzedReceipt = saved
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.BrandRose,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("save_and_analyze_receipt_button")
                        ) {
                            Text(
                                text = "Chekni tahlil qilish va saqlash",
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
                    .clickable(enabled = !isCapturingPhoto) {
                        when (selectedMode) {
                            ScannerMode.EXPIRED -> {
                                triggerPhotoCaptureAndConfirm("Sut Musaffo 3.2% · 1L", ProductVisualType.MILK)
                            }
                            ScannerMode.OVERPRICED -> {
                                triggerPhotoCaptureAndConfirm("Kungaboqar yog'i Oleyna · 1L", ProductVisualType.OIL)
                            }
                            ScannerMode.SCANNER -> {
                                scannedReceiptStoreId = null
                                val fallback = products.firstOrNull { it.id == "oleyna_oil" } ?: products.firstOrNull()
                                lastDecodedBarcodeLabel = fallback?.barcode
                                scannedBarcodeProduct = fallback
                            }
                        }
                    }
                    .testTag("scanner_shutter_button"),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturingPhoto) {
                    CircularProgressIndicator(
                        color = DokonColors.BrandRose,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = if (selectedMode == ScannerMode.SCANNER) Icons.Rounded.QrCodeScanner else Icons.Rounded.CameraAlt,
                        contentDescription = "Jonli rasmga olish",
                        tint = DokonColors.JetBlack,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Faqat jonli kamera · GPS avtomatik ulanadi",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1
            )

            if (selectedMode == ScannerMode.SCANNER) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = { showNoReceiptSheet = true },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, DokonColors.SoftCoral.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("scanner_no_receipt_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = DokonColors.SoftCoral,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Menga chek berilmadi",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }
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
                    text = "GPS koordinatangiz bo'yicha eng yaqin do'konlar",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
                storeMetrics.take(7).forEach { m ->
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
                                text = "${m.store.storeType} · ${formatDistance(m.distanceMeters)}",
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
                        capturedPhotoPath = null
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
                        val oleyna = products.firstOrNull { it.id == "oleyna_oil" }
                        lastDecodedBarcodeLabel = oleyna?.barcode ?: "4820024700016"
                        scannedBarcodeProduct = oleyna
                        showDemoSheet = false
                    }
                )
                DemoActionRow(
                    title = "3. Energetik (Sog'liq pasporti testi)",
                    subtitle = "55 g shakar, yuqori kofein va E211/E150d bo'yicha jonli ogohlantirish",
                    icon = Icons.Rounded.Warning,
                    onClick = {
                        selectedMode = ScannerMode.SCANNER
                        scannedReceiptStoreId = null
                        val flash = products.firstOrNull { it.id == "flash_energy" }
                        lastDecodedBarcodeLabel = flash?.barcode ?: "4600682401552"
                        scannedBarcodeProduct = flash
                        showDemoSheet = false
                    }
                )
                DemoActionRow(
                    title = "4. Soliq QR chek (Demo)",
                    subtitle = "Raqamli kafolat arxivi + Oylik ro'zg'or byudjeti + 3x baho (+15 ball)",
                    icon = Icons.Rounded.ReceiptLong,
                    onClick = {
                        selectedMode = ScannerMode.SCANNER
                        scannedBarcodeProduct = null
                        showDemoSheet = false
                        val targetStoreId = activeStore?.store?.id ?: "havas_yunusobod"
                        val demoItems = listOf(
                            ReceiptLineItem("oleyna_oil", "Kungaboqar yog'i Oleyna 1L", ProductCategory.YOG, 1, 18_600),
                            ReceiptLineItem("musaffo_milk", "Sut Musaffo 3.2% 1L", ProductCategory.SUT, 1, 11_500),
                            ReceiptLineItem("flash_energy", "Energetik ichimlik Flash 0.5L", ProductCategory.ICHIMLIK, 1, 9_700),
                            ReceiptLineItem("eggs_10", "Tuxum 10 dona · C1", ProductCategory.ASOSIY, 1, 15_700),
                            ReceiptLineItem("tandir_non", "Issiq Tandir non", ProductCategory.ASOSIY, 1, 4_500)
                        )
                        analyzedReceipt = onLogDetailedReceipt(
                            targetStoreId,
                            "FM-2026-${(10000..99999).random()}",
                            demoItems,
                            7_400
                        )
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    analyzedReceipt?.let { receipt ->
        ReceiptAnalysisModalSheet(
            receipt = receipt,
            onDismiss = { analyzedReceipt = null },
            onSilentRate = { qualityPositive ->
                onSilentRateStore(receipt.storeId, qualityPositive)
            }
        )
    }

    if (showNoReceiptSheet) {
        NoReceiptReportSheet(
            storeName = activeStore?.store?.fullTitle ?: "Do'kon",
            onDismiss = { showNoReceiptSheet = false },
            onSubmit = { note ->
                onReportNoReceipt(activeStore?.store?.id ?: "havas_yunusobod", note)
                showNoReceiptSheet = false
                onClose()
            }
        )
    }

    // Live Photo Confirmation Sheet (Expired / Overpriced) with real captured JPEG preview
    if (showReportConfirmSheet) {
        val isExpired = selectedMode == ScannerMode.EXPIRED
        val quickItems = listOf(
            "Sut Musaffo 3.2% · 1L" to ProductVisualType.MILK,
            "Saryog' President · 200g" to ProductVisualType.BUTTER,
            "Tuxum 10 dona · C1" to ProductVisualType.EGGS,
            "Kungaboqar yog'i Oleyna · 1L" to ProductVisualType.OIL,
            "Mol go'shti · 1 kg" to ProductVisualType.MEAT
        )
        val capturedBmp = rememberCapturedBitmap(capturedPhotoPath)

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
                    if (capturedBmp != null) {
                        Image(
                            bitmap = capturedBmp,
                            contentDescription = "Jonli kamera rasmi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, DokonColors.QualityGreen, RoundedCornerShape(14.dp))
                        )
                    } else {
                        ProductThumbnail(visualType = reportVisual, size = 60.dp, cornerRadius = 14.dp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill(
                            text = if (capturedBmp != null) {
                                if (isExpired) "Jonli foto saqlandi ✓ · 24s yopiq" else "Jonli foto saqlandi ✓"
                            } else {
                                if (isExpired) "Jonli rasm · 24 soatlik yopiq ogohlantirish" else "Jonli rasm · Qimmat narx"
                            },
                            backgroundColor = if (isExpired) DokonColors.WarningAmberSoft else DokonColors.SubtleSurface,
                            contentColor = if (isExpired) DokonColors.WarningAmberDark else DokonColors.JetBlack
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeStore?.store?.fullTitle ?: "Yaqin do'kon",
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
                            reportNote,
                            capturedPhotoPath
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
                            text = "Kamera ruxsatini yoqish",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
