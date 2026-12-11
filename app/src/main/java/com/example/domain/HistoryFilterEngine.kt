package com.example.domain

import com.example.model.ActivityCategory
import com.example.model.ActivityRecord
import com.example.model.CalendarDate

data class HistoryFilterCriteria(
    val searchQuery: String = "",
    val selectedCategory: ActivityCategory? = null,
    val startDateInput: String = "",
    val endDateInput: String = ""
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedCategory != null ||
            startDateInput.isNotBlank() ||
            endDateInput.isNotBlank()
}

data class HistoryFilterResult(
    val records: List<ActivityRecord>,
    val dateError: String?
)

object HistoryFilterEngine {
    fun filter(
        records: List<ActivityRecord>,
        criteria: HistoryFilterCriteria
    ): HistoryFilterResult {
        var dateError: String? = null
        val startParsed = if (criteria.startDateInput.isNotBlank()) {
            CalendarDate.parseIsoOrNull(criteria.startDateInput).also {
                if (it == null) dateError = "Start date must be valid YYYY-MM-DD"
            }
        } else null

        val endParsed = if (criteria.endDateInput.isNotBlank()) {
            CalendarDate.parseIsoOrNull(criteria.endDateInput).also {
                if (it == null) dateError = "End date must be valid YYYY-MM-DD"
            }
        } else null

        if (startParsed != null && endParsed != null && startParsed > endParsed) {
            dateError = "Start date cannot be after end date."
        }

        val query = criteria.searchQuery.trim()
        val filtered = records.filter { record ->
            val matchesSearch = if (query.isEmpty()) {
                true
            } else {
                record.title.contains(query, ignoreCase = true) ||
                    record.category.label.contains(query, ignoreCase = true)
            }
            val matchesCategory = criteria.selectedCategory == null || record.category == criteria.selectedCategory
            val matchesStart = startParsed == null || record.date >= startParsed
            val matchesEnd = endParsed == null || record.date <= endParsed
            matchesSearch && matchesCategory && matchesStart && matchesEnd
        }.sortedWith(
            compareByDescending<ActivityRecord> { it.date }
                .thenByDescending { it.createdAt }
                .thenByDescending { it.id }
        )

        return HistoryFilterResult(
            records = filtered,
            dateError = dateError
        )
    }
}
