package uz.dokontop.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import uz.dokontop.app.data.HealthEvaluation
import uz.dokontop.app.data.HealthPreferences
import uz.dokontop.app.data.HealthSeverity
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.ProductCategory
import uz.dokontop.app.data.ScannedReceipt
import uz.dokontop.app.data.SmartNotifType
import uz.dokontop.app.data.SmartNotification
import uz.dokontop.app.data.evaluateHealthWarnings
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.TabularTextStyle
import uz.dokontop.app.ui.theme.formatSom

// ==================== SOG'LIQ PASPORTI ====================

@Composable
fun HealthPassportSettingsCard(
    preferences: HealthPreferences,
    onUpdate: (HealthPreferences) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("health_passport_settings_card"),
        shape = RoundedCornerShape(20.dp),
        color = DokonColors.CardSurface,
        border = BorderStroke(1.dp, DokonColors.CardBorder),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DokonColors.SoftRoseTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HealthAndSafety,
                        contentDescription = null,
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sog'liq pasporti",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "Oilangiz uchun shaxsiy tarkib va shakar ogohlantirishlari",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = DokonColors.Divider)

            HealthToggleRow(
                title = "Qand nazorati (Diabet)",
                subtitle = "Yuqori shakarli tovarlarda darhol ogohlantirish",
                checked = preferences.diabetesControl,
                tag = "health_toggle_diabetes",
                onCheckedChange = { onUpdate(preferences.copy(diabetesControl = it)) }
            )
            HorizontalDivider(color = DokonColors.Divider)
            HealthToggleRow(
                title = "Yosh bolalarim bor",
                subtitle = "Kofein, energetik va bolalar uchun zararli qo'shimchalar",
                checked = preferences.hasYoungChildren,
                tag = "health_toggle_children",
                onCheckedChange = { onUpdate(preferences.copy(hasYoungChildren = it)) }
            )
            HorizontalDivider(color = DokonColors.Divider)
            HealthToggleRow(
                title = "GMO / E-qo'shimchalar",
                subtitle = "E211, E150d, E476 va shubhali konservantlarni ko'rsatish",
                checked = preferences.avoidGmoAndECodes,
                tag = "health_toggle_gmo",
                onCheckedChange = { onUpdate(preferences.copy(avoidGmoAndECodes = it)) }
            )
            HorizontalDivider(color = DokonColors.Divider)
            HealthToggleRow(
                title = "Laktoza / Allergiya",
                subtitle = "Sut va sut oqsili saqlovchi mahsulotlarni belgilash",
                checked = preferences.lactoseAllergy,
                tag = "health_toggle_lactose",
                onCheckedChange = { onUpdate(preferences.copy(lactoseAllergy = it)) }
            )
        }
    }
}

