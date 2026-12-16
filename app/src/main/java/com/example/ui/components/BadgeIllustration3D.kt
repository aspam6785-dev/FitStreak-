package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.BadgeRarity
import com.example.model.BadgeVisualType
import com.example.model.GamifiedBadge
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.fitStreakTypography
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun rarityAccentColor(rarity: BadgeRarity): Color = when (rarity) {
    BadgeRarity.BRONZE -> Color(0xFFD98841)
    BadgeRarity.SILVER -> Color(0xFFCBD5E1)
    BadgeRarity.GOLD -> Color(0xFFFBBF24)
    BadgeRarity.LEGENDARY -> Color(0xFFC084FC)
}

@Composable
fun BadgeRarityPill(
    rarity: BadgeRarity,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (isUnlocked) rarityAccentColor(rarity) else TextMuted
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = if (isUnlocked) 0.18f else 0.10f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (isUnlocked) 0.50f else 0.25f))
    ) {
        Text(
            text = rarity.label,
            style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                fontWeight = FontWeight.Bold
            ),
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun AnimatedMilestoneRing(
    progressFraction: Float,
    ringColors: List<Color>,
    modifier: Modifier = Modifier,
    size: Dp = 74.dp,
    strokeWidth: Dp = 7.dp,
    trackColor: Color = Color(0x28FFFFFF),
    centerContent: @Composable () -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()
    val animatedSweep by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow)
        },
        label = "milestone_ring_sweep"
    )
    val percent = (progressFraction.coerceIn(0f, 1f) * 100f).toInt()

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Progress $percent percent" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = ringColors + ringColors.first()
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedSweep * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun BadgeIllustration3D(
    badge: GamifiedBadge,
    modifier: Modifier = Modifier,
    size: Dp = 78.dp,
    animateUnlockPulse: Boolean = true
) {
    val reducedMotion = rememberReducedMotion()
    val pulseProgress = if (!badge.isUnlocked || reducedMotion || !animateUnlockPulse) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "badge_3d_pulse_${badge.id}")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "badge_glow_anim"
        )
        anim
    }

    val scale = if (badge.isUnlocked && !reducedMotion && animateUnlockPulse) {
        1f + pulseProgress * 0.035f
    } else {
        1f
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (badge.isUnlocked) 1f else 0.62f
            }
            .semantics {
                contentDescription = "${badge.title} ${badge.rarity.label} badge"
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.43f

            val accent = rarityAccentColor(badge.rarity)
            if (badge.isUnlocked) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.28f + pulseProgress * 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = r * 1.32f
                    ),
                    radius = r * 1.32f,
                    center = Offset(cx, cy)
                )
            }

            when (badge.rarity) {
                BadgeRarity.BRONZE -> drawBronzeCrest(cx, cy, r, badge.isUnlocked)
                BadgeRarity.SILVER -> drawSilverWingedShield(cx, cy, r, badge.isUnlocked)
                BadgeRarity.GOLD -> drawGoldScallopedCrest(cx, cy, r, badge.isUnlocked)
                BadgeRarity.LEGENDARY -> drawLegendaryCrystalCrest(cx, cy, r, badge.isUnlocked)
            }

            drawBadgeEmblem(
                visualType = badge.visualType,
                cx = cx,
                cy = cy + r * 0.03f,
                radius = r * 0.42f,
                isUnlocked = badge.isUnlocked,
                rarity = badge.rarity
            )
        }

        if (!badge.isUnlocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.30f).coerceAtLeast(18f).dp)
                    .clip(CircleShape)
                    .background(Color(0xE60B1228)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size((size.value * 0.17f).coerceAtLeast(11f).dp)
                )
            }
        }
    }
}

