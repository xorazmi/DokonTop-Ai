package uz.dokontop.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.dokontop.app.ui.theme.DokonColors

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

@Composable
fun ProductThumbnail(
    visualType: ProductVisualType,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp,
    cornerRadius: Dp = 14.dp,
    transparentBackground: Boolean = false
) {
    val bgTint = if (transparentBackground) {
        Color.Transparent
    } else {
        when (visualType) {
            ProductVisualType.OIL -> Color(0xFFFFFBEB)
            ProductVisualType.MILK -> Color(0xFFEFF6FF)
            ProductVisualType.ENERGY_DRINK -> Color(0xFFF4F4F5)
            ProductVisualType.SUGAR -> Color(0xFFFAFAFA)
            ProductVisualType.MEAT -> Color(0xFFFFF1F2)
            ProductVisualType.EGGS -> Color(0xFFFFF7ED)
            ProductVisualType.BREAD -> Color(0xFFFEF3C7)
            ProductVisualType.PASTA -> Color(0xFFFEF9C3)
            ProductVisualType.SWEETS -> Color(0xFFFDF2F8)
            ProductVisualType.TEA -> Color(0xFFECFDF5)
            ProductVisualType.BUTTER -> Color(0xFFFFFBEB)
            ProductVisualType.APPLES -> Color(0xFFFFF1F2)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgTint)
            .then(
                if (transparentBackground) Modifier
                else Modifier.border(1.dp, DokonColors.CardBorder.copy(alpha = 0.7f), RoundedCornerShape(cornerRadius))
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (transparentBackground) size * 0.06f else size * 0.14f)
        ) {
            val w = this.size.width
            val h = this.size.height
            when (visualType) {
                ProductVisualType.OIL -> {
                    // Golden oil bottle with cap & sunflower badge
                    drawRoundRect(
                        color = Color(0xFFD97706),
                        topLeft = Offset(w * 0.37f, h * 0.04f),
                        size = Size(w * 0.26f, h * 0.12f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFFFDE047), Color(0xFFF59E0B))
                        ),
                        topLeft = Offset(w * 0.24f, h * 0.20f),
                        size = Size(w * 0.52f, h * 0.74f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawRoundRect(
                        color = Color(0xFF1E3A8A),
                        topLeft = Offset(w * 0.27f, h * 0.44f),
                        size = Size(w * 0.46f, h * 0.24f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(
                        color = Color(0xFFFACC15),
                        radius = w * 0.11f,
                        center = Offset(w * 0.50f, h * 0.56f)
                    )
                    drawCircle(
                        color = Color(0xFF78350F),
                        radius = w * 0.055f,
                        center = Offset(w * 0.50f, h * 0.56f)
                    )
                }

                ProductVisualType.MILK -> {
                    // Blue & white tetra-pak milk carton
                    val roof = Path().apply {
                        moveTo(w * 0.22f, h * 0.26f)
                        lineTo(w * 0.35f, h * 0.08f)
                        lineTo(w * 0.65f, h * 0.08f)
                        lineTo(w * 0.78f, h * 0.26f)
                        close()
                    }
                    drawPath(roof, color = Color(0xFF2563EB))
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.22f, h * 0.24f),
                        size = Size(w * 0.56f, h * 0.70f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = Color(0xFF3B82F6),
                        topLeft = Offset(w * 0.22f, h * 0.24f),
                        size = Size(w * 0.56f, h * 0.22f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(
                        color = Color(0xFFDBEAFE),
                        radius = w * 0.13f,
                        center = Offset(w * 0.50f, h * 0.66f)
                    )
                    drawRoundRect(
                        color = Color(0xFFCBD5E1),
                        topLeft = Offset(w * 0.22f, h * 0.24f),
                        size = Size(w * 0.56f, h * 0.70f),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(width = 2f)
                    )
                }

                ProductVisualType.ENERGY_DRINK -> {
                    // Sleek metallic silver & jet black can with rose bolt
                    drawRoundRect(
                        color = Color(0xFFA1A1AA),
                        topLeft = Offset(w * 0.28f, h * 0.08f),
                        size = Size(w * 0.44f, h * 0.08f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF27272A), Color(0xFF52525B), Color(0xFF18181B))
                        ),
                        topLeft = Offset(w * 0.25f, h * 0.14f),
                        size = Size(w * 0.50f, h * 0.78f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                    val bolt = Path().apply {
                        moveTo(w * 0.54f, h * 0.30f)
                        lineTo(w * 0.39f, h * 0.54f)
                        lineTo(w * 0.50f, h * 0.54f)
                        lineTo(w * 0.45f, h * 0.76f)
                        lineTo(w * 0.62f, h * 0.49f)
                        lineTo(w * 0.51f, h * 0.49f)
                        close()
                    }
                    drawPath(bolt, color = DokonColors.SoftCoral)
                }

                ProductVisualType.SUGAR -> {
                    // Crisp white sugar pack with emerald ribbon
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.18f, h * 0.14f),
                        size = Size(w * 0.64f, h * 0.76f),
                        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                    )
                    drawRoundRect(
                        color = Color(0xFFD4D4D8),
                        topLeft = Offset(w * 0.18f, h * 0.14f),
                        size = Size(w * 0.64f, h * 0.76f),
                        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                        style = Stroke(width = 2.5f)
                    )
                    drawRoundRect(
                        color = Color(0xFF10B981),
                        topLeft = Offset(w * 0.24f, h * 0.42f),
                        size = Size(w * 0.52f, h * 0.20f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.38f, h * 0.52f))
                    drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.50f, h * 0.52f))
                    drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.62f, h * 0.52f))
                }

                ProductVisualType.MEAT -> {
                    // Fresh marbled beef steak cut
                    drawOval(
                        color = Color(0xFFDC2626),
                        topLeft = Offset(w * 0.10f, h * 0.22f),
                        size = Size(w * 0.80f, h * 0.58f)
                    )
                    drawOval(
                        color = Color(0xFFFCA5A5),
                        topLeft = Offset(w * 0.16f, h * 0.28f),
                        size = Size(w * 0.68f, h * 0.46f),
                        style = Stroke(width = 4f)
                    )
                    drawCircle(
                        color = Color(0xFFFEF2F2),
                        radius = w * 0.11f,
                        center = Offset(w * 0.36f, h * 0.48f)
                    )
                    drawLine(
                        color = Color(0xFFFEE2E2),
                        start = Offset(w * 0.54f, h * 0.36f),
                        end = Offset(w * 0.72f, h * 0.62f),
                        strokeWidth = 3.5f
                    )
                }

                ProductVisualType.EGGS -> {
                    // Carton tray with fresh farm eggs
                    drawRoundRect(
                        color = Color(0xFFD6B588),
                        topLeft = Offset(w * 0.10f, h * 0.42f),
                        size = Size(w * 0.80f, h * 0.42f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    for (i in 0..2) {
                        val cx = w * (0.26f + i * 0.24f)
                        drawOval(
                            color = Color(0xFFFDE68A),
                            topLeft = Offset(cx - w * 0.10f, h * 0.20f),
                            size = Size(w * 0.20f, h * 0.32f)
                        )
                    }
                    drawRoundRect(
                        color = Color(0xFFC29B68),
                        topLeft = Offset(w * 0.10f, h * 0.48f),
                        size = Size(w * 0.80f, h * 0.36f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }

                ProductVisualType.BREAD -> {
                    // Traditional Uzbek Tandir Non
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFBBF24), Color(0xFFB45309))
                        ),
                        radius = w * 0.40f,
                        center = Offset(w * 0.50f, h * 0.50f)
                    )
                    drawCircle(
                        color = Color(0xFFFEF3C7),
                        radius = w * 0.20f,
                        center = Offset(w * 0.50f, h * 0.50f)
                    )
                    drawCircle(
                        color = Color(0xFFD97706),
                        radius = w * 0.20f,
                        center = Offset(w * 0.50f, h * 0.50f),
                        style = Stroke(width = 3f)
                    )
                }

                ProductVisualType.PASTA -> {
                    // Pasta pack
                    drawRoundRect(
                        color = Color(0xFFF59E0B),
                        topLeft = Offset(w * 0.20f, h * 0.12f),
                        size = Size(w * 0.60f, h * 0.78f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color(0xFFFEF08A),
                        topLeft = Offset(w * 0.28f, h * 0.28f),
                        size = Size(w * 0.44f, h * 0.42f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    for (i in 0..3) {
                        val x = w * (0.34f + i * 0.10f)
                        drawLine(
                            color = Color(0xFFD97706),
                            start = Offset(x, h * 0.30f),
                            end = Offset(x, h * 0.68f),
                            strokeWidth = 3f
                        )
                    }
                }

                ProductVisualType.SWEETS -> {
                    // Chocolate bar
                    drawRoundRect(
                        color = Color(0xFF7C2D12),
                        topLeft = Offset(w * 0.20f, h * 0.12f),
                        size = Size(w * 0.60f, h * 0.76f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        color = DokonColors.BrandRose,
                        topLeft = Offset(w * 0.20f, h * 0.46f),
                        size = Size(w * 0.60f, h * 0.42f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawCircle(
                        color = Color(0xFFFFF1F2),
                        radius = w * 0.10f,
                        center = Offset(w * 0.50f, h * 0.67f)
                    )
                }

                ProductVisualType.TEA -> {
                    // Green tea box
                    drawRoundRect(
                        color = Color(0xFF059669),
                        topLeft = Offset(w * 0.16f, h * 0.20f),
                        size = Size(w * 0.68f, h * 0.64f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawCircle(
                        color = Color(0xFFA7F3D0),
                        radius = w * 0.16f,
                        center = Offset(w * 0.50f, h * 0.52f)
                    )
                }

                ProductVisualType.BUTTER -> {
                    // Butter foil block
                    drawRoundRect(
                        color = Color(0xFFFDE047),
                        topLeft = Offset(w * 0.12f, h * 0.28f),
                        size = Size(w * 0.76f, h * 0.46f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    drawRoundRect(
                        color = Color(0xFF18181B),
                        topLeft = Offset(w * 0.24f, h * 0.42f),
                        size = Size(w * 0.52f, h * 0.18f),
                        cornerRadius = CornerRadius(5f, 5f)
                    )
                }

                ProductVisualType.APPLES -> {
                    // Crisp red apple with green leaf
                    drawCircle(
                        color = DokonColors.BrandRose,
                        radius = w * 0.34f,
                        center = Offset(w * 0.50f, h * 0.56f)
                    )
                    drawOval(
                        color = Color(0xFF10B981),
                        topLeft = Offset(w * 0.52f, h * 0.12f),
                        size = Size(w * 0.22f, h * 0.14f)
                    )
                }
            }
        }
    }
}

@Composable
fun ProofPhotoCard(
    visualType: ProductVisualType,
    label: String,
    isAfter: Boolean,
    modifier: Modifier = Modifier
) {
    val borderTint = if (isAfter) DokonColors.QualityGreenBorder else DokonColors.DangerRedBorder
    val frameBg = if (isAfter) DokonColors.QualityGreenSoft else DokonColors.DangerRedSoft
    Box(
        modifier = modifier
            .size(width = 86.dp, height = 86.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(frameBg)
            .border(1.dp, borderTint, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProductThumbnail(
                visualType = visualType,
                size = 52.dp,
                cornerRadius = 10.dp
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxSize(1f)
                .padding(top = 62.dp)
                .background(
                    if (isAfter) DokonColors.QualityGreenDark.copy(alpha = 0.92f)
                    else DokonColors.JetBlack.copy(alpha = 0.85f)
                ),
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
