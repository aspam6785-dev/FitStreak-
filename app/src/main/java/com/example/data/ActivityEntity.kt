package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val category: String,
    val dateIso: String,
    val minutes: Int,
    val energyRating: Int,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): ActivityRecord? {
        val parsedDate = CalendarDate.parseIsoOrNull(dateIso) ?: return null
        return ActivityRecord(
            id = id,
            title = title,
            category = ActivityCategory.fromName(category),
            date = parsedDate,
            minutes = minutes.coerceAtLeast(1),
            energyRating = energyRating.coerceIn(1, 5),
            isSample = isSample,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(record: ActivityRecord): ActivityEntity {
            return ActivityEntity(
                id = record.id,
                title = record.title,
                category = record.category.name,
                dateIso = record.date.isoString,
                minutes = record.minutes,
                energyRating = record.energyRating,
                isSample = record.isSample,
                createdAt = record.createdAt
            )
        }
    }
}
