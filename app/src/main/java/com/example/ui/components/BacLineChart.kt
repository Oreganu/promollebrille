package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BacCurvePoint
import com.example.data.BacSnapshot
import com.example.ui.PegelFormatters
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NightSlateElevated
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.PegelAccents
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max

@Composable
fun BacLineChart(
    snapshot: BacSnapshot,
    modifier: Modifier = Modifier
) {
    val points = snapshot.curvePoints
    if (points.size < 2) {
        EmptyChartBanner(modifier = modifier)
        return
    }

    var scrubbedPoint by remember(snapshot.nowMillis, points.size) {
        mutableStateOf<BacCurvePoint?>(null)
    }

    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    val minTime = points.first().timestampMillis
    val maxTime = points.last().timestampMillis
    val timeRange = (maxTime - minTime).coerceAtLeast(60_000L).toDouble()

    val maxRawBac = max(snapshot.peakBac, points.maxOf { it.bac })
    val yMax = max(0.8, ceil((maxRawBac + 0.15) * 4.0) / 4.0)

    val leftPaddingPx = with(density) { 40.dp.toPx() }
    val rightPaddingPx = with(density) { 12.dp.toPx() }
    val topPaddingPx = with(density) { 24.dp.toPx() }
    val bottomPaddingPx = with(density) { 28.dp.toPx() }

    val labelStyle = remember {
        TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            color = TextMuted,
            fontFeatureSettings = "tnum"
        )
    }

    Column(modifier = modifier) {
        // Tooltip bar above chart (no jitter on scrub)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = scrubbedPoint != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                scrubbedPoint?.let { pt ->
                    val ptColor = PegelAccents.colorForBac(pt.bac)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(NightSlateElevated)
                            .border(1.dp, ptColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(start = 10.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ptColor)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = PegelFormatters.formatTime(pt.timestampMillis),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = PegelFormatters.formatBacWithUnit(pt.bac),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ptColor
                        )
                        IconButton(
                            onClick = { scrubbedPoint = null },
                            modifier = Modifier.testTag("chart_reset_scrub_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_reset_scrub),
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (scrubbedPoint == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tippen oder ziehen zum Ablesen",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    // Compact legend
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LegendDot(color = MintCyan, label = "Jetzt")
                        LegendDot(color = CoralRed, label = "Peak")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .testTag("bac_line_chart_canvas")
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val plotW = size.width - leftPaddingPx - rightPaddingPx
                        if (plotW > 0f) {
                            val frac = ((offset.x - leftPaddingPx) / plotW).coerceIn(0f, 1f)
                            val targetTs = minTime + (frac * timeRange).toLong()
                            scrubbedPoint = points.minByOrNull { abs(it.timestampMillis - targetTs) }
                        }
                    }
                }
                .pointerInput(points) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, _ ->
                            val plotW = size.width - leftPaddingPx - rightPaddingPx
                            if (plotW > 0f) {
                                val frac = ((change.position.x - leftPaddingPx) / plotW).coerceIn(0f, 1f)
                                val targetTs = minTime + (frac * timeRange).toLong()
                                scrubbedPoint = points.minByOrNull { abs(it.timestampMillis - targetTs) }
                            }
                        }
                    )
                }
        ) {
            val plotLeft = leftPaddingPx
            val plotRight = size.width - rightPaddingPx
            val plotTop = topPaddingPx
            val plotBottom = size.height - bottomPaddingPx
            val plotW = (plotRight - plotLeft).coerceAtLeast(1f)
            val plotH = (plotBottom - plotTop).coerceAtLeast(1f)

            fun xFor(ts: Long): Float =
                plotLeft + (((ts - minTime) / timeRange).toFloat().coerceIn(0f, 1f)) * plotW

            fun yFor(bac: Double): Float =
                plotBottom - ((bac / yMax).toFloat().coerceIn(0f, 1f)) * plotH

            // Horizontal subtle grid lines
            val yTicks = buildList {
                add(0.0)
                add(0.5)
                if (yMax >= 1.0) add(1.0)
                if (yMax >= 1.5) add(1.5)
                if (yMax >= 2.0) add(2.0)
                if (yMax >= 2.5) add(2.5)
                if (last() < yMax - 0.15) add(yMax)
            }

            val dashMinor = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
            val dashLegal = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)

            yTicks.forEach { tick ->
                val y = yFor(tick)
                val isLegal = abs(tick - 0.5) < 0.01
                val isZero = tick == 0.0
                drawLine(
                    color = when {
                        isLegal -> AmberGold.copy(alpha = 0.65f)
                        isZero -> HairlineBorder
                        else -> HairlineBorder.copy(alpha = 0.45f)
                    },
                    start = Offset(plotLeft, y),
                    end = Offset(plotRight, y),
                    strokeWidth = if (isLegal) 1.5.dp.toPx() else 1.dp.toPx(),
                    pathEffect = when {
                        isLegal -> dashLegal
                        isZero -> null
                        else -> dashMinor
                    }
                )
                drawChartText(
                    measurer = textMeasurer,
                    text = PegelFormatters.formatBacShort(tick),
                    style = if (isLegal) labelStyle.copy(color = AmberGold, fontWeight = FontWeight.Bold) else labelStyle,
                    topLeft = Offset(2.dp.toPx(), y - 7.dp.toPx())
                )
            }

            // Build smooth curve path
            val linePath = Path()
            val fillPath = Path()
            points.forEachIndexed { i, pt ->
                val x = xFor(pt.timestampMillis)
                val y = yFor(pt.bac)
                if (i == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, plotBottom)
                    fillPath.lineTo(x, y)
                } else {
                    val prev = points[i - 1]
                    val px = xFor(prev.timestampMillis)
                    val py = yFor(prev.bac)
                    val cx = (px + x) / 2f
                    linePath.cubicTo(cx, py, cx, y, x, y)
                    fillPath.cubicTo(cx, py, cx, y, x, y)
                }
            }
            fillPath.lineTo(xFor(points.last().timestampMillis), plotBottom)
            fillPath.close()

            // Gradient based on vertical BAC thresholds
            val y05Frac = (1f - ((0.5 / yMax).toFloat().coerceIn(0f, 1f)))
            val strokeStops = arrayOf(
                0f to CoralRed,
                y05Frac.coerceIn(0.05f, 0.9f) to AmberGold,
                1f to MintCyan
            )
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to (if (yMax > 0.5) CoralRed.copy(alpha = 0.24f) else AmberGold.copy(alpha = 0.20f)),
                        y05Frac.coerceIn(0.08f, 0.85f) to AmberGold.copy(alpha = 0.14f),
                        1f to MintCyan.copy(alpha = 0.02f)
                    ),
                    startY = plotTop,
                    endY = plotBottom
                )
            )
            drawPath(
                path = linePath,
                brush = Brush.verticalGradient(
                    colorStops = strokeStops,
                    startY = plotTop,
                    endY = plotBottom
                ),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Drink markers along curve
            snapshot.activeDrinkMarkers.forEach { marker ->
                val mx = xFor(marker.timestampMillis)
                val my = yFor(marker.bac)
                drawCircle(
                    color = ObsidianBackground,
                    radius = 5.dp.toPx(),
                    center = Offset(mx, my)
                )
                drawCircle(
                    color = TextPrimary.copy(alpha = 0.85f),
                    radius = 3.dp.toPx(),
                    center = Offset(mx, my)
                )
            }

            // "Jetzt" vertical cursor + glowing live dot
            if (snapshot.nowMillis in minTime..maxTime) {
                val nx = xFor(snapshot.nowMillis)
                val ny = yFor(snapshot.currentBac)
                drawLine(
                    color = MintCyan.copy(alpha = 0.65f),
                    start = Offset(nx, plotTop),
                    end = Offset(nx, plotBottom),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = dashMinor
                )
                drawCircle(
                    color = MintCyan.copy(alpha = 0.25f),
                    radius = 10.dp.toPx(),
                    center = Offset(nx, ny)
                )
                drawCircle(
                    color = ObsidianBackground,
                    radius = 6.dp.toPx(),
                    center = Offset(nx, ny)
                )
                drawCircle(
                    color = MintCyan,
                    radius = 4.dp.toPx(),
                    center = Offset(nx, ny)
                )
            }

            // Peak marker dot + compact label
            snapshot.peakTimeMillis?.let { peakTs ->
                if (snapshot.peakBac > 0.02) {
                    val px = xFor(peakTs)
                    val py = yFor(snapshot.peakBac)
                    val peakColor = PegelAccents.colorForBac(snapshot.peakBac)
                    drawCircle(
                        color = peakColor.copy(alpha = 0.26f),
                        radius = 9.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = ObsidianBackground,
                        radius = 5.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = peakColor,
                        radius = 3.5.dp.toPx(),
                        center = Offset(px, py)
                    )
                    val peakText = "${PegelFormatters.formatBac(snapshot.peakBac)} ‰"
                    val labelX = (px - 20.dp.toPx()).coerceIn(plotLeft, plotRight - 48.dp.toPx())
                    val labelY = (py - 20.dp.toPx()).coerceAtLeast(2.dp.toPx())
                    drawChartText(
                        measurer = textMeasurer,
                        text = peakText,
                        style = labelStyle.copy(color = peakColor, fontWeight = FontWeight.Bold),
                        topLeft = Offset(labelX, labelY)
                    )
                }
            }

            // Scrubbed crosshair overlay
            scrubbedPoint?.let { sp ->
                val sx = xFor(sp.timestampMillis)
                val sy = yFor(sp.bac)
                val sc = PegelAccents.colorForBac(sp.bac)
                drawLine(
                    color = TextPrimary.copy(alpha = 0.45f),
                    start = Offset(sx, plotTop),
                    end = Offset(sx, plotBottom),
                    strokeWidth = 1.dp.toPx()
                )
                drawCircle(
                    color = sc.copy(alpha = 0.30f),
                    radius = 11.dp.toPx(),
                    center = Offset(sx, sy)
                )
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(sx, sy)
                )
                drawCircle(
                    color = sc,
                    radius = 3.2.dp.toPx(),
                    center = Offset(sx, sy)
                )
            }

            // X-axis time labels (4 evenly spaced)
            val tickCount = 4
            for (i in 0 until tickCount) {
                val frac = i.toFloat() / (tickCount - 1)
                val ts = minTime + (frac * timeRange).toLong()
                val text = PegelFormatters.formatTimeCompact(ts)
                val x = when (i) {
                    0 -> plotLeft
                    tickCount - 1 -> plotRight - 34.dp.toPx()
                    else -> plotLeft + frac * plotW - 17.dp.toPx()
                }
                drawChartText(
                    measurer = textMeasurer,
                    text = text,
                    style = labelStyle,
                    topLeft = Offset(x, plotBottom + 8.dp.toPx())
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawChartText(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    topLeft: Offset
) {
    val result = measurer.measure(text = text, style = style)
    drawText(textLayoutResult = result, topLeft = topLeft)
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun EmptyChartBanner(modifier: Modifier = Modifier) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_night_wave_1798648660340)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianBackground)
            .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = R.drawable.img_night_wave_1798648660340,
            contentDescription = stringResource(R.string.cd_night_wave_banner),
            placeholder = previewPainter,
            error = previewPainter,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.72f
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBackground.copy(alpha = 0.35f),
                            ObsidianBackground.copy(alpha = 0.75f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Aktuell 0,00 ‰",
                style = MaterialTheme.typography.titleLarge,
                color = MintCyan
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Trage deinen ersten Drink ein, um Anstieg, Peak und die 0,5-/0,0-Zeiten live zu sehen.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
