package com.example.myapplication.ui.workout

data class ExerciseItem(
    val number: Int,
    val name: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val description: String,
    val tip: String,
    val muscles: List<String>
)