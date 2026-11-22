package com.marathi.vedcalendar.di

import android.content.Context
import com.marathi.vedcalendar.data.datasource.CalendarLocalDataSource
import com.marathi.vedcalendar.data.datasource.UserNoteDataSource
import com.marathi.vedcalendar.data.repository.CalendarRepositoryImpl
import com.marathi.vedcalendar.domain.repository.CalendarRepository
import com.marathi.vedcalendar.domain.usecase.GetDayDetailUseCase
import com.marathi.vedcalendar.domain.usecase.GetMonthCalendarUseCase
import com.marathi.vedcalendar.domain.usecase.SearchCalendarUseCase
import com.marathi.vedcalendar.domain.usecase.UserNotesUseCase

/**
 * Clean Architecture Dependency Injection Container
 */
interface AppContainer {
    val localDataSource: CalendarLocalDataSource
    val calendarRepository: CalendarRepository
    val getMonthCalendarUseCase: GetMonthCalendarUseCase
    val getDayDetailUseCase: GetDayDetailUseCase
    val searchCalendarUseCase: SearchCalendarUseCase
    val userNotesUseCase: UserNotesUseCase
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val localDataSource by lazy { CalendarLocalDataSource(context) }
    private val userNoteDataSource by lazy { UserNoteDataSource(context) }

    override val calendarRepository: CalendarRepository by lazy {
        CalendarRepositoryImpl(localDataSource, userNoteDataSource)
    }

    override val getMonthCalendarUseCase: GetMonthCalendarUseCase by lazy {
        GetMonthCalendarUseCase(calendarRepository)
    }

    override val getDayDetailUseCase: GetDayDetailUseCase by lazy {
        GetDayDetailUseCase(calendarRepository)
    }

    override val searchCalendarUseCase: SearchCalendarUseCase by lazy {
        SearchCalendarUseCase(calendarRepository)
    }

    override val userNotesUseCase: UserNotesUseCase by lazy {
        UserNotesUseCase(calendarRepository)
    }
}
