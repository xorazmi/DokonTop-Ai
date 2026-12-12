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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import uz.dokontop.app.data.RealDealReservation
import uz.dokontop.app.data.UserProfile
import uz.dokontop.app.data.formatCountdownHms
import uz.dokontop.app.ui.components.CrispCard
import uz.dokontop.app.ui.components.SegmentedPillSwitch
import uz.dokontop.app.ui.theme.DokonColors
import uz.dokontop.app.ui.theme.formatSom

@Composable
fun RealProfileScreen(
    authProfile: UserProfile?,
    isAuthLoading: Boolean,
    isUpdatingRole: Boolean,
    buyerReservations: List<RealDealReservation>,
    isFetchingBuyerReservations: Boolean,
    nowEpochSec: Long,
    onSignIn: (email: String, password: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onSignUp: (
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: String,
        onResult: (Boolean, Boolean, String?) -> Unit
    ) -> Unit,
    onSwitchRole: (String) -> Unit,
    onRefreshReservations: () -> Unit,
    onCompleteBuyerReservation: (RealDealReservation) -> Unit,
    onOpenBusinessTab: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(authProfile?.userId, authProfile?.phone) {
        if (authProfile != null) {
            onRefreshReservations()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DokonColors.CanvasBackground)
    ) {
        if (authProfile == null) {
            AuthEntryView(
                isAuthLoading = isAuthLoading,
                onSignIn = onSignIn,
                onSignUp = onSignUp
            )
        } else {
            AuthenticatedProfileView(
                profile = authProfile,
                isUpdatingRole = isUpdatingRole,
                buyerReservations = buyerReservations,
                isFetchingReservations = isFetchingBuyerReservations,
                nowEpochSec = nowEpochSec,
                onSwitchRole = onSwitchRole,
                onRefreshReservations = onRefreshReservations,
                onCompleteBuyerReservation = onCompleteBuyerReservation,
                onOpenBusinessTab = onOpenBusinessTab,
                onSignOut = onSignOut
            )
        }
    }
}

@Composable
private fun AuthEntryView(
    isAuthLoading: Boolean,
    onSignIn: (email: String, password: String, onResult: (Boolean, String?) -> Unit) -> Unit,
    onSignUp: (
        fullName: String,
        phone: String,
        email: String,
        password: String,
        role: String,
        onResult: (Boolean, Boolean, String?) -> Unit
    ) -> Unit
) {
    var modeIndex by remember { mutableIntStateOf(0) } // 0 = Kirish, 1 = Ro'yxatdan o'tish
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+998 ") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("buyer") }
    var feedbackError by remember { mutableStateOf<String?>(null) }
    var feedbackInfo by remember { mutableStateOf<String?>(null) }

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
                    text = "Profil",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DokonColors.TextPrimary
                )
                Text(
                    text = if (modeIndex == 0) {
                        "Bandlovlar va biznes boshqaruvi uchun tizimga kiring"
                    } else {
                        "Xaridor yoki do'kon egasi sifatida ro'yxatdan o'ting"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary
                )
            }
        }

        item {
            SegmentedPillSwitch(
                firstLabel = "Kirish",
                secondLabel = "Ro'yxatdan o'tish",
                selectedIndex = modeIndex,
                onSelect = {
                    modeIndex = it
                    feedbackError = null
                    feedbackInfo = null
                },
                firstTag = "auth_mode_signin",
                secondTag = "auth_mode_signup"
            )
        }

        item {
            CrispCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (modeIndex == 1) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                feedbackError = null
                            },
                            label = { Text("Ism-familiya") },
                            placeholder = { Text("Masalan: Sardor Karimov") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null, tint = DokonColors.TextSecondary)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_fullname_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                feedbackError = null
                            },
                            label = { Text("Telefon raqami") },
                            placeholder = { Text("+998 90 123 45 67") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Phone, contentDescription = null, tint = DokonColors.TextSecondary)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_phone_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            feedbackError = null
                        },
                        label = { Text("Email") },
                        placeholder = { Text("name@example.com") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Email, contentDescription = null, tint = DokonColors.TextSecondary)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            feedbackError = null
                        },
                        label = { Text("Parol") },
                        placeholder = { Text("Kamida 6 ta belgi") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = DokonColors.TextSecondary)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("auth_toggle_password_visibility")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Parolni yashirish" else "Parolni ko'rsatish",
                                    tint = DokonColors.TextSecondary
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (modeIndex == 1) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hisob turini tanlang",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RoleOptionCard(
                                title = "Xaridor",
                                subtitle = "Chegirma band qilish",
                                icon = Icons.Rounded.ShoppingBag,
                                selected = selectedRole == "buyer",
                                onClick = { selectedRole = "buyer" },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auth_role_buyer")
                            )
                            RoleOptionCard(
                                title = "Do'kon egasi",
                                subtitle = "Biznes kabinet",
                                icon = Icons.Rounded.Storefront,
                                selected = selectedRole == "seller",
                                onClick = { selectedRole = "seller" },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("auth_role_seller")
                            )
                        }
                    }

                    feedbackError?.let { err ->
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

                    feedbackInfo?.let { info ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DokonColors.QualityGreenSoft,
                            border = BorderStroke(1.dp, DokonColors.QualityGreenBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = info,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = DokonColors.QualityGreenDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            feedbackError = null
                            feedbackInfo = null
                            if (modeIndex == 0) {
                                onSignIn(email, password) { success, msg ->
                                    if (!success) {
                                        feedbackError = msg ?: "Tizimga kirishda xatolik."
                                    }
                                }
                            } else {
                                onSignUp(fullName, phone, email, password, selectedRole) { success, needsEmailConfirm, msg ->
                                    if (!success) {
                                        feedbackError = msg ?: "Ro'yxatdan o'tishda xatolik."
                                    } else if (needsEmailConfirm) {
                                        feedbackInfo = msg ?: "Email manzilingizni tasdiqlab, tizimga kiring."
                                        modeIndex = 0
                                    }
                                }
                            }
                        },
                        enabled = !isAuthLoading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.JetBlack,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (isAuthLoading) {
                            CircularProgressIndicator(
                                strokeWidth = 2.2.dp,
                                color = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (modeIndex == 0) "Kirilmoqda..." else "Yaratilmoqda...",
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Text(
                                text = if (modeIndex == 0) "Tizimga kirish" else "Ro'yxatdan o'tish",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedProfileView(
    profile: UserProfile,
    isUpdatingRole: Boolean,
    buyerReservations: List<RealDealReservation>,
    isFetchingReservations: Boolean,
    nowEpochSec: Long,
    onSwitchRole: (String) -> Unit,
    onRefreshReservations: () -> Unit,
    onCompleteBuyerReservation: (RealDealReservation) -> Unit,
    onOpenBusinessTab: () -> Unit,
    onSignOut: () -> Unit
) {
    val activeReservations = remember(buyerReservations, nowEpochSec) {
        buyerReservations.filter { it.isActivePending(nowEpochSec) }
    }
    val closedOrExpiredReservations = remember(buyerReservations, nowEpochSec) {
        buyerReservations.filterNot { it.isActivePending(nowEpochSec) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Profil",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = if (profile.isSeller) "Do'kon egasi hisobi" else "Xaridor hisobi",
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Chiqish",
                        tint = DokonColors.DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Chiqish",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = DokonColors.DangerRed
                    )
                }
            }
        }

        // User Identity & Role Switch Card
        item {
            CrispCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(if (profile.isSeller) DokonColors.BrandRose else DokonColors.JetBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.initials,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.fullName.ifBlank { profile.email.substringBefore("@") },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (profile.phone.isNotBlank()) {
                                Text(
                                    text = profile.phone,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = DokonColors.TextSecondary
                                )
                            }
                            if (profile.email.isNotBlank()) {
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DokonColors.TextTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hisob roli",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = DokonColors.TextPrimary
                            )
                            if (isUpdatingRole) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = DokonColors.BrandRose,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RoleOptionCard(
                                title = "Xaridor",
                                subtitle = "Chegirma va xarita",
                                icon = Icons.Rounded.ShoppingBag,
                                selected = !profile.isSeller,
                                enabled = !isUpdatingRole,
                                onClick = { if (profile.isSeller) onSwitchRole("buyer") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_switch_buyer")
                            )
                            RoleOptionCard(
                                title = "Do'kon egasi",
                                subtitle = "Biznes kabinet",
                                icon = Icons.Rounded.Storefront,
                                selected = profile.isSeller,
                                enabled = !isUpdatingRole,
                                onClick = { if (!profile.isSeller) onSwitchRole("seller") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_switch_seller")
                            )
                        }
                    }

                    if (profile.isSeller) {
                        Button(
                            onClick = onOpenBusinessTab,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DokonColors.BrandRose,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_open_business_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Biznes kabinetga o'tish",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Buyer Reservations Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mening bandlovlarim",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DokonColors.TextPrimary
                    )
                    Text(
                        text = if (buyerReservations.isNotEmpty()) {
                            "${activeReservations.size} ta faol · jami ${buyerReservations.size} ta bandlov"
                        } else {
                            "Telefon raqamingiz bo'yicha DT-kodlar"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = DokonColors.TextSecondary
                    )
                }
                Surface(
                    onClick = onRefreshReservations,
                    shape = CircleShape,
                    color = DokonColors.CardSurface,
                    border = BorderStroke(1.dp, DokonColors.CardBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("profile_refresh_reservations_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isFetchingReservations) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = DokonColors.JetBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Bandlovlarni yangilash",
                                tint = DokonColors.JetBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        if (buyerReservations.isEmpty() && !isFetchingReservations) {
            item {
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
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = null,
                                tint = DokonColors.TextSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "Hozircha bandlovlaringiz yo'q",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.TextPrimary
                        )
                        Text(
                            text = "Chegirmalar bo'limidan mahsulot band qilganingizda DT-kod shu yerda saqlanadi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DokonColors.TextSecondary
                        )
                    }
                }
            }
        } else {
            if (activeReservations.isNotEmpty()) {
                items(activeReservations, key = { "active_${it.id.ifBlank { it.reservationCode }}" }) { res ->
                    BuyerReservationCard(
                        reservation = res,
                        nowEpochSec = nowEpochSec,
                        onMarkReceived = { onCompleteBuyerReservation(res) }
                    )
                }
            }

            if (closedOrExpiredReservations.isNotEmpty()) {
                item {
                    Text(
                        text = "Yakunlangan va muddati tugagan (${closedOrExpiredReservations.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = DokonColors.TextSecondary,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                    )
                }
                items(closedOrExpiredReservations, key = { "closed_${it.id.ifBlank { it.reservationCode }}" }) { res ->
                    BuyerReservationCard(
                        reservation = res,
                        nowEpochSec = nowEpochSec,
                        onMarkReceived = { onCompleteBuyerReservation(res) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val bgColor = if (selected) DokonColors.SoftRoseTint else DokonColors.SubtleSurface
    val borderColor = if (selected) DokonColors.BrandRose else DokonColors.CardBorder
    val iconColor = if (selected) DokonColors.BrandRose else DokonColors.TextSecondary

    Surface(
        onClick = { if (enabled) onClick() },
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = modifier.height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Tanlangan",
                        tint = DokonColors.BrandRose,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = DokonColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BuyerReservationCard(
    reservation: RealDealReservation,
    nowEpochSec: Long,
    onMarkReceived: () -> Unit
) {
    val effectiveStatus = reservation.effectiveStatus(nowEpochSec)
    val isActivePending = effectiveStatus == "pending"
    val remainingSec = reservation.remainingValiditySeconds(nowEpochSec)
    val (statusLabel, statusBg, statusFg) = when (effectiveStatus) {
        "completed" -> Triple("Topshirildi ✓", DokonColors.QualityGreenSoft, DokonColors.QualityGreenDark)
        "cancelled" -> Triple("Bekor qilindi", DokonColors.DangerRedSoft, DokonColors.DangerRed)
        "expired" -> Triple("Muddati tugagan", DokonColors.SubtleSurface, DokonColors.TextSecondary)
        else -> Triple("Kutilmoqda", DokonColors.WarningAmberSoft, DokonColors.WarningAmberDark)
    }

    CrispCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        borderColor = if (isActivePending) DokonColors.CardBorder else DokonColors.CardBorder.copy(alpha = 0.7f)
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
                    shape = RoundedCornerShape(10.dp),
                    color = if (isActivePending) DokonColors.JetBlack else DokonColors.TextSecondary
                ) {
                    Text(
                        text = reservation.reservationCode,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = statusBg
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = reservation.dealTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = DokonColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reservation.storeName.ifBlank { "Do'kon" },
                    style = MaterialTheme.typography.bodySmall,
                    color = DokonColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${reservation.quantity} ta · ${formatSom(reservation.totalPriceUzs)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = DokonColors.TextPrimary
                )
            }

            if (isActivePending) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DokonColors.WarningAmberSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = DokonColors.WarningAmberDark,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Amal qilish vaqti: ${formatCountdownHms(remainingSec)} qoldi",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DokonColors.WarningAmberDark
                        )
                    }
                }

                if (reservation.id.isNotBlank()) {
                    Button(
                        onClick = onMarkReceived,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DokonColors.QualityGreenDark,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_complete_res_${reservation.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mahsulotni oldim ✓",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
