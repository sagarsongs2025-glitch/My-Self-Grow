package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.BadgePill
import com.example.ui.components.BotanicalCard
import com.example.ui.components.CardHeaderRow
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ForestDark
import com.example.ui.theme.ForestLeaf
import com.example.ui.theme.ForestMain
import com.example.ui.theme.ForestSoft
import com.example.ui.theme.GoldMuted
import com.example.ui.viewmodel.ChartPoint
import com.example.ui.viewmodel.MainUiState
import com.example.ui.viewmodel.formatMonthLabel
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    state: MainUiState,
    strings: AppStrings,
    onSelectRange: (Int) -> Unit,
    onStepCompareMonth: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val points = remember(state.entries, state.chartRangeDays) { state.chartPoints() }
    val catAverages = remember(state.entries, state.chartRangeDays) { state.categoryAverages() }
    val m1 = remember(state.entries, state.compareMonth1) { state.monthSummary(state.compareMonth1) }
    val m2 = remember(state.entries, state.compareMonth2) { state.monthSummary(state.compareMonth2) }
    val hasAnyData = points.any { it.score > 0 }
    var selectedPointIndex by remember(state.chartRangeDays) { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Growth Trends Line Chart Card
        BotanicalCard {
            CardHeaderRow(
                title = strings.growthTrends,
                badge = "${state.chartRangeDays}D",
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(7, 30, 90, 365).forEach { days ->
                    val selected = state.chartRangeDays == days
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectRange(days) },
                        label = { Text("${days}D", style = MaterialTheme.typography.labelMedium) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.weight(1f).testTag("range_${days}_chip"),
                    )
                }
            }

            if (!hasAnyData) {
                EmptyChartNotice(message = strings.noEntriesYet)
            } else {
                val activePoint = selectedPointIndex?.let { points.getOrNull(it) } ?: points.lastOrNull()
                if (activePoint != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = activePoint.date,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        BadgePill(text = "${activePoint.score} / 100")
                    }
                }
                TrendLineChart(
                    points = points,
                    selectedIndex = selectedPointIndex,
                    onSelectIndex = { selectedPointIndex = it },
                )
            }
        }

        // Category Averages Bar Chart Card
        BotanicalCard {
            CardHeaderRow(title = strings.categoryAverages)
            val labels = listOf(
                strings.catShortLoa,
                strings.catShortFear,
                strings.catShortMind,
                strings.catShortLearn,
                strings.catShortGrat,
                strings.catShortDiary,
            )
            val maxVals = listOf(20f, 15f, 20f, 20f, 15f, 10f)
            val barColors = listOf(
                ForestMain, ForestSoft, ForestLeaf, BurnishedGold, GoldMuted, ForestDark
            )
            if (!hasAnyData) {
                EmptyChartNotice(message = strings.noEntriesYet)
            } else {
                CategoryBarChart(
                    labels = labels,
                    values = catAverages,
                    maxValues = maxVals,
                    colors = barColors,
                )
            }
        }

        // Compare Two Months Card
        BotanicalCard {
            CardHeaderRow(title = strings.compareMonths)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MonthStepperBox(
                    title = strings.month1Label,
                    monthLabel = formatMonthLabel(m1.monthKey, strings.isHindi),
                    avg = m1.averageScore,
                    days = m1.activeDays,
                    daysSuffix = strings.activeDaysLabel,
                    onPrev = { onStepCompareMonth(1, -1) },
                    onNext = { onStepCompareMonth(1, 1) },
                    modifier = Modifier.weight(1f),
                )
                MonthStepperBox(
                    title = strings.month2Label,
                    monthLabel = formatMonthLabel(m2.monthKey, strings.isHindi),
                    avg = m2.averageScore,
                    days = m2.activeDays,
                    daysSuffix = strings.activeDaysLabel,
                    onPrev = { onStepCompareMonth(2, -1) },
                    onNext = { onStepCompareMonth(2, 1) },
                    modifier = Modifier.weight(1f),
                )
            }

            if (m1.activeDays > 0 || m2.activeDays > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                val delta = m1.averageScore - m2.averageScore
                val deltaText = when {
                    delta > 0 -> "+$delta pts vs ${formatMonthLabel(m2.monthKey, strings.isHindi)}"
                    delta < 0 -> "$delta pts vs ${formatMonthLabel(m2.monthKey, strings.isHindi)}"
                    else -> "Equal average"
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendLineChart(
    points: List<ChartPoint>,
    selectedIndex: Int?,
    onSelectIndex: (Int) -> Unit,
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column {
        Row(
            modifier = Modifier.fillMaxWidth().height(190.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.height(166.dp).padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                listOf("100", "75", "50", "25", "0").forEach { tick ->
                    Text(
                        text = tick,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                    )
                }
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(174.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.size > 1) {
                                val frac = (offset.x / size.width).coerceIn(0f, 1f)
                                val idx = (frac * (points.size - 1)).roundToInt().coerceIn(0, points.lastIndex)
                                onSelectIndex(idx)
                            }
                        }
                    }
            ) {
                val padTop = 10.dp.toPx()
                val padBottom = 10.dp.toPx()
                val chartH = size.height - padTop - padBottom
                val chartW = size.width

                // Subtle dashed gridlines
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                for (i in 0..4) {
                    val y = padTop + chartH * (i / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(chartW, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dash,
                    )
                }

                if (points.isEmpty()) return@Canvas
                val coords = points.mapIndexed { idx, p ->
                    val x = if (points.size == 1) chartW / 2f else chartW * idx / (points.size - 1).toFloat()
                    val y = padTop + chartH * (1f - (p.score.coerceIn(0, 100) / 100f))
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, padTop + chartH)
                    lineTo(coords.first().x, padTop + chartH)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(BurnishedGold.copy(alpha = 0.34f), BurnishedGold.copy(alpha = 0.02f)),
                        startY = padTop,
                        endY = padTop + chartH,
                    ),
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                // Draw dots on compact ranges or active selection
                if (points.size <= 14) {
                    coords.forEachIndexed { idx, pt ->
                        val isSel = idx == selectedIndex
                        drawCircle(
                            color = if (isSel) BurnishedGold else lineColor,
                            radius = if (isSel) 5.5.dp.toPx() else 3.2.dp.toPx(),
                            center = pt,
                        )
                        drawCircle(
                            color = Color.White,
                            radius = if (isSel) 2.5.dp.toPx() else 1.4.dp.toPx(),
                            center = pt,
                        )
                    }
                } else {
                    val idx = selectedIndex ?: coords.lastIndex
                    val pt = coords.getOrNull(idx)
                    if (pt != null) {
                        drawCircle(color = BurnishedGold, radius = 5.5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 2.5.dp.toPx(), center = pt)
                    }
                }
            }
        }
        // X-axis first, middle, last labels
        if (points.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 28.dp, top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = labelColor)
                if (points.size > 2) {
                    Text(points[points.size / 2].label, style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
                Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = labelColor)
            }
        }
    }
}

