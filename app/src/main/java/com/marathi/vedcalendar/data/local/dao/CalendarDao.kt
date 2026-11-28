package com.marathi.vedcalendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.PanchangExtrasEntity
import com.marathi.vedcalendar.data.local.entity.RashiBhavishyaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {

    @Query("SELECT * FROM calendar_days WHERE year = :year AND month = :month ORDER BY day ASC")
    fun getDaysForMonth(year: Int, month: Int): Flow<List<CalendarDayEntity>>

    @Query("SELECT * FROM calendar_days WHERE year = :year AND month = :month ORDER BY day ASC")
    suspend fun getDaysForMonthDirect(year: Int, month: Int): List<CalendarDayEntity>

    @Query("SELECT * FROM calendar_days WHERE year = :year ORDER BY month ASC, day ASC")
    suspend fun getDaysForYearDirect(year: Int): List<CalendarDayEntity>

    @Query("SELECT * FROM calendar_days WHERE date = :date LIMIT 1")
    suspend fun getDayByDate(date: String): CalendarDayEntity?

    @Query("SELECT COUNT(*) FROM calendar_days WHERE year = :year")
    suspend fun getDayCountForYear(year: Int): Int

    @Query("SELECT DISTINCT year FROM calendar_days ORDER BY year ASC")
    fun getAvailableYears(): Flow<List<Int>>

    @Query("SELECT DISTINCT year FROM calendar_days ORDER BY year ASC")
    suspend fun getAvailableYearsDirect(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarDays(days: List<CalendarDayEntity>)

    @Query("DELETE FROM calendar_days WHERE year = :year")
    suspend fun deleteDaysForYear(year: Int)

    @Query("DELETE FROM calendar_days WHERE year NOT IN (:activeYears)")
    suspend fun deleteDaysNotInYears(activeYears: List<Int>)

    @Query("DELETE FROM calendar_days")
    suspend fun clearAllCalendarDays()

    // Panchang Extras
    @Query("SELECT jsonContent FROM panchang_extras WHERE year = :year LIMIT 1")
    suspend fun getPanchangExtrasJson(year: Int): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPanchangExtras(extras: PanchangExtrasEntity)

    @Query("DELETE FROM panchang_extras WHERE year = :year")
    suspend fun deletePanchangExtrasForYear(year: Int)

    @Query("DELETE FROM panchang_extras WHERE year NOT IN (:activeYears)")
    suspend fun deletePanchangExtrasNotInYears(activeYears: List<Int>)

    @Query("DELETE FROM panchang_extras")
    suspend fun clearAllPanchangExtras()

    // Rashi Bhavishya
    @Query("SELECT jsonContent FROM rashi_bhavishya WHERE year = :year LIMIT 1")
    suspend fun getRashiBhavishyaJson(year: Int): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRashiBhavishya(rashi: RashiBhavishyaEntity)

    @Query("DELETE FROM rashi_bhavishya WHERE year = :year")
    suspend fun deleteRashiBhavishyaForYear(year: Int)

    @Query("DELETE FROM rashi_bhavishya WHERE year NOT IN (:activeYears)")
    suspend fun deleteRashiBhavishyaNotInYears(activeYears: List<Int>)

    @Query("DELETE FROM rashi_bhavishya")
    suspend fun clearAllRashiBhavishya()

    // Panchang Tables
    @Query("SELECT jsonContent FROM panchang_tables WHERE year = :year LIMIT 1")
    fun getPanchangTableJson(year: Int): Flow<String?>

    @Query("SELECT jsonContent FROM panchang_tables WHERE year = :year LIMIT 1")
    suspend fun getPanchangTableJsonSync(year: Int): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPanchangTable(table: com.marathi.vedcalendar.data.local.entity.PanchangTableEntity)

    @Query("DELETE FROM panchang_tables WHERE year = :year")
    suspend fun deletePanchangTableForYear(year: Int)

    @Query("DELETE FROM panchang_tables WHERE year NOT IN (:activeYears)")
    suspend fun deletePanchangTablesNotInYears(activeYears: List<Int>)

    @Query("DELETE FROM panchang_tables")
    suspend fun clearAllPanchangTables()
}
