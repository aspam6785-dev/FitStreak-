package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ActivityRecord
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.PurpleGlow
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.fitStreakTypography

@Composable
fun ActivityRecordCard(
    record: ActivityRecord,
    onEdit: (ActivityRecord) -> Unit,
    onDelete: (ActivityRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = record.category.accentColor

    GlassCard(
        modifier = modifier.testTag("activity_card_${record.id}"),
        borderColor = accent.copy(alpha = 0.34f),
        cornerRadius = 20.dp,
        contentPadding = 14.dp,
        onClick = { onEdit(record) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = record.category.icon,
                    contentDescription = record.category.label,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = record.title,
                        style = MaterialTheme.fitStreakTypography.cardHeading,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (record.isSample) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PurpleSoft,
                            border = BorderStroke(1.dp, PurplePrimary.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "Demo",
                                style = MaterialTheme.fitStreakTypography.chartAxisLabel.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = PurpleGlow,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = record.category.label,
                        style = MaterialTheme.fitStreakTypography.secondaryDescription.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = accent,
                        maxLines = 1
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextMuted
                    )
                    Text(
                        text = "${record.date.dayOfWeekShort()}, ${record.date.shortDisplay}",
                        style = MaterialTheme.fitStreakTypography.secondaryDescription,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${record.minutes} min",
                        style = MaterialTheme.fitStreakTypography.metricInline,
                        color = CyanElectric
                    )
                    EnergyRatingDots(rating = record.energyRating)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onEdit(record) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("edit_activity_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit ${record.title}",
                        tint = CyanElectric
                    )
                }
                IconButton(
                    onClick = { onDelete(record) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("delete_activity_${record.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete ${record.title}",
                        tint = CoralAlert
                    )
                }
            }
        }
    }
}
