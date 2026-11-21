package com.marathi.vedcalendar.domain.usecase

import com.marathi.vedcalendar.domain.model.MonthCalendarData
import com.marathi.vedcalendar.domain.repository.CalendarRepository

class GetMonthCalendarUseCase(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(year: Int, month: Int): MonthCalendarData {
        return repository.getMonthCalendar(year, month)
    }
}
