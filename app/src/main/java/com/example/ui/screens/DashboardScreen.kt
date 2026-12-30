package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Euro
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BacSnapshot
import com.example.data.BacTrend
import com.example.data.FavoriteDrink
import com.example.data.StomachState
import com.example.ui.PegelFormatters
import com.example.ui.PegelUiState
import com.example.ui.components.BacLineChart
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NightSlateElevated
import com.example.ui.theme.NightSlateSurface
import com.example.ui.theme.NightSlateVariant
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.PegelAccents
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    uiState: PegelUiState,
    onQuickAddInstant: (FavoriteDrink) -> Unit,
    onQuickAddCustomize: (FavoriteDrink) -> Unit,
    onChangeStomachDefault: (StomachState) -> Unit,
    onOpenDrinksTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.snapshot
    val builtInQuick = uiState.favorites.filter { it.isBuiltIn }.take(4)
    val customFavorites = uiState.favorites.filter { !it.isBuiltIn }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Brand Header & Evening Cost Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (snapshot.activeDrinkCount > 0) {
                                "${snapshot.activeDrinkCount} ${if (snapshot.activeDrinkCount == 1) "Drink" else "Drinks"} · ${PegelFormatters.formatGrams(snapshot.totalPureAlcoholGrams)} Alkohol"
                            } else {
                                "Bereit für deinen Abend"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        onClick = onOpenDrinksTab,
                        shape = RoundedCornerShape(14.dp),
                        color = NightSlateSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.testTag("dashboard_cost_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Euro,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = PegelFormatters.formatEuro(snapshot.totalEveningCost),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Hero Promille Gauge Card
            item {
                HeroBacCard(snapshot = snapshot)
            }

            // 0,5 ‰ & 0,0 ‰ Milestone Twin Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Milestone05Card(
                        snapshot = snapshot,
                        modifier = Modifier.weight(1f)
                    )
                    Milestone00Card(
                        snapshot = snapshot,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Interactive Promille Graph Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Promille-Verlauf",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            snapshot.peakTimeMillis?.let { peakTs ->
                                if (snapshot.peakBac > 0.01) {
                                    Text(
                                        text = "Peak ${PegelFormatters.formatTimeCompact(peakTs)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PegelAccents.colorForBac(snapshot.peakBac)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        BacLineChart(snapshot = snapshot)
                    }
                }
            }

            // Stomach Fullness Quick-Switch
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Magenfüllung für nächsten Drink",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "r = ${"%.2f".format(snapshot.distributionFactorR).replace('.', ',')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StomachState.entries.forEach { state ->
                            val selected = uiState.profile.defaultStomachState == state
                            Surface(
                                onClick = { onChangeStomachDefault(state) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MintCyan.copy(alpha = 0.16f) else NightSlateSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MintCyan else HairlineBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dashboard_stomach_${state.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = state.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MintCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Select Grid (Bier, Wein, Shot, Longdrink)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Schnell eintragen",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    val rows = builtInQuick.chunked(2)
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { fav ->
                                QuickDrinkCard(
                                    favorite = fav,
                                    onCustomize = { onQuickAddCustomize(fav) },
                                    onInstantAdd = { onQuickAddInstant(fav) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Custom Favorites Strip
            if (customFavorites.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Deine Favoriten",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextSecondary
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            customFavorites.forEach { fav ->
                                Surface(
                                    onClick = { onQuickAddInstant(fav) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = NightSlateSurface,
                                    border = BorderStroke(1.dp, fav.category.accentColor().copy(alpha = 0.45f)),
                                    modifier = Modifier.testTag("custom_fav_chip_${fav.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = fav.category.icon(),
                                            contentDescription = null,
                                            tint = fav.category.accentColor(),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = fav.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${PegelFormatters.formatVolume(fav.volumeMl)} · ${PegelFormatters.formatAbv(fav.alcoholPercent)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = MintCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact medical/safety disclaimer footer
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(NightSlateVariant.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.disclaimer_short),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBacCard(snapshot: BacSnapshot) {
    val accent by animateColorAsState(
        targetValue = PegelAccents.colorForBac(snapshot.currentBac),
        label = "bac_accent"
    )
    val gaugeSweepTarget = ((snapshot.currentBac / 1.5).toFloat().coerceIn(0f, 1f)) * 240f
    val peakSweepTarget = ((snapshot.peakBac / 1.5).toFloat().coerceIn(0f, 1f)) * 240f
    val gaugeSweep by animateFloatAsState(
        targetValue = gaugeSweepTarget,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "gauge_sweep"
    )
    val peakSweep by animateFloatAsState(
        targetValue = peakSweepTarget,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "peak_sweep"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_bac_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(500f, 120f),
                        radius = 520f
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Status Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(PegelAccents.containerForBac(snapshot.currentBac))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = PegelAccents.statusLabelForBac(snapshot.currentBac),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Precision Arc Gauge around large promille reading
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 12.dp.toPx()
                        val arcInset = strokeW / 2f + 8.dp.toPx()
                        val arcSize = Size(size.width - arcInset * 2f, size.height - arcInset * 2f)
                        val topLeft = Offset(arcInset, arcInset)

                        // Background track
                        drawArc(
                            color = NightSlateElevated,
                            startAngle = 150f,
                            sweepAngle = 240f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )

                        // Faint ghost arc showing upcoming peak height
                        if (snapshot.isPeakInFuture && peakSweep > gaugeSweep) {
                            drawArc(
                                color = PegelAccents.colorForBac(snapshot.peakBac).copy(alpha = 0.28f),
                                startAngle = 150f,
                                sweepAngle = peakSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        // Active live arc
                        if (gaugeSweep > 0.5f) {
                            drawArc(
                                color = accent,
                                startAngle = 150f,
                                sweepAngle = gaugeSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        // 0.5‰ tick notch on track (at 1/3 of 240 deg = +80 deg -> 230 deg)
                        val angleRad = Math.toRadians(230.0)
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = (size.width - arcInset * 2f) / 2f
                        val pInner = Offset(
                            cx + ((radius - strokeW * 0.7f) * kotlin.math.cos(angleRad)).toFloat(),
                            cy + ((radius - strokeW * 0.7f) * kotlin.math.sin(angleRad)).toFloat()
                        )
                        val pOuter = Offset(
                            cx + ((radius + strokeW * 0.7f) * kotlin.math.cos(angleRad)).toFloat(),
                            cy + ((radius + strokeW * 0.7f) * kotlin.math.sin(angleRad)).toFloat()
                        )
                        drawLine(
                            color = AmberGold,
                            start = pInner,
                            end = pOuter,
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "JETZT",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = PegelFormatters.formatBac(snapshot.currentBac),
                            style = MaterialTheme.typography.displayLarge,
                            color = TextPrimary,
                            modifier = Modifier.testTag("hero_bac_value")
                        )
                        Text(
                            text = "Promille (‰)",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Trend / Peak Forecast Callout
                val (trendIcon, trendColor, trendText) = when {
                    snapshot.isPeakInFuture && snapshot.peakTimeMillis != null -> Triple(
                        Icons.AutoMirrored.Rounded.TrendingUp,
                        PegelAccents.colorForBac(snapshot.peakBac),
                        "Steigt noch +${PegelFormatters.formatBac(snapshot.deltaToPeak)} ‰ bis ${PegelFormatters.formatTime(snapshot.peakTimeMillis)} (${PegelFormatters.formatBacWithUnit(snapshot.peakBac)})"
                    )
                    snapshot.trend == BacTrend.FALLING && snapshot.peakTimeMillis != null -> Triple(
                        Icons.AutoMirrored.Rounded.TrendingDown,
                        MintCyan,
                        "Fällt · Peak war ${PegelFormatters.formatBacWithUnit(snapshot.peakBac)} um ${PegelFormatters.formatTimeCompact(snapshot.peakTimeMillis)}"
                    )
                    snapshot.trend == BacTrend.PEAK -> Triple(
                        Icons.Rounded.Remove,
                        AmberGold,
                        "Höchstpunkt erreicht (${PegelFormatters.formatBacWithUnit(snapshot.peakBac)})"
                    )
                    else -> Triple(
                        Icons.Rounded.CheckCircle,
                        MintCyan,
                        "Kein aktiver Alkohol im Blut berechnet"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NightSlateVariant,
                    border = BorderStroke(1.dp, trendColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = null,
                            tint = trendColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = trendText,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary,
                            modifier = Modifier.testTag("hero_trend_text")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Milestone05Card(snapshot: BacSnapshot, modifier: Modifier = Modifier) {
    val (title, timeValue, subValue, accent, icon) = when {
        snapshot.fallsUnder05Millis != null -> {
            MilestoneData(
                title = "Unter 0,5 ‰",
                value = PegelFormatters.formatTime(snapshot.fallsUnder05Millis),
                subtitle = PegelFormatters.formatRelativeDuration(snapshot.fallsUnder05Millis, snapshot.nowMillis),
                accent = AmberGold,
                icon = Icons.Rounded.WarningAmber
            )
        }
        snapshot.crosses05UpMillis != null -> {
            MilestoneData(
                title = "Über 0,5 ‰ ab",
                value = PegelFormatters.formatTime(snapshot.crosses05UpMillis),
                subtitle = PegelFormatters.formatRelativeDuration(snapshot.crosses05UpMillis, snapshot.nowMillis),
                accent = CoralRed,
                icon = Icons.Rounded.WarningAmber
            )
        }
        snapshot.currentBac >= 0.5 -> {
            MilestoneData(
                title = "Über 0,5 ‰",
                value = "Berechnung läuft",
                subtitle = "Aktuell drüber",
                accent = CoralRed,
                icon = Icons.Rounded.WarningAmber
            )
        }
        else -> {
            MilestoneData(
                title = "Grenze 0,5 ‰",
                value = "Darunter",
                subtitle = if (snapshot.activeDrinkCount > 0) "Bleibt unter 0,5 ‰" else "Alles im grünen Bereich",
                accent = MintCyan,
                icon = Icons.Rounded.CheckCircle
            )
        }
    }

    MilestoneCard(
        data = MilestoneData(title, timeValue, subValue, accent, icon),
        modifier = modifier.testTag("milestone_05_card")
    )
}

@Composable
private fun Milestone00Card(snapshot: BacSnapshot, modifier: Modifier = Modifier) {
    val data = if (snapshot.reaches00Millis != null) {
        MilestoneData(
            title = "Wieder 0,0 ‰",
            value = PegelFormatters.formatTime(snapshot.reaches00Millis),
            subtitle = PegelFormatters.formatRelativeDuration(snapshot.reaches00Millis, snapshot.nowMillis),
            accent = MintCyan,
            icon = Icons.Rounded.Schedule
        )
    } else {
        MilestoneData(
            title = "Wieder 0,0 ‰",
            value = "Jetzt",
            subtitle = "Vollständig abgebaut",
            accent = MintCyan,
            icon = Icons.Rounded.CheckCircle
        )
    }

    MilestoneCard(
        data = data,
        modifier = modifier.testTag("milestone_00_card")
    )
}

private data class MilestoneData(
    val title: String,
    val value: String,
    val subtitle: String,
    val accent: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
private fun MilestoneCard(data: MilestoneData, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, data.accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(data.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = null,
                        tint = data.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = data.value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = data.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = data.accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickDrinkCard(
    favorite: FavoriteDrink,
    onCustomize: () -> Unit,
    onInstantAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = favorite.category.accentColor()
    Surface(
        onClick = onCustomize,
        shape = RoundedCornerShape(18.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier.testTag("quick_drink_${favorite.category.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = favorite.category.icon(),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = favorite.category.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${PegelFormatters.formatVolume(favorite.volumeMl)} · ${PegelFormatters.formatEuro(favorite.defaultPriceEuro)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            // Instant 1-tap + button reserving full 48.dp touch target
            IconButton(
                onClick = onInstantAdd,
                modifier = Modifier.testTag("quick_add_instant_${favorite.category.name.lowercase()}")
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_drink),
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
