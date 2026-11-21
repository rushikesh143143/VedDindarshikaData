package com.example.marathicalendar.domain.usecase

import com.example.marathicalendar.domain.model.MonthCalendarData
import com.example.marathicalendar.domain.repository.CalendarRepository

class GetMonthCalendarUseCase(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(year: Int, month: Int): MonthCalendarData {
        return repository.getMonthCalendar(year, month)
    }
}