private fun DrawScope.drawBronzeCrest(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val lightRim = if (unlocked) Color(0xFFF7B977) else Color(0xFF64748B)
    val midMetal = if (unlocked) Color(0xFFB45E25) else Color(0xFF475569)
    val deepShadow = if (unlocked) Color(0xFF5D2709) else Color(0xFF1E293B)
    val innerFillTop = if (unlocked) Color(0xFF7B3813) else Color(0xFF334155)
    val innerFillBottom = if (unlocked) Color(0xFF3B1906) else Color(0xFF1A2438)

    val outerPath = Path().apply {
        moveTo(cx - r * 0.78f, cy - r * 0.88f)
        lineTo(cx - r * 0.30f, cy - r * 0.56f)
        lineTo(cx + r * 0.30f, cy - r * 0.56f)
        lineTo(cx + r * 0.78f, cy - r * 0.88f)
        lineTo(cx + r * 0.82f, cy + r * 0.16f)
        quadraticTo(cx + r * 0.72f, cy + r * 0.68f, cx, cy + r * 0.98f)
        quadraticTo(cx - r * 0.72f, cy + r * 0.68f, cx - r * 0.82f, cy + r * 0.16f)
        close()
    }
    // Drop shadow
    drawPath(
        path = outerPath,
        color = Color(0x55000000),
        style = Stroke(width = r * 0.14f, join = StrokeJoin.Round)
    )
    // Outer metallic bevel
    drawPath(
        path = outerPath,
        brush = Brush.linearGradient(
            colors = listOf(lightRim, midMetal, deepShadow),
            start = Offset(cx - r, cy - r),
            end = Offset(cx + r, cy + r)
        )
    )
    // Inner shield cavity
    val innerScale = 0.78f
    val innerPath = Path().apply {
        moveTo(cx - r * 0.72f * innerScale, cy - r * 0.70f * innerScale)
        lineTo(cx - r * 0.28f * innerScale, cy - r * 0.45f * innerScale)
        lineTo(cx + r * 0.28f * innerScale, cy - r * 0.45f * innerScale)
        lineTo(cx + r * 0.72f * innerScale, cy - r * 0.70f * innerScale)
        lineTo(cx + r * 0.76f * innerScale, cy + r * 0.14f * innerScale)
        quadraticTo(cx + r * 0.66f * innerScale, cy + r * 0.62f * innerScale, cx, cy + r * 0.88f * innerScale)
        quadraticTo(cx - r * 0.66f * innerScale, cy + r * 0.62f * innerScale, cx - r * 0.76f * innerScale, cy + r * 0.14f * innerScale)
        close()
    }
    drawPath(
        path = innerPath,
        brush = Brush.verticalGradient(listOf(innerFillTop, innerFillBottom))
    )
    drawPath(
        path = innerPath,
        color = lightRim.copy(alpha = 0.55f),
        style = Stroke(width = r * 0.06f, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawSilverWingedShield(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val brightSilver = if (unlocked) Color(0xFFF8FAFC) else Color(0xFF94A3B8)
    val midSilver = if (unlocked) Color(0xFF94A3B8) else Color(0xFF475569)
    val darkSilver = if (unlocked) Color(0xFF334155) else Color(0xFF1E293B)

    // Sculpted metallic left & right wings
    for (dir in listOf(-1f, 1f)) {
        val wingPath = Path().apply {
            moveTo(cx + dir * r * 0.45f, cy - r * 0.24f)
            lineTo(cx + dir * r * 1.06f, cy - r * 0.36f)
            quadraticTo(cx + dir * r * 0.96f, cy - r * 0.08f, cx + dir * r * 0.76f, cy - r * 0.04f)
            lineTo(cx + dir * r * 0.96f, cy + r * 0.06f)
            quadraticTo(cx + dir * r * 0.84f, cy + r * 0.28f, cx + dir * r * 0.50f, cy + r * 0.28f)
            close()
        }
        drawPath(
            path = wingPath,
            brush = Brush.verticalGradient(listOf(brightSilver, midSilver, darkSilver))
        )
        drawPath(
            path = wingPath,
            color = brightSilver.copy(alpha = 0.6f),
            style = Stroke(width = r * 0.04f, join = StrokeJoin.Round)
        )
    }

    val shieldPath = Path().apply {
        moveTo(cx, cy - r * 0.88f)
        lineTo(cx + r * 0.72f, cy - r * 0.62f)
        lineTo(cx + r * 0.68f, cy + r * 0.16f)
        quadraticTo(cx + r * 0.56f, cy + r * 0.66f, cx, cy + r * 0.96f)
        quadraticTo(cx - r * 0.56f, cy + r * 0.66f, cx - r * 0.68f, cy + r * 0.16f)
        lineTo(cx - r * 0.72f, cy - r * 0.62f)
        close()
    }
    drawPath(
        path = shieldPath,
        brush = Brush.linearGradient(
            colors = listOf(brightSilver, midSilver, darkSilver),
            start = Offset(cx - r * 0.7f, cy - r * 0.8f),
            end = Offset(cx + r * 0.7f, cy + r * 0.9f)
        )
    )
    drawPath(
        path = shieldPath,
        color = brightSilver.copy(alpha = 0.7f),
        style = Stroke(width = r * 0.06f, join = StrokeJoin.Round)
    )

    // Inner recessed plate
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(midSilver.copy(alpha = 0.95f), darkSilver),
            center = Offset(cx - r * 0.15f, cy - r * 0.15f),
            radius = r * 0.62f
        ),
        radius = r * 0.50f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawGoldScallopedCrest(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val goldLight = if (unlocked) Color(0xFFFEF08A) else Color(0xFF94A3B8)
    val goldMid = if (unlocked) Color(0xFFF59E0B) else Color(0xFF64748B)
    val goldDeep = if (unlocked) Color(0xFFB45309) else Color(0xFF334155)
    val skyRim = if (unlocked) Color(0xFF60A5FA) else Color(0xFF475569)
    val innerCream = if (unlocked) Color(0xFFFFFBEB) else Color(0xFF1E293B)

    val crestPath = Path().apply {
        moveTo(cx, cy - r * 0.96f)
        quadraticTo(cx + r * 0.42f, cy - r * 0.92f, cx + r * 0.80f, cy - r * 0.62f)
        lineTo(cx + r * 0.76f, cy + r * 0.22f)
        quadraticTo(cx + r * 0.58f, cy + r * 0.72f, cx, cy + r * 0.98f)
        quadraticTo(cx - r * 0.58f, cy + r * 0.72f, cx - r * 0.76f, cy + r * 0.22f)
        lineTo(cx - r * 0.80f, cy - r * 0.62f)
        quadraticTo(cx - r * 0.42f, cy - r * 0.92f, cx, cy - r * 0.96f)
        close()
    }
    drawPath(
        path = crestPath,
        brush = Brush.verticalGradient(listOf(skyRim, Color(0xFF1D4ED8)))
    )
    drawPath(
        path = crestPath,
        color = Color(0xCCFFFFFF),
        style = Stroke(width = r * 0.07f, join = StrokeJoin.Round)
    )

    // 3 small crown stars at top
    val starOffsets = listOf(
        Offset(cx - r * 0.34f, cy - r * 0.52f) to r * 0.11f,
        Offset(cx, cy - r * 0.62f) to r * 0.14f,
        Offset(cx + r * 0.34f, cy - r * 0.52f) to r * 0.11f
    )
    starOffsets.forEach { (center, sr) ->
        drawStarPolygon(center.x, center.y, sr, sr * 0.45f, 5, goldLight)
    }

    // Center raised golden coin
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(goldLight, goldMid, goldDeep),
            start = Offset(cx - r * 0.5f, cy - r * 0.3f),
            end = Offset(cx + r * 0.5f, cy + r * 0.6f)
        ),
        radius = r * 0.50f,
        center = Offset(cx, cy + r * 0.10f)
    )
    drawCircle(
        color = innerCream.copy(alpha = 0.25f),
        radius = r * 0.40f,
        center = Offset(cx, cy + r * 0.10f),
        style = Stroke(width = r * 0.05f)
    )
}

private fun DrawScope.drawLegendaryCrystalCrest(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val crystalBright = if (unlocked) Color(0xFFF3E8FF) else Color(0xFF94A3B8)
    val crystalMid = if (unlocked) Color(0xFFA855F7) else Color(0xFF64748B)
    val crystalDeep = if (unlocked) Color(0xFF4C1D95) else Color(0xFF1E293B)
    val cyanSpark = if (unlocked) CyanElectric else Color(0xFF475569)

    // Back 10-point faceted crystal burst
    drawStarPolygon(
        cx = cx,
        cy = cy,
        outerRadius = r * 1.02f,
        innerRadius = r * 0.68f,
        points = 8,
        brush = Brush.linearGradient(
            colors = listOf(crystalBright, crystalMid, crystalDeep),
            start = Offset(cx - r, cy - r),
            end = Offset(cx + r, cy + r)
        )
    )
    // Inner faceted diamond halo
    drawStarPolygon(
        cx = cx,
        cy = cy,
        outerRadius = r * 0.74f,
        innerRadius = r * 0.48f,
        points = 5,
        brush = Brush.verticalGradient(listOf(crystalBright, crystalMid))
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(cyanSpark.copy(alpha = 0.45f), crystalDeep.copy(alpha = 0.90f)),
            center = Offset(cx, cy),
            radius = r * 0.45f
        ),
        radius = r * 0.44f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = crystalBright.copy(alpha = 0.78f),
        radius = r * 0.44f,
        center = Offset(cx, cy),
        style = Stroke(width = r * 0.06f)
    )
}