@Composable
private fun HealthToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DokonColors.BrandRose,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = DokonColors.CardBorder
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductHealthAnalysisCard(
    product: Product,
    preferences: HealthPreferences,
    modifier: Modifier = Modifier
) {
    val eval = remember(product, preferences) { evaluateHealthWarnings(product, preferences) }
    val (bg, border, accent, icon) = when (eval.severity) {
        HealthSeverity.DANGER -> QuadStyle(
            bg = DokonColors.SoftRoseTint,
            border = DokonColors.BrandRose,
            accent = DokonColors.BrandRose,
            icon = Icons.Rounded.Warning
        )
        HealthSeverity.CAUTION -> QuadStyle(
            bg = DokonColors.AmberSoft,
            border = DokonColors.AmberBorder,
            accent = DokonColors.AmberDark,
            icon = Icons.Rounded.ReportProblem
        )
        HealthSeverity.SAFE -> QuadStyle(
            bg = DokonColors.QualityGreenSoft,
            border = DokonColors.QualityGreenBorder,
            accent = DokonColors.QualityGreenDark,
            icon = Icons.Rounded.CheckCircle
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_health_analysis_card"),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.2.dp, border)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Sog'liq pasporti tahlili",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = eval.headline,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = if (eval.severity == HealthSeverity.DANGER) DokonColors.DangerRedDark else DokonColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = eval.summary,
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextPrimary
            )

            if (eval.bullets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                eval.bullets.forEach { bullet ->
                    Text(
                        text = "• $bullet",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (eval.severity == HealthSeverity.DANGER) DokonColors.DangerRedDark else DokonColors.TextPrimary,
                        modifier = Modifier.padding(vertical = 1.dp)
                    )
                }
            }

            if (eval.triggeredECodes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eval.triggeredECodes.forEach { code ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, border)
                        ) {
                            Text(
                                text = code,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            ExpandableText(
                text = "Tibbiy tashxis emas — qadoqdagi rasmiy tarkib ma'lumotlari asosida ko'rsatiladi. Tarkib: ${product.healthInfo.ingredientsShort}",
                collapsedMaxLines = 1,
                style = MaterialTheme.typography.labelSmall,
                color = DokonColors.TextSecondary
            )
        }
    }
}

@Composable
fun CompactHealthScanBadge(
    product: Product,
    preferences: HealthPreferences,
    modifier: Modifier = Modifier
) {
    val eval = remember(product, preferences) { evaluateHealthWarnings(product, preferences) }
    val (bg, border, fg) = when (eval.severity) {
        HealthSeverity.DANGER -> Triple(DokonColors.SoftRoseTint, DokonColors.BrandRose, DokonColors.DangerRedDark)
        HealthSeverity.CAUTION -> Triple(DokonColors.AmberSoft, DokonColors.AmberBorder, DokonColors.AmberDark)
        HealthSeverity.SAFE -> Triple(DokonColors.QualityGreenSoft, DokonColors.QualityGreenBorder, DokonColors.QualityGreenDark)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("scanner_health_badge"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (eval.severity == HealthSeverity.SAFE) Icons.Rounded.HealthAndSafety else Icons.Rounded.Warning,
                contentDescription = null,
                tint = fg,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sog'liq pasporti · ${eval.headline}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = fg
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = eval.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextPrimary
                )
            }
        }
    }
}

