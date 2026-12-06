package uz.dokontop.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.util.Locale
import kotlin.math.abs

object DokonColors {
    // Canvas & Surfaces
    val CanvasBackground = Color(0xFFF4F4F5)
    val CardSurface = Color(0xFFFFFFFF)
    val CardBorder = Color(0xFFE4E4E7)
    val SubtleSurface = Color(0xFFF4F4F5)

    // Primary Brand — Rose / Coral / Jet Black
    val BrandRose = Color(0xFFE11D48)
    val SoftCoral = Color(0xFFFB7185)
    val SoftRoseTint = Color(0xFFFFF1F2)
    val SoftRoseBorder = Color(0xFFFECDD3)

    val JetBlack = Color(0xFF18181B)
    val CharcoalElevated = Color(0xFF27272A)

    // Typography
    val TextPrimary = Color(0xFF18181B)
    val TextSecondary = Color(0xFF71717A)
    val TextTertiary = Color(0xFFA1A1AA)

    // Semantic Statuses (Distinct from Brand #E11D48)
    val QualityGreen = Color(0xFF10B981)
    val QualityGreenSoft = Color(0xFFECFDF5)
    val QualityGreenBorder = Color(0xFFA7F3D0)
    val QualityGreenDark = Color(0xFF059669)

    val WarningAmber = Color(0xFFF59E0B)
    val WarningAmberSoft = Color(0xFFFFFBEB)
    val WarningAmberBorder = Color(0xFFFDE68A)
    val WarningAmberDark = Color(0xFFB45309)

    val AmberSoft = WarningAmberSoft
    val AmberBorder = WarningAmberBorder
    val AmberDark = WarningAmberDark
    val Divider = CardBorder

    val DangerRed = Color(0xFF991B1B)
    val DangerRedSoft = Color(0xFFFEF2F2)
    val DangerRedBorder = Color(0xFFFECACA)
    val DangerRedDark = Color(0xFF991B1B)
}

val TabularTextStyle = TextStyle(fontFeatureSettings = "tnum")

val PlusJakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val DokonTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum"
    ),
    titleSmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    )
)

val DokonShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private val DokonLightColorScheme = lightColorScheme(
    primary = DokonColors.BrandRose,
    onPrimary = Color.White,
    primaryContainer = DokonColors.SoftRoseTint,
    onPrimaryContainer = DokonColors.BrandRose,
    secondary = DokonColors.JetBlack,
    onSecondary = Color.White,
    secondaryContainer = DokonColors.SubtleSurface,
    onSecondaryContainer = DokonColors.JetBlack,
    tertiary = DokonColors.QualityGreen,
    onTertiary = Color.White,
    background = DokonColors.CanvasBackground,
    onBackground = DokonColors.TextPrimary,
    surface = DokonColors.CardSurface,
    onSurface = DokonColors.TextPrimary,
    surfaceVariant = DokonColors.SubtleSurface,
    onSurfaceVariant = DokonColors.TextSecondary,
    outline = DokonColors.CardBorder,
    error = DokonColors.DangerRed,
    onError = Color.White
)

@Composable
fun DokonTopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DokonLightColorScheme,
        typography = DokonTypography,
        shapes = DokonShapes,
        content = content
    )
}

/** Formats integer UZS amounts with Uzbek space thousands separator: 18 200 so'm */
fun formatSom(amount: Int, includeUnit: Boolean = true): String {
    val sign = if (amount < 0) "-" else ""
    val digits = abs(amount).toString()
    val grouped = buildString {
        digits.forEachIndexed { index, ch ->
            if (index > 0 && (digits.length - index) % 3 == 0) append(' ')
            append(ch)
        }
    }
    return if (includeUnit) "$sign$grouped so'm" else "$sign$grouped"
}

/** Compact format for map markers: 152 400 -> "152k" */
fun formatShortSom(amount: Int): String {
    return if (amount >= 1_000_000) {
        String.format(Locale.US, "%.1fM", amount / 1_000_000.0)
    } else if (amount >= 1_000) {
        "${amount / 1_000}k"
    } else {
        "$amount"
    }
}

/** Formats meters to "320 m" or "1.4 km" */
fun formatDistance(meters: Int): String {
    return if (meters < 1000) {
        "$meters m"
    } else {
        String.format(Locale.US, "%.1f km", meters / 1000.0)
    }
}

/** Formats remaining seconds as HH:MM:SS */
fun formatCountdown(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val h = safe / 3600
    val m = (safe % 3600) / 60
    val s = safe % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

fun formatRating(rating: Double): String = String.format(Locale.US, "%.1f", rating)
