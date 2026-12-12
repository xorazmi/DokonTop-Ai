package uz.dokontop.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import uz.dokontop.app.data.RealDeal
import uz.dokontop.app.data.RealDealReservation
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.SupabaseReservationResult
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatSom

@Composable
fun RealDealsScreen(
    realDeals: List<RealDeal>,
    reservations: List<RealDealReservation>,
    storeMetrics: List<StoreComputedMetrics>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onOpenStore: (String) -> Unit,
    onReserveDeal: (
        deal: RealDeal,
        buyerPhone: String,
        quantity: Int,
        onResult: (SupabaseReservationResult) -> Unit
    ) -> Unit,
    managedStoreId: String? = null,
    defaultBuyerPhone: String = "",
    onManageOwnStore: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var reservingDeal by remember { mutableStateOf<RealDeal?>(null) }
    var showReservationsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (realDeals.isEmpty() && !isLoading) {
            onRefresh()
        }
    }

    val activeDeals = remember(realDeals) {
        realDeals.filter { it.isActive && it.quantityLeft > 0 }
    }
    val metricByStoreId = remember(storeMetrics) {
        storeMetrics.associateBy { it.store.id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chegirmalar",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = if (activeDeals.isNotEmpty()) {
                                "${activeDeals.size} ta faol real chegirma"
                            } else {
                                "Yaqin do'konlardagi haqiqiy takliflar"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (reservations.isNotEmpty()) {
                            Surface(
                                onClick = { showReservationsSheet = true },
                                shape = CircleShape,
                                color = DokonColors.JetBlack,
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("real_deals_my_reservations_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ConfirmationNumber,
                                        contentDescription = "Mening bandlovlarim",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${reservations.size}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onRefresh,
                            shape = CircleShape,
                            color = DokonColors.CardSurface,
                            border = BorderStroke(1.dp, DokonColors.CardBorder),
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("real_deals_refresh_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = DokonColors.BrandRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Yangilash",
                                        tint = DokonColors.TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading && activeDeals.isEmpty()) {
                item {
                    CrispCard(cornerRadius = 22.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = DokonColors.BrandRose,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Faol chegirmalar yuklanmoqda...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                }
            } else if (activeDeals.isEmpty()) {
                item {
                    CrispCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.testTag("real_deals_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(DokonColors.SubtleSurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = DokonColors.TextTertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = "Hozircha yaqin do'konlarda faol chegirma yo'q",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Hamkor do'konlar yangi chegirma joylaganda shu yerda darhol ko'rinadi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = onRefresh,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, DokonColors.CardBorder),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("real_deals_empty_refresh_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = DokonColors.TextPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Qayta tekshirish",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = DokonColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            } else {
                items(activeDeals, key = { it.id }) { deal ->
                    val storeMetric = metricByStoreId[deal.storeId]
                    val isOwnStoreDeal = !managedStoreId.isNullOrBlank() && deal.storeId == managedStoreId
                    RealDealCard(
                        deal = deal,
                        storeNameOverride = storeMetric?.store?.fullTitle,
                        distanceMeters = storeMetric?.distanceMeters,
                        isOwnStoreDeal = isOwnStoreDeal,
                        onManageOwnStoreClick = onManageOwnStore,
                        onStoreClick = if (storeMetric != null) {
                            { onOpenStore(deal.storeId) }
                        } else null,
                        onReserveClick = {
                            if (!isOwnStoreDeal) {
                                reservingDeal = deal
                            }
                        }
                    )
                }
            }
        }
    }

    reservingDeal?.let { deal ->
        val freshDeal = activeDeals.firstOrNull { it.id == deal.id } ?: deal
        val storeTitle = metricByStoreId[freshDeal.storeId]?.store?.fullTitle
            ?: freshDeal.storeName.ifBlank { "Do'kon" }
        RealDealReservationSheet(
            deal = freshDeal,
            storeDisplayName = storeTitle,
            initialBuyerPhone = defaultBuyerPhone,
            onDismiss = { reservingDeal = null },
            onSubmitReservation = onReserveDeal
        )
    }

    if (showReservationsSheet) {
        RealReservationsHistorySheet(
            reservations = reservations,
            onDismiss = { showReservationsSheet = false }
        )
    }
}

@Composable
fun RealDealCard(
    deal: RealDeal,
    storeNameOverride: String? = null,
    distanceMeters: Int? = null,
    isOwnStoreDeal: Boolean = false,
    onManageOwnStoreClick: (() -> Unit)? = null,
    onStoreClick: (() -> Unit)? = null,
    onReserveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val discountPct = deal.effectiveDiscountPercent
    val storeTitle = storeNameOverride?.takeIf { it.isNotBlank() } ?: deal.storeName
    val isSoldOut = deal.quantityLeft <= 0

    CrispCard(
        cornerRadius = 20.dp,
        borderColor = DokonColors.CardBorder,
        onClick = {
            when {
                isOwnStoreDeal -> onManageOwnStoreClick?.invoke()
                !isSoldOut -> onReserveClick()
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .testTag("real_deal_card_${deal.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Real photo if provided in Supabase, else crisp minimal offer tile
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DokonColors.SoftRoseTint),
                    contentAlignment = Alignment.Center
                ) {
                    if (!deal.imageUrl.isNullOrBlank()) {
                        SubcomposeAsyncImage(
                            model = deal.imageUrl,
                            contentDescription = deal.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                            loading = {
                                CircularProgressIndicator(
                                    color = DokonColors.BrandRose,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            error = {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = DokonColors.BrandRose,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = DokonColors.BrandRose,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (discountPct > 0) {
                            StatusPill(
                                text = "-$discountPct%",
                                backgroundColor = DokonColors.BrandRose,
                                contentColor = Color.White
                            )
                        }
                        StatusPill(
                            text = "${deal.quantityLeft} ${deal.unit} qoldi",
                            backgroundColor = DokonColors.QualityGreenSoft,
                            contentColor = DokonColors.QualityGreenDark
                        )
                        if (isOwnStoreDeal) {
                            StatusPill(
                                text = "Sizning do'koningiz",
                                backgroundColor = DokonColors.SubtleSurface,
                                contentColor = DokonColors.TextSecondary
                            )
                        }
                    }

                    Text(
                        text = deal.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (deal.description.isNotBlank()) {
                        Text(
                            text = deal.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (storeTitle.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.then(
                                if (onStoreClick != null) Modifier.clickable(onClick = onStoreClick) else Modifier
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            val distPart = distanceMeters?.let { " · ${formatDistance(it)}" }.orEmpty()
                            Text(
                                text = "$storeTitle$distPart",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!deal.expiresAt.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = DokonColors.WarningAmberDark,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Amal qilish muddati: ${formatExpiryDisplay(deal.expiresAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.WarningAmberDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    if (deal.dealPriceUzs > 0) {
                        Text(
                            text = formatSom(deal.dealPriceUzs),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.BrandRose
                        )
                    }
                    if (deal.originalPriceUzs > deal.dealPriceUzs && deal.originalPriceUzs > 0) {
                        Text(
                            text = formatSom(deal.originalPriceUzs),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = DokonColors.TextTertiary
                        )
                    }
                }

                if (isOwnStoreDeal) {
                    if (onManageOwnStoreClick != null) {
                        OutlinedButton(
                            onClick = onManageOwnStoreClick,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, DokonColors.CardBorder),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("real_deal_manage_own_btn_${deal.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = DokonColors.TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Boshqarish",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1
                            )
                        }
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = DokonColors.SubtleSurface,
                            border = BorderStroke(1.dp, DokonColors.CardBorder),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("real_deal_own_store_badge_${deal.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "Sizning do'koningiz",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = DokonColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = onReserveClick,
                        enabled = !isSoldOut,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.JetBlack,
                            contentColor = Color.White,
                            disabledContainerColor = DokonColors.SubtleSurface,
                            disabledContentColor = DokonColors.TextTertiary
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("real_deal_reserve_btn_${deal.id}")
                    ) {
                        Text(
                            text = if (isSoldOut) "Tugadi" else "Band qilish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealDealReservationSheet(
    deal: RealDeal,
    storeDisplayName: String,
    initialBuyerPhone: String = "",
    onDismiss: () -> Unit,
    onSubmitReservation: (
        deal: RealDeal,
        buyerPhone: String,
        quantity: Int,
        onResult: (SupabaseReservationResult) -> Unit
    ) -> Unit
) {
    var quantity by remember(deal.id) { mutableIntStateOf(1) }
    var buyerPhone by remember(deal.id, initialBuyerPhone) {
        mutableStateOf(initialBuyerPhone.trim().ifBlank { "+998 " })
    }
    var isSubmitting by remember(deal.id) { mutableStateOf(false) }
    var errorMessage by remember(deal.id) { mutableStateOf<String?>(null) }
    var confirmedResult by remember(deal.id) { mutableStateOf<SupabaseReservationResult?>(null) }

    val maxQty = deal.quantityLeft.coerceAtLeast(1)
    val totalPrice = deal.dealPriceUzs * quantity
    val totalSavings = ((deal.originalPriceUzs - deal.dealPriceUzs).coerceAtLeast(0)) * quantity
    val cleanDigits = buyerPhone.filter { it.isDigit() }
    val isPhoneValid = cleanDigits.length >= 9

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DokonColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .testTag("real_deal_reservation_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val confirmed = confirmedResult?.reservation
            if (confirmed == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Chegirmani band qilish",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    if (deal.effectiveDiscountPercent > 0) {
                        StatusPill(
                            text = "-${deal.effectiveDiscountPercent}%",
                            backgroundColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        )
                    }
                }

                // Deal summary box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DokonColors.SubtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = deal.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = storeDisplayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                        if (deal.dealPriceUzs > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = formatSom(deal.dealPriceUzs),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DokonColors.BrandRose
                                )
                                if (deal.originalPriceUzs > deal.dealPriceUzs) {
                                    Text(
                                        text = formatSom(deal.originalPriceUzs),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            textDecoration = TextDecoration.LineThrough
                                        ),
                                        color = DokonColors.TextTertiary
                                    )
                                }
                            }
                        }
                    }
                }

                // Quantity stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Miqdor",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Mavjud: ${deal.quantityLeft} ${deal.unit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, DokonColors.CardBorder, RoundedCornerShape(12.dp))
                            .background(DokonColors.CanvasBackground),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(enabled = !isSubmitting && quantity > 1) {
                                    quantity = (quantity - 1).coerceAtLeast(1)
                                }
                                .testTag("real_reserve_qty_minus"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Kamaytirish",
                                tint = if (quantity > 1) DokonColors.TextPrimary else DokonColors.TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "$quantity",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(enabled = !isSubmitting && quantity < maxQty) {
                                    quantity = (quantity + 1).coerceAtMost(maxQty)
                                }
                                .testTag("real_reserve_qty_plus"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Ko'paytirish",
                                tint = if (quantity < maxQty) DokonColors.TextPrimary else DokonColors.TextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Buyer phone input (required for real Supabase deal_reservations)
                OutlinedTextField(
                    value = buyerPhone,
                    onValueChange = {
                        buyerPhone = it
                        errorMessage = null
                    },
                    label = { Text("Telefon raqamingiz *") },
                    placeholder = { Text("+998 90 123 45 67") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    enabled = !isSubmitting,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("real_reserve_phone_input")
                )

                if (totalPrice > 0) {
                    HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Do'konda to'lanadigan summa",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                            Text(
                                text = formatSom(totalPrice),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.JetBlack
                            )
                        }
                        if (totalSavings > 0) {
                            StatusPill(
                                text = "${formatSom(totalSavings)} tejaysiz",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.DangerRedDark
                    )
                }

                Button(
                    onClick = {
                        if (!isPhoneValid) {
                            errorMessage = "Iltimos, to'liq telefon raqamingizni kiriting"
                            return@Button
                        }
                        isSubmitting = true
                        errorMessage = null
                        onSubmitReservation(deal, buyerPhone.trim(), quantity) { res ->
                            isSubmitting = false
                            if (res.isSuccess && res.reservation != null) {
                                confirmedResult = res
                            } else {
                                errorMessage = res.errorMessage ?: "Band qilishda xatolik yuz berdi"
                            }
                        }
                    },
                    enabled = !isSubmitting && deal.quantityLeft > 0 && isPhoneValid,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("real_reserve_confirm_button")
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Band qilinmoqda...",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Text(
                            text = "Band qilish va kod olish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            } else {
                // Confirmed DT-XXXX Ticket
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DokonColors.QualityGreenSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = DokonColors.QualityGreen,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = "Bandlov tasdiqlandi!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )

                    val notifNote = when (confirmed.notificationChannel) {
                        "telegram" -> "Do'kon egasiga Telegram orqali xabar yuborildi."
                        "sms" -> "Do'kon egasiga SMS orqali xabar yuborildi."
                        else -> "Do'kon kassiriga ushbu kodni ko'rsating."
                    }
                    Text(
                        text = notifNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DokonColors.JetBlack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "BANDLOV KODI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = confirmed.reservationCode,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.testTag("real_confirmed_reservation_code")
                            )
                            Text(
                                text = "${confirmed.dealTitle} × ${confirmed.quantity}" +
                                    if (confirmed.totalPriceUzs > 0) " · ${formatSom(confirmed.totalPriceUzs)}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                            StatusPill(
                                text = "${confirmed.storeName} · ${confirmed.buyerPhone}",
                                backgroundColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("real_reservation_done_button")
                    ) {
                        Text(
                            text = "Tushunarli",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealReservationsHistorySheet(
    reservations: List<RealDealReservation>,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DokonColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Mening bandlovlarim",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                StatusPill(
                    text = "${reservations.size} ta",
                    backgroundColor = DokonColors.SoftRoseTint,
                    contentColor = DokonColors.BrandRose
                )
            }

            reservations.forEach { res ->
                CrispCard(
                    cornerRadius = 16.dp,
                    borderColor = DokonColors.SoftRoseBorder
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(shape = CircleShape, color = DokonColors.JetBlack) {
                                Text(
                                    text = res.reservationCode,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            StatusPill(
                                text = "Faol",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        }
                        Text(
                            text = "${res.dealTitle} × ${res.quantity}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = res.storeName,
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (res.totalPriceUzs > 0) {
                                Text(
                                    text = formatSom(res.totalPriceUzs),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun formatExpiryDisplay(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.length >= 10 && trimmed[4] == '-' && trimmed[7] == '-') {
        trimmed.substring(0, 10)
    } else {
        trimmed
    }
}
