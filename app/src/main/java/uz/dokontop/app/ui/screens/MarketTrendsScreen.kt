package uz.dokontop.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.TimeRange
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.HeroBezierChart
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom

@Composable
fun MarketTrendsScreen(
    district: String,
    cleanShelfPercent: Int,
    storeMetrics: List<StoreComputedMetrics>,
    onBack: () -> Unit,
    onOpenStore: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedRange by remember { mutableStateOf(TimeRange.DAYS_30) }
    val sortedByBasket = remember(storeMetrics) { storeMetrics.sortedBy { it.cartTotalUzs } }
    val cheapest = sortedByBasket.firstOrNull()?.cartTotalUzs ?: 152_400
    val priciest = sortedByBasket.lastOrNull()?.cartTotalUzs ?: 182_000
    val spread = (priciest - cheapest).coerceAtLeast(0)

    val trendPoints = when (selectedRange) {
        TimeRange.DAYS_7 -> listOf(161.2f, 163.0f, 162.4f, 164.8f, 164.1f, 165.4f, 165.8f)
        TimeRange.DAYS_30 -> listOf(158.5f, 160.2f, 162.0f, 161.4f, 163.9f, 164.8f, 165.8f)
        TimeRange.SEASONAL -> listOf(154.0f, 158.5f, 161.2f, 163.0f, 164.5f, 165.8f)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Orqaga",
                        tint = DokonColors.TextPrimary
                    )
                }
                Column {
                    Text(
                        text = "Bozor va sifat indeksi",
                        style = MaterialTheme.typography.titleLarge,
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = district,
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
            }
        }

        item {
            CrispCard(
                cornerRadius = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kunlik asosiy savat indeksi",
                            style = MaterialTheme.typography.labelMedium,
                            color = DokonColors.TextSecondary
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(DokonColors.SubtleSurface)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TimeRange.entries.forEach { range ->
                                val active = selectedRange == range
                                Surface(
                                    onClick = { selectedRange = range },
                                    shape = CircleShape,
                                    color = if (active) DokonColors.JetBlack else Color.Transparent
                                ) {
                                    Text(
                                        text = range.labelUz,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) Color.White else DokonColors.TextSecondary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "165 800 so'm",
                        style = MaterialTheme.typography.displaySmall,
                        color = DokonColors.JetBlack
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Toza rastalar ulushi: $cleanShelfPercent% · Do'konlar orasidagi farq: ${formatSom(spread)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.BrandRose
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HeroBezierChart(
                        points = trendPoints,
                        lineColor = DokonColors.BrandRose,
                        fillTopColor = DokonColors.SoftCoral.copy(alpha = 0.34f),
                        fillBottomColor = DokonColors.SoftCoral.copy(alpha = 0.0f),
                        gridLineColor = DokonColors.CardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "Do'konlar bo'yicha savat taqqoslanishi",
                style = MaterialTheme.typography.titleMedium,
                color = DokonColors.TextPrimary
            )
        }

        itemsIndexed(sortedByBasket, key = { _, item -> item.store.id }) { idx, metric ->
            CrispCard(
                cornerRadius = 16.dp,
                onClick = { onOpenStore(metric.store.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (idx == 0) DokonColors.BrandRose else DokonColors.SubtleSurface
                    ) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (idx == 0) Color.White else DokonColors.JetBlack,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = metric.store.fullTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Sifat ${formatRating(metric.effectiveQualityRating)} ★ · ${formatDistance(metric.distanceMeters)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatSom(metric.cartTotalUzs),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.JetBlack
                        )
                        if (idx == 0) {
                            StatusPill(
                                text = "Eng foydali",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        } else {
                            Text(
                                text = "+${formatSom(metric.cartTotalUzs - cheapest)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
