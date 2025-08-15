package com.example.firebase_map_assignment

import android.app.Application
import com.google.firebase.FirebaseApp

class CollegeAssignmentApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}