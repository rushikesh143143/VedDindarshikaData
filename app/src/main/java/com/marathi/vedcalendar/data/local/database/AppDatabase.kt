package com.marathi.vedcalendar.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.marathi.vedcalendar.data.local.dao.CalendarDao
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.PanchangExtrasEntity
import com.marathi.vedcalendar.data.local.entity.RashiBhavishyaEntity

@Database(
    entities = [
        CalendarDayEntity::class,
        PanchangExtrasEntity::class,
        RashiBhavishyaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun calendarDao(): CalendarDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ved_calendar_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
