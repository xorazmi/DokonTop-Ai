package uz.dokontop.app.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.RealDeal
import uz.dokontop.app.data.Store
import uz.dokontop.app.data.StoreAuditLog
import uz.dokontop.app.data.StoreMember
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatSom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class OwnerTeamSubTab(val labelUz: String, val tag: String) {
    MEMBERS("Jamoa", "team_subtab_members"),
    AUDIT("Tarix", "team_subtab_audit"),
    SETTINGS("Sozlamalar", "team_subtab_settings")
}

@Composable
internal fun LockedBusinessPermissionCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    CrispCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("business_locked_permission_card"),
        cornerRadius = 22.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(DokonColors.SubtleSurface)
                    .border(1.dp, DokonColors.CardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Ruxsat cheklangan",
                    tint = DokonColors.TextSecondary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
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

@Composable
internal fun PendingOwnerApprovalDealCard(
    deal: RealDeal,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier
) {
    CrispCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("owner_pending_deal_${deal.id}"),
        cornerRadius = 18.dp,
        borderColor = DokonColors.AmberBorder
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
                Surface(
                    shape = CircleShape,
                    color = DokonColors.AmberSoft,
                    border = BorderStroke(1.dp, DokonColors.AmberBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HourglassTop,
                            contentDescription = null,
                            tint = DokonColors.AmberDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Tasdiq kutilmoqda",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.AmberDark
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

            Text(
                text = deal.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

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
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${deal.quantityLeft} ${deal.unit}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = DokonColors.TextSecondary
                )
            }

            if (!deal.createdByLabel.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DokonColors.SubtleSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = DokonColors.TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = deal.createdByLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onApprove,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.QualityGreenDark,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("owner_approve_deal_${deal.id}")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tasdiqlash ✓",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onReject,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("owner_reject_deal_${deal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = DokonColors.DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Rad etish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.DangerRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OwnerTeamAndSettingsContent(
    managedStore: Store?,
    storeMembers: List<StoreMember>,
    storeAuditLogs: List<StoreAuditLog>,
    isFetchingTeamData: Boolean,
    isSavingTeamAction: Boolean,
    onRefreshTeamAndAudit: () -> Unit,
    onUpsertAdmin: (
        targetIdentifier: String,
        memberTitle: String,
        canPostDeals: Boolean,
        canManageReservations: Boolean,
        canReplyComplaints: Boolean,
        canViewAnalytics: Boolean,
        maxDiscountPercent: Int,
        dailyDealLimit: Int,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit,
    onRevokeAdmin: (targetUserId: String, deactivateRecentDeals24h: Boolean) -> Unit,
    onUpdateStoreContacts: (ownerPhone: String, ownerTelegramChatId: String?, onResult: (Boolean, String?) -> Unit) -> Unit,
    onTransferOwnership: (newOwnerIdentifier: String, keepOldOwnerAsAdmin: Boolean, onResult: (Boolean, String?) -> Unit) -> Unit
) {
    var selectedSubTab by remember { mutableStateOf(OwnerTeamSubTab.MEMBERS) }
    var editingAdmin by remember { mutableStateOf<StoreMember?>(null) }
    var showUpsertAdminSheet by remember { mutableStateOf(false) }
    var revokeTargetMember by remember { mutableStateOf<StoreMember?>(null) }
    var showTransferDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sub-tab switcher: Jamoa | Tarix | Sozlamalar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DokonColors.SubtleSurface)
                .border(1.dp, DokonColors.CardBorder, RoundedCornerShape(14.dp))
                .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OwnerTeamSubTab.entries.forEach { tab ->
                val selected = selectedSubTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (selected) DokonColors.CardSurface else Color.Transparent)
                        .clickable { selectedSubTab = tab }
                        .testTag(tab.tag),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.labelUz,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        color = if (selected) DokonColors.TextPrimary else DokonColors.TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        when (selectedSubTab) {
            OwnerTeamSubTab.MEMBERS -> {
                Button(
                    onClick = {
                        editingAdmin = null
                        showUpsertAdminSheet = true
                    },
                    enabled = !isSavingTeamAction,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.BrandRose,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("business_add_admin_button")
                ) {
                    Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Yangi admin qo'shish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                if (isFetchingTeamData && storeMembers.isEmpty()) {
                    CrispCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = DokonColors.JetBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Jamoa ro'yxati yuklanmoqda...",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                } else if (storeMembers.isEmpty()) {
                    CrispCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Hozircha qo'shimcha adminlar yo'q",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            Text(
                                text = "Kassir yoki menejeringizni email yoki telefon orqali admin qilib qo'shishingiz va huquqlarini cheklashingiz mumkin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                } else {
                    storeMembers.forEach { member ->
                        StoreMemberCard(
                            member = member,
                            isBusy = isSavingTeamAction,
                            onEdit = {
                                editingAdmin = member
                                showUpsertAdminSheet = true
                            },
                            onRevoke = { revokeTargetMember = member }
                        )
                    }
                }
            }

            OwnerTeamSubTab.AUDIT -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Harakatlar tarixi",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Kim, qachon, qanday o'zgarish qilgani",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                    Surface(
                        onClick = onRefreshTeamAndAudit,
                        shape = CircleShape,
                        color = DokonColors.CardSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("audit_refresh_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isFetchingTeamData) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = DokonColors.JetBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Tarixni yangilash",
                                    tint = DokonColors.JetBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                if (storeAuditLogs.isEmpty() && !isFetchingTeamData) {
                    CrispCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Hozircha harakatlar qayd etilmagan",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            Text(
                                text = "Admin qo'shish, chegirma joylash, tasdiqlash yoki sozlama o'zgarishlari shu yerda ko'rinadi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary
                            )
                        }
                    }
                } else {
                    storeAuditLogs.forEach { log ->
                        AuditLogItemCard(log = log)
                    }
                }
            }

            OwnerTeamSubTab.SETTINGS -> {
                StoreContactsSettingsCard(
                    initialPhone = managedStore?.ownerPhone?.ifBlank { managedStore.phone }.orEmpty(),
                    initialTelegramChatId = managedStore?.ownerTelegramChatId.orEmpty(),
                    isSaving = isSavingTeamAction,
                    onSave = onUpdateStoreContacts
                )

                TransferOwnershipDangerCard(
                    storeName = managedStore?.name.orEmpty(),
                    isSaving = isSavingTeamAction,
                    onStartTransfer = { showTransferDialog = true }
                )
            }
        }
    }

    if (showUpsertAdminSheet) {
        UpsertStoreAdminBottomSheet(
            editingMember = editingAdmin,
            isSaving = isSavingTeamAction,
            onDismiss = { if (!isSavingTeamAction) showUpsertAdminSheet = false },
            onSave = { identifier, title, canPost, canRes, canComp, canAnalytics, maxDisc, dailyLim, onResult ->
                onUpsertAdmin(
                    identifier,
                    title,
                    canPost,
                    canRes,
                    canComp,
                    canAnalytics,
                    maxDisc,
                    dailyLim
                ) { ok, err ->
                    onResult(ok, err)
                    if (ok) {
                        showUpsertAdminSheet = false
                    }
                }
            }
        )
    }

    revokeTargetMember?.let { member ->
        RevokeAdminConfirmDialog(
            member = member,
            isBusy = isSavingTeamAction,
            onDismiss = { if (!isSavingTeamAction) revokeTargetMember = null },
            onConfirm = { deactivateRecent24h ->
                val targetId = member.userId.ifBlank { member.id }
                revokeTargetMember = null
                if (targetId.isNotBlank()) {
                    onRevokeAdmin(targetId, deactivateRecent24h)
                }
            }
        )
    }

    if (showTransferDialog) {
        TransferOwnershipTwoStepDialog(
            storeName = managedStore?.name ?: "Do'kon",
            isSaving = isSavingTeamAction,
            onDismiss = { if (!isSavingTeamAction) showTransferDialog = false },
            onConfirmTransfer = { identifier, keepAsAdmin, onResult ->
                onTransferOwnership(identifier, keepAsAdmin) { ok, err ->
                    onResult(ok, err)
                    if (ok) {
                        showTransferDialog = false
                    }
                }
            }
        )
    }
}

@Composable
private fun StoreMemberCard(
    member: StoreMember,
    isBusy: Boolean,
    onEdit: () -> Unit,
    onRevoke: () -> Unit
) {
    CrispCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("team_member_card_${member.userId.ifBlank { member.id }}"),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (member.isOwner) DokonColors.JetBlack else DokonColors.SoftRoseTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (member.isOwner) Icons.Rounded.VerifiedUser else Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (member.isOwner) Color.White else DokonColors.BrandRose,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.displayName.ifBlank { member.memberTitle }.ifBlank { member.email.substringBefore("@") }.ifBlank { "Xodim" },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val sub = listOf(
                            member.memberTitle.takeIf { it.isNotBlank() && it != member.displayName },
                            member.phone.takeIf { it.isNotBlank() },
                            member.email.takeIf { it.isNotBlank() }
                        ).filterNotNull().joinToString(" · ")
                        if (sub.isNotBlank()) {
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (member.isOwner) DokonColors.QualityGreenSoft else DokonColors.SubtleSurface,
                    border = BorderStroke(
                        1.dp,
                        if (member.isOwner) DokonColors.QualityGreenBorder else DokonColors.CardBorder
                    )
                ) {
                    Text(
                        text = if (member.isOwner) "Ega" else "Admin",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (member.isOwner) DokonColors.QualityGreenDark else DokonColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (member.isAdmin) {
                // Permission chips
                val activePerms = buildList {
                    if (member.canPostDeals) add("Chegirma")
                    if (member.canManageReservations) add("Bandlov")
                    if (member.canReplyComplaints) add("Shikoyat")
                    if (member.canViewAnalytics) add("AI Radar")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (activePerms.isEmpty()) {
                        Text(
                            text = "Faol ruxsatlar berilmagan",
                            style = MaterialTheme.typography.labelSmall,
                            color = DokonColors.TextTertiary
                        )
                    } else {
                        activePerms.forEach { perm ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DokonColors.SubtleSurface,
                                border = BorderStroke(1.dp, DokonColors.CardBorder)
                            ) {
                                Text(
                                    text = perm,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = DokonColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Chegirma limiti: maks ${member.maxDiscountPercent}% · kuniga ${member.dailyDealLimit} ta e'lon",
                    style = MaterialTheme.typography.labelSmall,
                    color = DokonColors.TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("team_edit_admin_${member.userId.ifBlank { member.id }}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = DokonColors.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tahrirlash",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                    }

                    OutlinedButton(
                        onClick = onRevoke,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DokonColors.SoftRoseBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("team_revoke_admin_${member.userId.ifBlank { member.id }}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = DokonColors.DangerRed,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Chetlatish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.DangerRed
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditLogItemCard(log: StoreAuditLog) {
    val timeLabel = remember(log.createdAtEpochSec, log.createdAt) {
        formatAuditTimestamp(log.createdAtEpochSec, log.createdAt)
    }
    val actionTitle = remember(log.action) {
        humanizeAuditAction(log.action)
    }
    val isOwnerActor = log.actorRole.equals("owner", ignoreCase = true)

    CrispCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isOwnerActor) DokonColors.QualityGreenSoft else DokonColors.SoftRoseTint
                    ) {
                        Text(
                            text = if (isOwnerActor) "Ega" else "Admin",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isOwnerActor) DokonColors.QualityGreenDark else DokonColors.BrandRose,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = log.actorLabel.ifBlank { "Xodim" },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = DokonColors.TextTertiary
                )
            }

            Text(
                text = actionTitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = DokonColors.TextPrimary
            )

            if (log.details.isNotBlank()) {
                Text(
                    text = log.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StoreContactsSettingsCard(
    initialPhone: String,
    initialTelegramChatId: String,
    isSaving: Boolean,
    onSave: (ownerPhone: String, ownerTelegramChatId: String?, onResult: (Boolean, String?) -> Unit) -> Unit
) {
    var ownerPhone by remember(initialPhone) { mutableStateOf(initialPhone.ifBlank { "+998 " }) }
    var telegramChatId by remember(initialTelegramChatId) { mutableStateOf(initialTelegramChatId) }
    var feedbackErr by remember { mutableStateOf<String?>(null) }

    CrispCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Do'kon aloqa ma'lumotlari",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )
            Text(
                text = "Xaridor band qilganda bildirishnoma yuboriladigan telefon raqami va Telegram Chat ID",
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )

            OutlinedTextField(
                value = ownerPhone,
                onValueChange = {
                    ownerPhone = it
                    feedbackErr = null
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
                    .testTag("settings_owner_phone_input")
            )

            OutlinedTextField(
                value = telegramChatId,
                onValueChange = {
                    telegramChatId = it
                    feedbackErr = null
                },
                label = { Text("Telegram Chat ID (ixtiyoriy)") },
                placeholder = { Text("Masalan: 123456789") },
                leadingIcon = {
                    Icon(Icons.Rounded.Send, contentDescription = null, tint = DokonColors.TextSecondary)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_owner_tg_input")
            )

            feedbackErr?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = DokonColors.DangerRed
                )
            }

            Button(
                onClick = {
                    if (ownerPhone.filter { it.isDigit() }.length < 7) {
                        feedbackErr = "To'g'ri telefon raqamini kiriting."
                        return@Button
                    }
                    feedbackErr = null
                    onSave(ownerPhone, telegramChatId.takeIf { it.isNotBlank() }) { ok, err ->
                        if (!ok) feedbackErr = err ?: "Saqlab bo'lmadi."
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.JetBlack,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_save_contacts_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saqlanmoqda...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text(
                        text = "Aloqani saqlash",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun TransferOwnershipDangerCard(
    storeName: String,
    isSaving: Boolean,
    onStartTransfer: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = DokonColors.DangerRedSoft,
        border = BorderStroke(1.dp, DokonColors.DangerRedBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = DokonColors.DangerRed,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Egalikni boshqa kishiga o'tkazish",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.DangerRedDark
                )
            }

            Text(
                text = "${storeName.ifBlank { "Do'kon" }} boshqaruvini va to'liq egalik huquqini boshqa ro'yxatdan o'tgan foydalanuvchiga o'tkazing. Bu amal orqaga qaytmaydi.",
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )

            OutlinedButton(
                onClick = onStartTransfer,
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, DokonColors.DangerRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_transfer_ownership_button")
            ) {
                Text(
                    text = "Egalikni o'tkazish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.DangerRed
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UpsertStoreAdminBottomSheet(
    editingMember: StoreMember?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        targetIdentifier: String,
        memberTitle: String,
        canPostDeals: Boolean,
        canManageReservations: Boolean,
        canReplyComplaints: Boolean,
        canViewAnalytics: Boolean,
        maxDiscountPercent: Int,
        dailyDealLimit: Int,
        onResult: (Boolean, String?) -> Unit
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var identifier by remember(editingMember) {
        mutableStateOf(editingMember?.email?.ifBlank { editingMember.phone }.orEmpty())
    }
    var memberTitle by remember(editingMember) {
        mutableStateOf(editingMember?.memberTitle.orEmpty())
    }
    var canPostDeals by remember(editingMember) { mutableStateOf(editingMember?.canPostDeals ?: true) }
    var canManageReservations by remember(editingMember) { mutableStateOf(editingMember?.canManageReservations ?: true) }
    var canReplyComplaints by remember(editingMember) { mutableStateOf(editingMember?.canReplyComplaints ?: false) }
    var canViewAnalytics by remember(editingMember) { mutableStateOf(editingMember?.canViewAnalytics ?: false) }
    var maxDiscountPercent by remember(editingMember) { mutableIntStateOf(editingMember?.maxDiscountPercent ?: 30) }
    var dailyDealLimit by remember(editingMember) { mutableIntStateOf(editingMember?.dailyDealLimit ?: 5) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                text = if (editingMember == null) "Yangi admin qo'shish" else "Admin huquqlarini tahrirlash",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )

            OutlinedTextField(
                value = identifier,
                onValueChange = {
                    identifier = it
                    errorMsg = null
                },
                label = { Text("Email yoki telefon raqami") },
                placeholder = { Text("admin@example.com yoki +998901234567") },
                enabled = editingMember == null || identifier.isBlank(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_sheet_identifier_input")
            )

            OutlinedTextField(
                value = memberTitle,
                onValueChange = { memberTitle = it },
                label = { Text("Lavozimi / unvoni (ixtiyoriy)") },
                placeholder = { Text("Masalan: Kassir, Sotuv menejeri") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_sheet_title_input")
            )

            Text(
                text = "Ruxsatlar",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DokonColors.SubtleSurface,
                border = BorderStroke(1.dp, DokonColors.CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    PermissionSwitchRow(
                        title = "Chegirma joylash",
                        subtitle = "Yangi chegirmalar kiritish va to'xtatish",
                        checked = canPostDeals,
                        onCheckedChange = { canPostDeals = it },
                        tag = "admin_perm_deals"
                    )
                    PermissionSwitchRow(
                        title = "Bandlovlarni boshqarish",
                        subtitle = "DT-kodlarni topshirildi yoki bekor qilish",
                        checked = canManageReservations,
                        onCheckedChange = { canManageReservations = it },
                        tag = "admin_perm_reservations"
                    )
                    PermissionSwitchRow(
                        title = "Shikoyatlarga javob berish",
                        subtitle = "Xaridor murojaatlari bilan ishlash",
                        checked = canReplyComplaints,
                        onCheckedChange = { canReplyComplaints = it },
                        tag = "admin_perm_complaints"
                    )
                    PermissionSwitchRow(
                        title = "AI Radar va statistika",
                        subtitle = "Talab tahlili va narx tavsiyalarini ko'rish",
                        checked = canViewAnalytics,
                        onCheckedChange = { canViewAnalytics = it },
                        tag = "admin_perm_analytics"
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Maksimal chegirma foizi",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = "Bundan katta chegirma do'kon egasining tasdig'iga tushadi",
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(15, 30, 50, 70).forEach { pct ->
                        val picked = maxDiscountPercent == pct
                        Surface(
                            onClick = { maxDiscountPercent = pct },
                            shape = CircleShape,
                            color = if (picked) DokonColors.JetBlack else DokonColors.SubtleSurface,
                            border = BorderStroke(1.dp, if (picked) DokonColors.JetBlack else DokonColors.CardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("admin_max_discount_$pct")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (picked) Color.White else DokonColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Kunlik e'lon limiti",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(3, 5, 10, 20).forEach { lim ->
                        val picked = dailyDealLimit == lim
                        Surface(
                            onClick = { dailyDealLimit = lim },
                            shape = CircleShape,
                            color = if (picked) DokonColors.BrandRose else DokonColors.SubtleSurface,
                            border = BorderStroke(1.dp, if (picked) DokonColors.BrandRose else DokonColors.CardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("admin_daily_limit_$lim")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$lim ta",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (picked) Color.White else DokonColors.TextSecondary
                                )
                            }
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
                    val cleanId = identifier.trim()
                    if (cleanId.length < 4) {
                        errorMsg = "Admin email yoki telefon raqamini kiriting."
                        return@Button
                    }
                    errorMsg = null
                    onSave(
                        cleanId,
                        memberTitle.trim(),
                        canPostDeals,
                        canManageReservations,
                        canReplyComplaints,
                        canViewAnalytics,
                        maxDiscountPercent,
                        dailyDealLimit
                    ) { ok, err ->
                        if (!ok) errorMsg = err ?: "Adminni saqlab bo'lmadi."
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
                    .testTag("admin_sheet_save_button")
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
                        text = if (editingMember == null) "Adminni qo'shish" else "O'zgarishlarni saqlash",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = DokonColors.TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DokonColors.BrandRose
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun RevokeAdminConfirmDialog(
    member: StoreMember,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (deactivateRecentDeals24h: Boolean) -> Unit
) {
    var deactivateRecent24h by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DokonColors.CardSurface,
        title = {
            Text(
                text = "Adminni chetlatish",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = DokonColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${member.displayName.ifBlank { member.email.ifBlank { "Bu admin" } }} darhol do'kon boshqaruvidan chiqariladi.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DokonColors.TextSecondary
                )
                Surface(
                    onClick = { deactivateRecent24h = !deactivateRecent24h },
                    shape = RoundedCornerShape(12.dp),
                    color = DokonColors.SubtleSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = deactivateRecent24h,
                            onCheckedChange = { deactivateRecent24h = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = DokonColors.BrandRose,
                                checkmarkColor = Color.White
                            ),
                            modifier = Modifier.testTag("revoke_deactivate_24h_checkbox")
                        )
                        Text(
                            text = "Oxirgi 24 soatdagi e'lonlarini ham to'xtatish",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = DokonColors.TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(deactivateRecent24h) },
                enabled = !isBusy,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DokonColors.DangerRed,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("revoke_admin_confirm_button")
            ) {
                Text(
                    text = "Chetlatish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy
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

@Composable
private fun TransferOwnershipTwoStepDialog(
    storeName: String,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onConfirmTransfer: (newOwnerIdentifier: String, keepOldOwnerAsAdmin: Boolean, onResult: (Boolean, String?) -> Unit) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var newOwnerIdentifier by remember { mutableStateOf("") }
    var keepOldOwnerAsAdmin by remember { mutableStateOf(true) }
    var confirmWord by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DokonColors.CardSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = DokonColors.DangerRed,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (step == 1) "Egalikni o'tkazish (1/2)" else "Qat'iy tasdiqlash (2/2)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (step == 1) {
                    Text(
                        text = "$storeName do'konining yangi egasini email yoki telefon raqami orqali kiriting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                    OutlinedTextField(
                        value = newOwnerIdentifier,
                        onValueChange = {
                            newOwnerIdentifier = it
                            errorMsg = null
                        },
                        label = { Text("Yangi ega email yoki telefoni") },
                        placeholder = { Text("yangi@example.com yoki +998901234567") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transfer_owner_identifier_input")
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DokonColors.SubtleSurface,
                        border = BorderStroke(1.dp, DokonColors.CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { keepOldOwnerAsAdmin = !keepOldOwnerAsAdmin }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "Men do'konda Admin bo'lib qolay",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DokonColors.TextPrimary
                                )
                                Text(
                                    text = if (keepOldOwnerAsAdmin) "Admin sifatida ishlashda davom etasiz" else "Boshqaruvdan to'liq chiqasiz",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DokonColors.TextSecondary
                                )
                            }
                            Switch(
                                checked = keepOldOwnerAsAdmin,
                                onCheckedChange = { keepOldOwnerAsAdmin = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = DokonColors.BrandRose
                                ),
                                modifier = Modifier.testTag("transfer_keep_admin_switch")
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DokonColors.DangerRedSoft,
                        border = BorderStroke(1.dp, DokonColors.DangerRedBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Diqqat! Bu amal darhol kuchga kiradi:",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = DokonColors.DangerRedDark
                            )
                            Text(
                                text = "• Yangi ega: ${newOwnerIdentifier.trim()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextPrimary
                            )
                            Text(
                                text = if (keepOldOwnerAsAdmin) {
                                    "• Sizning holatingiz: Admin bo'lib qolasiz"
                                } else {
                                    "• Sizning holatingiz: Do'kon boshqaruvidan chiqasiz"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = DokonColors.TextPrimary
                            )
                        }
                    }

                    Text(
                        text = "Tasdiqlash uchun pastga O'TKAZISH so'zini yozing:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.TextPrimary
                    )

                    OutlinedTextField(
                        value = confirmWord,
                        onValueChange = {
                            confirmWord = it
                            errorMsg = null
                        },
                        placeholder = { Text("O'TKAZISH") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("transfer_confirm_word_input")
                    )
                }

                errorMsg?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = DokonColors.DangerRed
                    )
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = {
                        if (newOwnerIdentifier.trim().length < 4) {
                            errorMsg = "Yangi eganing email yoki telefon raqamini kiriting."
                        } else {
                            errorMsg = null
                            step = 2
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.JetBlack,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("transfer_step1_next_button")
                ) {
                    Text(
                        text = "Davom etish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                val wordMatches = confirmWord.trim().equals("O'TKAZISH", ignoreCase = true) ||
                    confirmWord.trim().equals("OTKAZISH", ignoreCase = true)
                Button(
                    onClick = {
                        if (!wordMatches) {
                            errorMsg = "Tasdiqlash uchun O'TKAZISH so'zini to'g'ri yozing."
                            return@Button
                        }
                        errorMsg = null
                        onConfirmTransfer(newOwnerIdentifier.trim(), keepOldOwnerAsAdmin) { ok, err ->
                            if (!ok) errorMsg = err ?: "Egalikni o'tkazib bo'lmadi."
                        }
                    },
                    enabled = !isSaving && wordMatches,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DokonColors.DangerRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("transfer_step2_confirm_button")
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("O'tkazilmoqda...")
                    } else {
                        Text(
                            text = "Egalikni o'tkazish",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (step == 2 && !isSaving) {
                        step = 1
                        errorMsg = null
                    } else {
                        onDismiss()
                    }
                },
                enabled = !isSaving
            ) {
                Text(
                    text = if (step == 2) "Orqaga" else "Bekor qilish",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = DokonColors.TextSecondary
                )
            }
        }
    )
}

private fun formatAuditTimestamp(epochSec: Long?, rawIso: String?): String {
    if (epochSec != null && epochSec > 0L) {
        return runCatching {
            SimpleDateFormat("dd.MM · HH:mm", Locale.getDefault()).format(Date(epochSec * 1000L))
        }.getOrDefault("")
    }
    return rawIso?.trim()?.take(16)?.replace("T", " · ").orEmpty()
}

private fun humanizeAuditAction(raw: String): String {
    val key = raw.trim().lowercase()
    return when {
        key.contains("upsert_admin") || key.contains("add_admin") -> "Admin qo'shildi / huquqlari yangilandi"
        key.contains("revoke_admin") || key.contains("remove_admin") -> "Admin chetlatildi"
        key.contains("transfer_owner") -> "Do'kon egaligi o'tkazildi"
        key.contains("update_contact") -> "Do'kon aloqa ma'lumotlari yangilandi"
        key.contains("approve_deal") -> "Kutilayotgan chegirma tasdiqlandi"
        key.contains("reject_deal") -> "Kutilayotgan chegirma rad etildi"
        key.contains("create_deal") || key.contains("deal_created") -> "Yangi chegirma joylandi"
        key.contains("deactivate_deal") || key.contains("stop_deal") -> "Chegirma to'xtatildi"
        key.contains("reservation") -> "Bandlov holati yangilandi"
        raw.isNotBlank() -> raw.replace('_', ' ').replaceFirstChar { it.uppercase() }
        else -> "Tizim amali"
    }
}
