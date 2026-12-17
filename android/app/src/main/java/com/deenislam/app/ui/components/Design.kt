package com.deenislam.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deenislam.app.ui.theme.AmiriFamily
import com.deenislam.app.ui.theme.EmeraldDeep
import com.deenislam.app.ui.theme.EmeraldPrimary
import com.deenislam.app.ui.theme.EmeraldRich
import com.deenislam.app.ui.theme.GoldAccent
import com.deenislam.app.ui.theme.GoldLight

val HeroBrush = Brush.linearGradient(
    colors = listOf(EmeraldDeep, EmeraldPrimary, EmeraldRich),
)

/** Subtle repeating Islamic star pattern, drawn on top of gradients. */
@Composable
fun IslamicPattern(
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    alpha: Float = 0.07f,
) {
    Canvas(modifier) {
        val step = 46.dp.toPx()
        val radius = step * 0.28f
        val stroke = Stroke(width = 1.2.dp.toPx())
        val paint = color.copy(alpha = alpha)
        var row = 0
        var y = -step / 2
        while (y < size.height + step) {
            var x = if (row % 2 == 0) 0f else step / 2
            while (x < size.width + step) {
                drawRect(
                    color = paint,
                    topLeft = Offset(x - radius, y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = stroke,
                )
                rotate(45f, pivot = Offset(x, y)) {
                    drawRect(
                        color = paint,
                        topLeft = Offset(x - radius, y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = stroke,
                    )
                }
                drawCircle(
                    color = paint,
                    radius = radius * 0.28f,
                    center = Offset(x, y),
                    style = stroke,
                )
                x += step
            }
            y += step * 0.86f
            row++
        }
    }
}

/** Rounded emerald hero card used at the top of each screen. */
@Composable
fun ScreenHero(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    arabic: String? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(HeroBrush),
    ) {
        IslamicPattern(Modifier.matchParentSize())
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp)) {
            arabic?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    color = GoldLight,
                    fontFamily = AmiriFamily,
                    fontSize = 28.sp,
                    lineHeight = 40.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                )
            }
            Text(
                title,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            subtitle?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            content?.invoke(this)
        }
    }
}

/** Colored rounded square that holds an emoji icon. */
@Composable
fun IconTile(
    emoji: String,
    accent: Color,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = (size.value * 0.48f).sp)
    }
}

/** Small rounded label, e.g. "অফলাইন সংস্করণ". */
@Composable
fun Pill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    ) {
        Text(text, color = contentColor, style = MaterialTheme.typography.labelSmall)
    }
}

/** Soft card with a gold accent used for notes and disclaimers. */
@Composable
fun NoteCard(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(containerColor)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("✦", color = GoldAccent, fontWeight = FontWeight.Bold)
        Text(text, color = contentColor, style = MaterialTheme.typography.bodySmall)
    }
}

/** Feature card on the home grid: icon tile, title, subtitle and arrow. */
@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    emoji: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            IconTile(emoji = emoji, accent = accent)
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 10.dp),
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(
                "→",
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/** Rounded Arabic verse block on a soft ivory panel. */
@Composable
fun ArabicPanel(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 26,
    lineHeight: Int = 44,
    textAlign: TextAlign = TextAlign.End,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text,
            modifier = Modifier.fillMaxWidth(),
            textAlign = textAlign,
            fontFamily = AmiriFamily,
            fontSize = fontSize.sp,
            lineHeight = lineHeight.sp,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Decorative divider: thin gold line with a diamond in the middle. */
@Composable
fun OrnamentDivider(modifier: Modifier = Modifier, color: Color = GoldAccent) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.weight(1f).padding(end = 10.dp).height(1.dp).background(color.copy(alpha = 0.35f)))
        Canvas(Modifier.size(10.dp)) {
            val p = Path().apply {
                moveTo(size.width / 2, 0f)
                lineTo(size.width, size.height / 2)
                lineTo(size.width / 2, size.height)
                lineTo(0f, size.height / 2)
                close()
            }
            drawPath(p, color)
        }
        Box(Modifier.weight(1f).padding(start = 10.dp).height(1.dp).background(color.copy(alpha = 0.35f)))
    }
}
