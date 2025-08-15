package com.example.firebase_map_assignment.data

data class UserData(
    val firstName: String = "",
    val familyName: String = "",
    val age: String = "",
    val city: String = "",
    val country: String = "",
    val userId: String = ""
) {
    fun getFullName(): String = "$firstName $familyName"
    
    fun getBirthYear(): String {
        val currentYear = 2025
        return try {
            val ageInt = age.toInt()
            (currentYear - ageInt).toString()
        } catch (e: NumberFormatException) {
            "Unknown"
        }
    }
}