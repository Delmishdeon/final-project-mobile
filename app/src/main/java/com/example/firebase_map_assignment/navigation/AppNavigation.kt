package com.example.firebase_map_assignment.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.firebase_map_assignment.screens.LoginScreen
import com.example.firebase_map_assignment.screens.PersonalInfoScreen
import com.example.firebase_map_assignment.screens.QuestionsScreen
import com.example.firebase_map_assignment.screens.MapScreen
import com.example.firebase_map_assignment.screens.VideoRecordingScreen
import com.example.firebase_map_assignment.screens.VideoViewingScreen
import com.example.firebase_map_assignment.screens.FeedbackExitScreen
import com.example.firebase_map_assignment.screens.ProfileScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        
        composable(Screen.PersonalInfo.route) {
            PersonalInfoScreen(navController = navController)
        }
        
        composable(Screen.Questions.route) {
            QuestionsScreen(navController = navController)
        }
        
        composable(Screen.Map.route) {
            MapScreen(navController = navController)
        }
        
        composable(Screen.VideoRecording.route) {
            VideoRecordingScreen(navController = navController)
        }
        
        composable(Screen.VideoViewing.route) {
            VideoViewingScreen(navController = navController)
        }
        
        composable(Screen.FeedbackExit.route) {
            FeedbackExitScreen(navController = navController)
        }
        
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}