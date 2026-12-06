package uz.dokontop.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.dokontop.app.data.DealReservation
import uz.dokontop.app.data.DehqonMarketStat
import uz.dokontop.app.data.DiscountStatus
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.ExpiryDeal
import uz.dokontop.app.data.PricePerception
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.ProductCategory
import uz.dokontop.app.data.SampleData
import uz.dokontop.app.data.SilentShopperPrompt
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.data.TimeRange
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.DokonTopLogo
import uz.dokontop.app.ui.components.ExpiryDealCarouselCard
import uz.dokontop.app.ui.components.HeroBezierChart
import uz.dokontop.app.ui.components.MiniSparkline
import uz.dokontop.app.ui.components.MyReservationsModalSheet
import uz.dokontop.app.ui.components.OfflineCacheStrip
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.ProductVisualType
import uz.dokontop.app.ui.components.ReceiptArchiveAndBudgetSheet
import uz.dokontop.app.ui.components.ReserveExpiryDealSheet
import uz.dokontop.app.ui.components.SegmentedPillSwitch
import uz.dokontop.app.ui.components.ShopperNasiyaSheet
import uz.dokontop.app.ui.components.SmartNotificationsSheet
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.components.productPalette
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatDistance
import uz.dokontop.app.ui.theme.formatRating
import uz.dokontop.app.ui.theme.formatSom

