package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.AlertSeverity
import com.example.domain.SmartAlert
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DeepBlackNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassButtonFill
import com.example.ui.theme.GlassCardHighlight
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyBase
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography

@Composable
fun FitStreakBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = MaterialTheme.fitStreakPalette
    val isDark = palette.isDark
    val bgBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                palette.backgroundBase,
                Color(0xFF0A1229),
                palette.backgroundSecondary,
                Color(0xFF060A18)
            ),
            start = Offset.Zero,
            end = Offset(1200f, 2200f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                palette.backgroundBase,
                palette.backgroundSecondary,
                Color(0xFFF6F9FF),
                Color(0xFFEAF0FF)
            ),
            start = Offset.Zero,
            end = Offset(1200f, 2200f)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        // Layer 1: Large blurred ambient light orbs tuned to dark/light mode and active accent
        Box(
            modifier = Modifier
                .fillMaxSize()
                .compatBlur(radius = 86.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                .drawBehind {
                    val primaryOrb = palette.accentPrimary
                    val secondaryOrb = palette.accentSecondary
                    val topAlpha = if (isDark) 0.55f else 0.24f
                    val midAlpha = if (isDark) 0.45f else 0.20f
                    val cyanAlpha = if (isDark) 0.36f else 0.16f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryOrb.copy(alpha = topAlpha),
                                primaryOrb.copy(alpha = topAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.12f, size.height * 0.11f),
                            radius = size.maxDimension * 0.40f
                        ),
                        radius = size.maxDimension * 0.40f,
                        center = Offset(size.width * 0.12f, size.height * 0.11f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                secondaryOrb.copy(alpha = midAlpha),
                                secondaryOrb.copy(alpha = midAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.90f, size.height * 0.25f),
                            radius = size.maxDimension * 0.42f
                        ),
                        radius = size.maxDimension * 0.42f,
                        center = Offset(size.width * 0.90f, size.height * 0.25f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF22D3EE).copy(alpha = cyanAlpha),
                                Color(0xFF22D3EE).copy(alpha = cyanAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.08f, size.height * 0.56f),
                            radius = size.maxDimension * 0.36f
                        ),
                        radius = size.maxDimension * 0.36f,
                        center = Offset(size.width * 0.08f, size.height * 0.56f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryOrb.copy(alpha = midAlpha * 0.9f),
                                primaryOrb.copy(alpha = midAlpha * 0.4f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.84f, size.height * 0.72f),
                            radius = size.maxDimension * 0.38f
                        ),
                        radius = size.maxDimension * 0.38f,
                        center = Offset(size.width * 0.84f, size.height * 0.72f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF22D3EE).copy(alpha = cyanAlpha * 0.88f),
                                secondaryOrb.copy(alpha = cyanAlpha * 0.4f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.45f, size.height * 0.93f),
                            radius = size.maxDimension * 0.34f
                        ),
                        radius = size.maxDimension * 0.34f,
                        center = Offset(size.width * 0.45f, size.height * 0.93f)
                    )
                }
        )

        if (isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x16080D1C),
                                Color(0x00080D1C),
                                Color(0x2E060A18)
                            )
                        )
                    )
            )
        }

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = GlassBorder,
    accentTint: Color = MaterialTheme.fitStreakPalette.accentPrimary,
    cornerRadius: Dp = 22.dp,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MaterialTheme.fitStreakPalette
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()

    val targetScale = when {
        reducedMotion -> 1f
        isPressed -> 0.985f
        isHovered -> 1.01f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "glass_card_scale"
    )

    val topGlassAlpha by animateFloatAsState(
        targetValue = if (palette.isDark) {
            if (isHovered) 0.22f else 0.16f
        } else {
            if (isHovered) 0.92f else 0.80f
        },
        animationSpec = tween(durationMillis = 180),
        label = "glass_top_alpha"
    )
    val bottomGlassAlpha by animateFloatAsState(
        targetValue = if (palette.isDark) {
            if (isHovered) 0.14f else 0.10f
        } else {
            if (isHovered) 0.14f else 0.08f
        },
        animationSpec = tween(durationMillis = 180),
        label = "glass_bottom_alpha"
    )
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isHovered) GlassBorderBright else borderColor,
        animationSpec = tween(durationMillis = 180),
        label = "glass_card_border"
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Soft outer ambient halo without muddying the translucent interior
            .drawBehind {
                val r = cornerRadius.toPx()
                drawRoundRect(
                    color = accentTint.copy(alpha = if (isHovered) 0.16f else 0.08f),
                    topLeft = Offset(-2.dp.toPx(), 2.dp.toPx()),
                    size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                    cornerRadius = CornerRadius(r + 2.dp.toPx(), r + 2.dp.toPx()),
                    style = Stroke(width = 6.dp.toPx())
                )
            }
            .clip(shape)
            .hoverable(interactionSource = interactionSource)
            .then(clickableModifier)
            // Translucent glass background (~10-18% opacity)
            .background(
                brush = Brush.linearGradient(
                    colors = if (palette.isDark) {
                        listOf(
                            Color.White.copy(alpha = topGlassAlpha),
                            Color.White.copy(alpha = (topGlassAlpha + bottomGlassAlpha) / 2f),
                            accentTint.copy(alpha = bottomGlassAlpha)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = topGlassAlpha),
                            Color(0xFFF6F9FF).copy(alpha = topGlassAlpha),
                            accentTint.copy(alpha = bottomGlassAlpha)
                        )
                    },
                    start = Offset.Zero,
                    end = Offset(900f, 900f)
                )
            )
            // Thin white outer glass edge (12-20% opacity) + subtle accent refraction
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassCardHighlight,
                        animatedBorderColor,
                        GlassBorderSubtle
                    )
                ),
                shape = shape
            )
    ) {
        // Blurred internal glass refraction layer behind foreground content
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 20.dp)
                .drawBehind {
                    // Subtle top-left frost specular bloom
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0x28FFFFFF),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.15f, 0f),
                            radius = size.maxDimension * 0.55f
                        ),
                        radius = size.maxDimension * 0.55f,
                        center = Offset(size.width * 0.15f, 0f)
                    )
                    // Subtle bottom-right accent dispersion
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentTint.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.88f, size.height),
                            radius = size.maxDimension * 0.45f
                        ),
                        radius = size.maxDimension * 0.45f,
                        center = Offset(size.width * 0.88f, size.height)
                    )
                }
        )

        // Subtle inner rim highlight (top & left edge sheen)
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(1.dp)
                .border(
                    width = 0.75.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0x36FFFFFF),
                            Color(0x0AFFFFFF),
                            Color.Transparent
                        )
                    ),
                    shape = RoundedCornerShape((cornerRadius - 1.dp).coerceAtLeast(4.dp))
                )
        )

        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun FitStreakGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = GlassBorder,
    accentGlow: Color = CyanElectric,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()

    val scale by animateFloatAsState(
        targetValue = when {
            reducedMotion || !enabled -> 1f
            isPressed -> 0.96f
            isHovered -> 1.02f
            else -> 1f
        },
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            spring(stiffness = Spring.StiffnessMediumLow)
        },
        label = "glass_button_scale"
    )

    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.48f
            }
            .clip(shape)
            .hoverable(interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        if (isHovered) Color(0x36FFFFFF) else GlassButtonFill,
                        accentGlow.copy(alpha = if (isHovered) 0.16f else 0.09f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x40FFFFFF),
                        borderColor,
                        accentGlow.copy(alpha = 0.25f)
                    )
                ),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 14.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x1EFFFFFF), Color.Transparent)
                    )
                )
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun FitStreakGradientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    gradientColors: List<Color> = listOf(
        MaterialTheme.fitStreakPalette.accentPrimary,
        MaterialTheme.fitStreakPalette.accentSecondary
    ),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val reducedMotion = rememberReducedMotion()

    val scale by animateFloatAsState(
        targetValue = when {
            reducedMotion || !enabled -> 1f
            isPressed -> 0.965f
            isHovered -> 1.02f
            else -> 1f
        },
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            spring(stiffness = Spring.StiffnessMediumLow)
        },
        label = "button_scale"
    )

    val shape = RoundedCornerShape(16.dp)
    val glowColor = gradientColors.firstOrNull() ?: PurplePrimary

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = TextOnAccent,
            disabledContainerColor = Color(0x28FFFFFF),
            disabledContentColor = TextMuted
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hoverable(interactionSource)
            .drawBehind {
                if (enabled) {
                    val r = 16.dp.toPx()
                    drawRoundRect(
                        color = glowColor.copy(alpha = if (isHovered) 0.34f else 0.18f),
                        topLeft = Offset(-2.dp.toPx(), 1.dp.toPx()),
                        size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                        cornerRadius = CornerRadius(r + 2.dp.toPx(), r + 2.dp.toPx()),
                        style = Stroke(width = 6.dp.toPx())
                    )
                }
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x52FFFFFF),
                        Color(0x1EFFFFFF)
                    )
                ),
                shape = shape
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = if (enabled) {
                        Brush.horizontalGradient(gradientColors)
                    } else {
                        Brush.horizontalGradient(listOf(Color(0x2864748B), Color(0x2864748B)))
                    },
                    shape = shape
                )
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun FitStreakLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(PurplePrimary.copy(alpha = 0.45f), Color.Transparent),
                        radius = this.size.maxDimension * 0.85f
                    )
                )
            }
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PurplePrimary, ElectricBlue, CyanElectric)
                )
            )
            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.65f)) {
            val w = this.size.width
            val h = this.size.height
            val path = Path().apply {
                moveTo(w * 0.05f, h * 0.58f)
                lineTo(w * 0.28f, h * 0.58f)
                lineTo(w * 0.42f, h * 0.16f)
                lineTo(w * 0.58f, h * 0.84f)
                lineTo(w * 0.72f, h * 0.40f)
                lineTo(w * 0.95f, h * 0.40f)
            }
            drawPath(
                path = path,
                color = Color.White,
                style = Stroke(
                    width = w * 0.14f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
fun FitStreakBrandHeader(
    streakDays: Int,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isExtraCompact = maxWidth < 340.dp
        val logoSize = if (isExtraCompact) 38.dp else 44.dp
        val logoGap = if (isExtraCompact) 10.dp else 12.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                FitStreakLogoMark(size = logoSize)
                Spacer(modifier = Modifier.width(logoGap))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "FitStreak",
                            style = MaterialTheme.fitStreakTypography.brandTitle,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x24FFFFFF),
                            border = BorderStroke(1.dp, GlassBorder)
                        ) {
                            Text(
                                text = "V2",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CyanElectric,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = "Move More. Stay Active. Build Your Streak.",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = CyanElectric,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (streakDays > 0) AmberStreak.copy(alpha = 0.18f) else Color(0x1EFFFFFF)
                    )
                    .border(
                        width = 1.dp,
                        color = if (streakDays > 0) AmberStreak.copy(alpha = 0.55f) else GlassBorder,
                        shape = RoundedCornerShape(50)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (isExtraCompact) 10.dp else 12.dp,
                        vertical = 7.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = "Streak",
                        tint = if (streakDays > 0) AmberStreak else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${streakDays}d",
                        style = MaterialTheme.fitStreakTypography.metricInline,
                        color = if (streakDays > 0) AmberStreak else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedGoalProgressBar(
    progressFraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    completed: Boolean = false
) {
    val reducedMotion = rememberReducedMotion()
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "goal_progress"
    )

    val percentText = "${(progressFraction * 100).toInt()}%"
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Color(0x24FFFFFF))
            .border(0.75.dp, GlassBorderSubtle, RoundedCornerShape(50))
            .semantics {
                contentDescription = "Goal progress $percentText"
            }
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(height)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = if (completed) {
                                listOf(ElectricBlue, CyanElectric, EmeraldPulse)
                            } else {
                                listOf(PurplePrimary, ElectricBlue, CyanElectric)
                            }
                        )
                    )
            )
        }
    }
}

