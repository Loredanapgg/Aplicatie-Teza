package com.example.myapplication.data.model

data class UserProgress(
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val waterIntake: Double = 0.0,
    val dailyChallengeCompleted: Boolean = false,
    val lastChallengeDate: String = "",
    val lastWorkoutDate: String = "",
    val weeklyWorkouts: Int = 0,
    val totalWorkouts: Int = 0,
    val totalCalories: Int = 0,
    val totalActiveMinutes: Int = 0,
    val achievements: List<String> = emptyList(),
    val mood: String = "",
    val todaySteps: Int = 0,
    val todayCalories: Int = 0,
    val todayActiveMinutes: Int = 0
)
