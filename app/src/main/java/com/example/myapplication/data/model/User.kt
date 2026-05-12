package com.example.myapplication.data.model

data class User(
    val userId: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "",
    val height: Double = 0.0,
    val weight: Double = 0.0,
    val goal: String = "",
    val activityLevel: String = "",
    val email: String = ""
)