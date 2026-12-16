package com.example.ui.components

import android.os.Build
import android.provider.Settings
import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Immutable
data class FitStreakMotionPreferences(
    val animationsEnabled: Boolean = true,
    val reducedMotionEnabled: Boolean = false,
    val hapticFeedbackEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = false
)

val LocalBottomOverlayPadding = compositionLocalOf { 16.dp }
val LocalFitStreakMotionPreferences = compositionLocalOf { FitStreakMotionPreferences() }

fun Modifier.compatBlur(
    radius: Dp,
    edgeTreatment: BlurredEdgeTreatment = BlurredEdgeTreatment.Rectangle
): Modifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radius > 0.dp) {
    this.blur(radius = radius, edgeTreatment = edgeTreatment)
} else {
    this
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val prefs = LocalFitStreakMotionPreferences.current
    val systemReduced = remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
    return systemReduced || prefs.reducedMotionEnabled || !prefs.animationsEnabled
}

@Composable
fun rememberInteractionFeedback(): () -> Unit {
    val prefs = LocalFitStreakMotionPreferences.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    return remember(prefs.hapticFeedbackEnabled, prefs.soundEffectsEnabled, haptic, view) {
        {
            if (prefs.hapticFeedbackEnabled) {
                runCatching {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
            if (prefs.soundEffectsEnabled) {
                runCatching {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                }
            }
        }
    }
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    suffix: String = "",
    prefix: String = "",
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    val reducedMotion = rememberReducedMotion()
    val animatedNumber by animateIntAsState(
        targetValue = targetValue,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 0)
        } else {
            tween(durationMillis = 550, easing = FastOutSlowInEasing)
        },
        label = "counter_anim"
    )
    val displayNumber = if (reducedMotion) targetValue else animatedNumber
    Text(
        text = "$prefix$displayNumber$suffix",
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    var visible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            visible = true
        } else {
            delay((index.coerceAtMost(8) * 45L))
            visible = true
        }
    }

    if (reducedMotion) {
        Box(modifier = modifier) { content() }
    } else {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(260)) + slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 6 }
            ),
            modifier = modifier
        ) {
            content()
        }
    }
}

@Composable
fun SkeletonShimmerBlock(
    height: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp
) {
    val reducedMotion = rememberReducedMotion()
    val shimmerX = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_offset"
        )
        anim
    }

    val brush = Brush.linearGradient(
        colors = listOf(
            Color(0x2264748B),
            Color(0x448B5CF6),
            Color(0x2264748B)
        ),
        start = Offset(shimmerX * 600f - 200f, 0f),
        end = Offset(shimmerX * 600f + 200f, 120f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
fun DashboardSkeletonLoader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = LocalBottomOverlayPadding.current + 16.dp
            ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SkeletonShimmerBlock(height = 52.dp, cornerRadius = 16.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonShimmerBlock(height = 104.dp, cornerRadius = 20.dp, modifier = Modifier.weight(1f))
            SkeletonShimmerBlock(height = 104.dp, cornerRadius = 20.dp, modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonShimmerBlock(height = 104.dp, cornerRadius = 20.dp, modifier = Modifier.weight(1f))
            SkeletonShimmerBlock(height = 104.dp, cornerRadius = 20.dp, modifier = Modifier.weight(1f))
        }
        SkeletonShimmerBlock(height = 110.dp, cornerRadius = 20.dp)
        SkeletonShimmerBlock(height = 220.dp, cornerRadius = 20.dp)
        Spacer(modifier = Modifier.height(8.dp))
    }
}
