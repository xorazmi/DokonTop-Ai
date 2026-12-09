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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.DealReservation
import uz.dokontop.app.data.ExpiryDeal
import uz.dokontop.app.data.PricePerception
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.QualityAlert
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StorePromotion
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.ExpandableText
import uz.dokontop.app.ui.components.ExpiryDealFullCard
import uz.dokontop.app.ui.components.NoReceiptReportSheet
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.components.ProofPhotoCard
import uz.dokontop.app.ui.components.ReserveExpiryDealSheet
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.components.rememberCapturedBitmap
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreProfileScreen(
    metric: StoreComputedMetrics,
    storeAlerts: List<QualityAlert>,
    promotions: List<StorePromotion>,
    expiryDeals: List<ExpiryDeal>,
    products: List<Product>,
    onBack: () -> Unit,
    onRateStore: (qualityPositive: Boolean, price: PricePerception) -> Unit,
    onReportIssue: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onReserveExpiryDeal: (dealId: String, quantity: Int) -> DealReservation?,
    onReportNoReceipt: (note: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showRatingSheet by remember { mutableStateOf(false) }
    var showNoReceiptSheet by remember { mutableStateOf(false) }
    var zoomedPhoto by remember { mutableStateOf<Triple<String, ProductVisualType, String?>?>(null) }
    var showFullStorefrontPhoto by remember { mutableStateOf(false) }
    var reservingDeal by remember { mutableStateOf<ExpiryDeal?>(null) }
    val storefrontPhotoUrl = metric.store.effectiveStorefrontPhotoUrl?.takeIf { it.isNotBlank() }
    val landmarkNoteText = metric.store.effectiveLandmarkNote.trim()

    // CRITICAL 24-HOUR PRIVATE WARNING RULE: Never show PRIVATE_24H alerts publicly on Store Profile!
    val publicFeedAlerts = remember(storeAlerts) {
        storeAlerts.filter { it.status != AlertStatus.PRIVATE_24H }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("store_profile_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Orqaga",
                        tint = DokonColors.TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = metric.store.fullTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${metric.store.storeType} · ${metric.store.district} · ${formatDistance(metric.distanceMeters)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    text = if (metric.store.isOpen) "Ochiq" else "Yopiq",
                    backgroundColor = if (metric.store.isOpen) DokonColors.QualityGreenSoft else DokonColors.DangerRedSoft,
                    contentColor = if (metric.store.isOpen) DokonColors.QualityGreenDark else DokonColors.DangerRedDark
                )
            }
        }

        // Storefront Photo Banner (when storefront_photo_url / photo_url is available)
        if (storefrontPhotoUrl != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                        .testTag("store_storefront_photo_card")
                        .clickable { showFullStorefrontPhoto = true }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SubcomposeAsyncImage(
                            model = storefrontPhotoUrl,
                            contentDescription = "${metric.store.fullTitle} tashqi ko'rinishi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(DokonColors.SubtleSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = DokonColors.BrandRose,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            },
                            error = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(DokonColors.SubtleSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = DokonColors.TextSecondary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text(
                                            text = "Rasmni yuklab bo'lmadi",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DokonColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            DokonColors.JetBlack.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Do'kon kirish qismi",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (metric.store.isLocationVerified) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(DokonColors.QualityGreenSoft)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = DokonColors.QualityGreenDark,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Joylashuv tasdiqlangan",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = DokonColors.QualityGreenDark,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nominations & Trust Hero Card (#18181B Jet Black)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DokonColors.JetBlack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (metric.store.isLocationVerified) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(DokonColors.QualityGreenSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("store_location_verified_badge")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = DokonColors.QualityGreenDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Joylashuv tasdiqlangan ✓",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.QualityGreenDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (metric.hasHonestReceiptBadge) {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(DokonColors.QualityGreenSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                        .testTag("store_honest_receipt_badge")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = DokonColors.QualityGreenDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Halol Chek ✓",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.QualityGreenDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (metric.nominations.isNotEmpty()) {
                            items(metric.nominations.take(2)) { nom ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(DokonColors.QualityGreenSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = DokonColors.QualityGreenDark,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = nom.titleUz,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.QualityGreenDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        } else if (!metric.hasHonestReceiptBadge && !metric.store.isLocationVerified) {
                            item {
                                StatusPill(
                                    text = "Nazorat ostida",
                                    backgroundColor = Color.White.copy(alpha = 0.14f),
                                    contentColor = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dual Ratings inside Hero
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Sifat reytingi",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = formatRating(metric.effectiveQualityRating),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = DokonColors.SoftCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "${metric.store.qualityVotesCount} ta baho",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Hamyonboplik",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = formatRating(metric.effectivePriceRating),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = DokonColors.SoftCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Savat: ${formatSom(metric.cartTotalUzs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.SoftCoral,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = DokonColors.QualityGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tezkor nazorat: ${metric.store.fastControlCount} ta ogohlantirish 24 soatda hal qilingan",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = metric.store.workingHours,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = metric.store.phone,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1
                            )
                        }
                    }
                    if (landmarkNoteText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("store_landmark_note"),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = "Mo'ljal",
                                tint = DokonColors.BrandRose,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mo'ljal: $landmarkNoteText",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Action Buttons Row: Rate + Report
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showRatingSheet = true },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("store_rate_button")
                ) {
                    Text(
                        text = "Baholash (+5)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onReportIssue,
                    shape = CircleShape,
                    border = BorderStroke(1.2.dp, DokonColors.JetBlack.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("store_report_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReportProblem,
                        contentDescription = null,
                        tint = DokonColors.JetBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Xabar berish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.JetBlack,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showNoReceiptSheet = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DokonColors.BrandRose.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("store_no_receipt_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = DokonColors.BrandRose,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Menga chek berilmadi",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.BrandRose,
                    maxLines = 1
                )
            }
        }

        // Active Yaroqli chegirmalar in this store (if any)
        if (expiryDeals.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Yaroqli chegirmalar",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    StatusPill(
                        text = "2–5 kun bor · Isrofsiz",
                        backgroundColor = DokonColors.QualityGreenSoft,
                        contentColor = DokonColors.QualityGreenDark
                    )
                }
            }
            items(expiryDeals, key = { it.id }) { deal ->
                ExpiryDealFullCard(
                    deal = deal,
                    onReserveClick = { reservingDeal = deal }
                )
            }
        }

        // Public Transparency Feed (Oldin -> Keyin proofs & Overdue alerts)
        item {
            Text(
                text = "Shaffoflik va sifat nazorati tarixi",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
        }

        if (publicFeedAlerts.isEmpty()) {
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
                            tint = DokonColors.QualityGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Ommaviy qoidabuzarliklar yo'q",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark
                            )
                            Text(
                                text = "Oxirgi 30 kunda kechikkan muddati o'tgan tovar aniqlanmadi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.QualityGreenDark
                            )
                        }
                    }
                }
            }
        } else {
            items(publicFeedAlerts, key = { it.id }) { alert ->
                PublicTransparencyAlertCard(
                    alert = alert,
                    onZoomPhoto = { label, path ->
                        zoomedPhoto = Triple(label, alert.visualType, path)
                    }
                )
            }
        }

        // Honest Store Promotions (if any)
        if (promotions.isNotEmpty()) {
            item {
                Text(
                    text = "Do'kondagi halol aksiyalar",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
            }
            items(promotions, key = { it.id }) { promo ->
                CrispCard(cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.SoftRoseTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = DokonColors.BrandRose
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = promo.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            ExpandableText(
                                text = promo.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary,
                                collapsedMaxLines = 2
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusPill(
                            text = promo.discountTag,
                            backgroundColor = DokonColors.SoftRoseTint,
                            contentColor = DokonColors.BrandRose
                        )
                    }
                }
            }
        }

        // Top Products in this Store
        item {
            Text(
                text = "Asosiy mahsulotlar narxi",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
        }
        items(products.take(5), key = { it.id }) { product ->
            val storePrice = product.priceByStore[metric.store.id] ?: product.minPriceUzs
            CrispCard(
                cornerRadius = 16.dp,
                onClick = { onOpenProduct(product.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductThumbnail(visualType = product.visualType, size = 48.dp, cornerRadius = 12.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = product.unitLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    Text(
                        text = formatSom(storePrice),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                }
            }
        }
    }

    if (showRatingSheet) {
        var qualityPositive by remember { mutableStateOf(true) }
        var pricePerception by remember { mutableStateOf(PricePerception.ARZON) }

        ModalBottomSheet(
            onDismissRequest = { showRatingSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "${metric.store.fullTitle} ni baholang",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Halol baholar do'konlarga sifat reytingini tiklashga yordam beradi (7 kunda 1 marta).",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )

                Text(
                    text = "Mahsulotlar sifati va tozaligi",
                    style = MaterialTheme.typography.titleSmall,
                    color = DokonColors.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { qualityPositive = true },
                        shape = RoundedCornerShape(14.dp),
                        color = if (qualityPositive) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface,
                        border = BorderStroke(
                            1.5.dp,
                            if (qualityPositive) DokonColors.QualityGreen else DokonColors.CardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ThumbUp,
                                contentDescription = null,
                                tint = if (qualityPositive) DokonColors.QualityGreenDark else DokonColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Yaxshi / Toza",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (qualityPositive) DokonColors.QualityGreenDark else DokonColors.TextPrimary
                            )
                        }
                    }
                    Surface(
                        onClick = { qualityPositive = false },
                        shape = RoundedCornerShape(14.dp),
                        color = if (!qualityPositive) DokonColors.DangerRedSoft else DokonColors.SubtleSurface,
                        border = BorderStroke(
                            1.5.dp,
                            if (!qualityPositive) DokonColors.DangerRed else DokonColors.CardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ThumbDown,
                                contentDescription = null,
                                tint = if (!qualityPositive) DokonColors.DangerRedDark else DokonColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kamchilik bor",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (!qualityPositive) DokonColors.DangerRedDark else DokonColors.TextPrimary
                            )
                        }
                    }
                }

                Text(
                    text = "Narxlar darajasi",
                    style = MaterialTheme.typography.titleSmall,
                    color = DokonColors.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PricePerception.entries.forEach { item ->
                        val active = pricePerception == item
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(CircleShape)
                                .background(if (active) DokonColors.JetBlack else DokonColors.SubtleSurface)
                                .clickable { pricePerception = item },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item.labelUz,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else DokonColors.TextPrimary
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onRateStore(qualityPositive, pricePerception)
                        showRatingSheet = false
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Bahoni yuborish (+5 ball)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showFullStorefrontPhoto && storefrontPhotoUrl != null) {
        Dialog(onDismissRequest = { showFullStorefrontPhoto = false }) {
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
                            text = metric.store.fullTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showFullStorefrontPhoto = false }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Yopish")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(DokonColors.SubtleSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        SubcomposeAsyncImage(
                            model = storefrontPhotoUrl,
                            contentDescription = "${metric.store.fullTitle} rasmi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                CircularProgressIndicator(
                                    color = DokonColors.BrandRose,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        )
                    }
                    if (landmarkNoteText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mo'ljal: $landmarkNoteText",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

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
                            color = DokonColors.TextPrimary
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

    reservingDeal?.let { deal ->
        val freshDeal = expiryDeals.firstOrNull { it.id == deal.id } ?: deal
        ReserveExpiryDealSheet(
            deal = freshDeal,
            onDismiss = { reservingDeal = null },
            onConfirmReserve = onReserveExpiryDeal
        )
    }

    if (showNoReceiptSheet) {
        NoReceiptReportSheet(
            storeName = metric.store.fullTitle,
            onDismiss = { showNoReceiptSheet = false },
            onSubmit = { note ->
                onReportNoReceipt(note)
                showNoReceiptSheet = false
            }
        )
    }
}

@Composable
private fun PublicTransparencyAlertCard(
    alert: QualityAlert,
    onZoomPhoto: (label: String, photoPath: String?) -> Unit
) {
    val isOverdue = alert.status == AlertStatus.PUBLIC_OVERDUE
    CrispCard(
        cornerRadius = 18.dp,
        containerColor = if (isOverdue) DokonColors.DangerRedSoft else DokonColors.CardSurface,
        borderColor = if (isOverdue) DokonColors.DangerRedBorder else DokonColors.CardBorder
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isOverdue) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = DokonColors.DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ommaviy ogohlantirish · -1.0 reyting",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.DangerRedDark
                        )
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = DokonColors.QualityGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val statusLabel = if (alert.status == AlertStatus.RESOLVED_IN_24H) {
                            "Hal qilindi ✓ · 24 soatda (Reyting saqlandi)"
                        } else {
                            "Hal qilindi ✓ · Oldin → Keyin isbot bor"
                        }
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.QualityGreenDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = alert.productName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            ExpandableText(
                text = alert.ownerExplanation ?: alert.note,
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary,
                collapsedMaxLines = 2
            )

            if (!isOverdue) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProofPhotoCard(
                        visualType = alert.visualType,
                        label = "Oldin",
                        isAfter = false,
                        photoPath = alert.shopperPhotoPath,
                        onClick = { onZoomPhoto("Oldin · ${alert.productName}", alert.shopperPhotoPath) }
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = DokonColors.QualityGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    ProofPhotoCard(
                        visualType = alert.visualType,
                        label = "Keyin",
                        isAfter = true,
                        photoPath = alert.ownerProofPhotoPath,
                        onClick = { onZoomPhoto("Keyin · ${alert.productName}", alert.ownerProofPhotoPath) }
                    )
                }
            }
        }
    }
}
