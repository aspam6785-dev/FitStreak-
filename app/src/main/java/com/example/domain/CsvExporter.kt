package com.example.domain

import com.example.model.ActivityRecord

object CsvExporter {
    fun toCsv(records: List<ActivityRecord>): String {
        val sb = StringBuilder()
        sb.appendLine("ID,Title,Category,Date,Minutes,EnergyRating,SampleData")
        records.forEach { record ->
            sb.append(record.id).append(',')
                .append(escapeCsv(record.title)).append(',')
                .append(escapeCsv(record.category.label)).append(',')
                .append(record.date.isoString).append(',')
                .append(record.minutes).append(',')
                .append(record.energyRating).append(',')
                .append(record.isSample)
                .appendLine()
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
    }
}