private data class QuadStyle(
    val bg: Color,
    val border: Color,
    val accent: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// ==================== QR-CHEK TAHLILI & ARXIVI (LEVEL 1) ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptAnalysisModalSheet(
    receipt: ScannedReceipt,
    onDismiss: () -> Unit,
    onSilentRate: (qualityPositive: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var ratedChoice by remember { mutableStateOf<Boolean?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DokonColors.CanvasBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DokonColors.QualityGreenSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = DokonColors.QualityGreenDark,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "QR-Chek tahlili saqlandi ✓",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Raqamli kafolat arxivi · ${receipt.fiscalId} · +15 ball",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.QualityGreenDark
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Yopish", tint = DokonColors.TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Receipt summary dark header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DokonColors.JetBlack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = receipt.storeName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "${receipt.dateLabel} · Qog'oz o'chsa ham arxivda turadi",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                    Text(
                        text = formatSom(receipt.totalAmount),
                        style = MaterialTheme.typography.titleLarge.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
            }

            if (receipt.healthWarningCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.SoftRoseTint,
                    border = BorderStroke(1.dp, DokonColors.BrandRose),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = DokonColors.BrandRose,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sog'liq pasporti: Chekda ${receipt.healthWarningCount} ta yuqori shakarli/kofeinli mahsulot aniqlandi.",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.DangerRedDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DokonColors.CardSurface,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Chekdagi mahsulotlar (${receipt.items.size} ta)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    receipt.items.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${line.name} ×${line.qty}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DokonColors.TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatSom(line.price),
                                style = MaterialTheme.typography.bodyMedium.merge(TabularTextStyle).copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                        }
                        if (idx < receipt.items.lastIndex) {
                            HorizontalDivider(color = DokonColors.Divider)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2-second 3x Silent Shopper rating inside sheet
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DokonColors.CardSurface,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tezkor baho · 3x QR ta'siri",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        StatusPill(
                            text = "3x tasdiqlangan",
                            backgroundColor = DokonColors.QualityGreenSoft,
                            contentColor = DokonColors.QualityGreenDark
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    if (ratedChoice != null) {
                        Text(
                            text = "Rahmat! Do'kon reytingi 3x tasdiqlangan chek bilan yangilandi ✓",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.QualityGreenDark
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    ratedChoice = true
                                    onSilentRate(true)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("receipt_rate_good"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DokonColors.QualityGreenDark,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sifatli")
                            }
                            OutlinedButton(
                                onClick = {
                                    ratedChoice = false
                                    onSilentRate(false)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("receipt_rate_issue"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DokonColors.DangerRedBorder)
                            ) {
                                Icon(
                                    Icons.Rounded.ThumbDown,
                                    contentDescription = null,
                                    tint = DokonColors.DangerRedDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kamchilik bor", color = DokonColors.DangerRedDark)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DokonColors.JetBlack)
            ) {
                Text("Tayyor", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptArchiveAndBudgetSheet(
    receipts: List<ScannedReceipt>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val totalSpent = remember(receipts) { receipts.sumOf { it.totalAmount } }
    val totalSaved = remember(receipts) { receipts.sumOf { it.savedAmount } }
    val categoryTotals = remember(receipts) {
        val grouped = mutableMapOf<ProductCategory, Int>()
        receipts.forEach { r ->
            r.items.forEach { item ->
                grouped[item.category] = (grouped[item.category] ?: 0) + item.price
            }
        }
        grouped.entries.sortedByDescending { it.value }
    }
    var expandedReceiptId by remember { mutableStateOf<String?>(receipts.firstOrNull()?.id) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DokonColors.CanvasBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ro'zg'or byudjeti va Cheklar arxivi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "QR orqali Aqlli ro'zg'or · Raqamli kafolat (${receipts.size} ta chek)",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Yopish", tint = DokonColors.TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(470.dp)
            ) {
                item {
                    // Monthly total hero card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DokonColors.JetBlack,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Oylik ro'zg'or xarajati",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                Text(
                                    text = formatSom(totalSpent),
                                    style = MaterialTheme.typography.headlineSmall.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DokonColors.QualityGreenSoft
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "Tejaldi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.QualityGreenDark
                                    )
                                    Text(
                                        text = formatSom(totalSaved),
                                        style = MaterialTheme.typography.labelLarge.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                        }
                    }
                }

                // Category breakdown
                if (categoryTotals.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DokonColors.CardSurface,
                            border = BorderStroke(1.dp, DokonColors.CardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Kategoriyalar bo'yicha xarajat",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DokonColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                val maxVal = categoryTotals.first().value.coerceAtLeast(1)
                                categoryTotals.forEach { (cat, sum) ->
                                    val ratio = (sum.toFloat() / maxVal.toFloat()).coerceIn(0.08f, 1f)
                                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = cat.titleUz,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = DokonColors.TextPrimary
                                            )
                                            Text(
                                                text = formatSom(sum),
                                                style = MaterialTheme.typography.labelMedium.merge(TabularTextStyle).copy(fontWeight = FontWeight.Bold),
                                                color = DokonColors.BrandRose
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(DokonColors.CanvasBackground)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(ratio)
                                                    .height(7.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(DokonColors.BrandRose)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Cheklar arxivi (Raqamli kafolat)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(receipts, key = { it.id }) { receipt ->
                    val expanded = expandedReceiptId == receipt.id
                    Surface(
                        onClick = { expandedReceiptId = if (expanded) null else receipt.id },
                        shape = RoundedCornerShape(16.dp),
                        color = DokonColors.CardSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = receipt.storeName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.TextPrimary
                                    )
                                    Text(
                                        text = "${receipt.dateLabel} · ${receipt.fiscalId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatSom(receipt.totalAmount),
                                        style = MaterialTheme.typography.titleSmall.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.TextPrimary
                                    )
                                    if (receipt.healthWarningCount > 0) {
                                        Text(
                                            text = "⚠ ${receipt.healthWarningCount} ta sog'liq ogohlantirishi",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.BrandRose
                                        )
                                    } else {
                                        Text(
                                            text = "Sog'lom savat ✓",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.QualityGreenDark
                                        )
                                    }
                                }
                            }

                            if (expanded) {
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = DokonColors.Divider)
                                Spacer(modifier = Modifier.height(8.dp))
                                receipt.items.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.name} ×${item.qty}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DokonColors.TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatSom(item.price),
                                            style = MaterialTheme.typography.bodySmall.merge(TabularTextStyle).copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

// ==================== LEVEL 2: "MENGA CHEK BERILMADI" SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoReceiptReportSheet(
    storeName: String,
    onDismiss: () -> Unit,
    onSubmit: (note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DokonColors.CardSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(DokonColors.SoftRoseTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Menga chek berilmadi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = storeName,
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DokonColors.CanvasBackground,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Bu xabar do'kon egasiga yopiq tarzda yuboriladi — kassir intizomi va halol chek berilishini ta'minlash uchun.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Qisqa izoh (ixtiyoriy)") },
                placeholder = { Text("Masalan: 2-kassada QR-chek berilmadi") },
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("no_receipt_note_input"),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Bekor")
                }
                Button(
                    onClick = { onSubmit(note) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("submit_no_receipt_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Do'kon egasiga yuborish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// ==================== AQLLI BILDIRISHNOMALAR SHEET ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartNotificationsSheet(
    notifications: List<SmartNotification>,
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenNasiya: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenExpiryDealsMap: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unreadCount = notifications.count { it.isUnread }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DokonColors.CanvasBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aqlli bildirishnomalar",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "Nasiya eslatmalari, narx kuzatuvi va chegirmalar",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
                if (unreadCount > 0) {
                    TextButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("mark_all_notifs_read")
                    ) {
                        Text(
                            text = "O'qildi ✓",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.BrandRose
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (notifications.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Hozircha yangi bildirishnomalar yo'q",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DokonColors.TextSecondary,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
                ) {
                    items(notifications, key = { it.id }) { notif ->
                        val (icon, tint, iconBg) = when (notif.type) {
                            SmartNotifType.NASIYA_CONFIRM -> Triple(Icons.Rounded.Book, DokonColors.AmberDark, DokonColors.AmberSoft)
                            SmartNotifType.NASIYA_REMINDER -> Triple(Icons.Rounded.Book, DokonColors.BrandRose, DokonColors.SoftRoseTint)
                            SmartNotifType.PRICE_WATCH -> Triple(Icons.Rounded.TrendingDown, DokonColors.QualityGreenDark, DokonColors.QualityGreenSoft)
                            SmartNotifType.EXPIRY_DEAL -> Triple(Icons.Rounded.LocalFireDepartment, DokonColors.BrandRose, DokonColors.SoftRoseTint)
                        }
                        Surface(
                            onClick = {
                                onDismiss()
                                when (notif.type) {
                                    SmartNotifType.NASIYA_CONFIRM, SmartNotifType.NASIYA_REMINDER -> onOpenNasiya()
                                    SmartNotifType.PRICE_WATCH -> notif.relatedId?.let { onOpenProduct(it) }
                                    SmartNotifType.EXPIRY_DEAL -> onOpenExpiryDealsMap()
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (notif.isUnread) DokonColors.CardSurface else DokonColors.CardSurface.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                if (notif.isUnread) DokonColors.BrandRose.copy(alpha = 0.35f) else DokonColors.CardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("smart_notif_${notif.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = DokonColors.TextPrimary,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        if (notif.isUnread) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(DokonColors.BrandRose)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = notif.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = notif.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }
}
