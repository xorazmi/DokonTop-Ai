package uz.dokontop.app.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.dokontop.app.data.CartItem
import uz.dokontop.app.data.DokonTopUiState
import uz.dokontop.app.data.Product
import uz.dokontop.app.data.StoreComputedMetrics
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.OfflineCacheStrip
import uz.dokontop.app.ui.components.ProductThumbnail
import uz.dokontop.app.ui.components.SegmentedPillSwitch
import uz.dokontop.app.ui.components.StatusPill
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatSom

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartCartScreen(
    uiState: DokonTopUiState,
    storeMetrics: List<StoreComputedMetrics>,
    shareableCartText: String,
    onToggleChecked: (String) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onAddToCart: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddFamilyMember: (name: String, role: String) -> Unit,
    onRemoveFamilyMember: (String) -> Unit,
    onShowOnMapWithCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Joriy savat, 1 = Doimiy sevimlilar
    var showOilamSheet by remember { mutableStateOf(false) }

    val productById = remember(uiState.products) { uiState.products.associateBy { it.id } }

    val sortedByCart = remember(storeMetrics) { storeMetrics.sortedBy { it.cartTotalUzs } }
    val bestStore = sortedByCart.firstOrNull()
    val compareStore = sortedByCart.lastOrNull { it.store.id != bestStore?.store?.id }
    val savings = ((compareStore?.cartTotalUzs ?: 0) - (bestStore?.cartTotalUzs ?: 0)).coerceAtLeast(0)

    val stapleProducts = remember(uiState.products, uiState.favoriteProductIds) {
        uiState.products.sortedByDescending { it.id in uiState.favoriteProductIds }
    }

    // Strict Column layout so the dark summary card ALWAYS sits cleanly ABOVE the bottom dock & Scanner FAB
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Fixed Top Header + Segmented Switch
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OfflineCacheStrip(
                lastUpdatedTime = uiState.lastCacheTime,
                prefix = "Offline kesh faol · Oxirgi yangilanish"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SAVAT VA SEVIMLILAR",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = DokonColors.BrandRose
                    )
                    Text(
                        text = "Aqlli savat",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                }
                Surface(
                    onClick = { showOilamSheet = true },
                    shape = CircleShape,
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("oilam_share_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Oilam · Ulashish",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Ulashish",
                            tint = DokonColors.JetBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            SegmentedPillSwitch(
                firstLabel = "Joriy savat",
                secondLabel = "Doimiy sevimlilar",
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                firstTag = "cart_tab_current",
                secondTag = "cart_tab_favorites"
            )
        }

        // Scrollable Cart or Staples List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 2.dp,
                bottom = if (selectedTab == 0) 12.dp else 116.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedTab == 0) {
                if (uiState.cartItems.isEmpty()) {
                    item {
                        CrispCard(cornerRadius = 18.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Savatingiz hozircha bo'sh",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DokonColors.TextPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Doimiy sevimlilar bo'limidan 1 bosishda mahsulot qo'shing.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { selectedTab = 1 },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DokonColors.BrandRose,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Doimiy sevimlilarni ochish", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    items(uiState.cartItems, key = { it.productId }) { item ->
                        val product = productById[item.productId]
                        if (product != null) {
                            CartChecklistCard(
                                item = item,
                                product = product,
                                unitPrice = bestStore?.let { product.priceByStore[it.store.id] } ?: product.minPriceUzs,
                                onToggleChecked = { onToggleChecked(item.productId) },
                                onDecrement = { onUpdateQuantity(item.productId, -1) },
                                onIncrement = { onUpdateQuantity(item.productId, 1) }
                            )
                        }
                    }
                }
            } else {
                items(stapleProducts, key = { it.id }) { product ->
                    val isFav = product.id in uiState.favoriteProductIds
                    val inCartQty = uiState.cartItems.firstOrNull { it.productId == product.id }?.quantity ?: 0
                    FavoriteStapleCard(
                        product = product,
                        isFavorite = isFav,
                        inCartQty = inCartQty,
                        onToggleFavorite = { onToggleFavorite(product.id) },
                        onAddToCart = { onAddToCart(product.id) }
                    )
                }
            }
        }

        // Non-overlapping Jet Black Summary Card + Explicit Bottom Clearance Spacer above Floating Dock + Scanner FAB
        if (selectedTab == 0 && bestStore != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = DokonColors.JetBlack,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .testTag("cart_summary_bento")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Eng foydali do'kon",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        if (savings > 0) {
                            StatusPill(
                                text = "${formatSom(savings)} tejaysiz",
                                backgroundColor = DokonColors.QualityGreenSoft,
                                contentColor = DokonColors.QualityGreenDark
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${bestStore.store.name} · ${formatSom(bestStore.cartTotalUzs)}",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (compareStore != null && compareStore.store.id != bestStore.store.id) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${compareStore.store.name}: ${formatSom(compareStore.cartTotalUzs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onShowOnMapWithCart,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("show_cart_on_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Xaritada ko'rsatish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }
            // Guaranteed breathing room above the 64dp dock + 12dp protruding Scanner FAB + 10dp bottom margin
            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    // Oilam Group & Native Share Bottom Sheet
    if (showOilamSheet) {
        var newMemberName by remember { mutableStateOf("") }
        var newMemberRole by remember { mutableStateOf("Oila a'zosi") }

        ModalBottomSheet(
            onDismissRequest = { showOilamSheet = false },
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
                    text = "Oilam · Umumiy savat",
                    style = MaterialTheme.typography.titleLarge,
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Oila a'zolari yoki kursdoshlar bilan bitta savatni baham ko'ring.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )

                uiState.familyMembers.forEach { member ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(DokonColors.SubtleSurface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DokonColors.BrandRose),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = member.name.take(1).uppercase(),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = DokonColors.TextPrimary
                            )
                            Text(
                                text = member.role,
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                        if (member.id != "fam_1") {
                            IconButton(onClick = { onRemoveFamilyMember(member.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Olib tashlash",
                                    tint = DokonColors.TextSecondary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newMemberName,
                        onValueChange = { newMemberName = it },
                        label = { Text("Yangi a'zo ismi") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = {
                            if (newMemberName.isNotBlank()) {
                                onAddFamilyMember(newMemberName, newMemberRole)
                                newMemberName = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = DokonColors.JetBlack,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = "Qo'shish",
                                tint = Color.White
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "DokonTop — Aqlli savat")
                            putExtra(Intent.EXTRA_TEXT, shareableCartText)
                        }
                        val chooser = Intent.createChooser(sendIntent, "Savatni ulashish (Telegram va b.)")
                        context.startActivity(chooser)
                        showOilamSheet = false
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
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Telegram / Ilovalar orqali ulashish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CartChecklistCard(
    item: CartItem,
    product: Product,
    unitPrice: Int,
    onToggleChecked: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    CrispCard(cornerRadius = 18.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (item.isChecked) DokonColors.JetBlack else Color.Transparent)
                    .border(
                        1.5.dp,
                        if (item.isChecked) DokonColors.JetBlack else DokonColors.CardBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onToggleChecked)
                    .testTag("cart_check_${item.productId}"),
                contentAlignment = Alignment.Center
            ) {
                if (item.isChecked) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Tanlangan",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))
            ProductThumbnail(visualType = product.visualType, size = 56.dp, cornerRadius = 14.dp)
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.unitLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = DokonColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, DokonColors.CardBorder, RoundedCornerShape(10.dp))
                        .background(DokonColors.CanvasBackground),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onDecrement)
                            .testTag("cart_minus_${item.productId}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kamaytirish",
                            tint = DokonColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "${item.quantity}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clickable(onClick = onIncrement)
                            .testTag("cart_plus_${item.productId}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Ko'paytirish",
                            tint = DokonColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatSom(unitPrice * item.quantity),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FavoriteStapleCard(
    product: Product,
    isFavorite: Boolean,
    inCartQty: Int,
    onToggleFavorite: () -> Unit,
    onAddToCart: () -> Unit
) {
    CrispCard(cornerRadius = 16.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductThumbnail(visualType = product.visualType, size = 54.dp, cornerRadius = 12.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${product.unitLabel} · ${formatSom(product.minPriceUzs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Sevimli",
                    tint = if (isFavorite) DokonColors.BrandRose else DokonColors.TextSecondary
                )
            }
            OutlinedButton(
                onClick = onAddToCart,
                shape = CircleShape,
                border = BorderStroke(1.dp, DokonColors.JetBlack.copy(alpha = 0.3f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.height(38.dp)
            ) {
                Text(
                    text = if (inCartQty > 0) "Savatda ($inCartQty)" else "+ Savatga",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.JetBlack,
                    maxLines = 1
                )
            }
        }
    }
}
