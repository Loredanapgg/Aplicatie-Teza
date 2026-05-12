package com.example.myapplication.ui.workout

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class WorkoutActivity : AppCompatActivity() {

    private lateinit var btnWorkoutPlans: Button
    private lateinit var btnSmartGenerator: Button
    private lateinit var btnExerciseLibrary: Button
    private lateinit var btnMuscleGuide: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout)

        btnWorkoutPlans = findViewById(R.id.btnWorkoutPlans)
        btnSmartGenerator = findViewById(R.id.btnSmartGenerator)
        btnExerciseLibrary = findViewById(R.id.btnExerciseLibrary)
        btnMuscleGuide = findViewById(R.id.btnMuscleGuide)

        btnSmartGenerator.setOnClickListener {
            startActivity(Intent(this, SmartGeneratorActivity::class.java))
        }

        btnWorkoutPlans.setOnClickListener {
            startActivity(Intent(this, WorkoutPlansActivity::class.java))
        }

        btnExerciseLibrary.setOnClickListener {
            startActivity(Intent(this, ExerciseLibraryActivity::class.java))
        }

        btnMuscleGuide.setOnClickListener {
            startActivity(Intent(this, MuscleGuideActivity::class.java))
        }
    }
}