package com.marathi.vedcalendar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.marathi.vedcalendar.data.local.entity.CalendarDayEntity
import com.marathi.vedcalendar.data.local.entity.ChaturthiEntity
import com.marathi.vedcalendar.data.local.entity.EkadashiEntity
import com.marathi.vedcalendar.data.local.entity.GovtHolidaysEntity
import com.marathi.vedcalendar.data.local.entity.PanchangExtrasEntity
import com.marathi.vedcalendar.data.local.entity.PanchangTableEntity
import com.marathi.vedcalendar.data.local.entity.RashiBhavishyaEntity
import com.marathi.vedcalendar.data.local.entity.VivahMuhurtEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {

    @Query("SELECT * FROM calendar_days WHERE language = :language AND year = :year AND month = :month ORDER BY day ASC")
    fun getDaysForMonth(year: Int, month: Int, language: String = "mr"): Flow<List<CalendarDayEntity>>

    @Query("SELECT * FROM calendar_days WHERE language = :language AND year = :year AND month = :month ORDER BY day ASC")
    suspend fun getDaysForMonthDirect(year: Int, month: Int, language: String = "mr"): List<CalendarDayEntity>

    @Query("SELECT * FROM calendar_days WHERE language = :language AND year = :year ORDER BY month ASC, day ASC")
    suspend fun getDaysForYearDirect(year: Int, language: String = "mr"): List<CalendarDayEntity>

    @Query("SELECT * FROM calendar_days WHERE language = :language AND date = :date LIMIT 1")
    suspend fun getDayByDate(date: String, language: String = "mr"): CalendarDayEntity?

    @Query("SELECT date FROM calendar_days WHERE language = :language AND date >= :currentDate AND (isPurnima = 1 OR isPournima = 1 OR tithi LIKE '%पौर्णिमा%' OR tithi LIKE '%पूर्णिमा%') ORDER BY date ASC LIMIT 1")
    suspend fun getNextPurnimaDate(currentDate: String, language: String = "mr"): String?

    @Query("SELECT date FROM calendar_days WHERE language = :language AND date >= :currentDate AND (isAmavasya = 1 OR tithi LIKE '%अमावास्या%' OR tithi LIKE '%अमावस्या%') ORDER BY date ASC LIMIT 1")
    suspend fun getNextAmavasyaDate(currentDate: String, language: String = "mr"): String?

    @Query("SELECT COUNT(*) FROM calendar_days WHERE language = :language AND year = :year")
    suspend fun getDayCountForYear(year: Int, language: String = "mr"): Int

    @Query("SELECT * FROM calendar_days WHERE language = :language AND year = :year ORDER BY month ASC, day ASC")
    fun getDaysForYearDirectSync(year: Int, language: String = "mr"): List<CalendarDayEntity>

    @Query("SELECT DISTINCT year FROM calendar_days WHERE language = :language ORDER BY year ASC")
    fun getAvailableYears(language: String = "mr"): Flow<List<Int>>

    @Query("SELECT DISTINCT year FROM calendar_days WHERE language = :language ORDER BY year ASC")
    suspend fun getAvailableYearsDirect(language: String = "mr"): List<Int>

    @Query("SELECT DISTINCT year FROM calendar_days WHERE language = :language ORDER BY year ASC")
    fun getAvailableYearsDirectSync(language: String = "mr"): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarDays(days: List<CalendarDayEntity>)

    @Query("DELETE FROM calendar_days WHERE language = :language AND year = :year")
    suspend fun deleteDaysForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM calendar_days WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deleteDaysNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM calendar_days WHERE language = :language")
    suspend fun clearAllCalendarDays(language: String = "mr")

    // Panchang Extras
    @Query("SELECT jsonContent FROM panchang_extras WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getPanchangExtrasJson(year: Int, language: String = "mr"): String?

    @Query("SELECT jsonContent FROM panchang_extras WHERE language = :language AND year = :year LIMIT 1")
    fun getPanchangExtrasJsonSync(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPanchangExtras(extras: PanchangExtrasEntity)

    @Query("DELETE FROM panchang_extras WHERE language = :language AND year = :year")
    suspend fun deletePanchangExtrasForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM panchang_extras WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deletePanchangExtrasNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM panchang_extras WHERE language = :language")
    suspend fun clearAllPanchangExtras(language: String = "mr")

    // Rashi Bhavishya
    @Query("SELECT jsonContent FROM rashi_bhavishya WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getRashiBhavishyaJson(year: Int, language: String = "mr"): String?

    @Query("SELECT jsonContent FROM rashi_bhavishya WHERE language = :language AND year = :year LIMIT 1")
    fun getRashiBhavishyaJsonSync(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRashiBhavishya(rashi: RashiBhavishyaEntity)

    @Query("DELETE FROM rashi_bhavishya WHERE language = :language AND year = :year")
    suspend fun deleteRashiBhavishyaForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM rashi_bhavishya WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deleteRashiBhavishyaNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM rashi_bhavishya WHERE language = :language")
    suspend fun clearAllRashiBhavishya(language: String = "mr")

    // Panchang Tables
    @Query("SELECT jsonContent FROM panchang_tables WHERE language = :language AND year = :year LIMIT 1")
    fun getPanchangTableJson(year: Int, language: String = "mr"): Flow<String?>

    @Query("SELECT jsonContent FROM panchang_tables WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getPanchangTableJsonSync(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPanchangTable(table: PanchangTableEntity)

    @Query("DELETE FROM panchang_tables WHERE language = :language AND year = :year")
    suspend fun deletePanchangTableForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM panchang_tables WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deletePanchangTablesNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM panchang_tables WHERE language = :language")
    suspend fun clearAllPanchangTables(language: String = "mr")

    // Vivah Muhurt (विवाह मुहूर्त - स्वतंत्र डेटा)
    @Query("SELECT jsonContent FROM vivah_muhurt WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getVivahMuhurtJson(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVivahMuhurt(vivah: VivahMuhurtEntity)

    @Query("DELETE FROM vivah_muhurt WHERE language = :language AND year = :year")
    suspend fun deleteVivahMuhurtForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM vivah_muhurt WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deleteVivahMuhurtNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM vivah_muhurt WHERE language = :language")
    suspend fun clearAllVivahMuhurt(language: String = "mr")

    // Chaturthi (चतुर्थी - स्वतंत्र डेटा)
    @Query("SELECT jsonContent FROM chaturthi_data WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getChaturthiJson(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChaturthi(chaturthi: ChaturthiEntity)

    @Query("DELETE FROM chaturthi_data WHERE language = :language AND year = :year")
    suspend fun deleteChaturthiForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM chaturthi_data WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deleteChaturthiNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM chaturthi_data WHERE language = :language")
    suspend fun clearAllChaturthi(language: String = "mr")

    // Ekadashi (एकादशी - स्वतंत्र डेटा)
    @Query("SELECT jsonContent FROM ekadashi_data WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getEkadashiJson(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEkadashi(ekadashi: EkadashiEntity)

    @Query("DELETE FROM ekadashi_data WHERE language = :language AND year = :year")
    suspend fun deleteEkadashiForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM ekadashi_data WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deleteEkadashiNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM ekadashi_data WHERE language = :language")
    suspend fun clearAllEkadashi(language: String = "mr")

    // Govt Holidays (शासकीय सुट्ट्या - स्वतंत्र डेटा)
    @Query("SELECT jsonContent FROM govt_holidays_data WHERE language = :language AND year = :year LIMIT 1")
    suspend fun getGovtHolidaysJson(year: Int, language: String = "mr"): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGovtHolidays(holidays: GovtHolidaysEntity)

    @Query("DELETE FROM govt_holidays_data WHERE language = :language AND year = :year")
    suspend fun deleteGovtHolidaysForYear(year: Int, language: String = "mr")

    @Query("DELETE FROM govt_holidays_data WHERE language = :language AND year NOT IN (:activeYears)")
    suspend fun deleteGovtHolidaysNotInYears(activeYears: List<Int>, language: String = "mr")

    @Query("DELETE FROM govt_holidays_data WHERE language = :language")
    suspend fun clearAllGovtHolidays(language: String = "mr")
}
