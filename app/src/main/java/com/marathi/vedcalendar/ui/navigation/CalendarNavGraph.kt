package com.marathi.vedcalendar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.marathi.vedcalendar.di.AppContainer
import com.marathi.vedcalendar.ui.calendar.CalendarScreen
import com.marathi.vedcalendar.ui.calendar.CalendarViewModel
import com.marathi.vedcalendar.ui.components.CalendarTab
import com.marathi.vedcalendar.ui.detail.DayDetailScreen
import com.marathi.vedcalendar.ui.detail.DayDetailViewModel
import com.marathi.vedcalendar.ui.search.SearchScreen
import com.marathi.vedcalendar.ui.splash.SplashScreen
import com.marathi.vedcalendar.util.AppLaunchContract
import com.marathi.vedcalendar.util.AppLaunchRequest
import com.marathi.vedcalendar.util.findActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Calendar : Screen("calendar")
    data object Search : Screen("search")
    data object DayDetail : Screen("day_detail/{date}") {
        fun createRoute(date: String) = "day_detail/$date"
    }
}

@Composable
fun CalendarNavGraph(
    navController: NavHostController,
    container: AppContainer,
    isUpdateBlocked: Boolean = false,
    initialDate: String? = null,
    launchRequest: AppLaunchRequest? = null,
    onStartUpdateFlow: () -> Unit = {},
    onRequestPermission: ((() -> Unit) -> Unit)? = null,
    onLanguageChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var splashCompleted by remember { mutableStateOf(false) }
    var handledRequestId by remember { mutableLongStateOf(-1L) }
    var requestedTab by remember { mutableStateOf<CalendarTab?>(null) }

    fun dispatchLaunchRequest(request: AppLaunchRequest) {
        if (request.id == handledRequestId) return
        handledRequestId = request.id
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        when (request.action) {
            AppLaunchContract.ACTION_OPEN_SEARCH -> {
                navController.popBackStack(Screen.Calendar.route, inclusive = false)
                navController.navigate(Screen.Search.route) {
                    launchSingleTop = true
                }
            }
            AppLaunchContract.ACTION_OPEN_NOTES -> {
                navController.popBackStack(Screen.Calendar.route, inclusive = false)
                requestedTab = CalendarTab.NOTES
            }
            AppLaunchContract.ACTION_OPEN_BACKPAGE -> {
                navController.popBackStack(Screen.Calendar.route, inclusive = false)
                requestedTab = CalendarTab.BACK_PAGE
            }
            AppLaunchContract.ACTION_OPEN_PANCHANG -> {
                navController.popBackStack(Screen.Calendar.route, inclusive = false)
                requestedTab = CalendarTab.PANCHANG
            }
            AppLaunchContract.ACTION_OPEN_TODAY -> {
                navController.popBackStack(Screen.Calendar.route, inclusive = false)
                navController.navigate(Screen.DayDetail.createRoute(todayStr))
            }
            AppLaunchContract.ACTION_OPEN_DATE -> {
                val target = request.date?.takeIf { it.isNotBlank() } ?: todayStr
                navController.popBackStack(Screen.Calendar.route, inclusive = false)
                navController.navigate(Screen.DayDetail.createRoute(target))
            }
            else -> {
                val target = request.date?.takeIf { it.isNotBlank() }
                if (target != null) {
                    navController.popBackStack(Screen.Calendar.route, inclusive = false)
                    navController.navigate(Screen.DayDetail.createRoute(target))
                }
            }
        }
    }

    LaunchedEffect(launchRequest?.id, splashCompleted) {
        if (splashCompleted && launchRequest != null && launchRequest.id != handledRequestId) {
            dispatchLaunchRequest(launchRequest)
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // स्प्लॅश स्क्रीन (ॲनिमेटेड सूर्य, लोडर व स्टेटस टेक्स्ट आणि सक्तीचे अपडेट चेक)
        composable(Screen.Splash.route) {
            SplashScreen(
                isUpdateBlocked = isUpdateBlocked,
                onStartUpdateFlow = onStartUpdateFlow,
                onRequestPermission = onRequestPermission,
                onLanguageChanged = onLanguageChanged,
                onSplashFinished = {
                    navController.navigate(Screen.Calendar.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    splashCompleted = true
                    if (launchRequest != null) {
                        dispatchLaunchRequest(launchRequest)
                    } else if (!initialDate.isNullOrBlank()) {
                        navController.navigate(Screen.DayDetail.createRoute(initialDate))
                    }
                }
            )
        }

        // मुख्य कॅलेंडर स्क्रीन
        composable(Screen.Calendar.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val activity = context.findActivity()
            val calendarViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                CalendarViewModel(
                    getMonthCalendarUseCase = container.getMonthCalendarUseCase,
                    getDayDetailUseCase = container.getDayDetailUseCase,
                    searchCalendarUseCase = container.searchCalendarUseCase,
                    calendarRepository = container.calendarRepository
                )
            }

            CalendarScreen(
                viewModel = calendarViewModel,
                userNotesUseCase = container.userNotesUseCase,
                calendarRepository = container.calendarRepository,
                requestedTab = requestedTab,
                onRequestedTabHandled = { requestedTab = null },
                onDayClick = { day ->
                    if (activity != null) {
                        com.marathi.vedcalendar.util.AdManager.showInterstitialOnInterval(activity) {
                            navController.navigate(Screen.DayDetail.createRoute(day.date))
                        }
                    } else {
                        navController.navigate(Screen.DayDetail.createRoute(day.date))
                    }
                },
                onNavigateToDate = { dateStr ->
                    if (activity != null) {
                        com.marathi.vedcalendar.util.AdManager.showInterstitialOnInterval(activity) {
                            navController.navigate(Screen.DayDetail.createRoute(dateStr))
                        }
                    } else {
                        navController.navigate(Screen.DayDetail.createRoute(dateStr))
                    }
                },
                onSearchClick = {
                    navController.navigate(Screen.Search.route)
                },
                onLanguageChanged = onLanguageChanged
            )
        }

        // सण व उत्सव पूर्ण-स्क्रीन शोध (Full-Screen Festival & Event Search)
        composable(Screen.Search.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val activity = context.findActivity()
            val availableYears by produceState(
                initialValue = container.calendarRepository.getAvailableYears().takeIf { it.isNotEmpty() } ?: listOf(2026, 2027),
                key1 = container
            ) {
                container.calendarRepository.dataUpdateFlow.collect {
                    value = container.calendarRepository.getAvailableYears().takeIf { it.isNotEmpty() } ?: listOf(2026, 2027)
                }
            }
            val allDays by produceState(
                initialValue = emptyList(),
                key1 = container
            ) {
                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    container.searchCalendarUseCase.getAllDays()
                }
                container.calendarRepository.dataUpdateFlow.collect {
                    value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        container.searchCalendarUseCase.getAllDays()
                    }
                }
            }

            SearchScreen(
                allDays = allDays,
                availableYears = availableYears,
                onBackClick = { navController.popBackStack() },
                onDaySelect = { day ->
                    if (activity != null) {
                        com.marathi.vedcalendar.util.AdManager.showInterstitialOnInterval(activity) {
                            navController.navigate(Screen.DayDetail.createRoute(day.date))
                        }
                    } else {
                        navController.navigate(Screen.DayDetail.createRoute(day.date))
                    }
                }
            )
        }

        // तपशीलवार दिनदर्शिका स्क्रीन
        composable(
            route = Screen.DayDetail.route,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val dateStr = backStackEntry.arguments?.getString("date")
                ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val detailViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
                DayDetailViewModel(
                    getDayDetailUseCase = container.getDayDetailUseCase,
                    userNotesUseCase = container.userNotesUseCase,
                    calendarRepository = container.calendarRepository
                )
            }

            DayDetailScreen(
                dateStr = dateStr,
                viewModel = detailViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
