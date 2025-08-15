package com.example.firebase_map_assignment.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object PersonalInfo : Screen("personal_info")
    object Questions : Screen("questions")
    object Map : Screen("map")
    object VideoRecording : Screen("video_recording")
    object VideoViewing : Screen("video_viewing")
    object FeedbackExit : Screen("feedback_exit")
    object Profile : Screen("profile")
}