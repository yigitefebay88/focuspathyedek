package com.focuspath.app.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class, FocusHistoryEntity::class, HabitEntity::class, BookEntity::class], version = 11, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDaoProvider(): TaskDao
    abstract fun bookDaoProvider(): BookDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS `books` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL DEFAULT '',
                        `author` TEXT NOT NULL DEFAULT '',
                        `filePath` TEXT NOT NULL DEFAULT '',
                        `fileType` TEXT NOT NULL DEFAULT '',
                        `fileSize` INTEGER NOT NULL DEFAULT 0,
                        `coverPath` TEXT,
                        `category` TEXT NOT NULL DEFAULT 'Genel',
                        `tags` TEXT NOT NULL DEFAULT '',
                        `totalPages` INTEGER NOT NULL DEFAULT 0,
                        `currentPage` INTEGER NOT NULL DEFAULT 0,
                        `lastOpenedAt` INTEGER NOT NULL DEFAULT 0,
                        `addedAt` INTEGER NOT NULL DEFAULT 0,
                        `summary` TEXT,
                        `rating` INTEGER NOT NULL DEFAULT 0,
                        `textContent` TEXT
                    )
                """)
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE `books` ADD COLUMN `bookmarks` TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "focuspath_db"
                )
                    .addMigrations(MIGRATION_9_10, MIGRATION_10_11)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
