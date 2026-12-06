package uz.dokontop.app.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ReceiptLong
import uz.dokontop.app.data.AlertStatus
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.HealthPreferences
import uz.dokontop.app.data.NasiyaStatus
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.HealthPassportSettingsCard
import uz.dokontop.app.ui.components.MyReservationsModalSheet
import uz.dokontop.app.ui.components.OfflineCacheStrip
import uz.dokontop.app.ui.components.PairedCategoryBarChart
import uz.dokontop.app.ui.components.ReceiptArchiveAndBudgetSheet
import uz.dokontop.app.ui.components.ShopperNasiyaSheet
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatCountdown
import uz.dokontop.app.ui.theme.formatSom

private enum class ProfileSheetType {
    MY_NASIYA,
    RECEIPT_ARCHIVE,
    MY_RESERVATIONS,
    PRICE_ALERTS,
    MY_REPORTS,
    PARTNER_REWARDS,
    EXPENSE_BREAKDOWN
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: DokonTopUiState,
    onRemovePriceAlert: (String) -> Unit,
    onOpenCartOilam: () -> Unit,
    onOpenBusinessCabinet: () -> Unit,
    onUpdateHealthPreferences: (HealthPreferences) -> Unit,
    onConfirmNasiya: (String) -> Unit,
    onDisputeNasiya: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSheet by remember { mutableStateOf<ProfileSheetType?>(null) }

    val userSubmittedAlerts = remember(uiState.alerts) {
        uiState.alerts.filter { it.submittedByCurrentUser }
    }
    val resolvedCount = remember(userSubmittedAlerts) {
        userSubmittedAlerts.count {
            it.status == AlertStatus.RESOLVED_IN_24H || it.status == AlertStatus.RESOLVED_AFTER_24H
        }
    }
    val storeById = remember(uiState.stores) { uiState.stores.associateBy { it.id } }
    val productById = remember(uiState.products) { uiState.products.associateBy { it.id } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OfflineCacheStrip(lastUpdatedTime = uiState.lastCacheTime)
        }

