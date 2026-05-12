package com.example.myapplication.ui.workout

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.google.android.material.button.MaterialButton

class WorkoutDetailFragment : Fragment(R.layout.fragment_workout_detail) {

    private val exerciseList by lazy {
        listOf(
            ExerciseItem(
                number = 1,
                name = getString(R.string.exercise_barbell_bench_press),
                sets = 4,
                reps = "6-8",
                restSeconds = 90,
                description = getString(R.string.exercise_barbell_bench_press_desc),
                tip = getString(R.string.exercise_barbell_bench_press_tip),
                muscles = listOf(
                    getString(R.string.muscle_chest),
                    getString(R.string.muscle_triceps),
                    getString(R.string.muscle_front_delts)
                )
            ),
            ExerciseItem(
                number = 2,
                name = getString(R.string.exercise_incline_dumbbell_press),
                sets = 3,
                reps = "10-12",
                restSeconds = 75,
                description = getString(R.string.exercise_incline_dumbbell_press_desc),
                tip = getString(R.string.exercise_incline_dumbbell_press_tip),
                muscles = listOf(
                    getString(R.string.muscle_upper_chest),
                    getString(R.string.muscle_triceps)
                )
            ),
            ExerciseItem(
                number = 3,
                name = getString(R.string.exercise_cable_chest_flye),
                sets = 3,
                reps = "12-15",
                restSeconds = 60,
                description = getString(R.string.exercise_cable_chest_flye_desc),
                tip = getString(R.string.exercise_cable_chest_flye_tip),
                muscles = listOf(
                    getString(R.string.muscle_chest)
                )
            ),
            ExerciseItem(
                number = 4,
                name = getString(R.string.exercise_decline_push_up),
                sets = 3,
                reps = "15-20",
                restSeconds = 60,
                description = getString(R.string.exercise_decline_push_up_desc),
                tip = getString(R.string.exercise_decline_push_up_tip),
                muscles = listOf(
                    getString(R.string.muscle_lower_chest),
                    getString(R.string.muscle_triceps)
                )
            )
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerExercises = view.findViewById<RecyclerView>(R.id.recyclerExercises)
        val layoutTargetMuscles = view.findViewById<LinearLayout>(R.id.layoutTargetMuscles)
        val btnStartWorkout = view.findViewById<MaterialButton>(R.id.btnStartWorkout)
        val btnBack = view.findViewById<View>(R.id.btnBack)

        recyclerExercises.layoutManager = LinearLayoutManager(requireContext())
        recyclerExercises.adapter = WorkoutExerciseAdapter(exerciseList)

        val targetMuscles = listOf(
            getString(R.string.muscle_chest),
            getString(R.string.muscle_triceps),
            getString(R.string.muscle_front_delts)
        )

        layoutTargetMuscles.removeAllViews()
        targetMuscles.forEach { muscle ->
            layoutTargetMuscles.addView(createTag(muscle))
        }

        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        btnStartWorkout.setOnClickListener {
            Toast.makeText(requireContext(), getString(R.string.open_page_2), Toast.LENGTH_SHORT).show()
        }
    }

    private fun createTag(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 15f
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
            setPadding(26, 12, 26, 12)
            background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tag)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = 12
            layoutParams = params
        }
    }
}