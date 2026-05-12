package com.example.myapplication.data.model

data class Muscle(
    val id: String,
    val nameRes: Int,
    val subtitleRes: Int,
    val emoji: String,
    val introRes: Int,
    val whatItDoesRes: Int,
    val whyItMattersRes: Int,
    val bestExercisesRes: List<Int>,
    val beginnerTipsRes: List<Int>,
    val commonMistakesRes: List<Int>,
    val relatedWorkouts: List<WorkoutPreview>
)