private fun DrawScope.drawBadgeEmblem(
    visualType: BadgeVisualType,
    cx: Float,
    cy: Float,
    radius: Float,
    isUnlocked: Boolean,
    rarity: BadgeRarity
) {
    val highlight = if (isUnlocked) Color.White else Color(0xFFCBD5E1)
    val tint = if (isUnlocked) {
        when (rarity) {
            BadgeRarity.BRONZE -> Color(0xFFFFE4C4)
            BadgeRarity.SILVER -> Color(0xFFFFFFFF)
            BadgeRarity.GOLD -> Color(0xFFFFFFFF)
            BadgeRarity.LEGENDARY -> Color(0xFFFAF5FF)
        }
    } else {
        Color(0xFF94A3B8)
    }

    when (visualType) {
        BadgeVisualType.STREAK_3 -> drawFlameEmblem(cx, cy, radius, tint, Color(0xFFF59E0B), isUnlocked)
        BadgeVisualType.STREAK_7 -> {
            drawFlameEmblem(cx, cy, radius, tint, CyanElectric, isUnlocked)
            drawStarPolygon(cx, cy + radius * 0.25f, radius * 0.28f, radius * 0.13f, 4, Color.White)
        }
        BadgeVisualType.STREAK_14 -> {
            drawBoltEmblem(cx, cy, radius, tint)
            drawCircle(tint.copy(alpha = 0.45f), radius * 0.78f, Offset(cx, cy), style = Stroke(radius * 0.12f))
        }
        BadgeVisualType.STREAK_30 -> {
            drawCrownEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.ACTIVE_DAYS_100 -> {
            drawDiamondEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.FIRST_WORKOUT -> {
            drawStarPolygon(cx, cy, radius * 0.92f, radius * 0.42f, 4, tint)
        }
        BadgeVisualType.CYCLING_EXPLORER -> {
            drawWheelEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.RUNNING_EXPLORER -> {
            drawBoltEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.GYM_REGULAR -> {
            drawDumbbellEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.MULTI_ACTIVITY -> {
            drawPrismWheelEmblem(cx, cy, radius, isUnlocked)
        }
        BadgeVisualType.WATER_FIRST -> {
            drawDropletEmblem(cx, cy, radius, if (isUnlocked) Color(0xFF7DD3FC) else tint)
        }
        BadgeVisualType.WATER_STREAK_3 -> {
            drawDropletEmblem(cx - radius * 0.26f, cy + radius * 0.08f, radius * 0.72f, if (isUnlocked) CyanElectric else tint)
            drawDropletEmblem(cx + radius * 0.28f, cy - radius * 0.06f, radius * 0.72f, tint)
        }
        BadgeVisualType.WATER_STREAK_7 -> {
            drawDropletEmblem(cx, cy, radius * 0.95f, if (isUnlocked) CyanElectric else tint)
            drawStarPolygon(cx, cy + radius * 0.2f, radius * 0.26f, radius * 0.12f, 4, Color.White)
        }
        BadgeVisualType.WALKING_FIRST -> {
            drawFootstepEmblem(cx, cy, radius, if (isUnlocked) EmeraldPulse else tint)
        }
        BadgeVisualType.STEPS_3K -> {
            drawFootstepEmblem(cx - radius * 0.20f, cy, radius * 0.78f, tint)
            drawFootstepEmblem(cx + radius * 0.24f, cy - radius * 0.14f, radius * 0.66f, highlight.copy(alpha = 0.85f))
        }
        BadgeVisualType.STEPS_6K -> {
            drawCompassStarEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.STEPS_10K -> {
            drawTrophyEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.WALKING_7_DAYS -> {
            drawMountainPathEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.EXPLORER_FIRST_OPEN -> {
            drawCompassStarEmblem(cx, cy, radius * 0.92f, tint)
        }
        BadgeVisualType.EXPLORER_3_DAYS -> {
            drawSparkClusterEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.EXPLORER_7_DAYS -> {
            drawCompassStarEmblem(cx, cy, radius, if (isUnlocked) CyanElectric else tint)
        }
        BadgeVisualType.EXPLORER_30_DAYS -> {
            drawDiamondEmblem(cx, cy, radius, if (isUnlocked) PurpleGlow else tint)
        }
        BadgeVisualType.EXPLORER_ALL_SECTIONS -> {
            drawHexGridEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.MINUTES_500 -> {
            drawStopwatchEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.MINUTES_1000 -> {
            drawTrophyEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.MINUTES_5000 -> {
            drawCrownEmblem(cx, cy, radius, highlight)
        }
        BadgeVisualType.WEEKLY_GOAL_FIRST -> {
            drawCheckShieldEmblem(cx, cy, radius, tint)
        }
        BadgeVisualType.WEEKLY_GOALS_10 -> {
            drawTrophyEmblem(cx, cy, radius * 0.95f, highlight)
            drawStarPolygon(cx, cy - radius * 0.68f, radius * 0.26f, radius * 0.12f, 5, Color(0xFFFEF08A))
        }
    }
}

private fun DrawScope.drawStarPolygon(
    cx: Float,
    cy: Float,
    outerRadius: Float,
    innerRadius: Float,
    points: Int,
    color: Color
) {
    drawStarPolygon(
        cx = cx,
        cy = cy,
        outerRadius = outerRadius,
        innerRadius = innerRadius,
        points = points,
        brush = Brush.verticalGradient(listOf(color, color.copy(alpha = 0.85f)))
    )
}

private fun DrawScope.drawStarPolygon(
    cx: Float,
    cy: Float,
    outerRadius: Float,
    innerRadius: Float,
    points: Int,
    brush: Brush
) {
    val path = Path()
    val totalVertices = points * 2
    val startAngle = -PI / 2.0
    for (i in 0 until totalVertices) {
        val angle = startAngle + (i * PI / points)
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, brush = brush)
}

private fun DrawScope.drawFlameEmblem(
    cx: Float,
    cy: Float,
    r: Float,
    primary: Color,
    core: Color,
    unlocked: Boolean
) {
    val path = Path().apply {
        moveTo(cx, cy - r * 0.95f)
        quadraticTo(cx + r * 0.72f, cy - r * 0.10f, cx + r * 0.56f, cy + r * 0.54f)
        quadraticTo(cx + r * 0.36f, cy + r * 0.92f, cx, cy + r * 0.92f)
        quadraticTo(cx - r * 0.36f, cy + r * 0.92f, cx - r * 0.56f, cy + r * 0.54f)
        quadraticTo(cx - r * 0.72f, cy - r * 0.10f, cx, cy - r * 0.95f)
        close()
    }
    drawPath(path, primary)
    if (unlocked) {
        drawCircle(core.copy(alpha = 0.85f), r * 0.28f, Offset(cx, cy + r * 0.34f))
    }
}

private fun DrawScope.drawBoltEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx + r * 0.18f, cy - r * 0.92f)
        lineTo(cx - r * 0.48f, cy + r * 0.08f)
        lineTo(cx + r * 0.04f, cy + r * 0.08f)
        lineTo(cx - r * 0.18f, cy + r * 0.92f)
        lineTo(cx + r * 0.48f, cy - r * 0.08f)
        lineTo(cx - r * 0.04f, cy - r * 0.08f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawCrownEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - r * 0.78f, cy + r * 0.56f)
        lineTo(cx - r * 0.86f, cy - r * 0.34f)
        lineTo(cx - r * 0.36f, cy + r * 0.10f)
        lineTo(cx, cy - r * 0.62f)
        lineTo(cx + r * 0.36f, cy + r * 0.10f)
        lineTo(cx + r * 0.86f, cy - r * 0.34f)
        lineTo(cx + r * 0.78f, cy + r * 0.56f)
        close()
    }
    drawPath(path, color)
    drawRoundRect(
        color = color.copy(alpha = 0.85f),
        topLeft = Offset(cx - r * 0.74f, cy + r * 0.62f),
        size = Size(r * 1.48f, r * 0.22f),
        cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
    )
}

private fun DrawScope.drawDiamondEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy - r * 0.88f)
        lineTo(cx + r * 0.76f, cy)
        lineTo(cx, cy + r * 0.88f)
        lineTo(cx - r * 0.76f, cy)
        close()
    }
    drawPath(path, color)
    drawPath(path, Color.White.copy(alpha = 0.5f), style = Stroke(width = r * 0.10f))
}

private fun DrawScope.drawWheelEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color = color, radius = r * 0.76f, center = Offset(cx, cy), style = Stroke(width = r * 0.18f))
    drawCircle(color = color, radius = r * 0.20f, center = Offset(cx, cy))
    for (angleDeg in listOf(0f, 60f, 120f, 180f, 240f, 300f)) {
        val rad = angleDeg * (PI / 180.0)
        drawLine(
            color = color,
            start = Offset(cx, cy),
            end = Offset(cx + (cos(rad) * r * 0.74f).toFloat(), cy + (sin(rad) * r * 0.74f).toFloat()),
            strokeWidth = r * 0.10f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawDumbbellEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    drawLine(
        color = color,
        start = Offset(cx - r * 0.62f, cy),
        end = Offset(cx + r * 0.62f, cy),
        strokeWidth = r * 0.22f,
        cap = StrokeCap.Round
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - r * 0.80f, cy - r * 0.48f),
        size = Size(r * 0.28f, r * 0.96f),
        cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(cx + r * 0.52f, cy - r * 0.48f),
        size = Size(r * 0.28f, r * 0.96f),
        cornerRadius = CornerRadius(r * 0.10f, r * 0.10f)
    )
}

private fun DrawScope.drawPrismWheelEmblem(cx: Float, cy: Float, r: Float, unlocked: Boolean) {
    val colors = if (unlocked) {
        listOf(CyanElectric, PurplePrimary, EmeraldPulse, Color(0xFFF59E0B))
    } else {
        listOf(Color(0xFF94A3B8), Color(0xFF64748B), Color(0xFF94A3B8), Color(0xFF64748B))
    }
    colors.forEachIndexed { i, c ->
        drawArc(
            color = c,
            startAngle = i * 90f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.74f, cy - r * 0.74f),
            size = Size(r * 1.48f, r * 1.48f),
            style = Stroke(width = r * 0.24f, cap = StrokeCap.Round)
        )
    }
    drawCircle(Color.White, r * 0.20f, Offset(cx, cy))
}

private fun DrawScope.drawDropletEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy - r * 0.90f)
        cubicTo(
            cx + r * 0.72f, cy - r * 0.05f,
            cx + r * 0.72f, cy + r * 0.85f,
            cx, cy + r * 0.85f
        )
        cubicTo(
            cx - r * 0.72f, cy + r * 0.85f,
            cx - r * 0.72f, cy - r * 0.05f,
            cx, cy - r * 0.90f
        )
        close()
    }
    drawPath(path, color)
    drawArc(
        color = Color.White.copy(alpha = 0.65f),
        startAngle = 195f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.36f, cy - r * 0.10f),
        size = Size(r * 0.72f, r * 0.72f),
        style = Stroke(width = r * 0.11f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawFootstepEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    drawOval(
        color = color,
        topLeft = Offset(cx - r * 0.36f, cy - r * 0.56f),
        size = Size(r * 0.62f, r * 0.86f)
    )
    drawCircle(color, r * 0.22f, Offset(cx + r * 0.02f, cy + r * 0.58f))
}

private fun DrawScope.drawCompassStarEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.55f), r * 0.84f, Offset(cx, cy), style = Stroke(r * 0.10f))
    drawStarPolygon(cx, cy, r * 0.82f, r * 0.24f, 4, color)
}

