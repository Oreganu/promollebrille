package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DailyStatPoint
import com.example.data.EveningSessionSummary
import com.example.data.StatMetric
import com.example.ui.PegelFormatters
import com.example.ui.PegelUiState
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.AmberGold
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NightSlateSurface
import com.example.ui.theme.NightSlateVariant
import com.example.ui.theme.PegelAccents
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.max

@Composable
fun HistoryScreen(
    uiState: PegelUiState,
    onSelectMetric: (StatMetric) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedSessionId by remember { mutableStateOf<Long?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Verlauf & Statistik",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Letzte 7 Tage und alle gespeicherten Abende",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // 7-Day KPI Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        label = "Drinks (7T)",
                        value = uiState.weeklyDrinkCount.toString(),
                        accent = MintCyan,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        label = "Kosten (7T)",
                        value = PegelFormatters.formatEuro(uiState.weeklyCostEuro),
                        accent = AmberGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        label = "Max. Peak",
                        value = "${PegelFormatters.formatBac(uiState.weeklyMaxPeak)} ‰",
                        accent = PegelAccents.colorForBac(uiState.weeklyMaxPeak),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Weekly Bar Chart Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Wochenübersicht",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }

                        // Metric selector pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatMetric.entries.forEach { metric ->
                                val selected = metric == uiState.selectedStatMetric
                                val color = when (metric) {
                                    StatMetric.DRINKS -> MintCyan
                                    StatMetric.COST -> AmberGold
                                    StatMetric.PEAK -> PegelAccents.colorForBac(0.6)
                                }
                                Surface(
                                    onClick = { onSelectMetric(metric) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) color.copy(alpha = 0.18f) else NightSlateVariant,
                                    border = BorderStroke(1.dp, if (selected) color else HairlineBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stat_metric_${metric.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = metric.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) color else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        WeeklyBarChart(
                            stats = uiState.weeklyStats,
                            metric = uiState.selectedStatMetric
                        )
                    }
                }
            }

            // Sessions header
            item {
                Text(
                    text = "Vergangene Abende",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (uiState.sessions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NightSlateSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Noch kein Verlauf vorhanden",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Eingetragene Drinks werden hier automatisch nach Abenden gruppiert.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(items = uiState.sessions, key = { "session_${it.id}" }) { session ->
                    SessionCard(
                        session = session,
                        nowMillis = uiState.nowMillis,
                        expanded = expandedSessionId == session.id,
                        onToggle = {
                            expandedSessionId = if (expandedSessionId == session.id) null else session.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WeeklyBarChart(
    stats: List<DailyStatPoint>,
    metric: StatMetric
) {
    val values = stats.map {
        when (metric) {
            StatMetric.DRINKS -> it.drinkCount.toDouble()
            StatMetric.COST -> it.totalCostEuro
            StatMetric.PEAK -> it.maxPeakBac
        }
    }
    val maxVal = max(
        when (metric) {
            StatMetric.DRINKS -> 4.0
            StatMetric.COST -> 20.0
            StatMetric.PEAK -> 0.8
        },
        values.maxOrNull() ?: 0.0
    )

    val barColor = when (metric) {
        StatMetric.DRINKS -> MintCyan
        StatMetric.COST -> AmberGold
        StatMetric.PEAK -> PegelAccents.colorForBac(values.maxOrNull() ?: 0.0)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        stats.forEachIndexed { idx, day ->
            val v = values[idx]
            val fraction = (v / maxVal).toFloat().coerceIn(0f, 1f)
            val labelText = when {
                v <= 0.0 -> ""
                metric == StatMetric.DRINKS -> day.drinkCount.toString()
                metric == StatMetric.COST -> "%.0f€".format(v)
                else -> PegelFormatters.formatBacShort(v)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (v > 0) barColor else TextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NightSlateVariant.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (fraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction.coerceAtLeast(0.06f))
                                .clip(RoundedCornerShape(8.dp))
                                .background(barColor)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = day.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (idx == stats.lastIndex) TextPrimary else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SessionCard(
    session: EveningSessionSummary,
    nowMillis: Long,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val peakColor = PegelAccents.colorForBac(session.peakBac)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_card_${session.id}")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = PegelFormatters.formatSessionDateLabel(session.startTimeMillis, nowMillis),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${PegelFormatters.formatTimeCompact(session.startTimeMillis)} – ${PegelFormatters.formatTimeCompact(session.endTimeMillis)} · ${session.drinks.size} ${if (session.drinks.size == 1) "Drink" else "Drinks"} · ${PegelFormatters.formatEuro(session.totalCostEuro)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = PegelFormatters.formatBacWithUnit(session.peakBac),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = peakColor
                    )
                    Text(
                        text = "Peak ${PegelFormatters.formatTimeCompact(session.peakTimeMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = HairlineBorder)
                    session.drinks.forEach { d ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = d.category.icon(),
                                contentDescription = null,
                                tint = d.category.accentColor(),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = d.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${PegelFormatters.formatTimeCompact(d.timestampMillis)} · ${PegelFormatters.formatVolume(d.volumeMl)} · ${PegelFormatters.formatEuro(d.priceEuro)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
