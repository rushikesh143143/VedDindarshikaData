package com.marathi.vedcalendar.domain.usecase

import com.marathi.vedcalendar.domain.model.CalendarDay
import com.marathi.vedcalendar.domain.repository.CalendarRepository

class GetDayDetailUseCase(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(dateStr: String): CalendarDay? {
        return repository.getDayByDate(dateStr)
    }
}
