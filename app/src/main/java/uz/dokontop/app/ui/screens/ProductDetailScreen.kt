package uz.dokontop.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.dokontop.app.data.DiscountStatus
import uz.dokontop.app.data.HealthPreferences
import uz.dokontop.app.data.PriceAlertRule
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.TimeRange
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.ExpandableText
import uz.dokontop.app.ui.components.HeroBezierChart
import uz.dokontop.app.ui.components.ProductHealthAnalysisCard
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    storeMetrics: List<StoreComputedMetrics>,
    isFavorite: Boolean,
    isWatched: Boolean,
    healthPreferences: HealthPreferences,
    activePriceAlert: PriceAlertRule?,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleWatch: () -> Unit,
    onAddToCart: () -> Unit,
    onSavePriceAlert: (Int) -> Unit,
    onRemovePriceAlert: () -> Unit,
    onOpenStore: (String) -> Unit,
    onLaunchReport: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedRange by remember { mutableStateOf(TimeRange.DAYS_30) }
    var selectedVariantIndex by remember(product.id) {
        val bestIdx = product.sizeVariants.indexOfFirst { it == product.bestValueVariant }
        mutableIntStateOf(if (bestIdx >= 0) bestIdx else 0)
    }
    var showPriceAlertSheet by remember { mutableStateOf(false) }

    val sortedStoreOffers = remember(product, storeMetrics) {
        storeMetrics
            .mapNotNull { metric ->
                val price = product.priceByStore[metric.store.id] ?: return@mapNotNull null
                metric to price
            }
            .sortedBy { it.second }
    }

    val historyPoints = when (selectedRange) {
        TimeRange.DAYS_7 -> product.history7d
        TimeRange.DAYS_30 -> product.history30d
        TimeRange.SEASONAL -> product.historySeasonal
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("product_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Orqaga",
                        tint = DokonColors.TextPrimary
                    )
                }
                Text(
                    text = "Mahsulot tahlili",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    onClick = onToggleWatch,
                    shape = CircleShape,
                    color = if (isWatched) DokonColors.SoftRoseTint else DokonColors.CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isWatched) DokonColors.BrandRose else DokonColors.CardBorder
                    ),
                    modifier = Modifier.testTag("product_watch_bell_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isWatched) Icons.Rounded.NotificationsActive else Icons.Outlined.Notifications,
                            contentDescription = "Narx kuzatish",
                            tint = if (isWatched) DokonColors.BrandRose else DokonColors.TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isWatched) "Kuzatuvda" else "Kuzatish",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isWatched) DokonColors.BrandRose else DokonColors.TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    onClick = { showPriceAlertSheet = true },
                    shape = CircleShape,
                    color = if (activePriceAlert != null) DokonColors.JetBlack else DokonColors.CardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (activePriceAlert != null) DokonColors.JetBlack else DokonColors.CardBorder
                    ),
                    modifier = Modifier.testTag("price_alert_toggle_button")
                ) {
                    Text(
                        text = if (activePriceAlert != null) "Maqsad ✓" else "Maqsad",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (activePriceAlert != null) Color.White else DokonColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)
                    )
                }
            }
        }

        // 2. Product Summary + Fake vs Real Discount Shield
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProductThumbnail(
                            visualType = product.visualType,
                            size = 82.dp,
                            cornerRadius = 18.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = DokonColors.TextPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(
                                    onClick = onToggleFavorite,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("product_favorite_button")
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Sevimlilarga qo'shish",
                                        tint = if (isFavorite) DokonColors.BrandRose else DokonColors.TextSecondary
                                    )
                                }
                            }
                            Text(
                                text = "Asosiy hajm: ${product.unitLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = formatSom(product.minPriceUzs),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.JetBlack
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Discount Shield Banner
                    when (product.discountStatus) {
                        DiscountStatus.REAL_DISCOUNT -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DokonColors.QualityGreenSoft)
                                    .border(1.dp, DokonColors.QualityGreenBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = DokonColors.QualityGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Haqiqiy chegirma -${product.discountPercent}%",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.QualityGreenDark
                                        )
                                        if (product.hasActiveHonestPromo) {
                                            StatusPill(
                                                text = "Halol aksiya ✓",
                                                backgroundColor = DokonColors.SoftRoseTint,
                                                contentColor = DokonColors.BrandRose
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    ExpandableText(
                                        text = product.discountExplanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.QualityGreenDark,
                                        collapsedMaxLines = 2,
                                        toggleColor = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                        }

                        DiscountStatus.FAKE_DISCOUNT -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DokonColors.DangerRedSoft)
                                    .border(1.dp, DokonColors.DangerRedBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Error,
                                    contentDescription = null,
                                    tint = DokonColors.DangerRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Soxta chegirma: oldin oshirilgan",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.DangerRedDark
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    ExpandableText(
                                        text = product.discountExplanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.DangerRedDark,
                                        collapsedMaxLines = 2,
                                        toggleColor = DokonColors.DangerRedDark
                                    )
                                }
                            }
                        }

                        DiscountStatus.NORMAL -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DokonColors.SubtleSurface)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExpandableText(
                                    text = product.discountExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextSecondary,
                                    collapsedMaxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2.5 Sog'liq Pasporti Tahlili Card (Personalized Ingredients, Sugar, Children, E-codes)
        item {
            ProductHealthAnalysisCard(
                product = product,
                preferences = healthPreferences
            )
        }

        // 3. Fair Unit & Decoy Pricing Calculator Card (#ECFDF5 soft emerald tint)
        if (product.sizeVariants.isNotEmpty()) {
            item {
                val bestVariant = product.bestValueVariant ?: product.sizeVariants.first()
                val chosenVariant = product.sizeVariants.getOrElse(selectedVariantIndex) { bestVariant }
                CrispCard(
                    cornerRadius = 20.dp,
                    containerColor = DokonColors.QualityGreenSoft,
                    borderColor = DokonColors.QualityGreenBorder
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Haqqoniy birlik va hajm tahlili",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.JetBlack
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "1 ${bestVariant.baseUnitLabel} ga tenglashtirilgan real narx · Shrinkflation va decoy himoyasi",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.QualityGreenDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            product.sizeVariants.forEachIndexed { index, variant ->
                                val isBest = variant == bestVariant
                                val isSelected = index == selectedVariantIndex
                                val cardBg = when {
                                    isBest -> DokonColors.QualityGreenDark
                                    isSelected -> Color.White
                                    else -> Color.White.copy(alpha = 0.78f)
                                }
                                val borderCol = when {
                                    isBest -> DokonColors.QualityGreenDark
                                    variant.isDecoy -> DokonColors.WarningAmber
                                    isSelected -> DokonColors.QualityGreen
                                    else -> DokonColors.QualityGreenBorder
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(cardBg)
                                        .border(1.5.dp, borderCol, RoundedCornerShape(16.dp))
                                        .clickable { selectedVariantIndex = index }
                                        .padding(10.dp)
                                        .testTag("size_variant_$index")
                                ) {
                                    Text(
                                        text = variant.label,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = if (isBest) Color.White else DokonColors.TextPrimary,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatSom(variant.priceUzs, includeUnit = false),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = if (isBest) Color.White else DokonColors.TextPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${formatSom(variant.pricePerBaseUnit, false)}/${variant.baseUnitLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isBest) Color.White.copy(alpha = 0.85f) else DokonColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    if (isBest) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(DokonColors.JetBlack)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Eng foydali",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    } else if (variant.isDecoy) {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(DokonColors.WarningAmberSoft)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "Tuzoq hajm",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp
                                                ),
                                                color = DokonColors.WarningAmberDark,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        val diffPerUnit = chosenVariant.pricePerBaseUnit - bestVariant.pricePerBaseUnit
                        val insightText = if (diffPerUnit <= 0) {
                            "${bestVariant.label} eng tejamkor tanlov: 1 ${bestVariant.baseUnitLabel} uchun atigi ${formatSom(bestVariant.pricePerBaseUnit)}."
                        } else {
                            "${chosenVariant.label} tanlasangiz, 1 ${bestVariant.baseUnitLabel} uchun ${formatSom(diffPerUnit)} ko'proq to'laysiz. ${bestVariant.label} ancha foydali!"
                        }
                        Text(
                            text = insightText,
                            style = MaterialTheme.typography.labelMedium,
                            color = DokonColors.JetBlack
                        )
                    }
                }
            }
        }

        // 4. Price History Card (Rose #E11D48 line with Soft Coral #FB7185 gradient fill)
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Narx tarixi",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(DokonColors.SubtleSurface)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            listOf(
                                TimeRange.DAYS_7 to "7k",
                                TimeRange.DAYS_30 to "30k",
                                TimeRange.SEASONAL to "Mavsum"
                            ).forEach { (range, label) ->
                                val active = selectedRange == range
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (active) DokonColors.JetBlack else Color.Transparent)
                                        .clickable { selectedRange = range }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) Color.White else DokonColors.TextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HeroBezierChart(
                        points = historyPoints,
                        lineColor = DokonColors.BrandRose,
                        fillTopColor = DokonColors.SoftCoral.copy(alpha = 0.34f),
                        fillBottomColor = DokonColors.SoftCoral.copy(alpha = 0.0f),
                        gridLineColor = DokonColors.CardBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Eng past: ${formatSom(historyPoints.min().toInt())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.QualityGreenDark
                        )
                        Text(
                            text = "Eng yuqori: ${formatSom(historyPoints.max().toInt())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                }
            }
        }

        // 5. Do'konlardagi narxlar & sifat
        item {
            CrispCard(cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Do'konlardagi narxlar va sifat",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    sortedStoreOffers.take(6).forEachIndexed { idx, (metric, price) ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = DokonColors.CardBorder.copy(alpha = 0.65f),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenStore(metric.store.id) }
                            ) {
                                Text(
                                    text = metric.store.fullTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(DokonColors.SubtleSurface)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Sifat ${formatRating(metric.effectiveQualityRating)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = DokonColors.TextPrimary
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = DokonColors.JetBlack,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatDistance(metric.distanceMeters),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatSom(price),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DokonColors.JetBlack
                                )
                                if (idx == 0) {
                                    StatusPill(
                                        text = "Eng arzon",
                                        backgroundColor = DokonColors.QualityGreenSoft,
                                        contentColor = DokonColors.QualityGreenDark
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = onAddToCart,
                                shape = CircleShape,
                                color = if (idx == 0) DokonColors.JetBlack else DokonColors.CardSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (idx == 0) DokonColors.JetBlack else DokonColors.CardBorder
                                ),
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("add_to_cart_store_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Savatga qo'shish",
                                        tint = if (idx == 0) Color.White else DokonColors.JetBlack,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "Savat",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (idx == 0) Color.White else DokonColors.JetBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Bottom Secondary Outlined Report CTA
        item {
            OutlinedButton(
                onClick = onLaunchReport,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, DokonColors.JetBlack.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("product_report_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReportProblem,
                    contentDescription = null,
                    tint = DokonColors.JetBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Qimmat narx yoki muddati o'tgan tovar haqida xabar berish",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.JetBlack,
                    maxLines = 2
                )
            }
        }
    }

    if (showPriceAlertSheet) {
        var targetInput by remember(activePriceAlert, product) {
            mutableStateOf((activePriceAlert?.targetPriceUzs ?: (product.minPriceUzs - 1000).coerceAtLeast(1000)).toString())
        }
        ModalBottomSheet(
            onDismissRequest = { showPriceAlertSheet = false },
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
                    text = "Narx tushganda xabar berish",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "${product.name} hozir eng arzon ${formatSom(product.minPriceUzs)}. Qaysi narxdan pastga tushsa ogohlantiraylik?",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { input -> targetInput = input.filter { it.isDigit() } },
                    label = { Text("Maqsad narx (so'm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (activePriceAlert != null) {
                        TextButton(
                            onClick = {
                                onRemovePriceAlert()
                                showPriceAlertSheet = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("O'chirish", color = DokonColors.DangerRed)
                        }
                    }
                    Button(
                        onClick = {
                            val parsed = targetInput.toIntOrNull() ?: product.minPriceUzs
                            onSavePriceAlert(parsed)
                            showPriceAlertSheet = false
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(50.dp)
                    ) {
                        Text(
                            text = "Eslatmani saqlash",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
