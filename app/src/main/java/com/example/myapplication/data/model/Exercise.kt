package com.example.myapplication.data.model

data class Exercise(
    val id: Int,
    val name: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val description: String,
    val tip: String,
    val muscles: List<String>,
    val imageResId: Int? = null
)