private fun DrawScope.drawTrophyEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val cupPath = Path().apply {
        moveTo(cx - r * 0.58f, cy - r * 0.72f)
        lineTo(cx + r * 0.58f, cy - r * 0.72f)
        quadraticTo(cx + r * 0.54f, cy + r * 0.18f, cx, cy + r * 0.30f)
        quadraticTo(cx - r * 0.54f, cy + r * 0.18f, cx - r * 0.58f, cy - r * 0.72f)
        close()
    }
    drawPath(cupPath, color)
    drawLine(
        color = color,
        start = Offset(cx, cy + r * 0.26f),
        end = Offset(cx, cy + r * 0.68f),
        strokeWidth = r * 0.22f
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - r * 0.44f, cy + r * 0.62f),
        size = Size(r * 0.88f, r * 0.22f),
        cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
    )
}

private fun DrawScope.drawMountainPathEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - r * 0.82f, cy + r * 0.58f)
        lineTo(cx - r * 0.26f, cy - r * 0.46f)
        lineTo(cx + r * 0.06f, cy + r * 0.08f)
        lineTo(cx + r * 0.34f, cy - r * 0.28f)
        lineTo(cx + r * 0.82f, cy + r * 0.58f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawSparkClusterEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    drawStarPolygon(cx, cy - r * 0.12f, r * 0.62f, r * 0.22f, 4, color)
    drawStarPolygon(cx - r * 0.48f, cy + r * 0.42f, r * 0.30f, r * 0.12f, 4, color)
    drawStarPolygon(cx + r * 0.50f, cy + r * 0.36f, r * 0.26f, r * 0.10f, 4, color)
}

