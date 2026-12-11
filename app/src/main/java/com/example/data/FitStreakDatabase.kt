package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ActivityEntity::class], version = 1, exportSchema = false)
abstract class FitStreakDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile
        private var instance: FitStreakDatabase? = null

        fun getInstance(context: Context): FitStreakDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitStreakDatabase::class.java,
                    "fitstreak_db"
                ).build().also { instance = it }
            }
        }
    }
}
