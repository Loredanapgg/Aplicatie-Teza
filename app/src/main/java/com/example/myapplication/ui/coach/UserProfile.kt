package com.example.myapplication.coach

data class UserProfile(
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val heightCm: Int = 0,
    val weightKg: Int = 0,
    val goal: String = "",
    val level: String = "",
    val workoutDaysPerWeek: Int = 0,
    val workoutLocation: String = "",
    val availableEquipment: List<String> = emptyList(),
    val physicalIssues: List<String> = emptyList(),
    val allergies: List<String> = emptyList(),
    val foodPreferences: List<String> = emptyList()
)