private data class BentoCategoryTileItem(
    val category: ProductCategory,
    val labelUz: String,
    val visualType: ProductVisualType?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: DokonTopUiState,
    storeMetrics: List<StoreComputedMetrics>,
    cleanShelfPercent: Int,
    onSelectDistrict: (String) -> Unit,
    onSubmitSilentRating: (storeId: String, qualityPositive: Boolean, price: PricePerception, isQr: Boolean) -> Unit,
    onDismissSilentPrompt: () -> Unit,
    onOpenTrends: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onOpenStore: (String) -> Unit,
    onOpenMapWithExpiryDeals: () -> Unit,
    onReserveExpiryDeal: (dealId: String, quantity: Int) -> DealReservation?,
    onMarkAllNotificationsRead: () -> Unit,
    onConfirmNasiya: (String) -> Unit,
    onDisputeNasiya: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Do'konlar, 1 = Dehqon bozorlari
    var selectedCategory by remember { mutableStateOf(ProductCategory.BARCHASI) }
    var heroRange by remember { mutableStateOf(TimeRange.DAYS_7) }
    var showDistrictSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showBudgetArchiveSheet by remember { mutableStateOf(false) }
    var showShopperNasiyaSheet by remember { mutableStateOf(false) }
    var reservingDeal by remember { mutableStateOf<ExpiryDeal?>(null) }
    var showMyReservationsSheet by remember { mutableStateOf(false) }

    val storeById = remember(uiState.stores) { uiState.stores.associateBy { it.id } }
    val distanceByStoreId = remember(storeMetrics) { storeMetrics.associate { it.store.id to it.distanceMeters } }
    val activeExpiryDeals = remember(uiState.expiryDeals, selectedCategory) {
        uiState.expiryDeals.filter { deal ->
            deal.isActive && deal.remainingQty > 0 &&
                (selectedCategory == ProductCategory.BARCHASI || deal.category == selectedCategory)
        }
    }
    val activeReservations = remember(uiState.dealReservations) {
        uiState.dealReservations.filter { !it.isCompleted }
    }

    val filteredProducts = remember(uiState.products, searchQuery, selectedCategory) {
        uiState.products.filter { product ->
            val matchesCat = selectedCategory == ProductCategory.BARCHASI || product.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                product.name.contains(q, ignoreCase = true) ||
                product.category.titleUz.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    val matchingStores = remember(storeMetrics, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) emptyList()
        else storeMetrics.filter {
            it.store.name.contains(q, ignoreCase = true) ||
                it.store.branch.contains(q, ignoreCase = true)
        }
    }

    val nominatedStores = remember(storeMetrics) {
        storeMetrics.filter { it.nominations.isNotEmpty() }.take(4)
    }

    val cheapestStore = remember(storeMetrics) {
        storeMetrics.minByOrNull { it.cartTotalUzs }
    }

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

        // 1. Top Header (#E11D48 Shield Logo + District Picker + Notification Bell)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DokonTopLogo(size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showDistrictSheet = true }
                        .padding(vertical = 2.dp)
                        .testTag("district_picker_button")
                ) {
                    Text(
                        text = "DokonTop",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = uiState.selectedDistrict,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = DokonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Hududni tanlash",
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Surface(
                    onClick = { showNotificationsSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("notifications_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Bildirishnomalar",
                            tint = DokonColors.TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        if (uiState.smartNotifications.any { it.isUnread }) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(11.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(DokonColors.BrandRose)
                            )
                        }
                    }
                }
            }
        }

        // 2. Search Pill
        item {
            Surface(
                shape = CircleShape,
                color = DokonColors.CardSurface,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Qidirish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Mahsulot yoki do'kon qidirish",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DokonColors.TextTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = DokonColors.TextPrimary),
                            cursorBrush = SolidColor(DokonColors.BrandRose),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tozalash",
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2b. Compact Oylik ro'zg'or & Cheklar Arxivi Pill
        item {
            Surface(
                onClick = { showBudgetArchiveSheet = true },
                shape = RoundedCornerShape(16.dp),
                color = DokonColors.CardSurface,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_monthly_budget_pill")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(DokonColors.SoftRoseTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Oylik ro'zg'or: ${formatSom(uiState.monthlyExpense.totalSpentUzs)} →",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        text = "${uiState.scannedReceipts.size} ta chek",
                        backgroundColor = DokonColors.QualityGreenSoft,
                        contentColor = DokonColors.QualityGreenDark
                    )
                }
            }
        }

        // Search matching stores if user typed a store name
        if (matchingStores.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Topilgan do'konlar",
                        style = MaterialTheme.typography.titleSmall,
                        color = DokonColors.TextSecondary
                    )
                    matchingStores.forEach { metric ->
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = metric.store.fullTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DokonColors.TextPrimary
                                    )
                                    Text(
                                        text = "${formatDistance(metric.distanceMeters)} · Sifat ${formatRating(metric.effectiveQualityRating)} ★ · Narx ${formatRating(metric.effectivePriceRating)} ★",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Do'kon profili",
                                    tint = DokonColors.BrandRose
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Silent Shopper Feedback Card (Clean white with #18181B / #F4F4F5 chips and emerald +5 ball)
        item {
            AnimatedVisibility(
                visible = uiState.silentPrompt != null && searchQuery.isEmpty(),
                exit = shrinkVertically() + fadeOut()
            ) {
                uiState.silentPrompt?.let { prompt ->
                    SilentShopperCard(
                        prompt = prompt,
                        onSubmit = { isGood, price ->
                            onSubmitSilentRating(prompt.storeId, isGood, price, prompt.isQrVerified)
                        },
                        onDismiss = onDismissSilentPrompt
                    )
                }
            }
        }

        // 4. Crisp Light Analytics Section: 2 Side-by-Side White KPI Cards + Pure White Dynamics Chart Card
        if (searchQuery.isEmpty()) {
            item {
                LightAnalyticsOverview(
                    selectedRange = heroRange,
                    onSelectRange = { heroRange = it },
                    cleanShelfPercent = cleanShelfPercent,
                    cheapestStore = cheapestStore,
                    onOpenTrends = onOpenTrends
                )
            }
        }

        // 5. Segmented Switch: Do'konlar | Dehqon bozorlari (#18181B active pill)
        item {
            SegmentedPillSwitch(
                firstLabel = "Do'konlar",
                secondLabel = "Dehqon bozorlari",
                selectedIndex = selectedSegment,
                onSelect = { selectedSegment = it },
                firstTag = "segment_stores",
                secondTag = "segment_bazaars"
            )
        }

        if (selectedSegment == 0) {
            // Yandex Go Bento Style Category Tiles (88.dp x 84.dp, top-left title, bottom-right visual)
            item {
                val categories = listOf(
                    BentoCategoryTileItem(ProductCategory.BARCHASI, "Barchasi", null),
                    BentoCategoryTileItem(ProductCategory.SUT, "Sut", ProductVisualType.MILK),
                    BentoCategoryTileItem(ProductCategory.YOG, "Yog'", ProductVisualType.OIL),
                    BentoCategoryTileItem(ProductCategory.ICHIMLIK, "Ichimlik", ProductVisualType.ENERGY_DRINK),
                    BentoCategoryTileItem(ProductCategory.GOSHT, "Go'sht", ProductVisualType.MEAT),
                    BentoCategoryTileItem(ProductCategory.ASOSIY, "Non", ProductVisualType.BREAD)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { tile ->
                        val selected = selectedCategory == tile.category
                        BentoCategoryTile(
                            item = tile,
                            selected = selected,
                            onClick = { selectedCategory = tile.category }
                        )
                    }
                }
            }

            // Active Pickup Reservation Banner (subtle quick access if user has pending code)
            if (searchQuery.isEmpty() && activeReservations.isNotEmpty()) {
                item {
                    val latest = activeReservations.first()
                    Surface(
                        onClick = { showMyReservationsSheet = true },
                        shape = RoundedCornerShape(16.dp),
                        color = DokonColors.JetBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_active_reservation_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                StatusPill(
                                    text = latest.code,
                                    backgroundColor = DokonColors.BrandRose,
                                    contentColor = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Faol bandlov: ${latest.productName} (${latest.quantity} dona)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ko'rish →",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.SoftCoral,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Yaroqli chegirmalar (Expiry-Soon Deals) Carousel directly below Bento category tiles
            if (searchQuery.isEmpty() && activeExpiryDeals.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Yaroqli chegirmalar",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = DokonColors.TextPrimary,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                StatusPill(
                                    text = "2–5 kun bor · Isrofsiz",
                                    backgroundColor = DokonColors.QualityGreenSoft,
                                    contentColor = DokonColors.QualityGreenDark
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                onClick = onOpenMapWithExpiryDeals,
                                shape = CircleShape,
                                color = DokonColors.SoftRoseTint,
                                modifier = Modifier.testTag("home_expiry_deals_map_button")
                            ) {
                                Text(
                                    text = "Xaritada →",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.BrandRose,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(activeExpiryDeals, key = { it.id }) { deal ->
                                ExpiryDealCarouselCard(
                                    deal = deal,
                                    distanceMeters = distanceByStoreId[deal.storeId],
                                    onReserveClick = { reservingDeal = deal }
                                )
                            }
                        }
                    }
                }
            }

            // Nominated Top Stores Strip (Eng sifatli / Eng arzon / Xalq tanlovi)
            if (searchQuery.isEmpty() && nominatedStores.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Hudud yetakchi do'konlari",
                            style = MaterialTheme.typography.titleSmall,
                            color = DokonColors.TextPrimary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(nominatedStores, key = { it.store.id }) { metric ->
                                val topNom = metric.nominations.first()
                                CrispCard(
                                    cornerRadius = 16.dp,
                                    onClick = { onOpenStore(metric.store.id) },
                                    modifier = Modifier
                                        .width(214.dp)
                                        .testTag("nominated_store_${metric.store.id}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .weight(1f, fill = false)
                                                    .clip(CircleShape)
                                                    .background(DokonColors.QualityGreenSoft)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.EmojiEvents,
                                                    contentDescription = null,
                                                    tint = DokonColors.QualityGreenDark,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = topNom.shortTitleUz,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = DokonColors.QualityGreenDark,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = formatDistance(metric.distanceMeters),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = DokonColors.TextSecondary,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = metric.store.fullTitle,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DokonColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = metric.store.storeType,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DokonColors.TextSecondary,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "Sifat ${formatRating(metric.effectiveQualityRating)} ★",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DokonColors.QualityGreenDark
                                            )
                                            Text(
                                                text = "Narx ${formatRating(metric.effectivePriceRating)} ★",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DokonColors.TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Product Cards
            items(filteredProducts, key = { it.id }) { product ->
                val cheapestStoreName = storeById[product.cheapestStoreId]?.name ?: "Havas"
                ProductListCard(
                    product = product,
                    cheapestStoreName = cheapestStoreName,
                    onClick = { onOpenProduct(product.id) }
                )
            }

            if (filteredProducts.isEmpty()) {
                item {
                    CrispCard(cornerRadius = 16.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Hech narsa topilmadi",
                                style = MaterialTheme.typography.titleMedium,
                                color = DokonColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Boshqa mahsulot yoki do'kon nomini kiriting",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }
        } else {
            // Dehqon bozorlari — Official Read-Only Stats
            item {
                CrispCard(
                    cornerRadius = 16.dp,
                    containerColor = DokonColors.QualityGreenSoft,
                    borderColor = DokonColors.QualityGreenBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Rasmiy ma'lumot",
                            tint = DokonColors.QualityGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Rasmiy ochiq ma'lumotlar asosida. Dehqon bozorlari faqat o'rtacha narxlar kuzatuvi uchun taqdim etiladi.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = DokonColors.QualityGreenDark
                        )
                    }
                }
            }

            items(uiState.dehqonMarkets, key = { it.id }) { market ->
                DehqonMarketCard(market = market)
            }
        }
    }

    if (showDistrictSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDistrictSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DokonColors.CardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Hududni tanlang",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Yaqin do'konlar va sifat indeksi hudud bo'yicha hisoblanadi",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                SampleData.tashkentDistricts.forEach { district ->
                    val isSelected = district == uiState.selectedDistrict
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) DokonColors.SoftRoseTint else Color.Transparent)
                            .clickable {
                                onSelectDistrict(district)
                                showDistrictSheet = false
                            }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (isSelected) DokonColors.BrandRose else DokonColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = district,
                            style = MaterialTheme.typography.titleSmall,
                            color = DokonColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Tanlangan",
                                tint = DokonColors.BrandRose,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showNotificationsSheet) {
        SmartNotificationsSheet(
            notifications = uiState.smartNotifications,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = onMarkAllNotificationsRead,
            onOpenNasiya = { showShopperNasiyaSheet = true },
            onOpenProduct = onOpenProduct,
            onOpenExpiryDealsMap = onOpenMapWithExpiryDeals
        )
    }

    if (showShopperNasiyaSheet) {
        ShopperNasiyaSheet(
            records = uiState.nasiyaRecords.filter { it.isCurrentShopper },
            onDismiss = { showShopperNasiyaSheet = false },
            onConfirm = onConfirmNasiya,
            onDispute = onDisputeNasiya
        )
    }

    if (showBudgetArchiveSheet) {
        ReceiptArchiveAndBudgetSheet(
            receipts = uiState.scannedReceipts,
            onDismiss = { showBudgetArchiveSheet = false }
        )
    }

    reservingDeal?.let { deal ->
        val freshDeal = uiState.expiryDeals.firstOrNull { it.id == deal.id } ?: deal
        ReserveExpiryDealSheet(
            deal = freshDeal,
            onDismiss = { reservingDeal = null },
            onConfirmReserve = onReserveExpiryDeal
        )
    }

    if (showMyReservationsSheet) {
        MyReservationsModalSheet(
            reservations = uiState.dealReservations,
            onDismiss = { showMyReservationsSheet = false }
        )
    }
}

@Composable
private fun BentoCategoryTile(
    item: BentoCategoryTileItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = remember(item.visualType) {
        item.visualType?.let { productPalette(it) }
    }
    val gradientColors = if (palette != null) {
        listOf(Color.White, palette.gradientEnd.copy(alpha = 0.72f))
    } else {
        listOf(Color.White, DokonColors.SoftRoseTint)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = if (selected) 3.dp else 1.dp,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) DokonColors.JetBlack else (palette?.borderTint ?: DokonColors.SoftRoseBorder)
        ),
        modifier = Modifier
            .size(width = 96.dp, height = 88.dp)
            .testTag("cat_${item.category.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradientColors))
                .padding(start = 10.dp, top = 8.dp, end = 6.dp, bottom = 6.dp)
        ) {
            Text(
                text = item.labelUz,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold
                ),
                color = DokonColors.JetBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.TopStart)
            )

            if (item.visualType != null) {
                ProductThumbnail(
                    visualType = item.visualType,
                    size = 46.dp,
                    cornerRadius = 10.dp,
                    transparentBackground = true,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DokonColors.BrandRose.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LightAnalyticsOverview(
    selectedRange: TimeRange,
    onSelectRange: (TimeRange) -> Unit,
    cleanShelfPercent: Int,
    cheapestStore: StoreComputedMetrics?,
    onOpenTrends: () -> Unit
) {
    val chartPoints = when (selectedRange) {
        TimeRange.DAYS_7 -> listOf(161.2f, 163.0f, 162.4f, 164.8f, 164.1f, 165.4f, 165.8f)
        TimeRange.DAYS_30 -> listOf(158.5f, 160.2f, 162.0f, 161.4f, 163.9f, 164.8f, 165.8f)
        TimeRange.SEASONAL -> listOf(154.0f, 158.5f, 161.2f, 163.0f, 164.5f, 165.8f)
    }
    val deltaBadge = when (selectedRange) {
        TimeRange.DAYS_7 -> "-4.8%"
        TimeRange.DAYS_30 -> "-6.1%"
        TimeRange.SEASONAL -> "+2.9%"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Two Compact Side-by-Side White KPI Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CompactKpiCard(
                icon = Icons.Rounded.VerifiedUser,
                label = "Toza rastalar",
                value = "$cleanShelfPercent%",
                pillText = "Yaxshi",
                pillBg = DokonColors.QualityGreenSoft,
                pillFg = DokonColors.QualityGreenDark,
                onClick = onOpenTrends,
                modifier = Modifier.weight(1f)
            )
            CompactKpiCard(
                icon = Icons.Rounded.ShoppingBasket,
                label = "O'rtacha savat",
                value = "165 800",
                pillText = deltaBadge,
                pillBg = DokonColors.QualityGreenSoft,
                pillFg = DokonColors.QualityGreenDark,
                onClick = onOpenTrends,
                modifier = Modifier.weight(1f)
            )
        }

        // Pure White "Savat va sifat dinamikasi" Chart Card
        CrispCard(
            cornerRadius = 22.dp,
            onClick = onOpenTrends,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_bento_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Savat va sifat dinamikasi",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DokonColors.SubtleSurface)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TimeRange.entries.forEach { range ->
                            val active = selectedRange == range
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) DokonColors.JetBlack else Color.Transparent)
                                    .clickable { onSelectRange(range) }
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = range.labelUz,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) Color.White else DokonColors.TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "165 800 so'm",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.JetBlack,
                        maxLines = 1
                    )
                    StatusPill(
                        text = deltaBadge,
                        backgroundColor = DokonColors.QualityGreenSoft,
                        contentColor = DokonColors.QualityGreenDark
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                HeroBezierChart(
                    points = chartPoints,
                    lineColor = DokonColors.BrandRose,
                    fillTopColor = DokonColors.SoftCoral.copy(alpha = 0.34f),
                    fillBottomColor = DokonColors.SoftCoral.copy(alpha = 0.0f),
                    gridLineColor = DokonColors.CardBorder.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = DokonColors.CardBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sifat indeksi $cleanShelfPercent%",
                        style = MaterialTheme.typography.labelMedium,
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val storeLabel = cheapestStore?.let {
                        "${it.store.name} · ${formatSom(it.cartTotalUzs, includeUnit = false)} →"
                    } ?: "Havas · 152 400 →"
                    Text(
                        text = storeLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.BrandRose,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactKpiCard(
    icon: ImageVector,
    label: String,
    value: String,
    pillText: String,
    pillBg: Color,
    pillFg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CrispCard(
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DokonColors.SoftRoseTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(18.dp)
                    )
                }
                StatusPill(
                    text = pillText,
                    backgroundColor = pillBg,
                    contentColor = pillFg
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = DokonColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.JetBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SilentShopperCard(
    prompt: SilentShopperPrompt,
    onSubmit: (Boolean, PricePerception) -> Unit,
    onDismiss: () -> Unit
) {
    var chosenPrice by remember { mutableStateOf(PricePerception.ARZON) }

    CrispCard(
        cornerRadius = 20.dp,
        borderColor = DokonColors.CardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = "+5 ball",
                            backgroundColor = DokonColors.QualityGreenSoft,
                            contentColor = DokonColors.QualityGreenDark
                        )
                        if (prompt.isQrVerified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPill(
                                text = "QR chek · 3x ta'sir",
                                backgroundColor = DokonColors.SoftRoseTint,
                                contentColor = DokonColors.BrandRose
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = prompt.visitText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yopish",
                        tint = DokonColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Price Perception row (#18181B / #F4F4F5 chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Narx:",
                    style = MaterialTheme.typography.labelMedium,
                    color = DokonColors.TextSecondary
                )
                PricePerception.entries.forEach { perception ->
                    val active = chosenPrice == perception
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) DokonColors.JetBlack else DokonColors.SubtleSurface)
                            .clickable { chosenPrice = perception }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = perception.labelUz,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (active) Color.White else DokonColors.TextSecondary,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1-tap Quality vote buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { onSubmit(true, chosenPrice) },
                    shape = CircleShape,
                    color = DokonColors.QualityGreenSoft,
                    border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("silent_rate_good")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbUp,
                            contentDescription = "Sifatli",
                            tint = DokonColors.QualityGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sifatli",
                            style = MaterialTheme.typography.labelLarge,
                            color = DokonColors.QualityGreenDark,
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    onClick = { onSubmit(false, chosenPrice) },
                    shape = CircleShape,
                    color = DokonColors.SubtleSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("silent_rate_bad")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ThumbDown,
                            contentDescription = "Kamchilik bor",
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kamchilik bor",
                            style = MaterialTheme.typography.labelLarge,
                            color = DokonColors.TextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductListCard(
    product: Product,
    cheapestStoreName: String,
    onClick: () -> Unit
) {
    CrispCard(
        cornerRadius = 16.dp,
        onClick = onClick,
        modifier = Modifier.testTag("product_card_${product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductThumbnail(
                visualType = product.visualType,
                size = 64.dp,
                cornerRadius = 14.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.unitLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DokonColors.SubtleSurface)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$cheapestStoreName · eng arzon",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val sparkColor = when (product.discountStatus) {
                    DiscountStatus.FAKE_DISCOUNT -> DokonColors.DangerRed
                    DiscountStatus.REAL_DISCOUNT -> DokonColors.BrandRose
                    DiscountStatus.NORMAL -> DokonColors.BrandRose
                }
                MiniSparkline(
                    points = product.history7d,
                    color = sparkColor
                )
                Text(
                    text = formatSom(product.minPriceUzs),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.JetBlack,
                    maxLines = 1
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (product.hasActiveHonestPromo) {
                        StatusPill(
                            text = "Halol aksiya",
                            backgroundColor = DokonColors.SoftRoseTint,
                            contentColor = DokonColors.BrandRose,
                            borderColor = DokonColors.SoftRoseBorder
                        )
                    }
                    when (product.discountStatus) {
                        DiscountStatus.REAL_DISCOUNT -> {
                            StatusPill(
                                text = "-${product.discountPercent}%",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        }
                        DiscountStatus.FAKE_DISCOUNT -> {
                            StatusPill(
                                text = "! Soxta chegirma",
                                backgroundColor = DokonColors.DangerRedSoft,
                                contentColor = DokonColors.DangerRedDark,
                                borderColor = DokonColors.DangerRedBorder
                            )
                        }
                        DiscountStatus.NORMAL -> {
                            if (!product.hasActiveHonestPromo && product.sizeVariants.any { it.isDecoy }) {
                                StatusPill(
                                    text = "Hajm tahlili",
                                    backgroundColor = DokonColors.WarningAmberSoft,
                                    contentColor = DokonColors.WarningAmberDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DehqonMarketCard(market: DehqonMarketStat) {
    CrispCard(cornerRadius = 18.dp) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = market.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${market.district} · ${market.updatedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(
                    text = "Rasmiy",
                    backgroundColor = DokonColors.SubtleSurface,
                    contentColor = DokonColors.JetBlack
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            market.items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(
                        color = DokonColors.CardBorder.copy(alpha = 0.65f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.unit,
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${formatSom(item.minPrice, false)} – ${formatSom(item.maxPrice)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1
                        )
                        val deltaColor = if (item.weeklyChangePercent <= 0) DokonColors.QualityGreenDark else DokonColors.WarningAmberDark
                        val sign = if (item.weeklyChangePercent > 0) "+" else ""
                        Text(
                            text = "$sign${item.weeklyChangePercent}% haftalik",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = deltaColor
                        )
                    }
                }
            }
        }
    }
}