private fun DrawScope.drawHexGridEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val hexOffsets = listOf(
        Offset(cx, cy - r * 0.42f),
        Offset(cx - r * 0.40f, cy + r * 0.16f),
        Offset(cx + r * 0.40f, cy + r * 0.16f)
    )
    hexOffsets.forEach { pt ->
        drawCircle(color, r * 0.26f, pt)
    }
    drawLine(color, hexOffsets[0], hexOffsets[1], strokeWidth = r * 0.10f)
    drawLine(color, hexOffsets[0], hexOffsets[2], strokeWidth = r * 0.10f)
    drawLine(color, hexOffsets[1], hexOffsets[2], strokeWidth = r * 0.10f)
}

private fun DrawScope.drawStopwatchEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(color, r * 0.68f, Offset(cx, cy + r * 0.08f), style = Stroke(r * 0.16f))
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - r * 0.22f, cy - r * 0.86f),
        size = Size(r * 0.44f, r * 0.18f),
        cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
    )
    drawLine(
        color = color,
        start = Offset(cx, cy + r * 0.08f),
        end = Offset(cx + r * 0.30f, cy - r * 0.22f),
        strokeWidth = r * 0.14f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawCheckShieldEmblem(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx - r * 0.54f, cy + r * 0.04f)
        lineTo(cx - r * 0.14f, cy + r * 0.44f)
        lineTo(cx + r * 0.58f, cy - r * 0.40f)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = r * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
