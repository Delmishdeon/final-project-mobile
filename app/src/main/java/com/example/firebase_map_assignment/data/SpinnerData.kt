package com.example.firebase_map_assignment.data

object SpinnerData {
    val ages = (18..100).map { it.toString() }
    
    val cities = listOf(
        "Toronto", "Vancouver", "Montreal", "Calgary", "Ottawa", 
        "Edmonton", "Mississauga", "Winnipeg", "Quebec City", "Hamilton",
        "Brampton", "Surrey", "Laval", "Halifax", "London",
        "Markham", "Vaughan", "Gatineau", "Saskatoon", "Longueuil"
    )
    
    val countries = listOf(
        "Canada", "United States", "United Kingdom", "Australia", 
        "Germany", "France", "Italy", "Spain", "Netherlands", "Sweden",
        "Norway", "Denmark", "Finland", "Japan", "South Korea",
        "China", "India", "Brazil", "Mexico", "Argentina"
    )
    
    val questions = listOf(
        "What is my name?",
        "What is my family name?", 
        "What is my full name?",
        "What year was I born?",
        "What city am I living in?",
        "What country am I living in?"
    )
}