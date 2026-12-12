package uz.dokontop.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uz.dokontop.app.data.Store
import uz.dokontop.app.data.StoreClaimRequest
import uz.dokontop.app.data.UserProfile
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.theme.DokonColors
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun BusinessOwnershipCheckingView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CrispCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(
                    strokeWidth = 2.6.dp,
                    color = DokonColors.JetBlack,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Do'kon egaligi tekshirilmoqda...",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
            }
        }
    }
}

@Composable
internal fun PendingClaimStatusView(
    pendingClaim: StoreClaimRequest,
    isRefreshing: Boolean,
    onRefreshStatus: () -> Unit
) {
    val submittedTimeLabel = remember(pendingClaim.createdAtEpochSec, pendingClaim.createdAt) {
        formatClaimSubmittedTime(pendingClaim.createdAtEpochSec, pendingClaim.createdAt)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Biznes kabinet",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Do'kon egaligini tasdiqlash holati",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
            }
        }

        item {
            CrispCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("business_pending_claim_card"),
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(DokonColors.AmberSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HourglassTop,
                                contentDescription = null,
                                tint = DokonColors.AmberDark,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = DokonColors.AmberSoft,
                                border = BorderStroke(1.dp, DokonColors.AmberBorder)
                            ) {
                                Text(
                                    text = "Tekshiruvda",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.AmberDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "Egalik arizangiz tekshirilmoqda",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                        }
                    }

                    Text(
                        text = "Administrator do'koningizga tegishli jonli isbot rasmi va aloqa ma'lumotlarini tekshirmoqda. Tasdiqlangach, Biznes kabinet shu yerda avtomatik ochiladi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DokonColors.SubtleSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = DokonColors.BrandRose,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Tanlangan do'kon",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                    Text(
                                        text = pendingClaim.storeName.ifBlank { "Do'kon" },
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = DokonColors.TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Yuborilgan vaqt",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                    Text(
                                        text = submittedTimeLabel,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = DokonColors.TextPrimary
                                    )
                                }
                            }

                            if (pendingClaim.ownerPhone.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = null,
                                        tint = DokonColors.TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = pendingClaim.ownerPhone,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = DokonColors.TextPrimary
                                    )
                                }
                            }

                            if (!pendingClaim.proofPhotoUrl.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DokonColors.QualityGreenSoft,
                                    border = BorderStroke(1.dp, DokonColors.QualityGreenBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = DokonColors.QualityGreenDark,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Jonli isbot rasmi biriktirilgan ✓",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.QualityGreenDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onRefreshStatus,
                        enabled = !isRefreshing,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.JetBlack,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("business_refresh_claim_status_button")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                strokeWidth = 2.2.dp,
                                color = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Tekshirilmoqda...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Holatni yangilash",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun StoreClaimOnboardingView(
    authProfile: UserProfile?,
    latestRejectedClaim: StoreClaimRequest?,
    isSubmittingClaim: Boolean,
    isMockLocationDetected: Boolean,
    onSearchApprovedStores: (query: String, onResult: (List<Store>) -> Unit) -> Unit,
    onSubmitStoreClaim: (
        store: Store,
        ownerPhone: String,
        ownerTelegramChatId: String?,
        proofPhotoBytes: ByteArray,
        proofNote: String,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var candidateStores by remember { mutableStateOf<List<Store>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var selectedStore by remember { mutableStateOf<Store?>(null) }
    var ownerPhone by remember(authProfile?.phone) {
        mutableStateOf(authProfile?.phone.orEmpty().ifBlank { "+998 " })
    }
    var ownerTelegramChatId by remember { mutableStateOf("") }
    var proofNote by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            errorMessage = null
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
                    errorMessage = "Rasmni qayta ishlashda xatolik. Qayta suratga oling."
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
            val tempFile = File.createTempFile("claim_proof_", ".jpg", photoDir)
            pendingPhotoFile = tempFile
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )
            cameraPermissionDenied = false
            errorMessage = null
            takePictureLauncher.launch(uri)
        } catch (_: Exception) {
            errorMessage = "Kamerani ochishda xatolik yuz berdi. Qayta urinib ko'ring."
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

    LaunchedEffect(Unit) {
        isSearching = true
        onSearchApprovedStores("") { results ->
            candidateStores = results
            isSearching = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Biznes kabinet",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Do'koningizni tanlang va egalikni jonli kamera orqali tasdiqlashga yuboring",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
            }
        }

        if (latestRejectedClaim != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DokonColors.SoftRoseTint,
                    border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = DokonColors.DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Oldingi arizangiz rad etilgan",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.DangerRed
                            )
                            Text(
                                text = "${latestRejectedClaim.storeName.ifBlank { "Do'kon" }} uchun aniqroq jonli isbot rasmi bilan qayta ariza topshirishingiz mumkin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Step 1: Search & Pick Unclaimed Approved Store
        item {
            CrispCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Do'koningizni toping",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Do'kon nomi...") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = DokonColors.TextSecondary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            searchQuery = ""
                                            isSearching = true
                                            onSearchApprovedStores("") {
                                                candidateStores = it
                                                isSearching = false
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Tozalash")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("business_link_search_input")
                        )
                        Button(
                            onClick = {
                                isSearching = true
                                errorMessage = null
                                onSearchApprovedStores(searchQuery) { results ->
                                    candidateStores = results
                                    isSearching = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.JetBlack,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("business_link_search_button")
                        ) {
                            Text("Izlash", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (isSearching) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = DokonColors.JetBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Do'konlar yuklanmoqda...",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    } else if (candidateStores.isEmpty()) {
                        Text(
                            text = "Tasdiqlangan do'kon topilmadi. Boshqa nom bilan izlab ko'ring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            candidateStores.take(15).forEach { store ->
                                val isAlreadyClaimed = !store.ownerUserId.isNullOrBlank()
                                val isPicked = !isAlreadyClaimed && selectedStore?.id == store.id

                                Surface(
                                    onClick = {
                                        if (!isAlreadyClaimed) {
                                            selectedStore = store
                                            errorMessage = null
                                        }
                                    },
                                    enabled = !isAlreadyClaimed,
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isAlreadyClaimed -> DokonColors.SubtleSurface.copy(alpha = 0.65f)
                                        isPicked -> DokonColors.SoftRoseTint
                                        else -> DokonColors.SubtleSurface
                                    },
                                    border = BorderStroke(
                                        if (isPicked) 1.5.dp else 1.dp,
                                        when {
                                            isPicked -> DokonColors.BrandRose
                                            else -> DokonColors.CardBorder
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("business_pick_store_${store.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isAlreadyClaimed) Icons.Rounded.Lock else Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = when {
                                                isAlreadyClaimed -> DokonColors.TextTertiary
                                                isPicked -> DokonColors.BrandRose
                                                else -> DokonColors.TextSecondary
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = store.name,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = if (isAlreadyClaimed) DokonColors.TextSecondary else DokonColors.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val subtitle = listOf(
                                                store.storeType,
                                                store.address.ifBlank { store.effectiveLandmarkNote }
                                            ).filter { it.isNotBlank() }.joinToString(" · ")
                                            if (subtitle.isNotBlank()) {
                                                Text(
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (isAlreadyClaimed) DokonColors.TextTertiary else DokonColors.TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (isAlreadyClaimed) {
                                            Surface(
                                                shape = CircleShape,
                                                color = DokonColors.QualityGreenSoft,
                                                border = BorderStroke(1.dp, DokonColors.QualityGreenBorder)
                                            ) {
                                                Text(
                                                    text = "Band · Tasdiqlangan ✓",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = DokonColors.QualityGreenDark,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        } else if (isPicked) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Tanlangan",
                                                tint = DokonColors.BrandRose,
                                                modifier = Modifier.size(20.dp)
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

        // Step 2: Owner Contact Details + Mandatory Live Camera Proof + Submit Claim
        item {
            CrispCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Egalikni tasdiqlash",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )

                    selectedStore?.let { picked ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DokonColors.QualityGreenSoft,
                            border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = DokonColors.QualityGreenDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tanlangan do'kon: ${picked.name}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.QualityGreenDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = ownerPhone,
                        onValueChange = {
                            ownerPhone = it
                            errorMessage = null
                        },
                        label = { Text("Telefon raqami (+998...)") },
                        placeholder = { Text("+998 90 123 45 67") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = DokonColors.TextSecondary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_owner_phone_input")
                    )

                    OutlinedTextField(
                        value = ownerTelegramChatId,
                        onValueChange = { ownerTelegramChatId = it },
                        label = { Text("Telegram Chat ID (ixtiyoriy)") },
                        placeholder = { Text("Masalan: 123456789") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Send, contentDescription = null, tint = DokonColors.TextSecondary)
                        },
                        supportingText = {
                            Text("Xaridor band qilganda Telegram orqali xabar olish uchun")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_owner_tg_input")
                    )

                    OutlinedTextField(
                        value = proofNote,
                        onValueChange = { proofNote = it },
                        label = { Text("Qo'shimcha izoh (ixtiyoriy)") },
                        placeholder = { Text("Masalan: Do'kon egasi / kassa boshqaruvchisi") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_claim_note_input")
                    )

                    // Mandatory Live Camera Proof Box (Camera ONLY, no gallery picker)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DokonColors.SubtleSurface,
                        border = BorderStroke(
                            1.dp,
                            if (capturedPhotoBytes != null) DokonColors.QualityGreenBorder else DokonColors.CardBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Jonli isbot rasmi (majburiy)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = if (capturedPhotoBytes != null) DokonColors.QualityGreenSoft else DokonColors.SoftRoseTint,
                                    border = BorderStroke(
                                        1.dp,
                                        if (capturedPhotoBytes != null) DokonColors.QualityGreenBorder else DokonColors.SoftRoseBorder
                                    )
                                ) {
                                    Text(
                                        text = if (capturedPhotoBytes != null) "Tayyor ✓" else "Faqat kamera",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (capturedPhotoBytes != null) DokonColors.QualityGreenDark else DokonColors.BrandRose,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Do'kon egasi ekaningizni tasdiqlash uchun kassa / peshtaxta ichidan rasm yoki guvohnoma / Soliq QR-chekini jonli kamerada suratga oling.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )

                            if (isProcessingPhoto) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = DokonColors.JetBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Rasm tayyorlanmoqda...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                            } else {
                                capturedPreviewBitmap?.let { preview ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(172.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    ) {
                                        Image(
                                            bitmap = preview,
                                            contentDescription = "Jonli isbot rasmi",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            if (cameraPermissionDenied) {
                                Text(
                                    text = "Kamera ruxsati berilmadi. Isbot rasmini olish uchun ilova sozlamalaridan kameraga ruxsat bering.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = DokonColors.DangerRed
                                )
                            }

                            if (capturedPhotoBytes == null) {
                                Button(
                                    onClick = requestCameraAndCapture,
                                    enabled = !isSubmittingClaim && !isProcessingPhoto,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DokonColors.JetBlack,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("business_claim_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Kameradan rasmga olish",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = requestCameraAndCapture,
                                    enabled = !isSubmittingClaim && !isProcessingPhoto,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("business_claim_retake_camera_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        tint = DokonColors.TextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Qayta suratga olish",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (isMockLocationDetected) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DokonColors.DangerRedSoft,
                            border = BorderStroke(1.dp, DokonColors.DangerRedBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("business_claim_mock_gps_warning")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = DokonColors.DangerRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Soxta GPS (Mock Location) aniqlandi! Do'kon egaligini tasdiqlashga yuborish uchun soxta joylashuv ilovasini o'chiring va haqiqiy GPS ni yoqing.",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.DangerRedDark
                                )
                            }
                        }
                    }

                    errorMessage?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DokonColors.SoftRoseTint,
                            border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = DokonColors.DangerRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isMockLocationDetected) {
                                errorMessage = "Soxta GPS (Mock Location) yoqilgan. Haqiqiy GPS ni yoqing."
                                return@Button
                            }
                            val store = selectedStore
                            val photoBytes = capturedPhotoBytes
                            if (store == null) {
                                errorMessage = "Avval ro'yxatdan bo'sh do'koningizni tanlang."
                                return@Button
                            }
                            if (!store.ownerUserId.isNullOrBlank()) {
                                errorMessage = "Bu do'kon allaqachon tasdiqlangan egasiga biriktirilgan."
                                return@Button
                            }
                            if (ownerPhone.filter { it.isDigit() }.length < 7) {
                                errorMessage = "To'g'ri telefon raqamini kiriting."
                                return@Button
                            }
                            if (photoBytes == null || photoBytes.isEmpty()) {
                                errorMessage = "Iltimos, jonli kameradan isbot rasmini oling."
                                return@Button
                            }
                            errorMessage = null
                            onSubmitStoreClaim(
                                store,
                                ownerPhone,
                                ownerTelegramChatId.takeIf { it.isNotBlank() },
                                photoBytes,
                                proofNote.trim()
                            ) { ok, msg ->
                                if (!ok) {
                                    errorMessage = msg ?: "Arizani yuborishda xatolik yuz berdi."
                                }
                            }
                        },
                        enabled = !isMockLocationDetected && !isSubmittingClaim && !isProcessingPhoto,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("business_submit_claim_button")
                    ) {
                        if (isSubmittingClaim) {
                            CircularProgressIndicator(
                                strokeWidth = 2.2.dp,
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Ariza yuborilmoqda...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        } else {
                            Text(
                                text = "Egalikni tasdiqlashga yuborish",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatClaimSubmittedTime(epochSec: Long?, rawIso: String?): String {
    if (epochSec != null && epochSec > 0L) {
        return runCatching {
            SimpleDateFormat("dd.MM.yyyy · HH:mm", Locale.getDefault()).format(Date(epochSec * 1000L))
        }.getOrDefault("Hozirgina")
    }
    val fallback = rawIso?.trim()?.take(16)?.replace("T", " · ")
    return if (!fallback.isNullOrBlank()) fallback else "Hozirgina"
}
