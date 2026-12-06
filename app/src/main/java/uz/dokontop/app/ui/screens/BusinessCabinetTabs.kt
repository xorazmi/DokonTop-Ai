package uz.dokontop.app.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.NasiyaRecord
import uz.dokontop.app.data.NeighborhoodBenchmark
import uz.dokontop.app.data.NeighborhoodDemandStats
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.StoreNomination
import uz.dokontop.app.data.StoreRoiStats
import uz.dokontop.app.ui.components.BusinessNasiyaLedgerSheet
import uz.dokontop.app.ui.components.BusinessNasiyaSummaryCard
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.ExpandableText
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BusinessStoreAnalyticsTab(
    metric: StoreComputedMetrics,
    benchmarks: List<NeighborhoodBenchmark>,
    demandStats: NeighborhoodDemandStats,
    roiStats: StoreRoiStats,
    nasiyaRecords: List<NasiyaRecord>,
    onUpdateProductPrice: (productId: String, newPriceUzs: Int) -> Unit,
    onUpdateStoreInfo: (workingHours: String, phone: String, isOpen: Boolean) -> Unit,
    onAddNasiyaRecord: (
        storeId: String,
        customerName: String,
        customerPhone: String,
        isCurrentShopper: Boolean,
        itemsSummary: String,
        amount: Int,
        dueDays: Int
    ) -> Boolean,
    onSendNasiyaReminder: (String) -> Unit,
    onMarkNasiyaPaid: (String) -> Unit
) {
    var editingBenchmark by remember { mutableStateOf<NeighborhoodBenchmark?>(null) }
    var showEditStoreSheet by remember { mutableStateOf(false) }
    var showTariffSheet by remember { mutableStateOf(false) }
    var showNasiyaLedgerSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Aqlli Nasiya Daftari Summary Card (Stage 1)
        item {
            BusinessNasiyaSummaryCard(
                records = nasiyaRecords,
                onOpenLedger = { showNasiyaLedgerSheet = true }
            )
        }

        // 1. "Mahalla talabi (500 m radius)" Card
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Mahalla talabi (500 m radius)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (demandStats.recoveredBasketsCount > 0) {
                            StatusPill(
                                text = "+${demandStats.recoveredBasketsCount} qaytarildi",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        }
                    }

                    // Two clean side-by-side metric tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Left: Haftalik qidiruvlar
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DokonColors.SubtleSurface,
                            border = BorderStroke(1.dp, DokonColors.CardBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DokonColors.SoftRoseTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = DokonColors.BrandRose,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = "Haftalik qidiruvlar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${demandStats.weeklySearches500m} ta",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DokonColors.JetBlack
                                )
                                Text(
                                    text = "500 m atrofda",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                        }

                        // Right: Yo'qotilgan savatlar (dynamic reactive)
                        val hasLost = demandStats.lostBasketsCount > 0
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (hasLost) DokonColors.WarningAmberSoft else DokonColors.QualityGreenSoft,
                            border = BorderStroke(
                                1.dp,
                                if (hasLost) DokonColors.WarningAmber.copy(alpha = 0.45f) else DokonColors.QualityGreenBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("b2b_lost_baskets_tile")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.72f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ShoppingBasket,
                                            contentDescription = null,
                                            tint = if (hasLost) DokonColors.BrandRose else DokonColors.QualityGreenDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = "Yo'qotilgan savatlar",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hasLost) DokonColors.WarningAmberDark else DokonColors.QualityGreenDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${demandStats.lostBasketsCount} ta",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (hasLost) DokonColors.DangerRedDark else DokonColors.QualityGreenDark
                                )
                                Text(
                                    text = if (hasLost) {
                                        "~${formatMlnShort(demandStats.lostOpportunityUzs)} imkoniyat"
                                    } else {
                                        "Barcha narxlar qulay ✓"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hasLost) DokonColors.WarningAmberDark else DokonColors.QualityGreenDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Recovered Baskets Confirmation Strip
                    if (demandStats.recoveredBasketsCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DokonColors.QualityGreenSoft)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = DokonColors.QualityGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Qaytarilgan savatlar: ${demandStats.recoveredBasketsCount} ta (~${formatSom(demandStats.recoveredBasketsCount * 150_000)} qo'shimcha savdo)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark
                            )
                        }
                    }

                    // Top 3 most searched products in 500m
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Eng ko'p qidirilgan 3 tovar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(demandStats.topSearched, key = { it.rank }) { item ->
                                Surface(
                                    shape = CircleShape,
                                    color = DokonColors.SubtleSurface,
                                    border = BorderStroke(1.dp, DokonColors.CardBorder)
                                ) {
                                    Text(
                                        text = "${item.rank}. ${item.productName} · ${item.searchCount}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Actionable Price Recovery List ("Savatlarni qaytarish")
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Savatlarni qaytarish",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        StatusPill(
                            text = "Anonim bozor tahlili",
                            backgroundColor = DokonColors.SubtleSurface,
                            contentColor = DokonColors.TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    ExpandableText(
                        text = "Raqobatchi do'konlar nomi ochiqlanmaydi — faqat atrof narxi va yo'qotilgan savatlar soni ko'rsatiladi. Narxni yangilasangiz Asosiy, Xarita va Aqlli Savatda darhol aks etadi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary,
                        collapsedMaxLines = 2
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    benchmarks.take(4).forEachIndexed { idx, b ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = DokonColors.CardBorder.copy(alpha = 0.6f),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        val hasLoss = b.lostBasketsCount > 0
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = b.productName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Sizda: ${formatSom(b.yourPriceUzs, false)} · Atrofda: ${formatSom(b.cheapestAreaPriceUzs, false)} · ${b.lostBasketsCount} ta savat ketgan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusPill(
                                    text = if (hasLoss) "-${b.lostBasketsCount} savat" else "Qulay ✓",
                                    backgroundColor = if (hasLoss) DokonColors.SoftRoseTint else DokonColors.QualityGreenSoft,
                                    contentColor = if (hasLoss) DokonColors.BrandRose else DokonColors.QualityGreenDark
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = { editingBenchmark = b },
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        1.dp,
                                        if (hasLoss) DokonColors.BrandRose.copy(alpha = 0.55f) else DokonColors.JetBlack.copy(alpha = 0.28f)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("b2b_update_price_${b.productId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = if (hasLoss) DokonColors.BrandRose else DokonColors.JetBlack,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Narxni yangilash",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (hasLoss) DokonColors.BrandRose else DokonColors.JetBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. "Tarif va foyda (Biznes Pro)" Card
        item {
            CrispCard(
                cornerRadius = 20.dp,
                borderColor = DokonColors.SoftRoseBorder,
                onClick = { showTariffSheet = true },
                modifier = Modifier.testTag("b2b_tariffs_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DokonColors.SoftRoseTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = DokonColors.BrandRose,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DokonTop Biznes tariflari",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Oylik foyda tahlili va Biznes Pro imkoniyatlari",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = CircleShape,
                        color = DokonColors.JetBlack
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ko'rish",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4. Nominatsiya maqomi Card with visual progress bars
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Nominatsiya maqomi",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    StoreNomination.entries.forEach { nom ->
                        val earned = nom in metric.nominations
                        val (progress, reqText) = when (nom) {
                            StoreNomination.ENG_SIFATLI -> {
                                val p = if (metric.overdueAlertsCount > 0) 0.45f
                                else (metric.effectiveQualityRating / 4.7).toFloat().coerceIn(0.2f, 1f)
                                p to "Sifat ${formatRating(metric.effectiveQualityRating)} / 4.7 ★ · Kechikkanlar: ${metric.overdueAlertsCount} ta"
                            }
                            StoreNomination.ENG_ARZON -> {
                                val p = if (metric.store.hasFakeDiscountFlag) 0.40f
                                else (metric.effectivePriceRating / 4.7).toFloat().coerceIn(0.2f, 1f)
                                p to "Narx ${formatRating(metric.effectivePriceRating)} / 4.7 ★ · Soxta chegirmasiz"
                            }
                            StoreNomination.ENG_YAXSHI -> {
                                val avg = (metric.effectiveQualityRating + metric.effectivePriceRating) / 2.0
                                val p = if (metric.overdueAlertsCount > 0) 0.50f
                                else (avg / 4.6).toFloat().coerceIn(0.2f, 1f)
                                p to "Umumiy ${formatRating(avg)} / 4.6 ★ · Barqaror sifat va narx"
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (earned) DokonColors.QualityGreen else DokonColors.TextTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = nom.titleUz,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatusPill(
                                    text = if (earned) "Faol ✓" else "${(progress * 100).roundToInt()}%",
                                    backgroundColor = if (earned) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface,
                                    contentColor = if (earned) DokonColors.QualityGreenDark else DokonColors.TextSecondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (earned) 1f else progress },
                                color = if (earned) DokonColors.QualityGreen else DokonColors.BrandRose,
                                trackColor = DokonColors.SubtleSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = reqText,
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // 5. Do'kon ma'lumotlari Card with working "Tahrirlash" modal
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Do'kon ma'lumotlari",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        StatusPill(
                            text = if (metric.store.isOpen) "Ochiq ✓" else "Yopiq",
                            backgroundColor = if (metric.store.isOpen) DokonColors.QualityGreenSoft else DokonColors.DangerRedSoft,
                            contentColor = if (metric.store.isOpen) DokonColors.QualityGreenDark else DokonColors.DangerRedDark
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ish vaqti: ${metric.store.workingHours}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextPrimary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Telefon: ${metric.store.phone}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = { showEditStoreSheet = true },
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, DokonColors.JetBlack.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("b2b_edit_store_info_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, tint = DokonColors.JetBlack, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tahrirlash",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.JetBlack
                        )
                    }
                }
            }
        }
    }

    if (showNasiyaLedgerSheet) {
        BusinessNasiyaLedgerSheet(
            storeId = metric.store.id,
            storeName = metric.store.fullTitle,
            records = nasiyaRecords,
            onDismiss = { showNasiyaLedgerSheet = false },
            onAddRecord = onAddNasiyaRecord,
            onSendPoliteReminder = onSendNasiyaReminder,
            onMarkPaid = onMarkNasiyaPaid
        )
    }

    // Live Price Update Dialog with 1-tap "Atrof narxiga tenglash" chip
    editingBenchmark?.let { bench ->
        var priceInput by remember(bench.productId) { mutableStateOf(bench.yourPriceUzs.toString()) }
        val parsed = priceInput.toIntOrNull()
        AlertDialog(
            onDismissRequest = { editingBenchmark = null },
            containerColor = DokonColors.CardSurface,
            title = {
                Text(
                    text = "Narxni yangilash",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = bench.productName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "Hudud o'rtachasi: ${formatSom(bench.areaAvgPriceUzs)} · Atrofda eng arzon: ${formatSom(bench.cheapestAreaPriceUzs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                    // 1-tap Competitive Price Match Suggestion Chip
                    Surface(
                        onClick = { priceInput = bench.cheapestAreaPriceUzs.toString() },
                        shape = CircleShape,
                        color = DokonColors.QualityGreenSoft,
                        border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                        modifier = Modifier.testTag("b2b_match_area_price_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = null,
                                tint = DokonColors.QualityGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Atrof narxiga tenglash: ${formatSom(bench.cheapestAreaPriceUzs, false)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark
                            )
                        }
                    }
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { txt -> priceInput = txt.filter { it.isDigit() } },
                        label = { Text("Yangi narx (so'm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (parsed != null && parsed >= 500) {
                            onUpdateProductPrice(bench.productId, parsed)
                            editingBenchmark = null
                        }
                    },
                    enabled = parsed != null && parsed >= 500,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = DokonColors.BrandRose)
                ) {
                    Text("Saqlash", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBenchmark = null }) {
                    Text("Bekor qilish", color = DokonColors.TextSecondary)
                }
            }
        )
    }

    // 3-Step Trust Ladder Tariff & ROI Modal
    if (showTariffSheet) {
        val proMonthlyPrice = 190_000
        val savedRev = roiStats.savedSpoilageRevenueUzs.coerceAtLeast(proMonthlyPrice)
        val roiMultiple = String.format(Locale.US, "%.1f", (savedRev.toDouble() / proMonthlyPrice.toDouble()).coerceAtLeast(1.2))

        ModalBottomSheet(
            onDismissRequest = { showTariffSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DokonTop Biznes tariflari",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )

                // Live ROI Highlight Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DokonColors.QualityGreenSoft,
                    border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Oylik foyda tahlili (Live ROI)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.QualityGreenDark
                        )
                        Text(
                            text = "Sizning bu oylik qutqarilgan tushumingiz (${formatSom(roiStats.savedSpoilageRevenueUzs)}) Biznes Pro obuna narxidan ${roiMultiple}x yuqori!",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DokonColors.QualityGreenDark
                        )
                    }
                }

                // Tier 1: Bepul Start
                TariffTierCard(
                    title = "1. Bepul Start",
                    priceLabel = "0 so'm / oy",
                    description = "Xarita profili, 24 soatlik yopiq ogohlantirishlar va sifat reytingini boshqarish.",
                    badgeText = "Faol ✓",
                    badgeBg = DokonColors.QualityGreenSoft,
                    badgeFg = DokonColors.QualityGreenDark,
                    highlighted = false
                )

                // Tier 2: Natijadan to'lov
                TariffTierCard(
                    title = "2. Natijadan to'lov",
                    priceLabel = "50 000 so'm / kampaniya",
                    description = "1 km radiusdagi yaqin xaridorlarga Yaroqli chegirma push-xabarini yuborish.",
                    badgeText = "Moslashuvchan",
                    badgeBg = DokonColors.WarningAmberSoft,
                    badgeFg = DokonColors.WarningAmberDark,
                    highlighted = false
                )

                // Tier 3: Biznes Pro
                TariffTierCard(
                    title = "3. Biznes Pro",
                    priceLabel = "190 000 so'm / oy",
                    description = "Cheksiz Yaroqli chegirma, Mahalla talabi, Raqobatchi narxlari va Filiallar nazorati.",
                    badgeText = "Tavsiya etiladi",
                    badgeBg = DokonColors.BrandRose,
                    badgeFg = Color.White,
                    highlighted = true
                )

                Button(
                    onClick = { showTariffSheet = false },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.JetBlack,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = "Tushunarli",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Edit Store Info Modal Bottom Sheet
    if (showEditStoreSheet) {
        var hours by remember(metric.store.id) { mutableStateOf(metric.store.workingHours) }
        var phone by remember(metric.store.id) { mutableStateOf(metric.store.phone) }
        var isOpen by remember(metric.store.id) { mutableStateOf(metric.store.isOpen) }

        ModalBottomSheet(
            onDismissRequest = { showEditStoreSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Do'kon ma'lumotlarini tahrirlash",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                OutlinedTextField(
                    value = hours,
                    onValueChange = { hours = it },
                    label = { Text("Ish vaqti") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Aloqa telefoni") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DokonColors.SubtleSurface)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Do'kon holati",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = if (isOpen) "Xaritada \"Ochiq\" ko'rinadi" else "Xaritada \"Yopiq\" ko'rinadi",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    Switch(
                        checked = isOpen,
                        onCheckedChange = { isOpen = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = DokonColors.QualityGreen
                        )
                    )
                }
                Button(
                    onClick = {
                        onUpdateStoreInfo(hours, phone, isOpen)
                        showEditStoreSheet = false
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = DokonColors.BrandRose),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("O'zgarishlarni saqlash", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TariffTierCard(
    title: String,
    priceLabel: String,
    description: String,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    highlighted: Boolean
) {
    CrispCard(
        cornerRadius = 16.dp,
        containerColor = if (highlighted) DokonColors.SoftRoseTint.copy(alpha = 0.55f) else DokonColors.CardSurface,
        borderColor = if (highlighted) DokonColors.BrandRose.copy(alpha = 0.5f) else DokonColors.CardBorder
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                StatusPill(text = badgeText, backgroundColor = badgeBg, contentColor = badgeFg)
            }
            Text(
                text = priceLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (highlighted) DokonColors.BrandRose else DokonColors.JetBlack
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )
        }
    }
}

private fun formatMlnShort(amountUzs: Int): String {
    return if (amountUzs >= 1_000_000) {
        val mln = amountUzs / 1_000_000.0
        "${String.format(Locale.US, "%.1f", mln)} mln so'm"
    } else {
        formatSom(amountUzs)
    }
}
