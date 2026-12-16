package com.example.model

enum class ThemeMode(val label: String, val subtitle: String) {
    DARK("Dark", "Cosmic navy glassmorphism"),
    LIGHT("Light", "Daylight frosted slate"),
    SYSTEM("System", "Follow Android display setting");

    companion object {
        fun fromName(name: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: DARK
    }
}

enum class AccentColorOption(val label: String, val hexLabel: String) {
    PURPLE("Purple", "#8B5CF6"),
    BLUE("Blue", "#3B82F6"),
    CYAN("Cyan", "#22D3EE");

    companion object {
        fun fromName(name: String?): AccentColorOption =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PURPLE
    }
}

enum class WeekStartDay(val label: String, val shortLabel: String) {
    MONDAY("Monday", "Mon"),
    SUNDAY("Sunday", "Sun"),
    SATURDAY("Saturday", "Sat");

    companion object {
        fun fromName(name: String?): WeekStartDay =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MONDAY
    }
}

data class FitStreakSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentColor: AccentColorOption = AccentColorOption.PURPLE,
    val dailyReminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
    val inactivityAlertsEnabled: Boolean = true,
    val weeklyProgressNotificationsEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val reducedMotionEnabled: Boolean = false,
    val soundEffectsEnabled: Boolean = false,
    val defaultActivityCategory: ActivityCategory = ActivityCategory.WALKING,
    val defaultEnergyRating: Int = 4,
    val preferredActivityCategory: ActivityCategory = ActivityCategory.RUNNING,
    val weekStartDay: WeekStartDay = WeekStartDay.MONDAY
)
