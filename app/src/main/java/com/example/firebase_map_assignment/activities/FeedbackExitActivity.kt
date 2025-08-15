package com.example.firebase_map_assignment.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.firebase_map_assignment.screens.FeedbackExitScreen
import com.example.firebase_map_assignment.ui.theme.Firebase_map_assignmentTheme
import androidx.navigation.compose.rememberNavController

class FeedbackExitActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Firebase_map_assignmentTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    val navController = rememberNavController()
                    FeedbackExitScreen(navController)
                }
            }
        }
    }
}
