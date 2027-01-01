package com.suyash.planner2027.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp
    ) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

/** Subtle graph-paper dots — the engineer's-notebook world, very faint. */
@Composable
fun DottedBackground(modifier: Modifier = Modifier) {
    val dot = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier) {
        val step = 26.dp.toPx()
        val r = 1.3.dp.toPx()
        var y = step / 2f
        while (y < size.height) {
            var x = step / 2f
            while (x < size.width) {
                drawCircle(dot, r, Offset(x, y))
                x += step
            }
            y += step
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
fun ProgressRing(
    progress: Float,
    size: Int = 120,
    stroke: Int = 12,
    centerTop: String,
    centerBottom: String = ""
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(700), label = "ring")
    val track = MaterialTheme.colorScheme.outlineVariant
    val arc = MaterialTheme.colorScheme.tertiary // gold: the single accent / the moment
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size.dp)) {
        Canvas(Modifier.size(size.dp)) {
            val s = Stroke(width = stroke.dp.toPx(), cap = StrokeCap.Round)
            drawArc(track, 0f, 360f, false, style = s, size = Size(this.size.width, this.size.height))
            drawArc(arc, -90f, 360f * p, false, style = s, size = Size(this.size.width, this.size.height))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerTop,
                style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum", color = MaterialTheme.colorScheme.onSurface))
            if (centerBottom.isNotEmpty())
                Text(centerBottom, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    AppCard(modifier) {
        Text(value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Animated integer for count-up on key figures. */
@Composable
fun animatedInt(target: Int): Int {
    val v by animateIntAsState(target, tween(700), label = "count")
    return v
}

@Composable
fun Heatmap(days: List<Pair<Long, Float>>) {
    val base = MaterialTheme.colorScheme.tertiary
    val empty = MaterialTheme.colorScheme.outlineVariant
    // 5 rows x 7 cols
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        days.chunked(7).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { (_, frac) ->
                    val c = if (frac <= 0f) empty else base.copy(alpha = 0.25f + 0.75f * frac)
                    Box(
                        Modifier.size(18.dp).clip(RoundedCornerShape(5.dp)).background(c)
                    )
                }
            }
        }
    }
}

@Composable
fun MiniBars(values: List<Float>, labels: List<String> = emptyList(), height: Int = 90) {
    val c = MaterialTheme.colorScheme.tertiary
    val max = (values.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Row(
        Modifier.fillMaxWidth().height(height.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        values.forEachIndexed { i, v ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth(0.7f)
                        .fillMaxHeight((v / max).coerceIn(0.02f, 1f))
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(c)
                )
                if (labels.isNotEmpty())
                    Text(labels.getOrElse(i) { "" }, fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun Chip(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            fontSize = 12.sp, fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

@Composable
fun LinearMeter(progress: Float, height: Int = 8) {
    val p = progress.coerceIn(0f, 1f)
    Box(
        Modifier.fillMaxWidth().height(height.dp)
            .clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            Modifier.fillMaxWidth(p).fillMaxHeight()
                .clip(RoundedCornerShape(50)).background(MaterialTheme.colorScheme.tertiary)
        )
    }
}
