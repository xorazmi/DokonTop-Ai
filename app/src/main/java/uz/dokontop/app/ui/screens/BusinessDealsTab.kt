package uz.dokontop.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.DealReservation
import uz.dokontop.app.data.ExpiryDeal
import uz.dokontop.app.data.ExpiringBatchReminder
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.StorePromotion
import uz.dokontop.app.data.StoreRoiStats
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.ExpandableText
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.SegmentedPillSwitch
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatSom
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BusinessDealsAndPromotionsTab(
    storeId: String,
    products: List<Product>,
    roiStats: StoreRoiStats,
    expiryDeals: List<ExpiryDeal>,
    incomingReservations: List<DealReservation>,
    promotions: List<StorePromotion>,
    expiringBatches: List<ExpiringBatchReminder>,
    onCreateExpiryDeal: (
        storeId: String,
        productId: String,
        discountPriceUzs: Int,
        daysLeft: Int,
        totalQty: Int,
        notifyNearbyRadius: Boolean
    ) -> Boolean,
    onToggleExpiryDealActive: (dealId: String) -> Unit,
    onDeleteExpiryDeal: (dealId: String) -> Unit,
    onCompleteReservation: (code: String) -> Unit,
    onCreatePromotion: (
        storeId: String,
        productId: String,
        title: String,
        subtitle: String,
        promoPriceUzs: Int,
        durationDays: Int
    ) -> Boolean,
    onTogglePromotionActive: (promoId: String) -> Unit,
    onDeletePromotion: (promoId: String) -> Unit
) {
    var showCreatorSheet by remember { mutableStateOf(false) }
    var showBatchesExpanded by remember { mutableStateOf(true) }
    var prefillBatch by remember { mutableStateOf<ExpiringBatchReminder?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Header
        item {
            Text(
                text = "Yaroqli chegirma va Aksiyalar",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )
        }

        // Top B2B Financial ROI Hero Card (#18181B Jet Black, 16.dp radius)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DokonColors.JetBlack,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("b2b_roi_hero_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Spisaniyedan qutqarilgan tushum",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.76f)
                        )
                        StatusPill(
                            text = "Isrofdan saqlandi",
                            backgroundColor = DokonColors.QualityGreenSoft,
                            contentColor = DokonColors.QualityGreenDark
                        )
                    }

                    Text(
                        text = "+${formatSom(roiStats.savedSpoilageRevenueUzs)}",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.testTag("b2b_roi_revenue_value")
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RoiSubMetric(
                            label = "Faol chegirmalar",
                            value = "${roiStats.activeDealsCount} ta",
                            modifier = Modifier.weight(1f)
                        )
                        RoiSubMetric(
                            label = "Band qilindi",
                            value = "${roiStats.totalReservedUnits} dona",
                            modifier = Modifier.weight(1f)
                        )
                        RoiSubMetric(
                            label = "Ko'rishlar (1 km)",
                            value = "${roiStats.nearbyViews1Km}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Primary Dual-Mode CTA: "+ Yangi e'lon yaratish"
        item {
            Button(
                onClick = {
                    prefillBatch = null
                    showCreatorSheet = true
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.BrandRose,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("b2b_new_promo_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Yangi e'lon yaratish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }

        // Collapsible Partiya eslatmasi (Muddat kalendari)
        if (expiringBatches.isNotEmpty()) {
            item {
                CrispCard(
                    cornerRadius = 18.dp,
                    borderColor = DokonColors.WarningAmberBorder,
                    containerColor = DokonColors.WarningAmberSoft.copy(alpha = 0.55f),
                    modifier = Modifier.testTag("b2b_expiring_batches_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showBatchesExpanded = !showBatchesExpanded }
                                .testTag("b2b_expiring_batches_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DokonColors.CardSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = DokonColors.WarningAmberDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Muddati yaqin partiyalar (${expiringBatches.size} ta)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.TextPrimary
                                    )
                                    Text(
                                        text = "Partiya eslatmasi · 1 bosishda chegirmaga chiqaring",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.WarningAmberDark
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showBatchesExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (showBatchesExpanded) "Yig'ish" else "Ochish",
                                tint = DokonColors.WarningAmberDark
                            )
                        }

                        AnimatedVisibility(visible = showBatchesExpanded) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                expiringBatches.forEach { batch ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = DokonColors.CardSurface,
                                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = batch.productName,
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = DokonColors.TextPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${batch.daysLeft} kun qoldi (${batch.qty} dona)",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = DokonColors.WarningAmberDark
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Button(
                                                onClick = {
                                                    prefillBatch = batch
                                                    showCreatorSheet = true
                                                },
                                                shape = CircleShape,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DokonColors.BrandRose,
                                                    contentColor = Color.White
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .height(36.dp)
                                                    .testTag("batch_launch_deal_${batch.productId}")
                                            ) {
                                                Text(
                                                    text = "Chegirmaga chiqarish",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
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
            }
        }

        // Live Shopper Reservations Strip ("Kelgan bandlovlar")
        if (incomingReservations.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Kelgan bandlovlar",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    val pendingCount = incomingReservations.count { !it.isCompleted }
                    StatusPill(
                        text = if (pendingCount > 0) "$pendingCount kutilmoqda" else "Barchasi topshirildi",
                        backgroundColor = if (pendingCount > 0) DokonColors.WarningAmberSoft else DokonColors.QualityGreenSoft,
                        contentColor = if (pendingCount > 0) DokonColors.WarningAmberDark else DokonColors.QualityGreenDark
                    )
                }
            }

            items(incomingReservations, key = { it.code }) { res ->
                CrispCard(
                    cornerRadius = 16.dp,
                    borderColor = if (res.isCompleted) DokonColors.QualityGreenBorder else DokonColors.SoftRoseBorder,
                    modifier = Modifier.testTag("b2b_reservation_${res.code}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (res.isCompleted) DokonColors.QualityGreenSoft else DokonColors.SoftRoseTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = if (res.isCompleted) DokonColors.QualityGreenDark else DokonColors.BrandRose,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kod: ${res.code} · ${res.productName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${res.quantity} dona · ${formatSom(res.totalPrice)} · ${res.expiryDateLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (res.isCompleted) {
                            StatusPill(
                                text = "Topshirildi ✓",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        } else {
                            Button(
                                onClick = { onCompleteReservation(res.code) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DokonColors.QualityGreen,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("b2b_complete_res_${res.code}")
                            ) {
                                Text(
                                    text = "Topshirildi ✓",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active Yaroqli chegirmalar List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Yaroqli chegirmalar (${expiryDeals.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                StatusPill(
                    text = "2–5 kun muddat",
                    backgroundColor = DokonColors.WarningAmberSoft,
                    contentColor = DokonColors.WarningAmberDark
                )
            }
        }

        if (expiryDeals.isEmpty()) {
            item {
                CrispCard(cornerRadius = 16.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = DokonColors.TextTertiary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Hozircha Yaroqli chegirma yo'q",
                            style = MaterialTheme.typography.titleSmall,
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Muddati 2–5 kun qolgan tovarlarni 30–50% chegirma bilan e'lon qilib, spisaniyedan qutqaring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                }
            }
        } else {
            items(expiryDeals, key = { it.id }) { deal ->
                CrispCard(
                    cornerRadius = 18.dp,
                    borderColor = if (deal.isActive) DokonColors.WarningAmber.copy(alpha = 0.6f) else DokonColors.CardBorder
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            ProductThumbnail(visualType = deal.visualType, size = 50.dp, cornerRadius = 12.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(
                                        text = "-${deal.discountPercent}%",
                                        backgroundColor = DokonColors.BrandRose,
                                        contentColor = Color.White
                                    )
                                    StatusPill(
                                        text = "${deal.daysLeft} kun · ${deal.remainingQty}/${deal.totalQty} dona",
                                        backgroundColor = DokonColors.WarningAmberSoft,
                                        contentColor = DokonColors.WarningAmberDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "${deal.productName} · ${deal.unit}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = formatSom(deal.discountPrice),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.BrandRose
                                    )
                                    Text(
                                        text = formatSom(deal.originalPrice, false),
                                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                        color = DokonColors.TextTertiary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteExpiryDeal(deal.id) },
                                modifier = Modifier.testTag("b2b_delete_deal_${deal.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "O'chirish",
                                    tint = DokonColors.DangerRed
                                )
                            }
                        }

                        HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.6f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = DokonColors.TextSecondary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${deal.viewsCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = DokonColors.QualityGreenDark, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Band: ${deal.reservedCount} dona",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                            Switch(
                                checked = deal.isActive,
                                onCheckedChange = { onToggleExpiryDealActive(deal.id) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = DokonColors.BrandRose
                                )
                            )
                        }
                    }
                }
            }
        }

        // Halol aksiyalar Section
        item {
            Text(
                text = "Halol aksiyalar (${promotions.size})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )
        }

        if (promotions.isEmpty()) {
            item {
                CrispCard(cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = DokonColors.TextTertiary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Oddiy halol aksiyalar yo'q. \"Yangi e'lon yaratish\" tugmasidan qo'shing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                }
            }
        } else {
            items(promotions, key = { it.id }) { promo ->
                CrispCard(
                    cornerRadius = 18.dp,
                    borderColor = if (promo.isActive) DokonColors.SoftRoseBorder else DokonColors.CardBorder
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill(
                                        text = promo.discountTag,
                                        backgroundColor = if (promo.isActive) DokonColors.SoftRoseTint else DokonColors.SubtleSurface,
                                        contentColor = if (promo.isActive) DokonColors.BrandRose else DokonColors.TextSecondary
                                    )
                                    StatusPill(
                                        text = if (promo.isActive) "Faol · ${promo.validUntil}" else "To'xtatilgan",
                                        backgroundColor = if (promo.isActive) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface,
                                        contentColor = if (promo.isActive) DokonColors.QualityGreenDark else DokonColors.TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = promo.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                if (promo.promoPriceUzs != null) {
                                    Text(
                                        text = "Aksiya narxi: ${formatSom(promo.promoPriceUzs)}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.JetBlack
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                ExpandableText(
                                    text = promo.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextSecondary,
                                    collapsedMaxLines = 2
                                )
                            }
                            IconButton(
                                onClick = { onDeletePromotion(promo.id) },
                                modifier = Modifier.testTag("b2b_delete_promo_${promo.id}")
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "O'chirish", tint = DokonColors.DangerRed)
                            }
                        }
                        HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.6f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = DokonColors.TextSecondary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Ko'rishlar: ${promo.viewsCount}", style = MaterialTheme.typography.labelSmall, color = DokonColors.TextSecondary)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ShoppingCart, contentDescription = null, tint = DokonColors.TextSecondary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Savat: ${promo.cartAddsCount}", style = MaterialTheme.typography.labelSmall, color = DokonColors.TextSecondary)
                                }
                            }
                            Switch(
                                checked = promo.isActive,
                                onCheckedChange = { onTogglePromotionActive(promo.id) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DokonColors.BrandRose)
                            )
                        }
                    }
                }
            }
        }
    }

    // Dual-Mode Creator Sheet: "Yaroqli chegirma" (default) | "Halol aksiya"
    if (showCreatorSheet && products.isNotEmpty()) {
        val batchSeed = prefillBatch
        var creatorMode by remember(batchSeed?.id) { mutableIntStateOf(0) } // 0 = Yaroqli chegirma, 1 = Halol aksiya
        var selectedProduct by remember(batchSeed?.id) {
            val matched = batchSeed?.let { b -> products.firstOrNull { it.id == b.productId } }
            mutableStateOf(matched ?: products.first())
        }

        // Expiry Deal State
        val storeOriginalPrice = selectedProduct.priceByStore[storeId] ?: selectedProduct.avgPriceUzs
        var dealPriceInput by remember(selectedProduct.id) {
            val suggested = (((storeOriginalPrice * 0.62).roundToInt() + 50) / 100) * 100
            mutableStateOf(suggested.toString())
        }
        var daysLeft by remember(batchSeed?.id) { mutableIntStateOf((batchSeed?.daysLeft ?: 3).coerceIn(2, 5)) }
        var qtyInput by remember(batchSeed?.id) { mutableStateOf((batchSeed?.qty ?: 8).coerceIn(1, 50).toString()) }
        var notifyRadius by remember { mutableStateOf(true) }

        // Regular Honest Promo State
        val avg30d = selectedProduct.avg30dPriceUzs
        var promoPriceInput by remember(selectedProduct.id) {
            val suggested = (((avg30d * 0.90).roundToInt() + 50) / 100) * 100
            mutableStateOf(suggested.toString())
        }
        var durationDays by remember { mutableIntStateOf(7) }
        var titleInput by remember(selectedProduct.id) { mutableStateOf("${selectedProduct.name} — Halol aksiya") }
        var subtitleInput by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = {
                prefillBatch = null
                showCreatorSheet = false
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Yangi e'lon yaratish",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )

                // Dual-Mode Segmented Toggle
                SegmentedPillSwitch(
                    firstLabel = "Yaroqli chegirma",
                    secondLabel = "Halol aksiya",
                    selectedIndex = creatorMode,
                    onSelect = { creatorMode = it },
                    firstTag = "creator_mode_expiry_deal",
                    secondTag = "creator_mode_honest_promo"
                )

                // Shared Product Picker
                Text(
                    text = "1. Mahsulotni tanlang",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(products, key = { it.id }) { prod ->
                        val active = prod.id == selectedProduct.id
                        Surface(
                            onClick = { selectedProduct = prod },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) DokonColors.JetBlack else DokonColors.SubtleSurface,
                            border = BorderStroke(1.dp, if (active) DokonColors.JetBlack else DokonColors.CardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductThumbnail(visualType = prod.visualType, size = 30.dp, cornerRadius = 8.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = prod.name.substringBefore(" ("),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else DokonColors.TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (creatorMode == 0) {
                    // --- YAROQLI CHEGIRMA MODE ---
                    val parsedDealPrice = dealPriceInput.toIntOrNull() ?: 0
                    val parsedQty = (qtyInput.toIntOrNull() ?: 0).coerceIn(0, 50)
                    val calcPct = if (storeOriginalPrice > 0 && parsedDealPrice in 1 until storeOriginalPrice) {
                        (((storeOriginalPrice - parsedDealPrice).toDouble() / storeOriginalPrice.toDouble()) * 100.0).roundToInt()
                    } else 0
                    val isValidExpiryDrop = calcPct >= 20 && parsedQty in 1..50

                    Text(
                        text = "Do'kondagi oddiy narx: ${formatSom(storeOriginalPrice)} · Kamida -20% haqiqiy chegirma shart",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = dealPriceInput,
                            onValueChange = { txt -> dealPriceInput = txt.filter { it.isDigit() } },
                            label = { Text("Chegirma narxi") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = qtyInput,
                            onValueChange = { txt -> qtyInput = txt.filter { it.isDigit() }.take(2) },
                            label = { Text("Soni (1–50)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Live Anti-Fake & % Validation Banner
                    if (calcPct < 20) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.DangerRedSoft)
                                .border(1.dp, DokonColors.DangerRedBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = DokonColors.DangerRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Yaroqli chegirma kamida -20% arzon bo'lishi kerak (hozir: -$calcPct%)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.DangerRedDark
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.QualityGreenSoft)
                                .border(1.dp, DokonColors.QualityGreenBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = DokonColors.QualityGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Haqiqiy -$calcPct% chegirma · Spisaniyedan +${formatSom(parsedDealPrice * parsedQty)} tushum saqlanadi ✓",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark
                            )
                        }
                    }

                    // Remaining Days Picker: 2 kun | 3 kun | 4 kun | 5 kun
                    Text(
                        text = "Yaroqlilik muddati qolishi",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 3, 4, 5).forEach { d ->
                            val active = daysLeft == d
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(if (active) DokonColors.JetBlack else DokonColors.SubtleSurface)
                                    .clickable { daysLeft = d },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$d kun",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else DokonColors.TextPrimary
                                )
                            }
                        }
                    }

                    // 1 km Radius Push Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DokonColors.SubtleSurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "1 km radiusga xabar yuborish",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                Text(
                                    text = if (notifyRadius) "Taxminiy qamrov: ~420 ta yaqin xaridor" else "Faqat Asosiy va Xaritada ko'rinadi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = notifyRadius,
                            onCheckedChange = { notifyRadius = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DokonColors.BrandRose
                            )
                        )
                    }

                    Button(
                        onClick = {
                            val ok = onCreateExpiryDeal(
                                storeId,
                                selectedProduct.id,
                                parsedDealPrice,
                                daysLeft,
                                parsedQty,
                                notifyRadius
                            )
                            if (ok) showCreatorSheet = false
                        },
                        enabled = isValidExpiryDrop,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("b2b_publish_expiry_deal_cta")
                    ) {
                        Text(
                            text = "Yaroqli chegirmani e'lon qilish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                } else {
                    // --- HALOL AKSIYA MODE ---
                    val parsedPrice = promoPriceInput.toIntOrNull() ?: 0
                    val isFakeOrTooHigh = parsedPrice <= 0 || parsedPrice >= avg30d
                    val previewDiscountPct = if (!isFakeOrTooHigh) {
                        (((avg30d - parsedPrice).toDouble() / avg30d.toDouble()) * 100.0).roundToInt().coerceIn(1, 70)
                    } else 0

                    Text(
                        text = "30 kunlik o'rtacha narx: ${formatSom(avg30d)} · Halol aksiya bundan arzon bo'lishi shart",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )

                    OutlinedTextField(
                        value = promoPriceInput,
                        onValueChange = { txt -> promoPriceInput = txt.filter { it.isDigit() } },
                        label = { Text("Aksiya narxi (so'm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isFakeOrTooHigh) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.DangerRedSoft)
                                .border(1.dp, DokonColors.DangerRedBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = DokonColors.DangerRed, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Bu narx o'rtachadan arzon emas — halol aksiya talabiga mos kelmaydi",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.DangerRedDark
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.QualityGreenSoft)
                                .border(1.dp, DokonColors.QualityGreenBorder, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = DokonColors.QualityGreenDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Haqiqiy chegirma: -$previewDiscountPct% · Xaridorlarda \"Halol aksiya\" belgisi chiqadi ✓",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 7, 14).forEach { days ->
                            val active = durationDays == days
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(CircleShape)
                                    .background(if (active) DokonColors.JetBlack else DokonColors.SubtleSurface)
                                    .clickable { durationDays = days },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$days kun",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else DokonColors.TextPrimary
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Aksiya sarlavhasi") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = subtitleInput,
                        onValueChange = { subtitleInput = it },
                        label = { Text("Qisqacha tavsif (ixtiyoriy)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val created = onCreatePromotion(
                                storeId,
                                selectedProduct.id,
                                titleInput,
                                subtitleInput,
                                parsedPrice,
                                durationDays
                            )
                            if (created) showCreatorSheet = false
                        },
                        enabled = !isFakeOrTooHigh,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("b2b_publish_promo_cta")
                    ) {
                        Text(
                            text = "Halol aksiyani ishga tushirish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RoiSubMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.65f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 1
        )
    }
}
