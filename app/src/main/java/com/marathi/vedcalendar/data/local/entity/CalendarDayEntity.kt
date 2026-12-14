package com.marathi.vedcalendar.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import com.marathi.vedcalendar.domain.model.CalendarDay

@Entity(
    tableName = "calendar_days",
    primaryKeys = ["language", "date"],
    indices = [Index(value = ["language", "year", "month"])]
)
data class CalendarDayEntity(
    val language: String = "mr",
    val date: String, // "YYYY-MM-DD" e.g. "2026-11-11"
    val day: Int,
    val month: Int,
    val year: Int,
    val dayOfWeek: String,
    val dayOfWeekIndex: Int,
    val isHoliday: Boolean,
    val isShubhDiwas: Boolean,
    val marathiMonth: String?,
    val tithi: String?,
    val nakshatra: String?,
    val yoga: String?,
    val karana: String?,
    val rashi: String? = "",
    val festival1: String?,
    val festival2: String?,
    val festival3: String?,
    val festival4: String?,
    val festival5: String?,
    val festival6: String?,
    val festival7: String?,
    val festival8: String?,
    val sunrise: String?,
    val sunset: String?,
    val moonrise: String?,
    val isSankashti: Boolean,
    val isEkadashi: Boolean,
    val isPurnima: Boolean,
    val isPournima: Boolean,
    val isAmavasya: Boolean,
    val isShravan: Boolean = false,
    val shareableFestivals: String? = null
) {
    fun toDomainModel(): CalendarDay {
        return CalendarDay(
            date = date,
            day = day,
            month = month,
            year = year,
            dayOfWeek = dayOfWeek,
            dayOfWeekIndex = dayOfWeekIndex,
            isHoliday = isHoliday,
            isShubhDiwas = isShubhDiwas,
            marathiMonth = marathiMonth,
            tithi = tithi,
            nakshatra = nakshatra,
            yoga = yoga,
            karana = karana,
            rashi = rashi,
            festival1 = festival1,
            festival2 = festival2,
            festival3 = festival3,
            festival4 = festival4,
            festival5 = festival5,
            festival6 = festival6,
            festival7 = festival7,
            festival8 = festival8,
            sunrise = sunrise ?: com.marathi.vedcalendar.util.LanguageManager.formatDigits("06:45"),
            sunset = sunset ?: com.marathi.vedcalendar.util.LanguageManager.formatDigits("18:30"),
            moonrise = moonrise ?: "",
            isSankashti = isSankashti,
            isEkadashi = isEkadashi,
            isPurnima = isPurnima,
            isPournima = isPournima,
            isAmavasya = isAmavasya,
            isShravan = isShravan,
            shareableFestivals = shareableFestivals?.split("|||")?.map { it.trim() }?.filter { it.isNotEmpty() }
        )
    }

    companion object {
        fun fromDomainModel(model: CalendarDay, language: String = "mr"): CalendarDayEntity {
            return CalendarDayEntity(
                language = language,
                date = model.date,
                day = model.day,
                month = model.month,
                year = model.year,
                dayOfWeek = model.dayOfWeek,
                dayOfWeekIndex = model.dayOfWeekIndex,
                isHoliday = model.isHoliday,
                isShubhDiwas = model.isShubhDiwas,
                marathiMonth = model.marathiMonth,
                tithi = model.tithi,
                nakshatra = model.nakshatra,
                yoga = model.yoga,
                karana = model.karana,
                rashi = model.rashi,
                festival1 = model.festival1,
                festival2 = model.festival2,
                festival3 = model.festival3,
                festival4 = model.festival4,
                festival5 = model.festival5,
                festival6 = model.festival6,
                festival7 = model.festival7,
                festival8 = model.festival8,
                sunrise = model.sunrise,
                sunset = model.sunset,
                moonrise = model.moonrise,
                isSankashti = model.isSankashti,
                isEkadashi = model.isEkadashi,
                isPurnima = model.isPurnima,
                isPournima = model.isPournima,
                isAmavasya = model.isAmavasya,
                isShravan = model.isShravan,
                shareableFestivals = model.shareableFestivals?.joinToString("|||")
            )
        }
    }
}