@Composable
private fun CategoryBarChart(
    labels: List<String>,
    values: List<Float>,
    maxValues: List<Float>,
    colors: List<Color>,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(horizontal = 4.dp)
        ) {
            val count = values.size
            val slotW = size.width / count
            val barW = slotW * 0.56f
            val chartH = size.height - 6.dp.toPx()

            for (i in 0 until count) {
                val left = i * slotW + (slotW - barW) / 2f
                // Background rail
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barW, chartH),
                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                )
                // Scaled relative to max possible score (20) so bars reflect true point weights
                val pct = (values[i] / 20f).coerceIn(0f, 1f)
                val fillH = (chartH * pct).coerceAtLeast(if (values[i] > 0f) 6.dp.toPx() else 0f)
                if (fillH > 0f) {
                    drawRoundRect(
                        color = colors.getOrElse(i) { ForestMain },
                        topLeft = Offset(left, chartH - fillH),
                        size = Size(barW, fillH),
                        cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEachIndexed { i, label ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = String.format("%.1f", values.getOrElse(i) { 0f }),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$label",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "/${maxValues[i].toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthStepperBox(
    title: String,
    monthLabel: String,
    avg: Int,
    days: Int,
    daysSuffix: String,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(onClick = onPrev) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous month",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onNext) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next month",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Text(
                text = "$avg / 100",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "$days $daysSuffix",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyChartNotice(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Rounded.Insights,
            contentDescription = null,
            tint = BurnishedGold,
            modifier = Modifier.size(34.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
