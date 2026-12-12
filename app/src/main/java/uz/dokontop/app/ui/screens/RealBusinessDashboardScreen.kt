package uz.dokontop.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import uz.dokontop.app.data.RealDeal
import uz.dokontop.app.data.RealDealReservation
import uz.dokontop.app.data.SellerAiRadarReport
import uz.dokontop.app.data.Store
import uz.dokontop.app.data.UserProfile
import uz.dokontop.app.data.formatCountdownHms
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatSom
import kotlin.math.roundToInt

private enum class BusinessSegment(val labelUz: String, val tag: String) {
    DEALS("Chegirmalarim", "business_tab_deals"),
    RESERVATIONS("Bandlovlar", "business_tab_reservations"),
    AI_RADAR("AI Radar", "business_tab_ai_radar")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealBusinessDashboardScreen(
    authProfile: UserProfile?,
    managedStore: Store?,
    sellerStoreDeals: List<RealDeal>,
    sellerStoreReservations: List<RealDealReservation>,
    isFetchingBusinessData: Boolean,
    isLinkingStore: Boolean,
    isSavingSellerDeal: Boolean,
    isRunningSellerAiRadar: Boolean,
    sellerAiRadarReport: SellerAiRadarReport?,
    nowEpochSec: Long,
    onSearchApprovedStores: (query: String, onResult: (List<Store>) -> Unit) -> Unit,
    onLinkStore: (
        store: Store,
        ownerPhone: String,
        ownerTelegramChatId: String?,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit,
    onRefreshBusinessData: () -> Unit,
    onCreateDeal: (
        title: String,
        originalPriceUzs: Int,
        dealPriceUzs: Int,
        quantity: Int,
        unit: String,
        durationHours: Int,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit,
    onDeactivateDeal: (dealId: String) -> Unit,
    onUpdateReservationStatus: (reservationId: String, newStatus: String) -> Unit,
    onBulkUpdateReservationStatus: (reservationIds: Set<String>, newStatus: String) -> Unit,
    onRunAiRadar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasLinkedStore = !authProfile?.managedStoreId.isNullOrBlank()

    LaunchedEffect(authProfile?.managedStoreId) {
        if (!authProfile?.managedStoreId.isNullOrBlank()) {
            onRefreshBusinessData()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        if (!hasLinkedStore) {
            StoreLinkingOnboardingView(
                authProfile = authProfile,
                isLinkingStore = isLinkingStore,
                onSearchApprovedStores = onSearchApprovedStores,
                onLinkStore = onLinkStore
            )
        } else {
            LinkedBusinessWorkspace(
                managedStore = managedStore,
                sellerStoreDeals = sellerStoreDeals,
                sellerStoreReservations = sellerStoreReservations,
                isFetchingBusinessData = isFetchingBusinessData,
                isSavingSellerDeal = isSavingSellerDeal,
                isRunningSellerAiRadar = isRunningSellerAiRadar,
                sellerAiRadarReport = sellerAiRadarReport,
                nowEpochSec = nowEpochSec,
                onRefreshBusinessData = onRefreshBusinessData,
                onCreateDeal = onCreateDeal,
                onDeactivateDeal = onDeactivateDeal,
                onUpdateReservationStatus = onUpdateReservationStatus,
                onBulkUpdateReservationStatus = onBulkUpdateReservationStatus,
                onRunAiRadar = onRunAiRadar
            )
        }
    }
}

@Composable
private fun StoreLinkingOnboardingView(
    authProfile: UserProfile?,
    isLinkingStore: Boolean,
    onSearchApprovedStores: (query: String, onResult: (List<Store>) -> Unit) -> Unit,
    onLinkStore: (
        store: Store,
        ownerPhone: String,
        ownerTelegramChatId: String?,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var candidateStores by remember { mutableStateOf<List<Store>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var selectedStore by remember { mutableStateOf<Store?>(null) }
    var ownerPhone by remember(authProfile?.phone) {
        mutableStateOf(authProfile?.phone.orEmpty().ifBlank { "+998 " })
    }
    var ownerTelegramChatId by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isSearching = true
        onSearchApprovedStores("") { results ->
            candidateStores = results
            isSearching = false
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Biznes kabinet",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Tasdiqlangan do'koningizni tanlab, boshqaruvga ulang",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
            }
        }

        // Step 1: Search & Pick Approved Store
        item {
            CrispCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "1. Do'koningizni toping",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Do'kon nomi...") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = DokonColors.TextSecondary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            searchQuery = ""
                                            isSearching = true
                                            onSearchApprovedStores("") {
                                                candidateStores = it
                                                isSearching = false
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Tozalash")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("business_link_search_input")
                        )
                        Button(
                            onClick = {
                                isSearching = true
                                errorMessage = null
                                onSearchApprovedStores(searchQuery) { results ->
                                    candidateStores = results
                                    isSearching = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.JetBlack,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("business_link_search_button")
                        ) {
                            Text("Izlash", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (isSearching) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = DokonColors.JetBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Do'konlar yuklanmoqda...",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    } else if (candidateStores.isEmpty()) {
                        Text(
                            text = "Tasdiqlangan do'kon topilmadi. Boshqa nom bilan izlab ko'ring.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary,
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            candidateStores.take(12).forEach { store ->
                                val isPicked = selectedStore?.id == store.id
                                Surface(
                                    onClick = {
                                        selectedStore = store
                                        errorMessage = null
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isPicked) DokonColors.SoftRoseTint else DokonColors.SubtleSurface,
                                    border = BorderStroke(
                                        if (isPicked) 1.5.dp else 1.dp,
                                        if (isPicked) DokonColors.BrandRose else DokonColors.CardBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("business_pick_store_${store.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = if (isPicked) DokonColors.BrandRose else DokonColors.TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = store.name,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = DokonColors.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val subtitle = listOf(store.storeType, store.address.ifBlank { store.effectiveLandmarkNote })
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · ")
                                            if (subtitle.isNotBlank()) {
                                                Text(
                                                    text = subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = DokonColors.TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (isPicked) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Tanlangan",
                                                tint = DokonColors.BrandRose,
                                                modifier = Modifier.size(20.dp)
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

        // Step 2: Owner Contact Details & Link Button
        item {
            CrispCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "2. Aloqa ma'lumotlari",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )

                    selectedStore?.let { picked ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DokonColors.QualityGreenSoft,
                            border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = DokonColors.QualityGreenDark,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tanlangan do'kon: ${picked.name}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.QualityGreenDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = ownerPhone,
                        onValueChange = {
                            ownerPhone = it
                            errorMessage = null
                        },
                        label = { Text("Do'kon egasi telefoni") },
                        placeholder = { Text("+998 90 123 45 67") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Phone, contentDescription = null, tint = DokonColors.TextSecondary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_owner_phone_input")
                    )

                    OutlinedTextField(
                        value = ownerTelegramChatId,
                        onValueChange = { ownerTelegramChatId = it },
                        label = { Text("Telegram Chat ID (ixtiyoriy)") },
                        placeholder = { Text("Masalan: 123456789") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Send, contentDescription = null, tint = DokonColors.TextSecondary)
                        },
                        supportingText = {
                            Text("Xaridor band qilganda Telegram orqali xabar olish uchun")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("business_owner_tg_input")
                    )

                    errorMessage?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DokonColors.SoftRoseTint,
                            border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = DokonColors.DangerRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val store = selectedStore
                            if (store == null) {
                                errorMessage = "Avval ro'yxatdan do'koningizni tanlang."
                                return@Button
                            }
                            if (ownerPhone.filter { it.isDigit() }.length < 7) {
                                errorMessage = "To'g'ri telefon raqamini kiriting."
                                return@Button
                            }
                            errorMessage = null
                            onLinkStore(store, ownerPhone, ownerTelegramChatId.takeIf { it.isNotBlank() }) { ok, msg ->
                                if (!ok) errorMessage = msg ?: "Do'konni bog'lab bo'lmadi."
                            }
                        },
                        enabled = !isLinkingStore,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("business_link_store_button")
                    ) {
                        if (isLinkingStore) {
                            CircularProgressIndicator(
                                strokeWidth = 2.2.dp,
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Bog'lanmoqda...", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Text(
                                text = "Do'konni bog'lash",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LinkedBusinessWorkspace(
    managedStore: Store?,
    sellerStoreDeals: List<RealDeal>,
    sellerStoreReservations: List<RealDealReservation>,
    isFetchingBusinessData: Boolean,
    isSavingSellerDeal: Boolean,
    isRunningSellerAiRadar: Boolean,
    sellerAiRadarReport: SellerAiRadarReport?,
    nowEpochSec: Long,
    onRefreshBusinessData: () -> Unit,
    onCreateDeal: (
        title: String,
        originalPriceUzs: Int,
        dealPriceUzs: Int,
        quantity: Int,
        unit: String,
        durationHours: Int,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit,
    onDeactivateDeal: (dealId: String) -> Unit,
    onUpdateReservationStatus: (reservationId: String, newStatus: String) -> Unit,
    onBulkUpdateReservationStatus: (reservationIds: Set<String>, newStatus: String) -> Unit,
    onRunAiRadar: () -> Unit
) {
    var selectedSegment by remember { mutableStateOf(BusinessSegment.DEALS) }
    var showCreateDealSheet by remember { mutableStateOf(false) }
    var isMultiSelectMode by remember { mutableStateOf(false) }
    var selectedReservationIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBulkConfirmDialog by remember { mutableStateOf(false) }
    var isArchiveExpanded by remember { mutableStateOf(true) }

    val activePendingReservations = remember(sellerStoreReservations, nowEpochSec) {
        sellerStoreReservations.filter { it.isActivePending(nowEpochSec) }
    }
    val archivedReservations = remember(sellerStoreReservations, nowEpochSec) {
        sellerStoreReservations.filterNot { it.isActivePending(nowEpochSec) }
    }
    val selectableActiveIds = remember(activePendingReservations) {
        activePendingReservations.mapNotNull { it.id.takeIf(String::isNotBlank) }.toSet()
    }

    LaunchedEffect(selectableActiveIds, selectedSegment) {
        if (selectedSegment != BusinessSegment.RESERVATIONS || selectableActiveIds.isEmpty()) {
            isMultiSelectMode = false
            selectedReservationIds = emptySet()
        } else {
            val pruned = selectedReservationIds.intersect(selectableActiveIds)
            if (pruned != selectedReservationIds) {
                selectedReservationIds = pruned
            }
            if (isMultiSelectMode && pruned.isEmpty()) {
                isMultiSelectMode = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Store Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = managedStore?.name ?: "Biznes kabinet",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = CircleShape,
                            color = DokonColors.QualityGreenSoft,
                            border = BorderStroke(1.dp, DokonColors.QualityGreenBorder)
                        ) {
                            Text(
                                text = "Hamkor",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.QualityGreenDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    val subtitle = managedStore?.address?.ifBlank { managedStore.effectiveLandmarkNote }.orEmpty()
                    Text(
                        text = subtitle.ifBlank { "Haqiqiy sotuv va chegirma boshqaruvi" },
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedSegment != BusinessSegment.AI_RADAR) {
                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = onRefreshBusinessData,
                        shape = CircleShape,
                        color = DokonColors.CardSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("business_refresh_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isFetchingBusinessData) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = DokonColors.JetBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Yangilash",
                                    tint = DokonColors.JetBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3-Segment Clean Pill Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(DokonColors.CardSurface)
                    .border(1.dp, DokonColors.CardBorder, CircleShape)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BusinessSegment.entries.forEach { segment ->
                    val selected = selectedSegment == segment
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (selected) DokonColors.JetBlack else Color.Transparent)
                            .clickable { selectedSegment = segment }
                            .testTag(segment.tag),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = segment.labelUz,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (selected) Color.White else DokonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Segment Content
        when (selectedSegment) {
            BusinessSegment.DEALS -> {
                item {
                    Button(
                        onClick = { showCreateDealSheet = true },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.BrandRose,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("business_add_deal_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Yangi chegirma qo'shish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                if (sellerStoreDeals.isEmpty() && !isFetchingBusinessData) {
                    item {
                        BusinessEmptyCard(
                            icon = Icons.Rounded.LocalOffer,
                            title = "Hozircha chegirmalar yo'q",
                            body = "Yangi chegirma qo'shsangiz, u darhol barcha xaridorlarga Chegirmalar bo'limida ko'rinadi."
                        )
                    }
                } else {
                    items(sellerStoreDeals, key = { it.id }) { deal ->
                        SellerDealCard(
                            deal = deal,
                            onDeactivate = { onDeactivateDeal(deal.id) }
                        )
                    }
                }
            }

            BusinessSegment.RESERVATIONS -> {
                if (sellerStoreReservations.isEmpty() && !isFetchingBusinessData) {
                    item {
                        BusinessEmptyCard(
                            icon = Icons.Rounded.ConfirmationNumber,
                            title = "Hozircha bandlovlar yo'q",
                            body = "Xaridorlar chegirmangizni band qilganda DT-kod va telefon raqami shu yerda chiqadi."
                        )
                    }
                } else {
                    if (isMultiSelectMode) {
                        item {
                            val allSelected = selectableActiveIds.isNotEmpty() &&
                                selectedReservationIds.size == selectableActiveIds.size
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = DokonColors.JetBlack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("business_multiselect_toolbar")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${selectedReservationIds.size} ta tanlandi",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    selectedReservationIds = if (allSelected) {
                                                        emptySet()
                                                    } else {
                                                        selectableActiveIds
                                                    }
                                                },
                                                modifier = Modifier.testTag("business_select_all_res")
                                            ) {
                                                Text(
                                                    text = if (allSelected) "Tozalash" else "Barchasini tanlash",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = DokonColors.SoftCoral
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    isMultiSelectMode = false
                                                    selectedReservationIds = emptySet()
                                                },
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .testTag("business_exit_multiselect")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Tanlashni yopish",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { showBulkConfirmDialog = true },
                                        enabled = selectedReservationIds.isNotEmpty(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DokonColors.QualityGreenDark,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("business_bulk_complete_res")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Tanlanganlarni topshirildi qilish (${selectedReservationIds.size})",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active pending queue header
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Faol navbat (${activePendingReservations.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.TextPrimary
                            )
                            if (!isMultiSelectMode && activePendingReservations.isNotEmpty()) {
                                Text(
                                    text = "Suring · Uzoq bosib tanlang",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                        }
                    }

                    if (activePendingReservations.isEmpty()) {
                        item {
                            CrispCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 16.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = DokonColors.QualityGreenDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Faol kutilayotgan bandlov yo'q — navbat toza",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = DokonColors.TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            activePendingReservations,
                            key = { "active_${it.id.ifBlank { it.reservationCode }}" }
                        ) { res ->
                            val isSelected = res.id.isNotBlank() && res.id in selectedReservationIds
                            SwipeableSellerReservationCard(
                                reservation = res,
                                nowEpochSec = nowEpochSec,
                                isMultiSelectMode = isMultiSelectMode,
                                isSelected = isSelected,
                                onToggleSelect = {
                                    if (res.id.isNotBlank()) {
                                        selectedReservationIds = if (res.id in selectedReservationIds) {
                                            selectedReservationIds - res.id
                                        } else {
                                            selectedReservationIds + res.id
                                        }
                                    }
                                },
                                onEnterMultiSelect = {
                                    if (res.id.isNotBlank()) {
                                        isMultiSelectMode = true
                                        selectedReservationIds = selectedReservationIds + res.id
                                    }
                                },
                                onMarkCompleted = { onUpdateReservationStatus(res.id, "completed") },
                                onMarkCancelled = { onUpdateReservationStatus(res.id, "cancelled") }
                            )
                        }
                    }

                    // Compact History / Archive section
                    if (archivedReservations.isNotEmpty()) {
                        item {
                            Surface(
                                onClick = { isArchiveExpanded = !isArchiveExpanded },
                                shape = RoundedCornerShape(14.dp),
                                color = DokonColors.SubtleSurface,
                                border = BorderStroke(1.dp, DokonColors.CardBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                                    .testTag("business_archive_toggle")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tarix / Arxiv (${archivedReservations.size})",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextSecondary
                                    )
                                    Icon(
                                        imageVector = if (isArchiveExpanded) {
                                            Icons.Rounded.KeyboardArrowUp
                                        } else {
                                            Icons.Rounded.KeyboardArrowDown
                                        },
                                        contentDescription = if (isArchiveExpanded) "Yashirish" else "Ko'rsatish",
                                        tint = DokonColors.TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (isArchiveExpanded) {
                            items(
                                archivedReservations,
                                key = { "archive_${it.id.ifBlank { it.reservationCode }}" }
                            ) { res ->
                                ArchivedSellerReservationCard(
                                    reservation = res,
                                    nowEpochSec = nowEpochSec
                                )
                            }
                        }
                    }
                }
            }

            BusinessSegment.AI_RADAR -> {
                item {
                    CrispCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(DokonColors.SoftRoseTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = DokonColors.BrandRose,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "AI Talab Radari",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary
                                    )
                                    Text(
                                        text = "Faqat haqiqiy chegirma, bandlov va qidiruv signallari tahlili",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DokonColors.TextSecondary
                                    )
                                }
                            }

                            Button(
                                onClick = onRunAiRadar,
                                enabled = !isRunningSellerAiRadar,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DokonColors.JetBlack,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("business_run_ai_radar_button")
                            ) {
                                if (isRunningSellerAiRadar) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.2.dp,
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("AI tahlil qilmoqda...", style = MaterialTheme.typography.labelLarge)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "AI Tahlilni Yangilash",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                if (sellerAiRadarReport == null && !isRunningSellerAiRadar) {
                    item {
                        BusinessEmptyCard(
                            icon = Icons.Rounded.TrendingUp,
                            title = "Tahlil hali ishga tushirilmagan",
                            body = "Yuqoridagi tugmani bosing — Gemini AI bazadagi real ma'lumotlaringiz asosida amaliy tavsiyalar tayyorlaydi."
                        )
                    }
                } else if (sellerAiRadarReport != null) {
                    if (!sellerAiRadarReport.isSuccess) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = DokonColors.SoftRoseTint,
                                border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = sellerAiRadarReport.errorMessage ?: "AI tahlilini yaratib bo'lmadi.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = DokonColors.DangerRed,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "Yangilandi: ${sellerAiRadarReport.generatedAtLabel} · ${sellerAiRadarReport.analyzedDealsCount} chegirma · ${sellerAiRadarReport.analyzedReservationsCount} bandlov · ${sellerAiRadarReport.analyzedSignalsCount} qidiruv signali",
                                style = MaterialTheme.typography.labelSmall,
                                color = DokonColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        // Card 1: Real Demand Insights
                        item {
                            CrispCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Hududdagi real talablar",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary
                                    )
                                    sellerAiRadarReport.demandInsights.forEach { insight ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .padding(top = 7.dp)
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(DokonColors.BrandRose)
                                            )
                                            Text(
                                                text = insight,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DokonColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Card 2: Pricing & Sales Advice
                        item {
                            CrispCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Narx va sotuv tavsiyasi",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary
                                    )
                                    Text(
                                        text = sellerAiRadarReport.pricingAdvice,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DokonColors.TextPrimary
                                    )
                                }
                            }
                        }

                        // Card 3: Action Steps for Next 24 Hours
                        item {
                            CrispCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Keyingi 24 soat uchun qadamlar",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DokonColors.TextPrimary
                                    )
                                    sellerAiRadarReport.actionSteps.forEachIndexed { idx, step ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = DokonColors.JetBlack,
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${idx + 1}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DokonColors.TextPrimary,
                                                modifier = Modifier.weight(1f)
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

    if (showCreateDealSheet) {
        CreateSellerDealBottomSheet(
            isSaving = isSavingSellerDeal,
            onDismiss = { showCreateDealSheet = false },
            onSave = { title, oldPrice, dealPrice, qty, unit, hours, onResult ->
                onCreateDeal(title, oldPrice, dealPrice, qty, unit, hours) { ok, err ->
                    onResult(ok, err)
                    if (ok) {
                        showCreateDealSheet = false
                    }
                }
            }
        )
    }

    if (showBulkConfirmDialog) {
        val count = selectedReservationIds.size
        AlertDialog(
            onDismissRequest = { showBulkConfirmDialog = false },
            containerColor = DokonColors.CardSurface,
            title = {
                Text(
                    text = "Tanlanganlarni topshirildi qilish",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "$count ta faol bandlovni topshirildi deb belgilaysizmi?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DokonColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idsToComplete = selectedReservationIds
                        showBulkConfirmDialog = false
                        isMultiSelectMode = false
                        selectedReservationIds = emptySet()
                        onBulkUpdateReservationStatus(idsToComplete, "completed")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.QualityGreenDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("business_bulk_confirm_ok")
                ) {
                    Text(
                        text = "Tasdiqlash ✓",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showBulkConfirmDialog = false },
                    modifier = Modifier.testTag("business_bulk_confirm_cancel")
                ) {
                    Text(
                        text = "Bekor qilish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.TextSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun SellerDealCard(
    deal: RealDeal,
    onDeactivate: () -> Unit
) {
    val isLive = deal.isActive && deal.quantityLeft > 0
    CrispCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = deal.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (isLive) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface
                ) {
                    Text(
                        text = if (isLive) "Faol" else "To'xtatilgan",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isLive) DokonColors.QualityGreenDark else DokonColors.TextSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatSom(deal.dealPriceUzs),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.BrandRose
                    )
                    if (deal.originalPriceUzs > deal.dealPriceUzs) {
                        Text(
                            text = formatSom(deal.originalPriceUzs),
                            style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = DokonColors.TextTertiary
                        )
                    }
                }
                if (deal.effectiveDiscountPercent > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DokonColors.SoftRoseTint
                    ) {
                        Text(
                            text = "-${deal.effectiveDiscountPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.BrandRose,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Qoldiq: ${deal.quantityLeft} ${deal.unit}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = DokonColors.TextSecondary
                )

                if (deal.isActive) {
                    OutlinedButton(
                        onClick = onDeactivate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("business_stop_deal_${deal.id}")
                    ) {
                        Text(
                            text = "To'xtatish",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.DangerRed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SwipeableSellerReservationCard(
    reservation: RealDealReservation,
    nowEpochSec: Long,
    isMultiSelectMode: Boolean,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onEnterMultiSelect: () -> Unit,
    onMarkCompleted: () -> Unit,
    onMarkCancelled: () -> Unit
) {
    val density = LocalDensity.current
    val maxRevealPx = remember(density) { with(density) { 164.dp.toPx() } }
    val offsetX = remember(reservation.id) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val remainingSec = reservation.remainingValiditySeconds(nowEpochSec)

    LaunchedEffect(isMultiSelectMode) {
        if (isMultiSelectMode && offsetX.value != 0f) {
            offsetX.animateTo(0f, tween(180))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(18.dp))
    ) {
        // Right-side swipe-to-action tray revealed on swipe left
        if (!isMultiSelectMode && reservation.id.isNotBlank()) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(164.dp)
                    .padding(start = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        scope.launch { offsetX.animateTo(0f, tween(150)) }
                        onMarkCompleted()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.QualityGreenDark,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("business_swipe_complete_${reservation.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Topshirildi",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Topshirildi",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = {
                        scope.launch { offsetX.animateTo(0f, tween(150)) }
                        onMarkCancelled()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.DangerRed,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("business_swipe_cancel_${reservation.id}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Bekor qilish",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Bekor",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Foreground reservation card with horizontal swipe + long-press multi-select
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (isSelected) DokonColors.SoftRoseTint else DokonColors.CardSurface,
            border = BorderStroke(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) DokonColors.BrandRose else DokonColors.CardBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .then(
                    if (!isMultiSelectMode && reservation.id.isNotBlank()) {
                        Modifier.draggable(
                            orientation = Orientation.Horizontal,
                            state = rememberDraggableState { delta ->
                                val next = (offsetX.value + delta).coerceIn(-maxRevealPx, 0f)
                                scope.launch { offsetX.snapTo(next) }
                            },
                            onDragStopped = {
                                val target = if (offsetX.value < -maxRevealPx * 0.4f) -maxRevealPx else 0f
                                scope.launch { offsetX.animateTo(target, tween(180)) }
                            }
                        )
                    } else {
                        Modifier
                    }
                )
                .combinedClickable(
                    onClick = {
                        when {
                            isMultiSelectMode -> onToggleSelect()
                            offsetX.value < -10f -> scope.launch { offsetX.animateTo(0f, tween(160)) }
                        }
                    },
                    onLongClick = {
                        scope.launch { offsetX.animateTo(0f, tween(140)) }
                        onEnterMultiSelect()
                    }
                )
                .testTag("business_res_card_${reservation.id.ifBlank { reservation.reservationCode }}")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isMultiSelectMode) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggleSelect() },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = DokonColors.BrandRose,
                                    uncheckedColor = DokonColors.TextSecondary,
                                    checkmarkColor = Color.White
                                ),
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("business_res_checkbox_${reservation.id}")
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DokonColors.JetBlack
                        ) {
                            Text(
                                text = reservation.reservationCode,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = DokonColors.WarningAmberSoft
                    ) {
                        Text(
                            text = "Kutilmoqda",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.WarningAmberDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Text(
                    text = reservation.dealTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = reservation.buyerPhone.ifBlank { "Telefon ko'rsatilmagan" },
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = DokonColors.TextSecondary
                        )
                    }
                    Text(
                        text = "${reservation.quantity} ta · ${formatSom(reservation.totalPriceUzs)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = DokonColors.WarningAmberDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Qolgan vaqt: ${formatCountdownHms(remainingSec)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.WarningAmberDark
                    )
                }

                if (!isMultiSelectMode && reservation.id.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onMarkCompleted,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.QualityGreenDark,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("business_complete_res_${reservation.id}")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Topshirildi ✓",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        OutlinedButton(
                            onClick = onMarkCancelled,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("business_cancel_res_${reservation.id}")
                        ) {
                            Text(
                                text = "Bekor qilish",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.DangerRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchivedSellerReservationCard(
    reservation: RealDealReservation,
    nowEpochSec: Long
) {
    val effectiveStatus = reservation.effectiveStatus(nowEpochSec)
    val (statusLabel, statusBg, statusFg) = when (effectiveStatus) {
        "completed" -> Triple("Topshirildi ✓", DokonColors.QualityGreenSoft, DokonColors.QualityGreenDark)
        "cancelled" -> Triple("Bekor qilindi", DokonColors.DangerRedSoft, DokonColors.DangerRed)
        else -> Triple("Muddati tugagan", DokonColors.SubtleSurface, DokonColors.TextSecondary)
    }

    CrispCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        borderColor = DokonColors.CardBorder.copy(alpha = 0.7f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DokonColors.TextSecondary
                    ) {
                        Text(
                            text = reservation.reservationCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = reservation.dealTitle,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = statusBg
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reservation.buyerPhone.ifBlank { "Telefon ko'rsatilmagan" },
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
                Text(
                    text = "${reservation.quantity} ta · ${formatSom(reservation.totalPriceUzs)}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = DokonColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun BusinessEmptyCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    CrispCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(DokonColors.SubtleSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = DokonColors.TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateSellerDealBottomSheet(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        originalPriceUzs: Int,
        dealPriceUzs: Int,
        quantity: Int,
        unit: String,
        durationHours: Int,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var oldPriceText by remember { mutableStateOf("") }
    var dealPriceText by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("10") }
    var selectedUnit by remember { mutableStateOf("dona") }
    var durationHours by remember { mutableIntStateOf(24) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val oldPriceInt = oldPriceText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val dealPriceInt = dealPriceText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val previewDiscountPct = if (oldPriceInt > dealPriceInt && dealPriceInt > 0) {
        (((oldPriceInt - dealPriceInt).toDouble() / oldPriceInt.toDouble()) * 100.0).toInt()
    } else 0

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = DokonColors.CardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Yangi real chegirma",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMsg = null
                },
                label = { Text("Mahsulot nomi") },
                placeholder = { Text("Masalan: Sut Musaffo 1L") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deal_sheet_title_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = oldPriceText,
                    onValueChange = {
                        oldPriceText = it.filter { ch -> ch.isDigit() }
                        errorMsg = null
                    },
                    label = { Text("Eski narx (so'm)") },
                    placeholder = { Text("15000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deal_sheet_old_price_input")
                )
                OutlinedTextField(
                    value = dealPriceText,
                    onValueChange = {
                        dealPriceText = it.filter { ch -> ch.isDigit() }
                        errorMsg = null
                    },
                    label = { Text("Chegirma narx") },
                    placeholder = { Text("11000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("deal_sheet_new_price_input")
                )
            }

            if (previewDiscountPct > 0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DokonColors.QualityGreenSoft,
                    border = BorderStroke(1.dp, DokonColors.QualityGreenBorder)
                ) {
                    Text(
                        text = "Chegirma: -$previewDiscountPct% (${formatSom(oldPriceInt - dealPriceInt)} tejash)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.QualityGreenDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = {
                    quantityText = it.filter { ch -> ch.isDigit() }
                    errorMsg = null
                },
                label = { Text("Miqdor") },
                placeholder = { Text("10") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deal_sheet_qty_input")
            )

            Text(
                text = "O'lchov birligi",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("dona", "kg", "litr", "quti").forEach { unit ->
                    val picked = selectedUnit == unit
                    Surface(
                        onClick = { selectedUnit = unit },
                        shape = CircleShape,
                        color = if (picked) DokonColors.JetBlack else DokonColors.SubtleSurface,
                        border = BorderStroke(1.dp, if (picked) DokonColors.JetBlack else DokonColors.CardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = unit,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (picked) Color.White else DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }

            Text(
                text = "Amal qilish muddati",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(6, 12, 24, 48).forEach { hrs ->
                    val picked = durationHours == hrs
                    Surface(
                        onClick = { durationHours = hrs },
                        shape = CircleShape,
                        color = if (picked) DokonColors.BrandRose else DokonColors.SubtleSurface,
                        border = BorderStroke(1.dp, if (picked) DokonColors.BrandRose else DokonColors.CardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("deal_sheet_duration_${hrs}h")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${hrs} soat",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (picked) Color.White else DokonColors.TextSecondary
                            )
                        }
                    }
                }
            }

            errorMsg?.let { err ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DokonColors.SoftRoseTint,
                    border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = DokonColors.DangerRed,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    val qtyInt = quantityText.filter { it.isDigit() }.toIntOrNull() ?: 0
                    when {
                        title.trim().length < 2 -> errorMsg = "Mahsulot nomini kiriting."
                        oldPriceInt <= 0 || dealPriceInt <= 0 || dealPriceInt >= oldPriceInt ->
                            errorMsg = "Chegirma narxi eski narxdan arzon bo'lishi kerak."
                        qtyInt <= 0 -> errorMsg = "Mahsulot miqdorini kiriting."
                        else -> {
                            errorMsg = null
                            onSave(title, oldPriceInt, dealPriceInt, qtyInt, selectedUnit, durationHours) { ok, err ->
                                if (!ok) errorMsg = err ?: "Chegirmani saqlab bo'lmadi."
                            }
                        }
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.BrandRose,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("deal_sheet_submit_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        strokeWidth = 2.2.dp,
                        color = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Saqlanmoqda...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text(
                        text = "Chegirmani joylash",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
