package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CategoryBreakdownItem
import com.example.domain.DailyActivityPoint
import com.example.model.ActivityCategory
import com.example.model.CalendarDate
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun Daily7DayBarChart(
    points: List<DailyActivityPoint>,
    modifier: Modifier = Modifier,
    onFilterByDate: ((CalendarDate) -> Unit)? = null
) {
    val maxMinutes = (points.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)
    val reducedMotion = rememberReducedMotion()
    var appearTriggered by remember { mutableStateOf(reducedMotion) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(points, reducedMotion) {
        appearTriggered = true
    }

    val appearMultiplier by animateFloatAsState(
        targetValue = if (appearTriggered) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 520),
        label = "bar_chart_appear"
    )

    val selectedPoint = selectedIndex?.let { points.getOrNull(it) }

    GlassCard(
        modifier = modifier,
        borderColor = ElectricBlue.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Weekly Activity Chart",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = if (selectedPoint != null) {
                        "${selectedPoint.date.shortDisplay}: ${selectedPoint.minutes} active min"
                    } else {
                        "Last 7 calendar days (tap a bar)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedPoint != null) CyanElectric else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selectedPoint != null && onFilterByDate != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyanSoft,
                    border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f)),
                    modifier = Modifier.clickable { onFilterByDate(selectedPoint.date) }
                ) {
                    Text(
                        text = "Filter Day →",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanElectric,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = PurpleSoft,
                    border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${points.sumOf { it.minutes }} min",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = PurpleGlow,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (points.all { it.minutes == 0 }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No minutes logged in the last 7 days yet.\nTap Log Activity to chart your daily streak.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEachIndexed { index, point ->
                    val targetRatio = (point.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0f, 1f)
                    val animatedRatio by animateFloatAsState(
                        targetValue = targetRatio * appearMultiplier,
                        animationSpec = if (reducedMotion) {
                            tween(0)
                        } else {
                            spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessLow
                            )
                        },
                        label = "bar_${point.date.isoString}"
                    )
                    val isSelected = selectedIndex == index

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedIndex = if (isSelected) null else index
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (point.minutes > 0) "${point.minutes}" else "-",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = if (point.isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = when {
                                isSelected -> CyanElectric
                                point.isToday -> CyanElectric
                                else -> TextSecondary
                            },
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth(0.62f)
                                    .height(106.dp)
                            ) {
                                drawRoundRect(
                                    color = Color(0x2664748B),
                                    topLeft = Offset.Zero,
                                    size = size,
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                                if (animatedRatio > 0f) {
                                    val barHeight = (size.height * animatedRatio).coerceAtLeast(8f)
                                    val topY = size.height - barHeight
                                    val brush = when {
                                        isSelected -> Brush.verticalGradient(listOf(CyanElectric, ElectricBlue))
                                        point.isToday -> Brush.verticalGradient(listOf(CyanElectric, PurplePrimary))
                                        else -> Brush.verticalGradient(
                                            listOf(
                                                PurplePrimary.copy(alpha = 0.92f),
                                                ElectricBlue.copy(alpha = 0.78f)
                                            )
                                        )
                                    }
                                    drawRoundRect(
                                        brush = brush,
                                        topLeft = Offset(0f, topY),
                                        size = Size(size.width, barHeight),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (point.isToday) "Today" else point.dayLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = if (point.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (point.isToday || isSelected) CyanElectric else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDoughnutChart(
    breakdown: List<CategoryBreakdownItem>,
    totalMinutes: Int,
    modifier: Modifier = Modifier,
    onFilterByCategory: ((ActivityCategory) -> Unit)? = null
) {
    val reducedMotion = rememberReducedMotion()
    var appearTriggered by remember { mutableStateOf(reducedMotion) }
    var focusedIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(breakdown, reducedMotion) {
        appearTriggered = true
        focusedIndex = null
    }

    val sweepProgress by animateFloatAsState(
        targetValue = if (appearTriggered) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 620),
        label = "doughnut_sweep"
    )

    GlassCard(
        modifier = modifier,
        borderColor = PurplePrimary.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Activity Distribution",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Tap a category to inspect or filter",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val headerItem = focusedIndex?.let { breakdown.getOrNull(it) }
            if (headerItem != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyanSoft,
                    border = BorderStroke(1.dp, CyanElectric.copy(alpha = 0.55f)),
                    modifier = if (onFilterByCategory != null) {
                        Modifier.clickable { onFilterByCategory(headerItem.category) }
                    } else {
                        Modifier
                    }
                ) {
                    Text(
                        text = if (onFilterByCategory != null) {
                            "${headerItem.category.label} ${(headerItem.percentage * 100).toInt()}% • Filter →"
                        } else {
                            "${headerItem.category.label}: ${(headerItem.percentage * 100).toInt()}%"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanElectric,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (breakdown.isEmpty() || totalMinutes <= 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log any activity to see your category distribution.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val focusedItem = focusedIndex?.let { breakdown.getOrNull(it) }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackVertically = maxWidth < 310.dp

                val doughnutBlock: @Composable () -> Unit = {
                    Box(
                        modifier = Modifier.size(126.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(118.dp)) {
                            val baseStroke = 21.dp.toPx()
                            val diameter = size.minDimension - baseStroke
                            val topLeft = Offset(baseStroke / 2f, baseStroke / 2f)
                            val arcSize = Size(diameter, diameter)

                            drawArc(
                                color = Color(0x2464748B),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = baseStroke)
                            )

                            var startAngle = -90f
                            breakdown.forEachIndexed { idx, item ->
                                val sweep = item.percentage * 360f * sweepProgress
                                val gap = if (breakdown.size > 1) 4f else 0f
                                val effectiveSweep = (sweep - gap).coerceAtLeast(1f)
                                val isFocused = focusedIndex == idx
                                val alpha = if (focusedIndex == null || isFocused) 1f else 0.35f
                                val strokeW = if (isFocused) baseStroke + 4.dp.toPx() else baseStroke

                                drawArc(
                                    color = item.category.accentColor.copy(alpha = alpha),
                                    startAngle = startAngle + gap / 2f,
                                    sweepAngle = effectiveSweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                                startAngle += sweep
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${focusedItem?.minutes ?: totalMinutes}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = focusedItem?.category?.label ?: "min",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (focusedItem != null) CyanElectric else TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                val legendBlock: @Composable (Modifier) -> Unit = { legModifier ->
                    Column(
                        modifier = legModifier,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        breakdown.take(5).forEachIndexed { idx, item ->
                            val isFocused = focusedIndex == idx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isFocused) item.category.accentColor.copy(alpha = 0.16f)
                                        else Color.Transparent
                                    )
                                    .clickable {
                                        focusedIndex = if (isFocused) null else idx
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(item.category.accentColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.category.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${item.minutes}m (${(item.percentage * 100).toInt()}%)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily
                                    ),
                                    color = if (isFocused) CyanElectric else TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                        if (breakdown.size > 5) {
                            Text(
                                text = "+${breakdown.size - 5} more categories",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.padding(start = 6.dp, top = 2.dp)
                            )
                        }
                    }
                }

                if (stackVertically) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        doughnutBlock()
                        legendBlock(Modifier.fillMaxWidth())
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        doughnutBlock()
                        legendBlock(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
