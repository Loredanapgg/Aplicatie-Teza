package com.example.myapplication.ui.workout

import com.example.myapplication.data.model.Exercise
import com.example.myapplication.data.model.WorkoutPlan

object WorkoutData {

    val chestWorkout = WorkoutPlan(
        id = "chest_power_blast",
        title = "Chest Power Blast",
        subtitle = "Heavy compound movements for maximum chest thickness and strength.",
        difficulty = "Intermediate",
        durationMinutes = 45,
        targetMuscles = listOf("Chest", "Triceps", "Front Delts"),
        exercises = listOf(
            Exercise(
                id = 1,
                name = "Barbell Bench Press",
                sets = 4,
                reps = "6-8",
                restSeconds = 90,
                description = "Lie flat on bench. Grip barbell slightly wider than shoulder width. Lower bar to mid-chest, then press up explosively.",
                tip = "Keep shoulder blades pinched together. Feet flat on floor. Control the descent for 2-3 seconds.",
                muscles = listOf("Chest", "Triceps", "Front Delts")
            ),
            Exercise(
                id = 2,
                name = "Incline Dumbbell Press",
                sets = 3,
                reps = "10-12",
                restSeconds = 75,
                description = "Set bench to 30-45°. Press dumbbells from chest level up and slightly inward at the top.",
                tip = "Keep elbows at 45° from torso. Avoid locking elbows at top.",
                muscles = listOf("Upper Chest", "Triceps")
            ),
            Exercise(
                id = 3,
                name = "Cable Chest Flye",
                sets = 3,
                reps = "12-15",
                restSeconds = 60,
                description = "Stand between cables at shoulder height. Bring hands together in front of chest with slight elbow bend.",
                tip = "Focus on squeezing the chest at peak contraction. Maintain slight forward lean.",
                muscles = listOf("Chest")
            ),
            Exercise(
                id = 4,
                name = "Decline Push-Up",
                sets = 3,
                reps = "15-20",
                restSeconds = 60,
                description = "Place feet on elevated surface. Perform push-up focusing on lower chest engagement.",
                tip = "Keep core tight. Slow down the lowering phase for better stretch.",
                muscles = listOf("Lower Chest", "Triceps")
            )
        )
    )

    fun getWorkoutById(id: String): WorkoutPlan {
        return when (id) {
            "chest_power_blast" -> chestWorkout
            else -> chestWorkout
        }
    }
}