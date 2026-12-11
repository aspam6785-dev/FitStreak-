package com.example.domain

import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate

sealed class ValidationResult {
    data class Valid(val record: ActivityRecord) : ValidationResult()
    data class Invalid(
        val dateError: String? = null,
        val categoryError: String? = null,
        val minutesError: String? = null,
        val energyError: String? = null
    ) : ValidationResult()
}

object ActivityValidator {

    fun validate(
        id: Long = 0L,
        titleInput: String,
        dateInput: String,
        category: ActivityCategory?,
        minutesInput: String,
        energyRating: Int,
        isSample: Boolean = false,
        createdAt: Long = System.currentTimeMillis(),
        today: CalendarDate = CalendarDate.today()
    ): ValidationResult {
        var dateError: String? = null
        var categoryError: String? = null
        var minutesError: String? = null
        var energyError: String? = null

        val trimmedDate = dateInput.trim()
        val parsedDate = if (trimmedDate.isEmpty()) {
            dateError = "Date is required (YYYY-MM-DD)."
            null
        } else {
            val candidate = CalendarDate.parseIsoOrNull(trimmedDate)
            if (candidate == null) {
                dateError = "Enter a valid calendar date in YYYY-MM-DD format."
                null
            } else if (candidate > today) {
                dateError = "Future dates are not allowed."
                null
            } else {
                candidate
            }
        }

        if (category == null) {
            categoryError = "Select an activity category."
        }

        val trimmedMinutes = minutesInput.trim()
        val parsedMinutes = if (trimmedMinutes.isEmpty()) {
            minutesError = "Active minutes are required."
            null
        } else {
            val intVal = trimmedMinutes.toIntOrNull()
            when {
                intVal == null -> {
                    minutesError = "Minutes must be a whole number (no decimals or letters)."
                    null
                }
                intVal <= 0 -> {
                    minutesError = "Minutes must be greater than 0."
                    null
                }
                intVal > 1440 -> {
                    minutesError = "Minutes for a single session cannot exceed 1440."
                    null
                }
                else -> intVal
            }
        }

        if (energyRating !in 1..5) {
            energyError = "Select an energy rating between 1 and 5."
        }

        if (dateError != null || categoryError != null || minutesError != null || energyError != null ||
            parsedDate == null || category == null || parsedMinutes == null
        ) {
            return ValidationResult.Invalid(
                dateError = dateError,
                categoryError = categoryError,
                minutesError = minutesError,
                energyError = energyError
            )
        }

        val finalTitle = titleInput.trim().ifEmpty { category.label }
        return ValidationResult.Valid(
            ActivityRecord(
                id = id,
                title = finalTitle,
                category = category,
                date = parsedDate,
                minutes = parsedMinutes,
                energyRating = energyRating,
                isSample = isSample,
                createdAt = createdAt
            )
        )
    }

    fun validateWeeklyGoal(goalInput: String): Pair<Int?, String?> {
        val trimmed = goalInput.trim()
        if (trimmed.isEmpty()) {
            return null to "Weekly goal is required."
        }
        val parsed = trimmed.toIntOrNull()
            ?: return null to "Goal must be a positive whole number."
        if (parsed < 30) {
            return null to "Weekly goal must be at least 30 minutes."
        }
        if (parsed > 3000) {
            return null to "Weekly goal cannot exceed 3000 minutes."
        }
        return parsed to null
    }
}
