package uz.dokontop.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.dokontop.app.ui.theme.DokonColors

@Composable
fun DokonTopLogo(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(DokonColors.BrandRose),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = "DokonTop logotipi",
            tint = Color.White,
            modifier = Modifier.size(size * 0.58f)
        )
    }
}

@Composable
fun OfflineCacheStrip(
    lastUpdatedTime: String,
    modifier: Modifier = Modifier,
    prefix: String = "Offline kesh faol"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.CloudDone,
            contentDescription = "Offline kesh holati",
            tint = DokonColors.TextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$prefix · $lastUpdatedTime",
            style = MaterialTheme.typography.labelSmall,
            color = DokonColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CrispCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = DokonColors.CardSurface,
    borderColor: Color = DokonColors.CardBorder,
    elevation: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            color = containerColor,
            shadowElevation = elevation,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            shadowElevation = elevation,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun SegmentedPillSwitch(
    firstLabel: String,
    secondLabel: String,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    firstTag: String = "segment_0",
    secondTag: String = "segment_1"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFE4E4E7).copy(alpha = 0.65f))
            .border(1.dp, DokonColors.CardBorder, CircleShape)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(firstLabel to firstTag, secondLabel to secondTag).forEachIndexed { index, (label, tag) ->
            val selected = selectedIndex == index
            val bg by animateColorAsState(
                targetValue = if (selected) DokonColors.JetBlack else Color.Transparent,
                animationSpec = tween(180),
                label = "seg_bg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) Color.White else DokonColors.TextSecondary,
                animationSpec = tween(180),
                label = "seg_fg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(bg)
                    .clickable { onSelect(index) }
                    .testTag(tag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun HeroBezierChart(
    points: List<Float>,
    lineColor: Color = DokonColors.BrandRose,
    fillTopColor: Color = DokonColors.SoftCoral.copy(alpha = 0.32f),
    fillBottomColor: Color = DokonColors.SoftCoral.copy(alpha = 0.0f),
    gridLineColor: Color = DokonColors.CardBorder.copy(alpha = 0.65f),
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(92.dp)
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.min()
        val maxVal = points.max()
        val range = (maxVal - minVal).takeIf { it > 0.001f } ?: 1f

        val padTop = 12.dp.toPx()
        val padBottom = 10.dp.toPx()
        val padHorizontal = 6.dp.toPx()
        val drawWidth = size.width - padHorizontal * 2
        val drawHeight = size.height - padTop - padBottom

        // Subtle horizontal reference lines
        for (i in 0..2) {
            val y = padTop + drawHeight * (i / 2f)
            drawLine(
                color = gridLineColor,
                start = Offset(padHorizontal, y),
                end = Offset(size.width - padHorizontal, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        val coords = points.mapIndexed { idx, value ->
            val x = padHorizontal + drawWidth * (idx.toFloat() / (points.size - 1))
            val norm = (value - minVal) / range
            val y = padTop + drawHeight * (1f - norm)
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val ctrlX = (prev.x + curr.x) / 2f
                cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillTopColor, fillBottomColor),
                startY = padTop,
                endY = size.height
            )
        )

        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(
                width = 2.8.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        val last = coords.last()
        drawCircle(
            color = lineColor.copy(alpha = 0.24f),
            radius = 8.dp.toPx(),
            center = last
        )
        drawCircle(
            color = lineColor,
            radius = 4.2.dp.toPx(),
            center = last
        )
    }
}

@Composable
fun MiniSparkline(
    points: List<Float>,
    color: Color = DokonColors.BrandRose,
    modifier: Modifier = Modifier
        .width(56.dp)
        .height(22.dp)
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.min()
        val maxVal = points.max()
        val range = (maxVal - minVal).takeIf { it > 0.001f } ?: 1f

        val padY = 3.dp.toPx()
        val drawHeight = size.height - padY * 2
        val coords = points.mapIndexed { idx, value ->
            val x = size.width * (idx.toFloat() / (points.size - 1))
            val norm = (value - minVal) / range
            val y = padY + drawHeight * (1f - norm)
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun PairedCategoryBarChart(
    labels: List<String>,
    spentRatios: List<Float>,
    savedRatios: List<Float>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(104.dp)
) {
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val count = minOf(spentRatios.size, savedRatios.size)
            if (count == 0) return@Canvas
            val groupWidth = size.width / count
            val barWidth = (groupWidth * 0.30f).coerceAtMost(20.dp.toPx())
            val gap = 4.dp.toPx()
            val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())

            for (i in 0 until count) {
                val centerX = groupWidth * i + groupWidth / 2f
                val spentH = (size.height * spentRatios[i].coerceIn(0.12f, 1f))
                val savedH = (size.height * savedRatios[i].coerceIn(0.10f, 1f))

                drawRoundRect(
                    color = DokonColors.BrandRose,
                    topLeft = Offset(centerX - barWidth - gap / 2f, size.height - spentH),
                    size = Size(barWidth, spentH),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = DokonColors.SoftCoral,
                    topLeft = Offset(centerX + gap / 2f, size.height - savedH),
                    size = Size(barWidth, savedH),
                    cornerRadius = radius
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = DokonColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, CircleShape)
                else Modifier
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ExpandableText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: Color = DokonColors.TextSecondary,
    collapsedMaxLines: Int = 2,
    toggleColor: Color = DokonColors.BrandRose
) {
    var expanded by remember(text) { mutableStateOf(false) }
    var isOverflowing by remember(text) { mutableStateOf(false) }

    Column(
        modifier = modifier.animateContentSize(animationSpec = tween(180))
    ) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result ->
                if (!expanded) {
                    isOverflowing = result.hasVisualOverflow
                }
            }
        )
        if (isOverflowing || expanded) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (expanded) "Yopish" else "Batafsil",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = toggleColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 2.dp, horizontal = 2.dp)
            )
        }
    }
}

@Composable
fun MinimalScanViewfinderIcon(
    tint: Color = Color.White,
    modifier: Modifier = Modifier.size(24.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.3.dp.toPx()
        val pad = stroke * 0.65f
        val cornerLen = w * 0.27f

        // Top-left bracket
        drawLine(tint, Offset(pad, pad + cornerLen), Offset(pad, pad), stroke, StrokeCap.Round)
        drawLine(tint, Offset(pad, pad), Offset(pad + cornerLen, pad), stroke, StrokeCap.Round)
        // Top-right bracket
        drawLine(tint, Offset(w - pad - cornerLen, pad), Offset(w - pad, pad), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w - pad, pad), Offset(w - pad, pad + cornerLen), stroke, StrokeCap.Round)
        // Bottom-left bracket
        drawLine(tint, Offset(pad, h - pad - cornerLen), Offset(pad, h - pad), stroke, StrokeCap.Round)
        drawLine(tint, Offset(pad, h - pad), Offset(pad + cornerLen, h - pad), stroke, StrokeCap.Round)
        // Bottom-right bracket
        drawLine(tint, Offset(w - pad - cornerLen, h - pad), Offset(w - pad, h - pad), stroke, StrokeCap.Round)
        drawLine(tint, Offset(w - pad, h - pad - cornerLen), Offset(w - pad, h - pad), stroke, StrokeCap.Round)
        // Crisp center horizontal scan beam
        drawLine(
            color = tint,
            start = Offset(w * 0.16f, h * 0.50f),
            end = Offset(w * 0.84f, h * 0.50f),
            strokeWidth = 2.1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