@Composable
fun SmartAlertBanner(
    alert: SmartAlert,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val (accentColor, icon) = when (alert.severity) {
        AlertSeverity.WARNING -> AmberStreak to Icons.Rounded.WarningAmber
        AlertSeverity.SUCCESS -> EmeraldPulse to Icons.Rounded.CheckCircle
        AlertSeverity.INFO -> CyanElectric to Icons.Rounded.NotificationsActive
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val r = 22.dp.toPx()
                drawRoundRect(
                    color = accentColor.copy(alpha = if (isHovered && onClick != null) 0.22f else 0.12f),
                    topLeft = Offset(-2.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                    cornerRadius = CornerRadius(r + 2.dp.toPx(), r + 2.dp.toPx()),
                    style = Stroke(width = 5.dp.toPx())
                )
            }
            .clip(shape)
            .hoverable(interactionSource)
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
            // True translucent tinted glass (~14% opacity)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.17f),
                        Color(0x1EFFFFFF),
                        accentColor.copy(alpha = 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x3DFFFFFF),
                        accentColor.copy(alpha = if (isHovered && onClick != null) 0.85f else 0.55f),
                        Color(0x24FFFFFF)
                    )
                ),
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 18.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(28.dp.toPx(), size.height / 2f),
                            radius = size.maxDimension * 0.4f
                        ),
                        radius = size.maxDimension * 0.4f,
                        center = Offset(28.dp.toPx(), size.height / 2f)
                    )
                }
        )

        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .compatBlur(radius = 8.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.35f))
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.20f))
                        .border(0.75.dp, Color(0x40FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = alert.title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.fitStreakTypography.alertHeading,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = alert.message,
                    style = MaterialTheme.fitStreakTypography.alertMessage,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun EnergyRatingDots(
    rating: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics {
            contentDescription = "Energy rating $rating out of 5"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (i in 1..5) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = if (i <= rating) AmberStreak else Color(0x4494A3B8),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun MetricBentoTile(
    label: String,
    value: String,
    subtext: String,
    accentColor: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    numericValue: Int? = null,
    numericPrefix: String = "",
    numericSuffix: String = "",
    onClick: (() -> Unit)? = null
) {
    GlassCard(
        modifier = modifier,
        borderColor = accentColor.copy(alpha = 0.36f),
        accentTint = accentColor,
        cornerRadius = 22.dp,
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.fitStreakTypography.kpiLabel,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            // Soft neon icon glow behind frosted icon container
            Box(
                modifier = Modifier.size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .compatBlur(radius = 8.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                        .border(0.75.dp, Color(0x44FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        val valueStyle = MaterialTheme.fitStreakTypography.kpiNumber
        if (numericValue != null) {
            AnimatedCounterText(
                targetValue = numericValue,
                prefix = numericPrefix,
                suffix = numericSuffix,
                style = valueStyle,
                color = TextPrimary
            )
        } else {
            Text(
                text = value,
                style = valueStyle,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtext,
            style = MaterialTheme.fitStreakTypography.secondaryDescription,
            color = accentColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
