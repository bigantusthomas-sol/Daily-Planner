package com.oya.planner.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.oya.planner.data.OyaViewModel
import com.oya.planner.ui.components.OyaTab
import com.oya.planner.ui.screens.AssistantScreen
import com.oya.planner.ui.screens.FollowupScreen
import com.oya.planner.ui.screens.HistoryScreen
import com.oya.planner.ui.screens.MyDayScreen
import com.oya.planner.ui.screens.OnboardCheckinsScreen
import com.oya.planner.ui.screens.OnboardRemindersScreen
import com.oya.planner.ui.screens.OnboardSetupScreen
import com.oya.planner.ui.screens.OnboardWelcomeScreen
import com.oya.planner.ui.screens.PlanReviewScreen
import com.oya.planner.ui.screens.PlanSuggestedScreen
import com.oya.planner.ui.screens.QuickAddScreen
import com.oya.planner.ui.screens.ReminderPreviewScreen

object Routes {
    const val Onboard1 = "onboard/welcome"
    const val Onboard2 = "onboard/setup"
    const val Onboard3 = "onboard/checkins"
    const val Onboard4 = "onboard/reminders"
    const val MyDay = "myday"
    const val QuickAdd = "quickadd"
    const val Assistant = "assistant"
    const val PlanReview = "plan/review"
    const val PlanSuggested = "plan/suggested"
    const val History = "history"
    const val Reminder = "reminder/{id}"
    const val Followup = "followup/{id}"
    fun reminder(id: Long) = "reminder/$id"
    fun followup(id: Long) = "followup/$id"
}

private fun NavController.goTab(tab: OyaTab) {
    val route = when (tab) {
        OyaTab.MyDay -> Routes.MyDay
        OyaTab.Plan -> Routes.PlanReview
        OyaTab.Assistant -> Routes.Assistant
        OyaTab.History -> Routes.History
    }
    navigate(route) {
        popUpTo(Routes.MyDay)
        launchSingleTop = true
    }
}

private fun NavController.goHome() {
    navigate(Routes.MyDay) {
        popUpTo(Routes.MyDay) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
fun OyaApp(vm: OyaViewModel = viewModel()) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.Onboard1) {
        // ---- Onboarding ----
        composable(Routes.Onboard1) {
            OnboardWelcomeScreen(
                onStart = { nav.navigate(Routes.Onboard2) },
                onLogIn = {
                    nav.navigate(Routes.MyDay) { popUpTo(Routes.Onboard1) { inclusive = true } }
                },
            )
        }
        composable(Routes.Onboard2) {
            OnboardSetupScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onNext = { nav.navigate(Routes.Onboard3) },
                onSkip = { nav.navigate(Routes.Onboard4) },
            )
        }
        composable(Routes.Onboard3) {
            OnboardCheckinsScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onNext = { nav.navigate(Routes.Onboard4) },
                onSkip = { nav.navigate(Routes.Onboard4) },
            )
        }
        composable(Routes.Onboard4) {
            OnboardRemindersScreen(
                vm = vm,
                onDone = {
                    nav.navigate(Routes.MyDay) { popUpTo(Routes.Onboard1) { inclusive = true } }
                },
            )
        }

        // ---- Tabs ----
        composable(Routes.MyDay) {
            MyDayScreen(
                vm = vm,
                onAdd = { nav.navigate(Routes.QuickAdd) },
                onOpenTask = { id -> nav.navigate(Routes.reminder(id)) },
                onTab = { nav.goTab(it) },
            )
        }
        composable(Routes.Assistant) {
            AssistantScreen(
                vm = vm,
                onSaved = { nav.goHome() },
                onTab = { nav.goTab(it) },
            )
        }
        composable(Routes.History) {
            HistoryScreen(vm = vm, onTab = { nav.goTab(it) })
        }

        // ---- Add ----
        composable(Routes.QuickAdd) {
            QuickAddScreen(
                vm = vm,
                onClose = { nav.popBackStack() },
                onAdded = { nav.popBackStack() },
                onManyThings = {
                    nav.navigate(Routes.Assistant) { popUpTo(Routes.MyDay) }
                },
            )
        }

        // ---- Planner ----
        composable(Routes.PlanReview) {
            PlanReviewScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onSuggest = { nav.navigate(Routes.PlanSuggested) },
            )
        }
        composable(Routes.PlanSuggested) {
            PlanSuggestedScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onStartOver = {
                    vm.resetPlan()
                    nav.popBackStack()
                },
                onUsePlan = { nav.goHome() },
            )
        }

        // ---- Reminders ----
        composable(
            Routes.Reminder,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            ReminderPreviewScreen(
                vm = vm,
                taskId = id,
                onClose = { nav.popBackStack() },
                onReschedule = {
                    nav.navigate(Routes.followup(id)) { popUpTo(Routes.MyDay) }
                },
            )
        }
        composable(
            Routes.Followup,
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            FollowupScreen(
                vm = vm,
                taskId = id,
                onBack = { nav.popBackStack() },
                onFinished = { nav.goHome() },
            )
        }
    }
}
