package com.example.myapplication.data.model

data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val difficulty: String,
    val durationMinutes: Int,
    val targetMuscles: List<String>,
    val exercises: List<Exercise>,
    val emoji: String = "🏋️"
)