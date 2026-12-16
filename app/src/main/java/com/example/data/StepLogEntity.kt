package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.CalendarDate
import com.example.model.StepLog

@Entity(tableName = "step_logs")
data class StepLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateIso: String,
    val steps: Int,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): StepLog? {
        val parsedDate = CalendarDate.parseIsoOrNull(dateIso) ?: return null
        return StepLog(
            id = id,
            date = parsedDate,
            steps = steps.coerceAtLeast(1),
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(log: StepLog): StepLogEntity {
            return StepLogEntity(
                id = log.id,
                dateIso = log.date.isoString,
                steps = log.steps,
                createdAt = log.createdAt
            )
        }
    }
}
