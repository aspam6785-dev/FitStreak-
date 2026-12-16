package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ActivityEntity::class,
        WaterLogEntity::class,
        StepLogEntity::class,
        ChatConversationEntity::class,
        ChatMessageEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class FitStreakDatabase : RoomDatabase() {
    abstract fun activityDao(): ActivityDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun stepLogDao(): StepLogDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var instance: FitStreakDatabase? = null

        const val CREATE_WATER_LOGS_SQL = """
            CREATE TABLE IF NOT EXISTS `water_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `dateIso` TEXT NOT NULL,
                `amountMl` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
        """

        const val CREATE_STEP_LOGS_SQL = """
            CREATE TABLE IF NOT EXISTS `step_logs` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `dateIso` TEXT NOT NULL,
                `steps` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
        """

        const val CREATE_CHAT_CONVERSATIONS_SQL = """
            CREATE TABLE IF NOT EXISTS `chat_conversations` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                `previewText` TEXT NOT NULL,
                `messageCount` INTEGER NOT NULL
            )
        """

        const val CREATE_CHAT_MESSAGES_SQL = """
            CREATE TABLE IF NOT EXISTS `chat_messages` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `conversationId` INTEGER NOT NULL,
                `sender` TEXT NOT NULL,
                `text` TEXT NOT NULL,
                `timestampMillis` INTEGER NOT NULL,
                `isError` INTEGER NOT NULL,
                FOREIGN KEY(`conversationId`) REFERENCES `chat_conversations`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """

        const val CREATE_CHAT_MESSAGES_INDEX_SQL = """
            CREATE INDEX IF NOT EXISTS `index_chat_messages_conversationId` ON `chat_messages` (`conversationId`)
        """

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(CREATE_WATER_LOGS_SQL)
                db.execSQL(CREATE_STEP_LOGS_SQL)
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(CREATE_CHAT_CONVERSATIONS_SQL)
                db.execSQL(CREATE_CHAT_MESSAGES_SQL)
                db.execSQL(CREATE_CHAT_MESSAGES_INDEX_SQL)
            }
        }

        fun getInstance(context: Context): FitStreakDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitStreakDatabase::class.java,
                    "fitstreak_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
