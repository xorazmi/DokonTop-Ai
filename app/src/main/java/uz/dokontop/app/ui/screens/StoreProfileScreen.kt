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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import androidx.compose.material.icons.rounded.Phone
import uz.dokontop.app.FeatureFlags
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.DealReservation
import uz.dokontop.app.data.ExpiryDeal
import uz.dokontop.app.data.PricePerception
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.QualityAlert
import uz.dokontop.app.data.RealDeal
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StorePromotion
import uz.dokontop.app.data.SupabaseReservationResult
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
    onReportNoReceipt: (note: String) -> Unit,
    realDeals: List<RealDeal> = emptyList(),
    managedStoreId: String? = null,
    defaultBuyerPhone: String = "",
    onManageOwnStore: (() -> Unit)? = null,
    onReserveRealDeal: (
        deal: RealDeal,
        buyerPhone: String,
        quantity: Int,
        onResult: (SupabaseReservationResult) -> Unit
    ) -> Unit = { _, _, _, _ -> }
) {
    BackHandler(onBack = onBack)

    var showRatingSheet by remember { mutableStateOf(false) }
    var showNoReceiptSheet by remember { mutableStateOf(false) }
    var zoomedPhoto by remember { mutableStateOf<Triple<String, ProductVisualType, String?>?>(null) }
    var showFullStorefrontPhoto by remember { mutableStateOf(false) }
    var reservingDeal by remember { mutableStateOf<ExpiryDeal?>(null) }
    var reservingRealDeal by remember { mutableStateOf<RealDeal?>(null) }
    val storefrontPhotoUrl = metric.store.effectiveStorefrontPhotoUrl?.takeIf { it.isNotBlank() }
    val landmarkNoteText = metric.store.effectiveLandmarkNote.trim()
    val addressText = metric.store.address.trim()
    val workingHoursText = metric.store.workingHours.trim()
    val contactPhoneText = (metric.store.ownerPhone ?: metric.store.phone).trim()
    val hasRealRating = metric.effectiveQualityRating > 0.0 && metric.store.qualityVotesCount > 0
    val activeRealDeals = remember(realDeals) {
        realDeals.filter { it.isActive && it.quantityLeft > 0 }
    }

    // CRITICAL 24-HOUR PRIVATE WARNING RULE: Never show PRIVATE_24H alerts publicly on Store Profile!
    val publicFeedAlerts = remember(storeAlerts) {
        storeAlerts.filter { it.status != AlertStatus.PRIVATE_24H }
    }

    val commLens = remember(metric.store) { resolveCommunicationLens(metric.store) }
    val (priceTierLabel, priceTierBg, priceTierFg) = remember(metric) {
        when {
            metric.store.hasFakeDiscountFlag -> Triple("Qimmat", DokonColors.DangerRedSoft, DokonColors.DangerRedDark)
            metric.effectivePriceRating >= 4.5 -> Triple("Arzon", DokonColors.QualityGreenSoft, DokonColors.QualityGreenDark)
            metric.effectivePriceRating >= 3.5 -> Triple("O'rtacha", DokonColors.WarningAmberSoft, DokonColors.WarningAmberDark)
            else -> Triple("Qimmat", DokonColors.DangerRedSoft, DokonColors.DangerRedDark)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Edge-to-Edge Storefront Hero + Clean White Title Header
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(268.dp)
                            .then(
                                if (storefrontPhotoUrl != null) {
                                    Modifier
                                        .testTag("store_storefront_photo_card")
                                        .clickable { showFullStorefrontPhoto = true }
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        if (storefrontPhotoUrl != null) {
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
                                    StorefrontHeroPlaceholder()
                                }
                            )
                        } else {
                            StorefrontHeroPlaceholder()
                        }

                        // Subtle top scrim so status bar & floating buttons always stay crisp
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.28f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        // Floating Open/Closed status pill at top-right over the hero photo
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .statusBarsPadding()
                                .padding(top = 12.dp, end = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (metric.store.isOpen) DokonColors.QualityGreen else DokonColors.DangerRed
                                        )
                                )
                                Text(
                                    text = if (metric.store.isOpen) "Ochiq" else "Yopiq",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (metric.store.isOpen) DokonColors.QualityGreenDark else DokonColors.DangerRedDark,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Clean White Title Surface
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White)
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Text(
                            text = metric.store.fullTitle,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        // Single crisp line: real rating (if exists) · store type · verified/partner ✓
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (hasRealRating) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = DokonColors.SoftCoral,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatRating(metric.effectiveQualityRating),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = " (${metric.store.qualityVotesCount}) · ${metric.store.storeType}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DokonColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            } else {
                                Text(
                                    text = "${metric.store.storeType} · ${formatDistance(metric.distanceMeters)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = DokonColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                            }
                            if (metric.store.isPartner || metric.store.isLocationVerified) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.testTag("store_location_verified_badge")
                                ) {
                                    Text(
                                        text = "· ",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DokonColors.TextSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = if (metric.store.isPartner) "Rasmiy hamkor" else "Tasdiqlangan lokatsiya",
                                        tint = DokonColors.QualityGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (metric.store.isPartner) "Hamkor ✓" else "Tasdiqlangan ✓",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.QualityGreenDark,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Subtle trust pills (only when real badges exist)
                        if (metric.hasHonestReceiptBadge || metric.nominations.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (metric.hasHonestReceiptBadge) {
                                    item {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(DokonColors.QualityGreenSoft)
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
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
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = DokonColors.QualityGreenDark,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                items(metric.nominations.take(2)) { nom ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(DokonColors.SubtleSurface)
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = DokonColors.TextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = nom.titleUz,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = DokonColors.TextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.7f))
                }
            }

            // Clean White Info Rows Card (ONLY real non-empty fields from Supabase / OSM)
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        var hasPreviousRow = false

                        if (landmarkNoteText.isNotBlank()) {
                            StoreProfileInfoRow(
                                icon = Icons.Rounded.Place,
                                label = "Mo'ljal",
                                value = landmarkNoteText,
                                modifier = Modifier.testTag("store_landmark_note")
                            )
                            hasPreviousRow = true
                        }

                        if (addressText.isNotBlank()) {
                            if (hasPreviousRow) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                    color = DokonColors.CardBorder.copy(alpha = 0.6f)
                                )
                            }
                            StoreProfileInfoRow(
                                icon = Icons.Rounded.Storefront,
                                label = "Manzil",
                                value = addressText
                            )
                            hasPreviousRow = true
                        }

                        if (hasPreviousRow) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                color = DokonColors.CardBorder.copy(alpha = 0.6f)
                            )
                        }
                        StoreProfileInfoRow(
                            icon = Icons.Rounded.LocationOn,
                            label = "Masofa",
                            value = "${formatDistance(metric.distanceMeters)} · ${metric.store.district}"
                        )
                        hasPreviousRow = true

                        if (FeatureFlags.ENABLE_SMART_BASKET && metric.effectivePriceRating > 0.0 && metric.cartTotalUzs > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                color = DokonColors.CardBorder.copy(alpha = 0.6f)
                            )
                            StoreProfileInfoRow(
                                icon = Icons.Rounded.Payments,
                                label = "Narx darajasi",
                                value = "★ ${formatRating(metric.effectivePriceRating)} · Savat ${formatSom(metric.cartTotalUzs)}",
                                trailingBadgeText = priceTierLabel,
                                trailingBadgeBg = priceTierBg,
                                trailingBadgeFg = priceTierFg
                            )
                        }

                        if (FeatureFlags.ENABLE_COMPLAINTS && metric.store.fastControlCount > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                color = DokonColors.CardBorder.copy(alpha = 0.6f)
                            )
                            StoreProfileInfoRow(
                                icon = Icons.Rounded.Forum,
                                label = "Javob tezligi",
                                value = "${commLens.cardLabelText} · ${metric.store.fastControlCount} ta tezkor nazorat"
                            )
                        }

                        if (workingHoursText.isNotBlank()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                color = DokonColors.CardBorder.copy(alpha = 0.6f)
                            )
                            StoreProfileInfoRow(
                                icon = Icons.Rounded.Schedule,
                                label = "Ish vaqti",
                                value = workingHoursText
                            )
                        }

                        if (contactPhoneText.isNotBlank()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                                color = DokonColors.CardBorder.copy(alpha = 0.6f)
                            )
                            StoreProfileInfoRow(
                                icon = Icons.Rounded.Phone,
                                label = "Aloqa",
                                value = contactPhoneText
                            )
                        }
                    }
                }
            }

            // Action Buttons Row (strictly hidden when ENABLE_COMPLAINTS is false)
            if (FeatureFlags.ENABLE_COMPLAINTS) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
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
                            if (FeatureFlags.ENABLE_SCANNER) {
                                OutlinedButton(
                                    onClick = onReportIssue,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = DokonColors.TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("store_report_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReportProblem,
                                        contentDescription = null,
                                        tint = DokonColors.TextPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Xabar berish",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { showNoReceiptSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DokonColors.BrandRose.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = DokonColors.BrandRose
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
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
                }
            }

            // REAL Supabase Deals for THIS store ONLY (hidden completely when empty!)
            if (FeatureFlags.ENABLE_REAL_DEALS && activeRealDeals.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Faol chegirmalar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        StatusPill(
                            text = "${activeRealDeals.size} ta faol",
                            backgroundColor = DokonColors.SoftRoseTint,
                            contentColor = DokonColors.BrandRose
                        )
                    }
                }
                items(activeRealDeals, key = { it.id }) { deal ->
                    val isOwnStoreDeal = !managedStoreId.isNullOrBlank() && deal.storeId == managedStoreId
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        RealDealCard(
                            deal = deal,
                            storeNameOverride = metric.store.fullTitle,
                            isOwnStoreDeal = isOwnStoreDeal,
                            onManageOwnStoreClick = onManageOwnStore,
                            onReserveClick = {
                                if (!isOwnStoreDeal) {
                                    reservingRealDeal = deal
                                }
                            }
                        )
                    }
                }
            }

            // Legacy Expiry Deals (only when legacy mode is active and realDeals are not replacing them)
            if (FeatureFlags.hasAnyLegacyShopperExtras && expiryDeals.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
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
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ExpiryDealFullCard(
                            deal = deal,
                            onReserveClick = { reservingDeal = deal }
                        )
                    }
                }
            }

            // Public Transparency Feed (hidden when ENABLE_COMPLAINTS is false)
            if (FeatureFlags.ENABLE_COMPLAINTS) {
                item {
                    Text(
                        text = "Shaffoflik va sifat nazorati tarixi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (publicFeedAlerts.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            CrispCard(
                                cornerRadius = 18.dp,
                                containerColor = Color.White,
                                borderColor = DokonColors.CardBorder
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
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Ommaviy qoidabuzarliklar yo'q",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.TextPrimary
                                        )
                                        Text(
                                            text = "Oxirgi 30 kunda kechikkan muddati o'tgan tovar aniqlanmadi.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DokonColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(publicFeedAlerts, key = { it.id }) { alert ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            PublicTransparencyAlertCard(
                                alert = alert,
                                onZoomPhoto = { label, path ->
                                    zoomedPhoto = Triple(label, alert.visualType, path)
                                }
                            )
                        }
                    }
                }
            }

            // Honest Store Promotions (only when legacy features enabled and non-empty)
            if (FeatureFlags.hasAnyLegacyShopperExtras && promotions.isNotEmpty()) {
                item {
                    Text(
                        text = "Do'kondagi halol aksiyalar",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(promotions, key = { it.id }) { promo ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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
            }

            // Top Products in this Store (hidden when ENABLE_SMART_BASKET is false)
            if (FeatureFlags.ENABLE_SMART_BASKET && products.isNotEmpty()) {
                item {
                    Text(
                        text = "Asosiy mahsulotlar narxi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(products.take(5), key = { it.id }) { product ->
                    val storePrice = product.priceByStore[metric.store.id] ?: product.minPriceUzs
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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
            }
        }

        // Floating white circular Back button over the Edge-to-Edge storefront hero
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.95f),
            shadowElevation = 4.dp,
            border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.06f)),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 10.dp)
                .size(48.dp)
                .testTag("store_profile_back")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Orqaga",
                    tint = DokonColors.TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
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

    reservingRealDeal?.let { deal ->
        val freshDeal = activeRealDeals.firstOrNull { it.id == deal.id } ?: deal
        RealDealReservationSheet(
            deal = freshDeal,
            storeDisplayName = metric.store.fullTitle,
            initialBuyerPhone = defaultBuyerPhone,
            onDismiss = { reservingRealDeal = null },
            onSubmitReservation = onReserveRealDeal
        )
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

@Composable
private fun StorefrontHeroPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF4F4F5),
                        Color(0xFFE4E4E7)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = null,
                tint = DokonColors.TextSecondary.copy(alpha = 0.65f),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "Do'kon tashqi ko'rinishi",
                style = MaterialTheme.typography.labelMedium,
                color = DokonColors.TextSecondary
            )
        }
    }
}

@Composable
private fun StoreProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    trailingBadgeText: String? = null,
    trailingBadgeBg: Color = DokonColors.SubtleSurface,
    trailingBadgeFg: Color = DokonColors.TextPrimary
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = DokonColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = DokonColors.TextSecondary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = DokonColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingBadgeText != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(trailingBadgeBg)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = trailingBadgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = trailingBadgeFg,
                    maxLines = 1
                )
            }
        }
    }
}

