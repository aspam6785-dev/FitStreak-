package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.ValidationResult
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import com.example.ui.ActivityDraftPrefill
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakPalette
import com.example.ui.theme.fitStreakTypography

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ActivityFormContent(
    editingRecord: ActivityRecord?,
    draftPrefill: ActivityDraftPrefill?,
    showInlineSuccessBanner: Boolean,
    onSave: (
        id: Long,
        title: String,
        dateInput: String,
        category: ActivityCategory?,
        minutesInput: String,
        energyRating: Int,
        isSample: Boolean,
        createdAt: Long
    ) -> ValidationResult,
    onCancel: (() -> Unit)?,
    onSavedSuccess: (ActivityRecord) -> Unit,
    modifier: Modifier = Modifier,
    defaultCategory: ActivityCategory = ActivityCategory.WALKING,
    defaultEnergyRating: Int = 4
) {
    val today = remember { CalendarDate.today() }

    var titleInput by rememberSaveable(editingRecord?.id, draftPrefill?.title) {
        mutableStateOf(editingRecord?.title ?: draftPrefill?.title ?: "")
    }
    var dateInput by rememberSaveable(editingRecord?.id) {
        mutableStateOf(editingRecord?.date?.isoString ?: today.isoString)
    }
    var selectedCategoryName by rememberSaveable(
        editingRecord?.id,
        draftPrefill?.category?.name,
        defaultCategory.name
    ) {
        mutableStateOf(
            (editingRecord?.category ?: draftPrefill?.category ?: defaultCategory).name
        )
    }
    var selectedCategory by remember(selectedCategoryName) {
        mutableStateOf<ActivityCategory?>(ActivityCategory.fromName(selectedCategoryName))
    }
    var minutesInput by rememberSaveable(editingRecord?.id, draftPrefill?.minutes) {
        mutableStateOf(
            when {
                editingRecord != null -> editingRecord.minutes.toString()
                draftPrefill?.minutes != null -> draftPrefill.minutes.toString()
                else -> "30"
            }
        )
    }
    var energyRating by rememberSaveable(editingRecord?.id, defaultEnergyRating) {
        mutableIntStateOf(editingRecord?.energyRating ?: defaultEnergyRating.coerceIn(1, 5))
    }

    var dateError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var minutesError by remember { mutableStateOf<String?>(null) }
    var energyError by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(editingRecord?.id, draftPrefill) {
        dateError = null
        categoryError = null
        minutesError = null
        energyError = null
        successMessage = null
    }

    if (showDatePicker) {
        val initialDate = CalendarDate.parseIsoOrNull(dateInput) ?: today
        val todayUtcMillis = today.toEpochDay() * 86_400_000L
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDate.toEpochDay() * 86_400_000L,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayUtcMillis
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = CalendarDate.fromEpochDay(CalendarDate.epochDayFromUtcMillis(millis))
                            dateInput = picked.isoString
                            dateError = null
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select", color = CyanElectric)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanElectric,
        unfocusedBorderColor = GlassBorder,
        errorBorderColor = CoralAlert,
        focusedLabelColor = CyanElectric,
        unfocusedLabelColor = TextMuted,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = CyanElectric
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showInlineSuccessBanner) {
            AnimatedVisibility(visible = successMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldSoft,
                    border = BorderStroke(1.dp, EmeraldPulse.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_activity_success_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldPulse
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = successMessage.orEmpty(),
                            style = MaterialTheme.fitStreakTypography.alertMessage,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Session Name & Date Picker
        GlassCard {
            Text(
                text = "Session Details",
                style = MaterialTheme.fitStreakTypography.cardHeading,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = titleInput,
                onValueChange = {
                    titleInput = it
                    successMessage = null
                },
                label = { Text("Activity Name (optional)") },
                placeholder = { Text("e.g., Morning Park Walk") },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_title_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = dateInput,
                onValueChange = {
                    dateInput = it
                    dateError = null
                    successMessage = null
                },
                label = { Text("Date (YYYY-MM-DD) *") },
                isError = dateError != null,
                supportingText = dateError?.let { err -> { Text(err, color = CoralAlert) } },
                trailingIcon = {
                    IconButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_date_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Open calendar date picker",
                            tint = CyanElectric
                        )
                    }
                },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_date_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf(
                    "Today" to today,
                    "Yesterday" to today.minusDays(1),
                    "2 Days Ago" to today.minusDays(2)
                )
                presets.forEach { (label, presetDate) ->
                    val selected = dateInput.trim() == presetDate.isoString
                    FilterChip(
                        selected = selected,
                        onClick = {
                            dateInput = presetDate.isoString
                            dateError = null
                            successMessage = null
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurplePrimary.copy(alpha = 0.25f),
                            selectedLabelColor = CyanElectric,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        // Activity Category Selector
        GlassCard {
            Text(
                text = "Activity Category *",
                style = MaterialTheme.fitStreakTypography.cardHeading,
                color = TextPrimary
            )
            if (categoryError != null) {
                Text(
                    text = categoryError.orEmpty(),
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = CoralAlert,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityCategory.entries.forEach { category ->
                    val isSelected = selectedCategory == category
                    val chipScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "cat_chip_scale"
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            category.accentColor.copy(alpha = 0.24f)
                        } else {
                            Color(0x1CFFFFFF)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) category.accentColor else GlassBorder
                        ),
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                            }
                            .minimumInteractiveComponentSize()
                            .clickable {
                                selectedCategoryName = category.name
                                selectedCategory = category
                                categoryError = null
                                successMessage = null
                            }
                            .testTag("category_chip_${category.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = if (isSelected) category.accentColor else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = category.label,
                                style = MaterialTheme.fitStreakTypography.chipLabel.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) TextPrimary else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Active Minutes & Energy Rating (1-5)
        GlassCard {
            Text(
                text = "Duration & Energy",
                style = MaterialTheme.fitStreakTypography.cardHeading,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = minutesInput,
                onValueChange = {
                    minutesInput = it
                    minutesError = null
                    successMessage = null
                },
                label = { Text("Active Minutes *") },
                placeholder = { Text("Enter positive whole minutes (e.g., 30)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = minutesError != null,
                supportingText = minutesError?.let { err -> { Text(err, color = CoralAlert) } },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("activity_minutes_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(15, 20, 30, 45, 60).forEach { presetMin ->
                    val selected = minutesInput.trim() == presetMin.toString()
                    FilterChip(
                        selected = selected,
                        onClick = {
                            minutesInput = presetMin.toString()
                            minutesError = null
                            successMessage = null
                        },
                        label = { Text("${presetMin}m") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanElectric.copy(alpha = 0.22f),
                            selectedLabelColor = CyanElectric,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Energy After Activity (1–5) *",
                    style = MaterialTheme.fitStreakTypography.kpiLabel.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary
                )
                Text(
                    text = "$energyRating / 5",
                    style = MaterialTheme.fitStreakTypography.metricInline,
                    color = AmberStreak
                )
            }

            if (energyError != null) {
                Text(
                    text = energyError.orEmpty(),
                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                    color = CoralAlert
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (1..5).forEach { level ->
                    val selected = energyRating == level
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) AmberStreak.copy(alpha = 0.22f) else Color(0x1CFFFFFF),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) AmberStreak else GlassBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clickable {
                                energyRating = level
                                energyError = null
                                successMessage = null
                            }
                            .testTag("energy_rating_$level")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = "Energy $level",
                                tint = if (selected) AmberStreak else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "$level",
                                style = MaterialTheme.fitStreakTypography.metricInline,
                                color = if (selected) AmberStreak else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Save / Cancel Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onCancel != null) {
                FitStreakGlassButton(
                    onClick = onCancel,
                    accentGlow = CyanElectric,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.fitStreakTypography.buttonLabel,
                        color = TextSecondary
                    )
                }
            }

            FitStreakGradientButton(
                onClick = {
                    val result = onSave(
                        editingRecord?.id ?: 0L,
                        titleInput,
                        dateInput,
                        selectedCategory,
                        minutesInput,
                        energyRating,
                        editingRecord?.isSample ?: false,
                        editingRecord?.createdAt ?: System.currentTimeMillis()
                    )
                    when (result) {
                        is ValidationResult.Invalid -> {
                            dateError = result.dateError
                            categoryError = result.categoryError
                            minutesError = result.minutesError
                            energyError = result.energyError
                            successMessage = null
                        }
                        is ValidationResult.Valid -> {
                            dateError = null
                            categoryError = null
                            minutesError = null
                            energyError = null
                            successMessage = "Activity saved: ${result.record.title} (${result.record.minutes} min on ${result.record.date.isoString})"
                            if (editingRecord == null) {
                                titleInput = ""
                            }
                            onSavedSuccess(result.record)
                        }
                    }
                },
                gradientColors = listOf(PurplePrimary, ElectricBlue),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("save_activity_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingRecord != null) "Update Activity" else "Save Activity",
                    style = MaterialTheme.fitStreakTypography.buttonLabel
                )
            }
        }
    }
}

@Composable
fun AnimatedAddActivityModal(
    visible: Boolean,
    editingRecord: ActivityRecord?,
    draftPrefill: ActivityDraftPrefill?,
    onDismiss: () -> Unit,
    onSave: (
        id: Long,
        title: String,
        dateInput: String,
        category: ActivityCategory?,
        minutesInput: String,
        energyRating: Int,
        isSample: Boolean,
        createdAt: Long
    ) -> ValidationResult,
    defaultCategory: ActivityCategory = ActivityCategory.WALKING,
    defaultEnergyRating: Int = 4
) {
    if (!visible) return

    val reducedMotion = rememberReducedMotion()
    val palette = MaterialTheme.fitStreakPalette
    var animateContent by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        animateContent = true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (palette.isDark) Color(0xAA040711) else Color(0x660F172A))
                .clickable(onClick = onDismiss)
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = animateContent,
                enter = if (reducedMotion) fadeIn(tween(0)) else (
                    fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    ),
                exit = if (reducedMotion) fadeOut(tween(0)) else (
                    fadeOut(tween(150)) + scaleOut(targetScale = 0.95f)
                    )
            ) {
                val modalShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .heightIn(max = 760.dp)
                        .clickable(enabled = false, onClick = {})
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (palette.isDark) {
                                    listOf(
                                        Color(0xD90A1228),
                                        Color(0xCC0D1836),
                                        Color(0xD9080D1C)
                                    )
                                } else {
                                    listOf(
                                        Color(0xF5FFFFFF),
                                        Color(0xF0F1F5FF),
                                        Color(0xF5F8FAFF)
                                    )
                                }
                            ),
                            shape = modalShape
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    palette.glassCardHighlight,
                                    palette.accentPrimary.copy(alpha = 0.55f),
                                    CyanElectric.copy(alpha = 0.45f)
                                )
                            ),
                            shape = modalShape
                        )
                        .testTag("add_activity_modal")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (editingRecord != null) "Edit Activity" else "Quick Log Activity",
                                    style = MaterialTheme.fitStreakTypography.screenHeading,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Updates stats, charts, and smart alerts immediately",
                                    style = MaterialTheme.fitStreakTypography.secondaryDescription,
                                    color = CyanElectric
                                )
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("close_activity_modal_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close activity modal",
                                    tint = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                        ) {
                            ActivityFormContent(
                                editingRecord = editingRecord,
                                draftPrefill = draftPrefill,
                                showInlineSuccessBanner = false,
                                onSave = onSave,
                                onCancel = onDismiss,
                                onSavedSuccess = { onDismiss() },
                                defaultCategory = defaultCategory,
                                defaultEnergyRating = defaultEnergyRating
                            )
                        }
                    }
                }
            }
        }
    }
}
