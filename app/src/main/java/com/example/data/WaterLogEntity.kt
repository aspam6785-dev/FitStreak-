package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.CalendarDate
import com.example.model.WaterLog

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateIso: String,
    val amountMl: Int,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): WaterLog? {
        val parsedDate = CalendarDate.parseIsoOrNull(dateIso) ?: return null
        return WaterLog(
            id = id,
            date = parsedDate,
            amountMl = amountMl.coerceAtLeast(1),
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(log: WaterLog): WaterLogEntity {
            return WaterLogEntity(
                id = log.id,
                dateIso = log.date.isoString,
                amountMl = log.amountMl,
                createdAt = log.createdAt
            )
        }
    }
}
