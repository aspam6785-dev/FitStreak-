package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.AmberStreak
import com.example.ui.theme.BlueSky
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanElectric
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.PinkEnergy
import com.example.ui.theme.VioletMotion

enum class ActivityCategory(
    val label: String,
    val accentColor: Color,
    val icon: ImageVector
) {
    WALKING(
        label = "Walking",
        accentColor = EmeraldPulse,
        icon = Icons.AutoMirrored.Rounded.DirectionsWalk
    ),
    RUNNING(
        label = "Running",
        accentColor = CyanElectric,
        icon = Icons.AutoMirrored.Rounded.DirectionsRun
    ),
    CYCLING(
        label = "Cycling",
        accentColor = BlueSky,
        icon = Icons.AutoMirrored.Rounded.DirectionsBike
    ),
    SPORTS(
        label = "Sports",
        accentColor = AmberStreak,
        icon = Icons.Rounded.SportsBasketball
    ),
    DANCING(
        label = "Dancing",
        accentColor = PinkEnergy,
        icon = Icons.Rounded.MusicNote
    ),
    YOGA(
        label = "Yoga",
        accentColor = VioletMotion,
        icon = Icons.Rounded.SelfImprovement
    ),
    GYM(
        label = "Gym",
        accentColor = CoralAlert,
        icon = Icons.Rounded.FitnessCenter
    ),
    OTHER(
        label = "Other",
        accentColor = IndigoAccent,
        icon = Icons.Rounded.Bolt
    );

    companion object {
        fun fromName(name: String): ActivityCategory {
            return entries.firstOrNull {
                it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true)
            } ?: OTHER
        }
    }
}
