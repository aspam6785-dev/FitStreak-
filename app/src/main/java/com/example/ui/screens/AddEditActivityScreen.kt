package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.ValidationResult
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.ui.ActivityDraftPrefill
import com.example.ui.components.ActivityFormContent
import com.example.ui.components.LocalBottomOverlayPadding
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakTypography

@Composable
fun AddEditActivityScreen(
    editingRecord: ActivityRecord?,
    draftPrefill: ActivityDraftPrefill?,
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
    onCancelEdit: () -> Unit,
    onNavigateAfterEdit: () -> Unit,
    modifier: Modifier = Modifier,
    defaultCategory: ActivityCategory = ActivityCategory.WALKING,
    defaultEnergyRating: Int = 4
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = LocalBottomOverlayPadding.current
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (editingRecord != null) "Edit Activity" else "Add Activity",
                            style = MaterialTheme.fitStreakTypography.screenHeading,
                            color = TextPrimary
                        )
                        Text(
                            text = if (editingRecord != null) {
                                "Update session details and recalculate metrics immediately"
                            } else {
                                "Log a movement session to keep your streak alive"
                            },
                            style = MaterialTheme.fitStreakTypography.secondaryDescription,
                            color = TextMuted
                        )
                    }
                    if (editingRecord != null) {
                        IconButton(
                            onClick = {
                                onCancelEdit()
                                onNavigateAfterEdit()
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel editing",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                ActivityFormContent(
                    editingRecord = editingRecord,
                    draftPrefill = draftPrefill,
                    showInlineSuccessBanner = true,
                    onSave = onSave,
                    onCancel = if (editingRecord != null) {
                        {
                            onCancelEdit()
                            onNavigateAfterEdit()
                        }
                    } else null,
                    onSavedSuccess = {
                        if (editingRecord != null) {
                            onNavigateAfterEdit()
                        }
                    },
                    defaultCategory = defaultCategory,
                    defaultEnergyRating = defaultEnergyRating
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
