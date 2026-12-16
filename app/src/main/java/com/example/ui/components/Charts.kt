package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakTypography

@Composable
private fun FrostedTooltipPill(
    text: String,
    accentColor: Color = CyanElectric,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0x30FFFFFF),
                        accentColor.copy(alpha = 0.20f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0x4DFFFFFF), accentColor.copy(alpha = 0.55f))
                ),
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 12.dp)
                .background(Color(0x14FFFFFF))
        )
        Text(
            text = text,
            style = MaterialTheme.fitStreakTypography.chartTooltip,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun Daily7DayBarChart(
    points: List<DailyActivityPoint>,
    modifier: Modifier = Modifier,
    onFilterByDate: ((CalendarDate) -> Unit)? = null
) {
    val maxMinutes = (points.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(30)
    val reducedMotion = rememberReducedMotion()
    var appearTriggered by remember { mutableStateOf(reducedMotion) }
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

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
        borderColor = GlassBorder,
        accentTint = ElectricBlue,
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Weekly Activity Chart",
                    style = MaterialTheme.fitStreakTypography.chartTitle,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (selectedPoint != null) {
                        "${selectedPoint.date.shortDisplay}: ${selectedPoint.minutes} active min"
                    } else {
                        "Last 7 calendar days (tap a bar)"
                    },
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = if (selectedPoint != null) CyanElectric else TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (selectedPoint != null && onFilterByDate != null) {
                FrostedTooltipPill(
                    text = "Filter Day →",
                    accentColor = CyanElectric,
                    onClick = { onFilterByDate(selectedPoint.date) }
                )
            } else {
                FrostedTooltipPill(
                    text = "${points.sumOf { it.minutes }} min",
                    accentColor = PurpleGlow
                )
            }
        }

        AnimatedVisibility(
            visible = selectedPoint != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            if (selectedPoint != null) {
                Box(modifier = Modifier.padding(top = 10.dp)) {
                    FrostedTooltipPill(
                        text = "${selectedPoint.date.dayOfWeekShort()}, ${selectedPoint.date.shortDisplay} • ${selectedPoint.minutes} min logged",
                        accentColor = CyanElectric,
                        onClick = onFilterByDate?.let { fn -> { fn(selectedPoint.date) } }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (points.all { it.minutes == 0 }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No minutes logged in the last 7 days yet.\nTap Log Activity to chart your daily streak.",
                    style = MaterialTheme.fitStreakTypography.body,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                    val interactionSource = remember { MutableInteractionSource() }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = LocalIndication.current
                            ) {
                                selectedIndex = if (isSelected) null else index
                            }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (point.minutes > 0) "${point.minutes}" else "-",
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                fontWeight = if (point.isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = when {
                                isSelected -> CyanElectric
                                point.isToday -> CyanElectric
                                else -> TextSecondary
                            },
                            maxLines = 1,
                            softWrap = false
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
                                    .fillMaxWidth(0.64f)
                                    .height(106.dp)
                            ) {
                                // Translucent glass track behind each bar
                                drawRoundRect(
                                    color = Color(0x1EFFFFFF),
                                    topLeft = Offset.Zero,
                                    size = size,
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                                drawRoundRect(
                                    color = Color(0x18FFFFFF),
                                    topLeft = Offset.Zero,
                                    size = size,
                                    cornerRadius = CornerRadius(14f, 14f),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                                if (animatedRatio > 0f) {
                                    val barHeight = (size.height * animatedRatio).coerceAtLeast(10f)
                                    val topY = size.height - barHeight
                                    val glowColor = if (isSelected || point.isToday) CyanElectric else PurplePrimary
                                    // Soft neon glow aura around active bar
                                    drawRoundRect(
                                        color = glowColor.copy(alpha = if (isSelected) 0.34f else 0.18f),
                                        topLeft = Offset(-3.dp.toPx(), (topY - 2.dp.toPx()).coerceAtLeast(0f)),
                                        size = Size(size.width + 6.dp.toPx(), (barHeight + 4.dp.toPx()).coerceAtMost(size.height)),
                                        cornerRadius = CornerRadius(16f, 16f)
                                    )
                                    val brush = when {
                                        isSelected -> Brush.verticalGradient(listOf(CyanElectric, ElectricBlue))
                                        point.isToday -> Brush.verticalGradient(listOf(CyanElectric, PurplePrimary))
                                        else -> Brush.verticalGradient(
                                            listOf(
                                                PurpleGlow,
                                                PurplePrimary.copy(alpha = 0.88f),
                                                ElectricBlue.copy(alpha = 0.82f)
                                            )
                                        )
                                    }
                                    drawRoundRect(
                                        brush = brush,
                                        topLeft = Offset(0f, topY),
                                        size = Size(size.width, barHeight),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                    // Subtle inner top specular reflection on bar
                                    drawRoundRect(
                                        color = Color(0x45FFFFFF),
                                        topLeft = Offset(1.dp.toPx(), topY + 1.dp.toPx()),
                                        size = Size((size.width - 2.dp.toPx()).coerceAtLeast(2f), (barHeight * 0.18f).coerceAtMost(8f)),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = point.dayLabel,
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                fontWeight = if (point.isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (point.isToday || isSelected) CyanElectric else TextMuted,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(if (point.isToday) CyanElectric else Color.Transparent)
                            )
                        }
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
    var focusedIndex by rememberSaveable { mutableStateOf<Int?>(null) }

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
        borderColor = GlassBorder,
        accentTint = PurplePrimary,
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Activity Distribution",
                    style = MaterialTheme.fitStreakTypography.chartTitle,
                    color = TextPrimary
                )
                Text(
                    text = "Tap a category to inspect or filter",
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val headerItem = focusedIndex?.let { breakdown.getOrNull(it) }
            if (headerItem != null) {
                Spacer(modifier = Modifier.width(8.dp))
                FrostedTooltipPill(
                    text = if (onFilterByCategory != null) {
                        "${headerItem.category.label} ${(headerItem.percentage * 100).toInt()}% • Filter →"
                    } else {
                        "${headerItem.category.label}: ${(headerItem.percentage * 100).toInt()}%"
                    },
                    accentColor = CyanElectric,
                    onClick = onFilterByCategory?.let { fn -> { fn(headerItem.category) } }
                )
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
                    style = MaterialTheme.fitStreakTypography.body,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val focusedItem = focusedIndex?.let { breakdown.getOrNull(it) }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackVertically = maxWidth < 320.dp

                val doughnutBlock: @Composable () -> Unit = {
                    Box(
                        modifier = Modifier.size(128.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(120.dp)) {
                            val baseStroke = 20.dp.toPx()
                            val diameter = size.minDimension - baseStroke
                            val topLeft = Offset(baseStroke / 2f, baseStroke / 2f)
                            val arcSize = Size(diameter, diameter)

                            // Translucent frosted track ring
                            drawArc(
                                color = Color(0x1EFFFFFF),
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

                                // Soft neon glow halo behind focused/active slice
                                if (focusedIndex == null || isFocused) {
                                    drawArc(
                                        color = item.category.accentColor.copy(alpha = if (isFocused) 0.35f else 0.16f),
                                        startAngle = startAngle + gap / 2f,
                                        sweepAngle = effectiveSweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeW + 7.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }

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
                                style = MaterialTheme.fitStreakTypography.kpiNumber.copy(
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = focusedItem?.category?.label ?: "min",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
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
                            val rowShape = RoundedCornerShape(10.dp)
                            val interactionSource = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(rowShape)
                                    .background(
                                        if (isFocused) item.category.accentColor.copy(alpha = 0.20f)
                                        else Color(0x0DFFFFFF)
                                    )
                                    .border(
                                        width = 0.75.dp,
                                        color = if (isFocused) item.category.accentColor.copy(alpha = 0.55f) else GlassBorderSubtle,
                                        shape = rowShape
                                    )
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current
                                    ) {
                                        focusedIndex = if (isFocused) null else idx
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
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
                                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${item.minutes}m (${(item.percentage * 100).toInt()}%)",
                                    style = MaterialTheme.fitStreakTypography.chartTooltip,
                                    color = if (isFocused) CyanElectric else TextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                        if (breakdown.size > 5) {
                            Text(
                                text = "+${breakdown.size - 5} more categories",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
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
