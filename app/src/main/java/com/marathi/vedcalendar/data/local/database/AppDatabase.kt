package com.marathi.vedcalendar.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.marathi.vedcalendar.data.local.dao.CalendarDao
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.PanchangExtrasEntity
import com.marathi.vedcalendar.data.local.entity.RashiBhavishyaEntity

@Database(
    entities = [
        CalendarDayEntity::class,
        PanchangExtrasEntity::class,
        RashiBhavishyaEntity::class,
        com.marathi.vedcalendar.data.local.entity.PanchangTableEntity::class,
        com.marathi.vedcalendar.data.local.entity.VivahMuhurtEntity::class,
        com.marathi.vedcalendar.data.local.entity.ChaturthiEntity::class,
        com.marathi.vedcalendar.data.local.entity.EkadashiEntity::class,
        com.marathi.vedcalendar.data.local.entity.GovtHolidaysEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun calendarDao(): CalendarDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `rashi_bhavishya` (
                        `year` INTEGER NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        PRIMARY KEY(`year`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Create new table matching exact Room schema
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_days_new` (
                        `date` TEXT NOT NULL,
                        `day` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `year` INTEGER NOT NULL,
                        `dayOfWeek` TEXT NOT NULL,
                        `dayOfWeekIndex` INTEGER NOT NULL,
                        `isHoliday` INTEGER NOT NULL,
                        `isShubhDiwas` INTEGER NOT NULL,
                        `marathiMonth` TEXT,
                        `tithi` TEXT,
                        `nakshatra` TEXT,
                        `yoga` TEXT,
                        `karana` TEXT,
                        `festival1` TEXT,
                        `festival2` TEXT,
                        `festival3` TEXT,
                        `festival4` TEXT,
                        `festival5` TEXT,
                        `festival6` TEXT,
                        `festival7` TEXT,
                        `festival8` TEXT,
                        `sunrise` TEXT,
                        `sunset` TEXT,
                        `moonrise` TEXT,
                        `isSankashti` INTEGER NOT NULL,
                        `isEkadashi` INTEGER NOT NULL,
                        `isPurnima` INTEGER NOT NULL,
                        `isPournima` INTEGER NOT NULL,
                        `isAmavasya` INTEGER NOT NULL,
                        PRIMARY KEY(`date`)
                    )
                    """.trimIndent()
                )

                // 2. Copy existing data
                db.execSQL(
                    """
                    INSERT INTO `calendar_days_new` (
                        `date`, `day`, `month`, `year`, `dayOfWeek`, `dayOfWeekIndex`,
                        `isHoliday`, `isShubhDiwas`, `marathiMonth`, `tithi`, `nakshatra`,
                        `yoga`, `karana`, `festival1`, `festival2`, `festival3`, `festival4`,
                        `festival5`, `festival6`, `festival7`, `festival8`, `sunrise`, `sunset`,
                        `moonrise`, `isSankashti`, `isEkadashi`, `isPurnima`, `isPournima`, `isAmavasya`
                    )
                    SELECT 
                        `date`, `day`, `month`, `year`, `dayOfWeek`, `dayOfWeekIndex`,
                        `isHoliday`, `isShubhDiwas`, `marathiMonth`, `tithi`, `nakshatra`,
                        `yoga`, `karana`, `festival1`, `festival2`, `festival3`, `festival4`,
                        `festival5`, `festival6`, `festival7`, `festival8`, `sunrise`, `sunset`,
                        `moonrise`, `isSankashti`, `isEkadashi`, `isPurnima`, `isPournima`, `isAmavasya`
                    FROM `calendar_days`
                    """.trimIndent()
                )

                // 3. Drop old table and rename new table
                db.execSQL("DROP TABLE `calendar_days`")
                db.execSQL("ALTER TABLE `calendar_days_new` RENAME TO `calendar_days`")
            }
        }

        val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_1_2.migrate(db)
                MIGRATION_2_3.migrate(db)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `calendar_days` ADD COLUMN `rashi` TEXT DEFAULT ''")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `panchang_tables` (
                        `year` INTEGER NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        PRIMARY KEY(`year`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `calendar_days` ADD COLUMN `isShravan` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `calendar_days` SET `isShravan` = 1 WHERE `date` >= '2026-08-13' AND `date` <= '2026-09-10'")
                db.execSQL("UPDATE `calendar_days` SET `isShravan` = 1 WHERE `date` >= '2027-08-03' AND `date` <= '2027-08-30'")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `calendar_days` ADD COLUMN `shareableFestivals` TEXT DEFAULT NULL")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `vivah_muhurt` (
                        `year` INTEGER NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        PRIMARY KEY(`year`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `chaturthi_data` (
                        `year` INTEGER NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        PRIMARY KEY(`year`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ekadashi_data` (
                        `year` INTEGER NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        PRIMARY KEY(`year`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `govt_holidays_data` (
                        `year` INTEGER NOT NULL,
                        `jsonContent` TEXT NOT NULL,
                        PRIMARY KEY(`year`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. calendar_days -> add language PK + composite index
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_days_new` (
                        `language` TEXT NOT NULL DEFAULT 'mr',
                        `date` TEXT NOT NULL,
                        `day` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `year` INTEGER NOT NULL,
                        `dayOfWeek` TEXT NOT NULL,
                        `dayOfWeekIndex` INTEGER NOT NULL,
                        `isHoliday` INTEGER NOT NULL,
                        `isShubhDiwas` INTEGER NOT NULL,
                        `marathiMonth` TEXT,
                        `tithi` TEXT,
                        `nakshatra` TEXT,
                        `yoga` TEXT,
                        `karana` TEXT,
                        `rashi` TEXT,
                        `festival1` TEXT,
                        `festival2` TEXT,
                        `festival3` TEXT,
                        `festival4` TEXT,
                        `festival5` TEXT,
                        `festival6` TEXT,
                        `festival7` TEXT,
                        `festival8` TEXT,
                        `sunrise` TEXT,
                        `sunset` TEXT,
                        `moonrise` TEXT,
                        `isSankashti` INTEGER NOT NULL,
                        `isEkadashi` INTEGER NOT NULL,
                        `isPurnima` INTEGER NOT NULL,
                        `isPournima` INTEGER NOT NULL,
                        `isAmavasya` INTEGER NOT NULL,
                        `isShravan` INTEGER NOT NULL DEFAULT 0,
                        `shareableFestivals` TEXT,
                        PRIMARY KEY(`language`, `date`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `calendar_days_new` (
                        `language`, `date`, `day`, `month`, `year`, `dayOfWeek`, `dayOfWeekIndex`,
                        `isHoliday`, `isShubhDiwas`, `marathiMonth`, `tithi`, `nakshatra`,
                        `yoga`, `karana`, `rashi`, `festival1`, `festival2`, `festival3`, `festival4`,
                        `festival5`, `festival6`, `festival7`, `festival8`, `sunrise`, `sunset`,
                        `moonrise`, `isSankashti`, `isEkadashi`, `isPurnima`, `isPournima`, `isAmavasya`,
                        `isShravan`, `shareableFestivals`
                    )
                    SELECT
                        'mr', `date`, `day`, `month`, `year`, `dayOfWeek`, `dayOfWeekIndex`,
                        `isHoliday`, `isShubhDiwas`, `marathiMonth`, `tithi`, `nakshatra`,
                        `yoga`, `karana`, `rashi`, `festival1`, `festival2`, `festival3`, `festival4`,
                        `festival5`, `festival6`, `festival7`, `festival8`, `sunrise`, `sunset`,
                        `moonrise`, `isSankashti`, `isEkadashi`, `isPurnima`, `isPournima`, `isAmavasya`,
                        `isShravan`, `shareableFestivals`
                    FROM `calendar_days`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `calendar_days`")
                db.execSQL("ALTER TABLE `calendar_days_new` RENAME TO `calendar_days`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_calendar_days_language_year_month` ON `calendar_days` (`language`, `year`, `month`)")

                // 2. Migrate all year-keyed JSON tables to composite (language, year)
                val tables = listOf(
                    "panchang_extras",
                    "rashi_bhavishya",
                    "panchang_tables",
                    "vivah_muhurt",
                    "chaturthi_data",
                    "ekadashi_data",
                    "govt_holidays_data"
                )
                for (table in tables) {
                    db.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS `${table}_new` (
                            `language` TEXT NOT NULL DEFAULT 'mr',
                            `year` INTEGER NOT NULL,
                            `jsonContent` TEXT NOT NULL,
                            PRIMARY KEY(`language`, `year`)
                        )
                        """.trimIndent()
                    )
                    try {
                        db.execSQL(
                            """
                            INSERT INTO `${table}_new` (`language`, `year`, `jsonContent`)
                            SELECT 'mr', `year`, `jsonContent` FROM `$table`
                            """.trimIndent()
                        )
                    } catch (_: Exception) {}
                    db.execSQL("DROP TABLE IF EXISTS `$table`")
                    db.execSQL("ALTER TABLE `${table}_new` RENAME TO `$table`")
                }
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ved_calendar_database"
                )
                    .addMigrations(
                        MIGRATION_1_2, MIGRATION_2_3, MIGRATION_1_3, MIGRATION_3_4,
                        MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8,
                        MIGRATION_8_9, MIGRATION_9_10
                    )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            try {
                                db.execSQL("UPDATE `calendar_days` SET `isShravan` = 1 WHERE `language` = 'mr' AND `date` >= '2026-08-13' AND `date` <= '2026-09-10'")
                                db.execSQL("UPDATE `calendar_days` SET `isShravan` = 1 WHERE `language` = 'mr' AND `date` >= '2027-08-03' AND `date` <= '2027-08-30'")
                            } catch (_: Exception) {}
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
