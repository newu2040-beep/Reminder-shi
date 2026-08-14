package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object AddEditTask : Screen("add_edit_task?taskId={taskId}") {
        fun createRoute(taskId: Long = -1L) = "add_edit_task?taskId=$taskId"
    }
    object ActiveFocus : Screen("active_focus?taskId={taskId}") {
        fun createRoute(taskId: Long = -1L) = "active_focus?taskId=$taskId"
    }
    object PhotoCapture : Screen("photo_capture/{taskId}/{taskTitle}") {
        fun createRoute(taskId: Long, taskTitle: String) = "photo_capture/$taskId/${java.net.URLEncoder.encode(taskTitle, "UTF-8")}"
    }
    object AppBlockerSetup : Screen("app_blocker_setup")
    object TaskHistory : Screen("task_history")
    object ProductivityStats : Screen("productivity_stats")
    object Settings : Screen("settings")
    object Profile : Screen("profile")
}
