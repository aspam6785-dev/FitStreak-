package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccentColorOption
import com.example.model.ThemeMode
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.DarkDeepBlackNavy
import com.example.ui.theme.DarkTextMuted
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LightSlateBg
import com.example.ui.theme.LightTextMuted
import com.example.ui.theme.LightTextPrimary
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography
import com.example.ui.theme.resolveDarkTheme

@Composable
fun SettingsGroupHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val palette = MaterialTheme.fitStreakPalette
    Text(
        text = title.uppercase(),
        style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
            fontFamily = InterFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.7.sp
        ),
        color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted,
        modifier = modifier.padding(start = 6.dp, top = 8.dp, bottom = 2.dp)
    )
}

@Composable
fun SettingsGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = MaterialTheme.fitStreakPalette
    val shape = RoundedCornerShape(20.dp)
    val baseFill = if (palette.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xBD121C38),
                Color(0xA60B1226)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xE8FFFFFF),
                Color(0xD9F4F7FF)
            )
        )
    }
    val cardBorderColor = if (palette.isDark) Color(0x24FFFFFF) else palette.glassBorder

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (palette.isDark) 10.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.42f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.50f else 0.14f)
            )
            .clip(shape)
            .background(baseFill)
            .border(width = 0.75.dp, color = cardBorderColor, shape = shape)
    ) {
        // Separate blurred background tint layer behind unblurred foreground content
        Box(
            modifier = Modifier
                .matchParentSize()
                .compatBlur(radius = 12.dp)
                .background(
                    if (palette.isDark) Color(0x14FFFFFF) else Color(0x26FFFFFF)
                )
        )

        // Foreground content remains 100% sharp and unblurred
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    val palette = MaterialTheme.fitStreakPalette
    HorizontalDivider(
        modifier = modifier.padding(start = 52.dp, end = 16.dp),
        thickness = 0.75.dp,
        color = palette.dividerSubtle
    )
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val palette = MaterialTheme.fitStreakPalette
    val feedback = rememberInteractionFeedback()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clickable {
                feedback()
                onCheckedChange(!checked)
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.fitStreakTypography.body.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 15.5.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = { newVal ->
                feedback()
                onCheckedChange(newVal)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnAccent,
                checkedTrackColor = palette.accentPrimary,
                checkedBorderColor = Color.Transparent,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = palette.switchTrackOff,
                uncheckedBorderColor = palette.glassBorder
            )
        )
    }
}

@Composable
fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    description: String? = null,
    trailingValue: String? = null,
    tint: Color? = null,
    trailingIcon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null
) {
    val feedback = rememberInteractionFeedback()
    val effectiveTint = tint ?: TextPrimary
    val iconTint = tint ?: TextSecondary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable {
                feedback()
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        val palette = MaterialTheme.fitStreakPalette
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.fitStreakTypography.body.copy(
                    fontFamily = InterFontFamily,
                    fontSize = 15.5.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = effectiveTint,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
                )
            }
        }
        if (!trailingValue.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = trailingValue,
                style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.fitStreakPalette.accentOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun SettingsExpandableRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingValue: String? = null,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    expandedContent: @Composable ColumnScope.() -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val feedback = rememberInteractionFeedback()
    val palette = MaterialTheme.fitStreakPalette
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (reducedMotion) tween(0) else tween(200),
        label = "expand_chevron"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable {
                    feedback()
                    onToggleExpand()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .let { if (testTag != null) it.testTag(testTag) else it },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.fitStreakTypography.body.copy(
                        fontFamily = InterFontFamily,
                        fontSize = 15.5.sp,
                        lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                            fontFamily = InterFontFamily,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = if (palette.isDark) Color(0xFFB3C2D8) else TextMuted
                    )
                }
            }
            if (!trailingValue.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = trailingValue,
                    style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.accentOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = TextMuted,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = if (reducedMotion) fadeIn(tween(0)) else (expandVertically(tween(220)) + fadeIn(tween(200))),
            exit = if (reducedMotion) fadeOut(tween(0)) else (shrinkVertically(tween(180)) + fadeOut(tween(140)))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 52.dp, end = 16.dp, bottom = 14.dp),
                content = expandedContent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> SettingsOptionChipGroup(
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    dotColorOf: ((T) -> Color)? = null
) {
    val palette = MaterialTheme.fitStreakPalette
    val feedback = rememberInteractionFeedback()

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            val chipTint = dotColorOf?.invoke(option) ?: palette.accentPrimary
            val displayColor = if (!palette.isDark && chipTint == CyanElectric) {
                Color(0xFF0E7490)
            } else {
                chipTint
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) {
                    chipTint.copy(alpha = if (palette.isDark) 0.22f else 0.14f)
                } else {
                    palette.rowPressedOverlay
                },
                border = BorderStroke(
                    width = if (isSelected) 1.25.dp else 0.75.dp,
                    color = if (isSelected) displayColor else palette.glassBorder
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        feedback()
                        onSelect(option)
                    }
                    .testTag("${testTagPrefix}_$index")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dotColorOf != null) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(chipTint)
                                .border(0.75.dp, Color(0x66FFFFFF), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = labelOf(option),
                        style = MaterialTheme.fitStreakTypography.chipLabel.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isSelected) TextPrimary else TextSecondary
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = displayColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ThemePreviewCard(
    themeMode: ThemeMode,
    accentOption: AccentColorOption,
    modifier: Modifier = Modifier
) {
    val previewDark = resolveDarkTheme(themeMode)
    val accentColor = when (accentOption) {
        AccentColorOption.PURPLE -> PurplePrimary
        AccentColorOption.BLUE -> ElectricBlue
        AccentColorOption.CYAN -> CyanElectric
    }
    val secondaryColor = when (accentOption) {
        AccentColorOption.PURPLE -> ElectricBlue
        AccentColorOption.BLUE -> CyanElectric
        AccentColorOption.CYAN -> ElectricBlue
    }
    val bgBrush = if (previewDark) {
        Brush.linearGradient(listOf(DarkDeepBlackNavy, Color(0xFF101B3A)))
    } else {
        Brush.linearGradient(listOf(LightSlateBg, Color(0xFFFFFFFF)))
    }
    val cardColor = if (previewDark) Color(0x22FFFFFF) else Color(0xE6FFFFFF)
    val borderColor = if (previewDark) Color(0x2DFFFFFF) else Color(0x3364748B)
    val titleColor = if (previewDark) DarkTextPrimary else LightTextPrimary
    val mutedColor = if (previewDark) DarkTextMuted else LightTextMuted

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_theme_preview"),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(0.75.dp, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Theme Preview",
                            style = MaterialTheme.fitStreakTypography.kpiLabel.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = titleColor
                        )
                        Text(
                            text = "${themeMode.label} • ${accentOption.label} (${accentOption.hexLabel})",
                            style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                            color = mutedColor
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.2f),
                        border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "7d",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = titleColor
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cardColor,
                    border = BorderStroke(0.75.dp, borderColor)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Weekly Goal",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel,
                                color = mutedColor
                            )
                            Text(
                                text = "82%",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accentColor
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (previewDark) Color(0x24FFFFFF) else Color(0x2264748B))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.82f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(accentColor, secondaryColor)))
                            )
                        }
                    }
                }
            }
        }
    }
}
