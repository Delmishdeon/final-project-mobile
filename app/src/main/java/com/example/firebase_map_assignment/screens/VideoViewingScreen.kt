package com.example.firebase_map_assignment.screens

import android.content.Intent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.firebase_map_assignment.activities.VideoViewingActivity

@Composable
fun VideoViewingScreen(navController: NavController) {
    val context = LocalContext.current
    
    // Immediately launch the VideoViewingActivity and go back
    LaunchedEffect(Unit) {
        val intent = Intent(context, VideoViewingActivity::class.java)
        context.startActivity(intent)
        navController.popBackStack()
    }
}
