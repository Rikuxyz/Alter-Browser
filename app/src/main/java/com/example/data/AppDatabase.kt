package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.core.DEFAULT_QUICK_DIALS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [BookmarkEntity::class, HistoryEntity::class, SavedTabEntity::class, DownloadEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun browserDao(): BrowserDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Remove old Servo GitHub quick-dial link and localize Wikipedia URL to English
                db.execSQL("DELETE FROM bookmarks WHERE url = 'https://github.com/servo/servo'")
                db.execSQL("DELETE FROM bookmarks WHERE url = 'https://servo.org'")
                db.execSQL("UPDATE bookmarks SET url = 'https://en.wikipedia.org' WHERE url = 'https://id.wikipedia.org'")
                db.execSQL("UPDATE saved_tabs SET title = 'New Tab' WHERE title = 'Tab Baru'")
                db.execSQL("UPDATE saved_tabs SET title = 'Private Tab' WHERE title = 'Tab Pribadi'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `downloads` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fileName` TEXT NOT NULL, " +
                        "`sourceUrl` TEXT NOT NULL, " +
                        "`mimeType` TEXT, " +
                        "`sizeBytes` INTEGER NOT NULL, " +
                        "`contentUri` TEXT, " +
                        "`source` TEXT NOT NULL, " +
                        "`downloadedAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_downloads_downloadedAt` ON `downloads` (`downloadedAt`)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `downloads` ADD COLUMN `downloadManagerId` INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE `downloads` ADD COLUMN `status` TEXT NOT NULL DEFAULT 'COMPLETED'")
                db.execSQL("ALTER TABLE `downloads` ADD COLUMN `downloadedBytes` INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            lateinit var db: AppDatabase
            db = Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "alter_browser.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .addCallback(object : Callback() {
                    override fun onCreate(database: SupportSQLiteDatabase) {
                        super.onCreate(database)
                        CoroutineScope(Dispatchers.IO).launch {
                            val dao = db.browserDao()
                            val now = System.currentTimeMillis()
                            DEFAULT_QUICK_DIALS.forEachIndexed { index, preset ->
                                dao.insertBookmark(
                                    BookmarkEntity(
                                        title = preset.title,
                                        url = preset.url,
                                        shortCode = preset.shortCode,
                                        accentHex = preset.accentHex,
                                        isPinned = true,
                                        createdAt = now + index
                                    )
                                )
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration(true)
                .build()
            return db
        }
    }
}
