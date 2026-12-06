package uz.dokontop.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.VerifiedUser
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
import uz.dokontop.app.data.NasiyaRecord
import uz.dokontop.app.data.NasiyaStatus
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.TabularTextStyle
import uz.dokontop.app.ui.theme.formatSom

private enum class NasiyaFilter(val labelUz: String) {
    ALL("Barchasi"),
    ACTIVE("Faol"),
    OVERDUE("Muddati o'tgan"),
    PAID("To'landi")
}

@Composable
fun BusinessNasiyaSummaryCard(
    records: List<NasiyaRecord>,
    onOpenLedger: () -> Unit,
    modifier: Modifier = Modifier
) {
    val openRecords = records.filter { it.status != NasiyaStatus.PAID }
    val totalActiveAmount = openRecords.sumOf { it.amount }
    val dueSoonOrOverdueCount = openRecords.count { it.daysUntilDue <= 1 || it.status == NasiyaStatus.OVERDUE }
    val onTimePct = if (records.isEmpty()) 92 else {
        val good = records.count { it.status != NasiyaStatus.OVERDUE }
        ((good * 100) / records.size).coerceIn(70, 100)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("business_nasiya_summary_card"),
        shape = RoundedCornerShape(20.dp),
        color = DokonColors.CardSurface,
        border = BorderStroke(1.dp, DokonColors.CardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DokonColors.SoftRoseTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Book,
                            contentDescription = null,
                            tint = DokonColors.BrandRose,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Aqlli Nasiya Daftari",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "2 tomonlama tasdiqli mahalla qarz daftari",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StatusPill(
                    text = "Vaqtida: $onTimePct%",
                    backgroundColor = DokonColors.QualityGreenSoft,
                    contentColor = DokonColors.QualityGreenDark
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(14.dp),
                    color = DokonColors.JetBlack
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Jami nasiya",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = formatSom(totalActiveAmount),
                            style = MaterialTheme.typography.titleMedium.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = if (dueSoonOrOverdueCount > 0) DokonColors.AmberSoft else DokonColors.QualityGreenSoft,
                    border = BorderStroke(
                        1.dp,
                        if (dueSoonOrOverdueCount > 0) DokonColors.AmberBorder else DokonColors.QualityGreenBorder
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Muddati yaqin / o'tgan",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "$dueSoonOrOverdueCount ta",
                            style = MaterialTheme.typography.titleMedium.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                            color = if (dueSoonOrOverdueCount > 0) DokonColors.AmberDark else DokonColors.QualityGreenDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onOpenLedger,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_nasiya_ledger_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.BrandRose,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Daftarni ochish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessNasiyaLedgerSheet(
    storeId: String,
    storeName: String,
    records: List<NasiyaRecord>,
    onDismiss: () -> Unit,
    onAddRecord: (
        storeId: String,
        customerName: String,
        customerPhone: String,
        isCurrentShopper: Boolean,
        itemsSummary: String,
        amount: Int,
        dueDays: Int
    ) -> Boolean,
    onSendPoliteReminder: (String) -> Unit,
    onMarkPaid: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedFilter by remember { mutableStateOf(NasiyaFilter.ALL) }
    var showCreateForm by remember { mutableStateOf(false) }

    val filtered = remember(records, selectedFilter) {
        when (selectedFilter) {
            NasiyaFilter.ALL -> records
            NasiyaFilter.ACTIVE -> records.filter {
                it.status == NasiyaStatus.ACTIVE || it.status == NasiyaStatus.PENDING_CONFIRMATION
            }
            NasiyaFilter.OVERDUE -> records.filter { it.status == NasiyaStatus.OVERDUE }
            NasiyaFilter.PAID -> records.filter { it.status == NasiyaStatus.PAID }
        }
    }

    val openTotal = remember(records) {
        records.filter { it.status != NasiyaStatus.PAID }.sumOf { it.amount }
    }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (showCreateForm) "Yangi nasiya yozish" else "Aqlli Nasiya Daftari",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "$storeName · Jami faol: ${formatSom(openTotal)}",
                        style = MaterialTheme.typography.bodySmall.merge(TabularTextStyle),
                        color = DokonColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {
                    if (showCreateForm) showCreateForm = false else onDismiss()
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Yopish",
                        tint = DokonColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (showCreateForm) {
                CreateNasiyaForm(
                    storeId = storeId,
                    onCancel = { showCreateForm = false },
                    onSave = { name, phone, isShopper, items, amount, days ->
                        if (onAddRecord(storeId, name, phone, isShopper, items, amount, days)) {
                            showCreateForm = false
                        }
                    }
                )
            } else {
                // Create CTA
                Button(
                    onClick = { showCreateForm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_new_nasiya_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.JetBlack,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "+ Yangi nasiya yozish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NasiyaFilter.entries.forEach { filter ->
                        val active = selectedFilter == filter
                        Surface(
                            onClick = { selectedFilter = filter },
                            shape = RoundedCornerShape(50),
                            color = if (active) DokonColors.JetBlack else DokonColors.CardSurface,
                            border = BorderStroke(1.dp, if (active) DokonColors.JetBlack else DokonColors.CardBorder),
                            modifier = Modifier.testTag("nasiya_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = filter.labelUz,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else DokonColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (filtered.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DokonColors.CardSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Ushbu bo'limda yozuvlar yo'q",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Yangi nasiya qo'shish uchun yuqoridagi tugmani bosing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                    ) {
                        items(filtered, key = { it.id }) { record ->
                            BusinessNasiyaRecordCard(
                                record = record,
                                onSendPoliteReminder = { onSendPoliteReminder(record.id) },
                                onMarkPaid = { onMarkPaid(record.id) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessNasiyaRecordCard(
    record: NasiyaRecord,
    onSendPoliteReminder: () -> Unit,
    onMarkPaid: () -> Unit
) {
    val (statusBg, statusFg) = when (record.status) {
        NasiyaStatus.PENDING_CONFIRMATION -> DokonColors.AmberSoft to DokonColors.AmberDark
        NasiyaStatus.ACTIVE -> DokonColors.QualityGreenSoft to DokonColors.QualityGreenDark
        NasiyaStatus.OVERDUE -> DokonColors.DangerRedSoft to DokonColors.DangerRedDark
        NasiyaStatus.PAID -> DokonColors.CanvasBackground to DokonColors.TextSecondary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DokonColors.CardSurface,
        border = BorderStroke(
            1.dp,
            if (record.status == NasiyaStatus.OVERDUE) DokonColors.DangerRedBorder else DokonColors.CardBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nasiya_card_${record.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.customerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = "Ishonchli qo'shni · ${record.trustScore} ball",
                            backgroundColor = DokonColors.QualityGreenSoft,
                            contentColor = DokonColors.QualityGreenDark
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatSom(record.amount),
                        style = MaterialTheme.typography.titleMedium.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                        color = if (record.status == NasiyaStatus.PAID) DokonColors.TextSecondary else DokonColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    StatusPill(
                        text = record.status.labelUz,
                        backgroundColor = statusBg,
                        contentColor = statusFg
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Mahsulotlar: ${record.itemsSummary}",
                style = MaterialTheme.typography.bodyMedium,
                color = DokonColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Yozildi: ${record.createdDateLabel} · Muddat: ${record.dueDateLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = if (record.status == NasiyaStatus.OVERDUE) DokonColors.DangerRedDark else DokonColors.TextSecondary
            )

            if (!record.disputeNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DokonColors.DangerRedSoft,
                    border = BorderStroke(1.dp, DokonColors.DangerRedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReportProblem,
                            contentDescription = null,
                            tint = DokonColors.DangerRedDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Xaridor izohi: ${record.disputeNote}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DokonColors.DangerRedDark
                        )
                    }
                }
            }

            if (record.status != NasiyaStatus.PAID) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSendPoliteReminder,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("nasiya_remind_${record.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DokonColors.CardBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = DokonColors.BrandRose,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (record.reminderSent) "Eslatildi ✓" else "Muloyim eslatma",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onMarkPaid,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("nasiya_paid_${record.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.QualityGreenDark,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "To'landi ✓",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateNasiyaForm(
    storeId: String,
    onCancel: () -> Unit,
    onSave: (
        customerName: String,
        customerPhone: String,
        isCurrentShopper: Boolean,
        itemsSummary: String,
        amount: Int,
        dueDays: Int
    ) -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("+998 90 ") }
    var isCurrentShopper by remember { mutableStateOf(false) }
    var itemsSummary by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var dueDays by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Tezkor tanlov (Jonli sinxronlash uchun):",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = DokonColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            onClick = {
                customerName = "Eldor (Siz)"
                customerPhone = "+998 90 123-45-67"
                isCurrentShopper = true
                if (itemsSummary.isBlank()) itemsSummary = "Sut 1L, non, tuxum"
                if (amountText.isBlank()) amountText = "32000"
            },
            shape = RoundedCornerShape(50),
            color = if (isCurrentShopper) DokonColors.SoftRoseTint else DokonColors.CardSurface,
            border = BorderStroke(
                1.dp,
                if (isCurrentShopper) DokonColors.BrandRose else DokonColors.CardBorder
            ),
            modifier = Modifier.testTag("demo_current_shopper_chip")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = DokonColors.BrandRose,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Joriy xaridor (Eldor)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.BrandRose
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = customerName,
            onValueChange = {
                customerName = it
                isCurrentShopper = it.contains("Eldor", ignoreCase = true)
            },
            label = { Text("Mijoz ismi") },
            placeholder = { Text("Masalan: Sardor aka") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nasiya_customer_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = itemsSummary,
            onValueChange = { itemsSummary = it },
            label = { Text("Olingan mahsulotlar") },
            placeholder = { Text("Masalan: Non, sut, shakar") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nasiya_items_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
            label = { Text("Summa (so'm)") },
            placeholder = { Text("45000") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nasiya_amount_input"),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Qaytarish muddati",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = DokonColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(3, 7, 14).forEach { days ->
                val selected = dueDays == days
                Surface(
                    onClick = { dueDays = days },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) DokonColors.JetBlack else DokonColors.CardSurface,
                    border = BorderStroke(1.dp, if (selected) DokonColors.JetBlack else DokonColors.CardBorder)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$days kun",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else DokonColors.TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Bekor qilish")
            }
            val parsedAmount = amountText.toIntOrNull() ?: 0
            Button(
                onClick = {
                    onSave(
                        customerName,
                        customerPhone,
                        isCurrentShopper,
                        itemsSummary,
                        parsedAmount,
                        dueDays
                    )
                },
                enabled = customerName.isNotBlank() && parsedAmount >= 500,
                modifier = Modifier
                    .weight(1.3f)
                    .height(48.dp)
                    .testTag("save_nasiya_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.BrandRose,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Saqlash va yuborish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopperNasiyaSheet(
    records: List<NasiyaRecord>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onDispute: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val myRecords = remember(records) { records.filter { it.isCurrentShopper } }
    val trustScore = myRecords.maxOfOrNull { it.trustScore } ?: 94
    val activeDebt = myRecords.filter { it.status != NasiyaStatus.PAID }.sumOf { it.amount }
    var disputingId by remember { mutableStateOf<String?>(null) }
    var disputeText by remember { mutableStateOf("") }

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
                        text = "Mening nasiyalarim",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = "Shaffof 2 tomonlama tasdiqli daftar",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Yopish", tint = DokonColors.TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Trust score & total active summary banner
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
                            text = "Faol nasiya summasi",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formatSom(activeDebt),
                            style = MaterialTheme.typography.titleLarge.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DokonColors.QualityGreenSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = DokonColors.QualityGreenDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Ishonch: $trustScore ball",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.QualityGreenDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (myRecords.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Sizda faol nasiya yozuvlari yo'q",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                ) {
                    items(myRecords, key = { it.id }) { rec ->
                        val (badgeBg, badgeFg) = when (rec.status) {
                            NasiyaStatus.PENDING_CONFIRMATION -> DokonColors.AmberSoft to DokonColors.AmberDark
                            NasiyaStatus.ACTIVE -> DokonColors.QualityGreenSoft to DokonColors.QualityGreenDark
                            NasiyaStatus.OVERDUE -> DokonColors.DangerRedSoft to DokonColors.DangerRedDark
                            NasiyaStatus.PAID -> DokonColors.CanvasBackground to DokonColors.TextSecondary
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DokonColors.CardSurface,
                            border = BorderStroke(1.dp, DokonColors.CardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shopper_nasiya_card_${rec.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rec.storeName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = DokonColors.TextPrimary
                                        )
                                        Text(
                                            text = rec.itemsSummary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DokonColors.TextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatSom(rec.amount),
                                        style = MaterialTheme.typography.titleMedium.merge(TabularTextStyle).copy(fontWeight = FontWeight.ExtraBold),
                                        color = DokonColors.BrandRose
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Muddat: ${rec.dueDateLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DokonColors.TextSecondary
                                    )
                                    StatusPill(
                                        text = rec.status.labelUz,
                                        backgroundColor = badgeBg,
                                        contentColor = badgeFg
                                    )
                                }

                                if (rec.reminderSent && rec.status != NasiyaStatus.PAID) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = DokonColors.SoftRoseTint,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Do'kondan muloyim eslatma kelgan · Imkoningizga qarab hisob-kitob qilishingiz mumkin.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DokonColors.BrandRose,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }

                                if (!rec.disputeNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Sizning izohingiz: ${rec.disputeNote}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = DokonColors.DangerRedDark
                                    )
                                }

                                if (rec.status == NasiyaStatus.PENDING_CONFIRMATION) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (disputingId == rec.id) {
                                        OutlinedTextField(
                                            value = disputeText,
                                            onValueChange = { disputeText = it },
                                            label = { Text("Qanday xatolik bor?") },
                                            placeholder = { Text("Masalan: Summa 40 000 so'm edi") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = {
                                                    disputingId = null
                                                    disputeText = ""
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Bekor") }
                                            Button(
                                                onClick = {
                                                    onDispute(rec.id, disputeText)
                                                    disputingId = null
                                                    disputeText = ""
                                                },
                                                modifier = Modifier.weight(1.2f),
                                                colors = ButtonDefaults.buttonColors(containerColor = DokonColors.DangerRedDark)
                                            ) { Text("Yuborish") }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { disputingId = rec.id },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .testTag("shopper_nasiya_dispute_${rec.id}"),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, DokonColors.DangerRedBorder)
                                            ) {
                                                Text(
                                                    text = "Xatolik bor",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = DokonColors.DangerRedDark
                                                )
                                            }
                                            Button(
                                                onClick = { onConfirm(rec.id) },
                                                modifier = Modifier
                                                    .weight(1.2f)
                                                    .height(44.dp)
                                                    .testTag("shopper_nasiya_confirm_${rec.id}"),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DokonColors.QualityGreenDark,
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Text(
                                                    text = "Tasdiqlayman ✓",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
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
}
