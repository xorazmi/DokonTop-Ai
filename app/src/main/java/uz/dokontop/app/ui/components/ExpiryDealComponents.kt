package uz.dokontop.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.DealReservation
import uz.dokontop.app.data.ExpiryDeal
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatSom

@Composable
fun ExpiryDealCarouselCard(
    deal: ExpiryDeal,
    distanceMeters: Int?,
    onReserveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shortStore = deal.storeName.substringBefore(" ·")
    val distLabel = distanceMeters?.let { " · ${formatDistance(it)}" } ?: ""
    val isSoldOut = deal.remainingQty <= 0

    CrispCard(
        cornerRadius = 16.dp,
        borderColor = DokonColors.CardBorder,
        onClick = { if (!isSoldOut) onReserveClick() },
        modifier = modifier
            .width(236.dp)
            .testTag("expiry_deal_card_${deal.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Top Row: Product vector icon + top-right crimson -% pill + warm amber days pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProductThumbnail(
                    visualType = deal.visualType,
                    size = 48.dp,
                    cornerRadius = 12.dp
                )
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusPill(
                        text = "-${deal.discountPercent}%",
                        backgroundColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    )
                    StatusPill(
                        text = "${deal.daysLeft} kun bor",
                        backgroundColor = DokonColors.WarningAmberSoft,
                        contentColor = DokonColors.WarningAmberDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Product title
            Text(
                text = "${deal.productName} · ${deal.unit}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(3.dp))

            // Store name + real distance + remaining pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$shortStore$distLabel",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = DokonColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                StatusPill(
                    text = if (isSoldOut) "Tugadi" else "${deal.remainingQty} dona qoldi",
                    backgroundColor = if (isSoldOut) DokonColors.SubtleSurface else DokonColors.QualityGreenSoft,
                    contentColor = if (isSoldOut) DokonColors.TextSecondary else DokonColors.QualityGreenDark
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Price row: crossed-out original + bold #E11D48 deal price
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = formatSom(deal.discountPrice),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.BrandRose,
                    maxLines = 1
                )
                Text(
                    text = formatSom(deal.originalPrice, includeUnit = false),
                    style = MaterialTheme.typography.labelSmall.copy(
                        textDecoration = TextDecoration.LineThrough
                    ),
                    color = DokonColors.TextTertiary,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compact #18181B pill CTA button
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .testTag("reserve_deal_btn_${deal.id}")
            ) {
                Text(
                    text = if (isSoldOut) "Tugagan" else "Band qilish",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ExpiryDealFullCard(
    deal: ExpiryDeal,
    onReserveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSoldOut = deal.remainingQty <= 0
    CrispCard(
        cornerRadius = 18.dp,
        borderColor = DokonColors.WarningAmber.copy(alpha = 0.55f),
        onClick = { if (!isSoldOut) onReserveClick() },
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductThumbnail(visualType = deal.visualType, size = 56.dp, cornerRadius = 14.dp)
            Spacer(modifier = Modifier.width(12.dp))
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
                        text = "${deal.daysLeft} kun bor · ${deal.remainingQty} dona",
                        backgroundColor = DokonColors.WarningAmberSoft,
                        contentColor = DokonColors.WarningAmberDark
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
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
                        text = formatSom(deal.originalPrice, includeUnit = false),
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = DokonColors.TextTertiary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onReserveClick,
                enabled = !isSoldOut,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.JetBlack,
                    contentColor = Color.White
                ),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = if (isSoldOut) "Tugadi" else "Band qilish",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReserveExpiryDealSheet(
    deal: ExpiryDeal,
    onDismiss: () -> Unit,
    onConfirmReserve: (dealId: String, quantity: Int) -> DealReservation?
) {
    var quantity by remember(deal.id) { mutableIntStateOf(1) }
    var confirmedReservation by remember(deal.id) { mutableStateOf<DealReservation?>(null) }

    val maxQty = deal.remainingQty.coerceAtLeast(1)
    val totalPrice = deal.discountPrice * quantity
    val totalSavings = ((deal.originalPrice - deal.discountPrice) * quantity).coerceAtLeast(0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DokonColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val res = confirmedReservation
            if (res == null) {
                // Reservation Selection View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Band qilish va olib ketish",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    StatusPill(
                        text = "-${deal.discountPercent}%",
                        backgroundColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    )
                }

                // Product + Store Summary
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DokonColors.SubtleSurface)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductThumbnail(visualType = deal.visualType, size = 58.dp, cornerRadius = 14.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${deal.productName} · ${deal.unit}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = deal.storeName,
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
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
                                text = formatSom(deal.originalPrice),
                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = DokonColors.TextTertiary
                            )
                        }
                    }
                }

                // Freshness & Anti-Waste Trust Info Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.QualityGreenSoft,
                    border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = DokonColors.QualityGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Yaroqlilik muddati: ${deal.expiryDateLabel} (${deal.daysLeft} kun bor)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark
                            )
                            ExpandableText(
                                text = "Mahsulot muddati o'tmagan — yana ${deal.daysLeft} kun to'liq yaroqli. Do'kon isrof bo'lmasligi uchun halol chegirma qildi. Kassada bandlov kodini ko'rsatib olib ketasiz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.QualityGreenDark,
                                collapsedMaxLines = 2
                            )
                        }
                    }
                }

                // Quantity Stepper & Remaining
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Miqdorni tanlang",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Omborda ${deal.remainingQty} dona mavjud",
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
                                .clickable(enabled = quantity > 1) { quantity = (quantity - 1).coerceAtLeast(1) }
                                .testTag("reserve_qty_minus"),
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
                                .clickable(enabled = quantity < maxQty) { quantity = (quantity + 1).coerceAtMost(maxQty) }
                                .testTag("reserve_qty_plus"),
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

                HorizontalDivider(color = DokonColors.CardBorder.copy(alpha = 0.7f))

                // Total Price & Savings Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Jami to'lov (do'konda)",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary
                        )
                        Text(
                            text = formatSom(totalPrice),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.JetBlack
                        )
                    }
                    StatusPill(
                        text = "${formatSom(totalSavings)} tejaysiz",
                        backgroundColor = DokonColors.QualityGreenSoft,
                        contentColor = DokonColors.QualityGreenDark
                    )
                }

                // Primary #E11D48 CTA
                Button(
                    onClick = {
                        val created = onConfirmReserve(deal.id, quantity)
                        if (created != null) {
                            confirmedReservation = created
                        }
                    },
                    enabled = deal.remainingQty > 0,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_reserve_deal_cta")
                ) {
                    Text(
                        text = "Band qilish (Do'konda olib ketaman)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            } else {
                // Instant Confirmation Ticket State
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
                        text = "Mahsulot band qilindi!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "Kassada ushbu kodni ko'rsating. Do'kon biznes kabinetiga ham darhol yuborildi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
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
                                text = "OLIB KETISH KODI",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = res.code,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.testTag("confirmed_reservation_code")
                            )
                            Text(
                                text = "${res.productName} × ${res.quantity} · ${formatSom(res.totalPrice)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            StatusPill(
                                text = "${res.storeName} · ${res.expiryDateLabel}",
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
                    ) {
                        Text(
                            text = "Tushunarli ✓",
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
fun MyReservationsModalSheet(
    reservations: List<DealReservation>,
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
                val activeCount = reservations.count { !it.isCompleted }
                StatusPill(
                    text = "$activeCount ta faol",
                    backgroundColor = DokonColors.SoftRoseTint,
                    contentColor = DokonColors.BrandRose
                )
            }

            if (reservations.isEmpty()) {
                CrispCard(cornerRadius = 16.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            tint = DokonColors.TextTertiary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Hozircha faol bandlovlar yo'q",
                            style = MaterialTheme.typography.titleSmall,
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Asosiy ekrandagi Yaroqli chegirmalardan mahsulot band qiling va -50% gacha tejang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                }
            } else {
                reservations.forEach { r ->
                    CrispCard(
                        cornerRadius = 16.dp,
                        borderColor = if (r.isCompleted) DokonColors.QualityGreenBorder else DokonColors.SoftRoseBorder
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = DokonColors.JetBlack
                                ) {
                                    Text(
                                        text = "Kod: ${r.code}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                StatusPill(
                                    text = r.status,
                                    backgroundColor = if (r.isCompleted) DokonColors.QualityGreenSoft else DokonColors.WarningAmberSoft,
                                    contentColor = if (r.isCompleted) DokonColors.QualityGreenDark else DokonColors.WarningAmberDark
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ProductThumbnail(visualType = r.visualType, size = 46.dp, cornerRadius = 12.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${r.productName} × ${r.quantity}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${r.storeName} · ${r.expiryDateLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatSom(r.totalPrice),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.JetBlack
                                    )
                                    Text(
                                        text = "-${formatSom(r.savedAmount, false)} tejaldi",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
