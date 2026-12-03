package com.marathi.vedcalendar.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.marathi.vedcalendar.di.AppContainer
import com.marathi.vedcalendar.ui.calendar.CalendarScreen
import com.marathi.vedcalendar.ui.calendar.CalendarViewModel
import com.marathi.vedcalendar.ui.detail.DayDetailScreen
import com.marathi.vedcalendar.ui.detail.DayDetailViewModel
import com.marathi.vedcalendar.ui.splash.SplashScreen

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Calendar : Screen("calendar")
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
    onStartUpdateFlow: () -> Unit = {},
    onRequestPermission: ((() -> Unit) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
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
                onSplashFinished = {
                    navController.navigate(Screen.Calendar.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    if (!initialDate.isNullOrBlank()) {
                        navController.navigate(Screen.DayDetail.createRoute(initialDate))
                    }
                }
            )
        }

        // मुख्य कॅलेंडर स्क्रीन
        composable(Screen.Calendar.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val activity = context as? android.app.Activity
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
                ?: java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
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
