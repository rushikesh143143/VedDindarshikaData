package com.marathi.vedcalendar.domain.usecase

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.repository.CalendarRepository

class SearchCalendarUseCase(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(query: String): List<CalendarDay> {
        if (query.isBlank()) return emptyList()
        return repository.searchCalendar(query.trim())
    }
}