        // 1. User Header with Avatar & Gamification Badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(DokonColors.BrandRose),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.userInitials,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.userName,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DokonColors.QualityGreenSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = DokonColors.QualityGreenDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Faol nazoratchi · ${formatSom(uiState.userPoints, includeUnit = false)} ball",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.QualityGreenDark,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2. Beginner-Friendly Monthly Expense Card ("Bu oylik hisobot")
        item {
            CrispCard(
                cornerRadius = 22.dp,
                onClick = { activeSheet = ProfileSheetType.RECEIPT_ARCHIVE },
                modifier = Modifier.testTag("monthly_report_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Bu oylik hisobot",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                            Text(
                                text = "${uiState.monthlyExpense.monthLabel} · oddiy va tushunarli (${uiState.monthlyExpense.receiptsScanned} ta chek)",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DokonColors.SubtleSurface)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Oziq-ovqatga sarflandi",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = formatSom(uiState.monthlyExpense.totalSpentUzs),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DokonColors.SoftRoseTint)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "DokonTop bilan tejadingiz",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.BrandRose,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = formatSom(uiState.monthlyExpense.totalSavedUzs),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.BrandRose,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PairedCategoryBarChart(
                        labels = uiState.monthlyExpense.categoryLabels,
                        spentRatios = uiState.monthlyExpense.spentRatios,
                        savedRatios = uiState.monthlyExpense.savedRatios,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                    )
                }
            }
        }

        // 2.5 Sog'liq Pasporti Interactive Toggle Card
        item {
            HealthPassportSettingsCard(
                preferences = uiState.healthPreferences,
                onUpdate = onUpdateHealthPreferences
            )
        }

        // 3. Clean Grouped Menu Card
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val myNasiyas = uiState.nasiyaRecords.filter { it.isCurrentShopper }
                    val activeNasiyaCount = myNasiyas.count { it.status != NasiyaStatus.PAID }
                    val myTrust = myNasiyas.maxOfOrNull { it.trustScore } ?: 94
                    ProfileMenuRow(
                        icon = Icons.Outlined.Book,
                        title = "Mening nasiyalarim · Ishonch: $myTrust ball",
                        trailingText = if (activeNasiyaCount > 0) "$activeNasiyaCount faol" else "0 faol",
                        isBadgePill = activeNasiyaCount > 0,
                        isRosePill = activeNasiyaCount > 0,
                        onClick = { activeSheet = ProfileSheetType.MY_NASIYA },
                        testTag = "menu_my_nasiya"
                    )
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    ProfileMenuRow(
                        icon = Icons.Outlined.ReceiptLong,
                        title = "Ro'zg'or byudjeti va Cheklar arxivi",
                        trailingText = "${uiState.scannedReceipts.size} ta chek",
                        onClick = { activeSheet = ProfileSheetType.RECEIPT_ARCHIVE },
                        testTag = "menu_receipt_archive"
                    )
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    val activeReservationsCount = uiState.dealReservations.count { !it.isCompleted }
                    ProfileMenuRow(
                        icon = Icons.Outlined.ConfirmationNumber,
                        title = "Mening bandlovlarim (Yaroqli chegirma)",
                        trailingText = if (activeReservationsCount > 0) "$activeReservationsCount faol" else "${uiState.dealReservations.size}",
                        isBadgePill = activeReservationsCount > 0,
                        isRosePill = activeReservationsCount > 0,
                        onClick = { activeSheet = ProfileSheetType.MY_RESERVATIONS },
                        testTag = "menu_my_reservations"
                    )
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    ProfileMenuRow(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "Kuzatilayotgan narxlar (Price Alert)",
                        trailingText = "${uiState.priceAlerts.size}",
                        onClick = { activeSheet = ProfileSheetType.PRICE_ALERTS },
                        testTag = "menu_price_alerts"
                    )
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    ProfileMenuRow(
                        icon = Icons.Outlined.Group,
                        title = "Oilam guruhi",
                        trailingText = "${uiState.familyMembers.size} a'zo",
                        onClick = onOpenCartOilam,
                        testTag = "menu_oilam"
                    )
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    ProfileMenuRow(
                        icon = Icons.Outlined.Shield,
                        title = "Mening ogohlantirishlarim",
                        trailingText = "${userSubmittedAlerts.size} ta ($resolvedCount hal)",
                        onClick = { activeSheet = ProfileSheetType.MY_REPORTS },
                        testTag = "menu_my_reports"
                    )
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    ProfileMenuRow(
                        icon = Icons.Outlined.LocalOffer,
                        title = "Hamkor chegirmalari",
                        trailingText = "Tez kunda",
                        isBadgePill = true,
                        onClick = { activeSheet = ProfileSheetType.PARTNER_REWARDS },
                        testTag = "menu_partner_rewards"
                    )
                }
            }
        }

        // 4. Bottom Jet Black B2B Switch Banner (#18181B) with Rose CTA
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = DokonColors.JetBlack,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.10f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Storefront,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Do'kon egasimisiz?",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                            Text(
                                text = "24 soatlik ogohlantirish va reytingni boshqaring",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.76f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onOpenBusinessCabinet,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("open_business_cabinet_button")
                    ) {
                        Text(
                            text = "Biznes kabinet",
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

    // Profile Interactive Sheets
    if (activeSheet == ProfileSheetType.MY_NASIYA) {
        ShopperNasiyaSheet(
            records = uiState.nasiyaRecords,
            onDismiss = { activeSheet = null },
            onConfirm = onConfirmNasiya,
            onDispute = onDisputeNasiya
        )
    }

    if (activeSheet == ProfileSheetType.RECEIPT_ARCHIVE) {
        ReceiptArchiveAndBudgetSheet(
            receipts = uiState.scannedReceipts,
            onDismiss = { activeSheet = null }
        )
    }

    if (activeSheet == ProfileSheetType.MY_RESERVATIONS) {
        MyReservationsModalSheet(
            reservations = uiState.dealReservations,
            onDismiss = { activeSheet = null }
        )
    }

    activeSheet?.takeIf {
        it != ProfileSheetType.MY_RESERVATIONS &&
            it != ProfileSheetType.MY_NASIYA &&
            it != ProfileSheetType.RECEIPT_ARCHIVE
    }?.let { sheet ->
        ModalBottomSheet(
            onDismissRequest = { activeSheet = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (sheet) {
                    ProfileSheetType.MY_RESERVATIONS,
                    ProfileSheetType.MY_NASIYA,
                    ProfileSheetType.RECEIPT_ARCHIVE -> Unit
                    ProfileSheetType.PRICE_ALERTS -> {
                        Text(
                            text = "Kuzatilayotgan narxlar",
                            style = MaterialTheme.typography.titleLarge,
                            color = DokonColors.TextPrimary
                        )
                        if (uiState.priceAlerts.isEmpty()) {
                            Text(
                                text = "Hozircha faol narx eslatmalari yo'q. Istalgan mahsulot sahifasida qo'ng'iroqchani bosing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        } else {
                            uiState.priceAlerts.forEach { rule ->
                                val prod = productById[rule.productId]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DokonColors.SubtleSurface)
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = prod?.name ?: rule.productId,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = DokonColors.TextPrimary
                                        )
                                        Text(
                                            text = "Maqsad: ${formatSom(rule.targetPriceUzs)} · Hozir: ${formatSom(prod?.minPriceUzs ?: 0)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DokonColors.QualityGreenDark
                                        )
                                    }
                                    IconButton(onClick = { onRemovePriceAlert(rule.productId) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "O'chirish",
                                            tint = DokonColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ProfileSheetType.MY_REPORTS -> {
                        Text(
                            text = "Mening ogohlantirishlarim",
                            style = MaterialTheme.typography.titleLarge,
                            color = DokonColors.TextPrimary
                        )
                        userSubmittedAlerts.forEach { alert ->
                            val storeTitle = storeById[alert.storeId]?.fullTitle ?: alert.storeId
                            val (statusLabel, bg, fg) = when (alert.status) {
                                AlertStatus.PRIVATE_24H -> Triple(
                                    "24 soatlik ko'rib chiqishda · ${formatCountdown(alert.remainingSeconds(uiState.nowEpochSec))}",
                                    DokonColors.WarningAmberSoft,
                                    DokonColors.WarningAmberDark
                                )
                                AlertStatus.RESOLVED_IN_24H, AlertStatus.RESOLVED_AFTER_24H -> Triple(
                                    "Hal qilindi ✓",
                                    DokonColors.QualityGreenSoft,
                                    DokonColors.QualityGreenDark
                                )
                                AlertStatus.PUBLIC_OVERDUE -> Triple(
                                    "Ommaviy e'lon qilindi",
                                    DokonColors.DangerRedSoft,
                                    DokonColors.DangerRedDark
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DokonColors.SubtleSurface)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${alert.productName} · $storeTitle",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DokonColors.TextPrimary
                                )
                                StatusPill(text = statusLabel, backgroundColor = bg, contentColor = fg)
                            }
                        }
                    }

                    ProfileSheetType.PARTNER_REWARDS -> {
                        Text(
                            text = "Hamkor chegirmalari (Tez kunda)",
                            style = MaterialTheme.typography.titleLarge,
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Sizda ${formatSom(uiState.userPoints, false)} ball bor. Tez orada ballaringizni halol do'konlarda kupon va chegirmalarga almashtirishingiz mumkin bo'ladi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                        CrispCard(
                            cornerRadius = 14.dp,
                            containerColor = DokonColors.QualityGreenSoft,
                            borderColor = DokonColors.QualityGreenBorder
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "1 500 ball → 25 000 so'm vaucher",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.QualityGreenDark
                                )
                                Text(
                                    text = "Yana atigi ${(1500 - uiState.userPoints).coerceAtLeast(0)} ball qoldi!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.QualityGreenDark
                                )
                            }
                        }
                    }

                    ProfileSheetType.EXPENSE_BREAKDOWN -> {
                        Text(
                            text = "Oylik xarajatlar tafsiloti",
                            style = MaterialTheme.typography.titleLarge,
                            color = DokonColors.TextPrimary
                        )
                        val breakdowns = listOf(
                            "Go'sht va parranda" to 460_000,
                            "Sut mahsulotlari" to 285_000,
                            "Yog' va asosiy oziq-ovqat" to 340_000,
                            "Ichimliklar va choy" to 195_000,
                            "Meva-sabzavot" to 140_000
                        )
                        breakdowns.forEach { (cat, sum) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DokonColors.SubtleSurface)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = cat, style = MaterialTheme.typography.bodyMedium, color = DokonColors.TextPrimary)
                                Text(
                                    text = formatSom(sum),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.JetBlack
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    trailingText: String,
    onClick: () -> Unit,
    testTag: String,
    isBadgePill: Boolean = false,
    isRosePill: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isRosePill) DokonColors.BrandRose else DokonColors.JetBlack,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = DokonColors.TextPrimary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(8.dp))
        if (isBadgePill) {
            StatusPill(
                text = trailingText,
                backgroundColor = if (isRosePill) DokonColors.SoftRoseTint else DokonColors.SubtleSurface,
                contentColor = if (isRosePill) DokonColors.BrandRose else DokonColors.TextSecondary
            )
        } else {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = DokonColors.TextSecondary,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = DokonColors.TextTertiary,
            modifier = Modifier.size(20.dp)
        )
    }
}
