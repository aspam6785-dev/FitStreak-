package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate
import com.example.ui.FitStreakUiState
import com.example.ui.components.ActivityRecordCard
import com.example.ui.components.FitStreakGlassButton
import com.example.ui.components.FitStreakGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    uiState: FitStreakUiState,
    onSearchChange: (String) -> Unit,
    onCategoryFilterChange: (ActivityCategory?) -> Unit,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    onEditActivity: (ActivityRecord) -> Unit,
    onDeleteActivity: (ActivityRecord) -> Unit,
    onNavigateToAdd: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filter = uiState.filterState
    var activeDatePickerTarget by rememberSaveable { mutableStateOf<String?>(null) }

    activeDatePickerTarget?.let { target ->
        key(target) {
            val currentText = if (target == "start") filter.startDateInput else filter.endDateInput
            val initialDate = CalendarDate.parseIsoOrNull(currentText) ?: CalendarDate.today()
            val pickerState = rememberDatePickerState(
                initialSelectedDateMillis = initialDate.toEpochDay() * 86_400_000L
            )
            DatePickerDialog(
                onDismissRequest = { activeDatePickerTarget = null },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let { millis ->
                                val picked = CalendarDate.fromEpochDay(CalendarDate.epochDayFromUtcMillis(millis)).isoString
                                if (target == "start") onStartDateChange(picked)
                                else onEndDateChange(picked)
                            }
                            activeDatePickerTarget = null
                        }
                    ) {
                    Text("Apply", color = CyanElectric)
                }
            },
                dismissButton = {
                    TextButton(onClick = { activeDatePickerTarget = null }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CyanElectric,
        unfocusedBorderColor = GlassBorder,
        focusedLabelColor = CyanElectric,
        unfocusedLabelColor = TextMuted,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = CyanElectric
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = LocalBottomOverlayPadding.current
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Activity History",
                            style = MaterialTheme.fitStreakTypography.screenHeading,
                            color = TextPrimary
                        )
                        Text(
                            text = "${uiState.filteredRecords.size} of ${uiState.allRecords.size} sessions shown (newest first)",
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = TextMuted
                        )
                    }
                    if (filter.hasActiveFilters) {
                        TextButton(
                            onClick = onClearFilters,
                            modifier = Modifier.testTag("clear_filters_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterAltOff,
                                contentDescription = null,
                                tint = CoralAlert,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Clear",
                                style = MaterialTheme.fitStreakTypography.buttonLabel,
                                color = CoralAlert
                            )
                        }
                    }
                }
            }

            // F4: Search, Category & Date Range Filters
            item {
                GlassCard(contentPadding = 14.dp) {
                    OutlinedTextField(
                        value = filter.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search by activity name or category...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = CyanElectric
                            )
                        },
                        trailingIcon = {
                            if (filter.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Clear,
                                        contentDescription = "Clear search",
                                        tint = TextMuted
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        colors = textFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = filter.selectedCategory == null,
                                onClick = { onCategoryFilterChange(null) },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanElectric.copy(alpha = 0.22f),
                                    selectedLabelColor = CyanElectric,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("filter_category_all")
                            )
                        }
                        items(ActivityCategory.entries) { category ->
                            val selected = filter.selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onCategoryFilterChange(if (selected) null else category)
                                },
                                label = { Text(category.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = if (selected) category.accentColor else TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = category.accentColor.copy(alpha = 0.2f),
                                    selectedLabelColor = TextPrimary,
                                    labelColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("filter_category_${category.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = filter.startDateInput,
                            onValueChange = onStartDateChange,
                            label = { Text("From") },
                            placeholder = { Text("YYYY-MM-DD") },
                            trailingIcon = {
                                IconButton(
                                    onClick = { activeDatePickerTarget = "start" },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "Pick start date",
                                        tint = CyanElectric,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            singleLine = true,
                            colors = textFieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("filter_start_date")
                        )

                        OutlinedTextField(
                            value = filter.endDateInput,
                            onValueChange = onEndDateChange,
                            label = { Text("To") },
                            placeholder = { Text("YYYY-MM-DD") },
                            trailingIcon = {
                                IconButton(
                                    onClick = { activeDatePickerTarget = "end" },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "Pick end date",
                                        tint = CyanElectric,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            singleLine = true,
                            colors = textFieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("filter_end_date")
                        )
                    }

                    if (uiState.dateFilterError != null) {
                        Text(
                            text = uiState.dateFilterError,
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = CoralAlert,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }

            if (uiState.allRecords.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.testTag("history_empty_state")) {
                        Image(
                            painter = painterResource(id = R.drawable.img_fitstreak_empty_1796999005550),
                            contentDescription = "No activities recorded illustration",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No activities recorded yet",
                            style = MaterialTheme.fitStreakTypography.cardHeading,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Start moving today or load fictional demo records to explore filtering, charts, and streaks.",
                            style = MaterialTheme.fitStreakTypography.body,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FitStreakGradientButton(
                                onClick = onNavigateToAdd,
                                gradientColors = listOf(PurplePrimary, ElectricBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "Log Activity",
                                    style = MaterialTheme.fitStreakTypography.buttonLabel
                                )
                            }
                            FitStreakGlassButton(
                                onClick = onLoadSampleData,
                                borderColor = EmeraldPulse.copy(alpha = 0.5f),
                                accentGlow = EmeraldPulse,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "Load Demo",
                                    color = EmeraldPulse,
                                    style = MaterialTheme.fitStreakTypography.buttonLabel
                                )
                            }
                        }
                    }
                }
            } else if (uiState.filteredRecords.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.testTag("history_no_matches")) {
                        Text(
                            text = "No matching activities",
                            style = MaterialTheme.fitStreakTypography.cardHeading,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try adjusting your search query, category chip, or date range.",
                            style = MaterialTheme.fitStreakTypography.body,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FitStreakGlassButton(
                            onClick = onClearFilters,
                            borderColor = CyanElectric.copy(alpha = 0.5f),
                            accentGlow = CyanElectric,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = "Clear All Filters",
                                color = CyanElectric,
                                style = MaterialTheme.fitStreakTypography.buttonLabel
                            )
                        }
                    }
                }
            } else {
                items(uiState.filteredRecords, key = { it.id }) { record ->
                    ActivityRecordCard(
                        record = record,
                        onEdit = onEditActivity,
                        onDelete = onDeleteActivity
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
