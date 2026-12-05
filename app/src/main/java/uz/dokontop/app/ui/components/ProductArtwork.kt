package uz.dokontop.app.ui.components

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import uz.dokontop.app.ui.theme.DokonColors
import java.io.File

enum class ProductVisualType {
    OIL,
    MILK,
    ENERGY_DRINK,
    SUGAR,
    MEAT,
    EGGS,
    BREAD,
    PASTA,
    SWEETS,
    TEA,
    BUTTER,
    APPLES
}

data class ProductPalette(
    @DrawableRes val drawableRes: Int,
    val gradientStart: Color,
    val gradientEnd: Color,
    val borderTint: Color
)

fun productPalette(visualType: ProductVisualType): ProductPalette = when (visualType) {
    ProductVisualType.OIL -> ProductPalette(
        drawableRes = R.drawable.ic_prod_oil,
        gradientStart = Color(0xFFFFFBEB),
        gradientEnd = Color(0xFFFEF3C7),
        borderTint = Color(0xFFFDE68A)
    )
    ProductVisualType.MILK -> ProductPalette(
        drawableRes = R.drawable.ic_prod_milk,
        gradientStart = Color(0xFFF0F9FF),
        gradientEnd = Color(0xFFDBEAFE),
        borderTint = Color(0xFFBFDBFE)
    )
    ProductVisualType.ENERGY_DRINK -> ProductPalette(
        drawableRes = R.drawable.ic_prod_drink,
        gradientStart = Color(0xFFF4F4F5),
        gradientEnd = Color(0xFFE4E4E7),
        borderTint = Color(0xFFD4D4D8)
    )
    ProductVisualType.SUGAR -> ProductPalette(
        drawableRes = R.drawable.ic_prod_sugar,
        gradientStart = Color(0xFFECFDF5),
        gradientEnd = Color(0xFFD1FAE5),
        borderTint = Color(0xFFA7F3D0)
    )
    ProductVisualType.MEAT -> ProductPalette(
        drawableRes = R.drawable.ic_prod_meat,
        gradientStart = Color(0xFFFFF1F2),
        gradientEnd = Color(0xFFFFE4E6),
        borderTint = Color(0xFFFECDD3)
    )
    ProductVisualType.EGGS -> ProductPalette(
        drawableRes = R.drawable.ic_prod_eggs,
        gradientStart = Color(0xFFFFF7ED),
        gradientEnd = Color(0xFFFFEDD5),
        borderTint = Color(0xFFFED7AA)
    )
    ProductVisualType.BREAD -> ProductPalette(
        drawableRes = R.drawable.ic_prod_bread,
        gradientStart = Color(0xFFFFFBEB),
        gradientEnd = Color(0xFFFDE68A).copy(alpha = 0.55f),
        borderTint = Color(0xFFFCD34D).copy(alpha = 0.7f)
    )
    ProductVisualType.PASTA -> ProductPalette(
        drawableRes = R.drawable.ic_prod_pasta,
        gradientStart = Color(0xFFFEFCE8),
        gradientEnd = Color(0xFFFEF08A).copy(alpha = 0.65f),
        borderTint = Color(0xFFFDE047).copy(alpha = 0.7f)
    )
    ProductVisualType.SWEETS -> ProductPalette(
        drawableRes = R.drawable.ic_prod_sweets,
        gradientStart = Color(0xFFFDF2F8),
        gradientEnd = Color(0xFFFCE7F3),
        borderTint = Color(0xFFFBCFE8)
    )
    ProductVisualType.TEA -> ProductPalette(
        drawableRes = R.drawable.ic_prod_tea,
        gradientStart = Color(0xFFECFDF5),
        gradientEnd = Color(0xFFD1FAE5),
        borderTint = Color(0xFFA7F3D0)
    )
    ProductVisualType.BUTTER -> ProductPalette(
        drawableRes = R.drawable.ic_prod_butter,
        gradientStart = Color(0xFFFEFCE8),
        gradientEnd = Color(0xFFFEF3C7),
        borderTint = Color(0xFFFDE68A)
    )
    ProductVisualType.APPLES -> ProductPalette(
        drawableRes = R.drawable.ic_prod_apples,
        gradientStart = Color(0xFFFFF1F2),
        gradientEnd = Color(0xFFFFE4E6),
        borderTint = Color(0xFFFECDD3)
    )
}

@Composable
fun rememberCapturedBitmap(photoPath: String?): ImageBitmap? {
    return remember(photoPath) {
        if (photoPath.isNullOrBlank()) return@remember null
        try {
            val file = File(photoPath)
            if (!file.exists() || file.length() == 0L) return@remember null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 2
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun ProductThumbnail(
    visualType: ProductVisualType,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp,
    cornerRadius: Dp = 14.dp,
    transparentBackground: Boolean = false
) {
    val palette = remember(visualType) { productPalette(visualType) }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .then(
                if (transparentBackground) {
                    Modifier
                } else {
                    Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(palette.gradientStart, palette.gradientEnd)
                            )
                        )
                        .border(1.dp, palette.borderTint.copy(alpha = 0.85f), shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = palette.drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (transparentBackground) size * 0.04f else size * 0.10f)
        )
    }
}

@Composable
fun ProofPhotoCard(
    visualType: ProductVisualType,
    label: String,
    isAfter: Boolean,
    modifier: Modifier = Modifier,
    photoPath: String? = null,
    size: Dp = 86.dp,
    onClick: (() -> Unit)? = null
) {
    val borderTint = if (isAfter) DokonColors.QualityGreenBorder else DokonColors.DangerRedBorder
    val frameBg = if (isAfter) DokonColors.QualityGreenSoft else DokonColors.DangerRedSoft
    val capturedBitmap = rememberCapturedBitmap(photoPath)
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(frameBg)
            .border(1.dp, borderTint, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (capturedBitmap != null) {
            Image(
                bitmap = capturedBitmap,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                ProductThumbnail(
                    visualType = visualType,
                    size = (size.value * 0.62f).dp,
                    cornerRadius = 10.dp
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    if (isAfter) DokonColors.QualityGreenDark.copy(alpha = 0.90f)
                    else DokonColors.JetBlack.copy(alpha = 0.82f)
                )
                .padding(vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
