package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.example.myapplication.R

class ExerciseDetailFragment : Fragment(R.layout.fragment_exercise_detail) {

    private data class ExerciseDetail(
        val titleRes: Int,
        val instructionsRes: Int,
        val setsRes: Int,
        val imageRes: Int
    )

    companion object {
        private const val ARG_EXERCISE_NAME = "exercise_name"

        fun newInstance(exerciseName: String): ExerciseDetailFragment {
            return ExerciseDetailFragment().apply {
                arguments = bundleOf(ARG_EXERCISE_NAME to exerciseName)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val exerciseKey = arguments?.getString(ARG_EXERCISE_NAME) ?: "exercise"

        val exercise = getExerciseDetail(exerciseKey)

        view.findViewById<TextView>(R.id.tvExerciseTitle).text = getString(exercise.titleRes)
        view.findViewById<TextView>(R.id.tvExerciseSubtitle).text =
            getString(R.string.exercise_details_subtitle)

        view.findViewById<ImageView>(R.id.imgExercise).setImageResource(exercise.imageRes)
        view.findViewById<TextView>(R.id.tvInstructions).text = getString(exercise.instructionsRes)
        view.findViewById<TextView>(R.id.tvSuggestedSets).text = getString(exercise.setsRes)

        view.findViewById<ImageView>(R.id.btnBackExercise).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun getExerciseDetail(exerciseKey: String): ExerciseDetail {
        return when (exerciseKey) {
            "barbell_bench_press" -> ExerciseDetail(R.string.barbell_bench_press, R.string.barbell_bench_press_instructions, R.string.exercise_sets_strength_push, R.drawable.ic_exercise_chest)
            "incline_dumbbell_press" -> ExerciseDetail(R.string.incline_dumbbell_press, R.string.incline_dumbbell_press_instructions, R.string.exercise_sets_hypertrophy_push, R.drawable.ic_exercise_chest)
            "dips_chest_focus" -> ExerciseDetail(R.string.dips_chest_focus, R.string.dips_chest_focus_instructions, R.string.exercise_sets_bodyweight_push, R.drawable.ic_exercise_chest)
            "cable_fly" -> ExerciseDetail(R.string.cable_fly, R.string.cable_fly_instructions, R.string.exercise_sets_isolation, R.drawable.ic_exercise_chest)

            "pull_ups" -> ExerciseDetail(R.string.ex_pull_ups, R.string.ex_pull_up_desc, R.string.exercise_sets_bodyweight_pull, R.drawable.ic_exercise_back)
            "barbell_row" -> ExerciseDetail(R.string.ex_barbell_row, R.string.ex_barbell_row_desc, R.string.exercise_sets_strength_pull, R.drawable.ic_exercise_back)
            "seated_cable_row" -> ExerciseDetail(R.string.ex_seated_cable_row, R.string.ex_seated_cable_row_desc, R.string.exercise_sets_hypertrophy_pull, R.drawable.ic_exercise_back)
            "lat_pulldown" -> ExerciseDetail(R.string.ex_lat_pulldown, R.string.ex_lat_pulldown_desc, R.string.exercise_sets_hypertrophy_pull, R.drawable.ic_exercise_back)

            "overhead_press" -> ExerciseDetail(R.string.ex_overhead_press, R.string.ex_overhead_press_desc, R.string.exercise_sets_strength_push, R.drawable.ic_exercise_shoulders)
            "lateral_raise" -> ExerciseDetail(R.string.ex_lateral_raise, R.string.ex_lateral_raise_desc, R.string.exercise_sets_isolation, R.drawable.ic_exercise_shoulders)
            "rear_delt_fly" -> ExerciseDetail(R.string.ex_rear_delt_fly, R.string.ex_rear_delt_fly_desc, R.string.exercise_sets_isolation, R.drawable.ic_exercise_shoulders)
            "arnold_press" -> ExerciseDetail(R.string.ex_arnold_press, R.string.ex_arnold_press_desc, R.string.exercise_sets_hypertrophy_push, R.drawable.ic_exercise_shoulders)

            "barbell_curl" -> ExerciseDetail(R.string.ex_barbell_curl, R.string.ex_barbell_curl_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_arms)
            "incline_dumbbell_curl" -> ExerciseDetail(R.string.ex_incline_dumbbell_curl, R.string.ex_incline_dumbbell_curl_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_arms)
            "hammer_curl" -> ExerciseDetail(R.string.ex_hammer_curl, R.string.ex_hammer_curl_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_arms)
            "cable_curl" -> ExerciseDetail(R.string.ex_cable_curl, R.string.ex_cable_curl_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_arms)

            "triceps_pushdown" -> ExerciseDetail(R.string.ex_triceps_pushdown, R.string.ex_tricep_pushdown_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_triceps)
            "overhead_dumbbell_extension" -> ExerciseDetail(R.string.ex_overhead_dumbbell_extension, R.string.ex_overhead_dumbbell_extension_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_triceps)
            "close_grip_bench_press" -> ExerciseDetail(R.string.ex_close_grip_bench_press, R.string.ex_close_grip_bench_press_desc, R.string.exercise_sets_strength_push, R.drawable.ic_exercise_triceps)
            "skull_crushers" -> ExerciseDetail(R.string.ex_skull_crushers, R.string.ex_skull_crushers_desc, R.string.exercise_sets_arms, R.drawable.ic_exercise_triceps)

            "barbell_squat" -> ExerciseDetail(R.string.ex_barbell_squat, R.string.ex_barbell_squat_desc, R.string.exercise_sets_strength_legs, R.drawable.ic_exercise_legs)
            "romanian_deadlift" -> ExerciseDetail(R.string.ex_romanian_deadlift, R.string.ex_romanian_deadlift_desc, R.string.exercise_sets_strength_legs, R.drawable.ic_exercise_legs)
            "leg_press" -> ExerciseDetail(R.string.ex_leg_press, R.string.ex_leg_press_desc, R.string.exercise_sets_hypertrophy_legs, R.drawable.ic_exercise_legs)
            "walking_lunges" -> ExerciseDetail(R.string.ex_walking_lunges, R.string.ex_walking_lunges_desc, R.string.exercise_sets_unilateral_legs, R.drawable.ic_exercise_legs)

            "cable_crunch" -> ExerciseDetail(R.string.ex_cable_crunch, R.string.ex_cable_crunch_desc, R.string.exercise_sets_core, R.drawable.ic_exercise_abs)
            "hanging_leg_raise" -> ExerciseDetail(R.string.ex_hanging_leg_raise, R.string.ex_hanging_leg_raise_desc, R.string.exercise_sets_core, R.drawable.ic_exercise_abs)
            "plank" -> ExerciseDetail(R.string.ex_plank, R.string.ex_plank_desc, R.string.exercise_sets_plank, R.drawable.ic_exercise_abs)
            "russian_twist" -> ExerciseDetail(R.string.ex_russian_twist, R.string.ex_russian_twist_desc, R.string.exercise_sets_core, R.drawable.ic_exercise_abs)

            else -> ExerciseDetail(R.string.exercise, R.string.exercise_default_instructions, R.string.exercise_sets_default, R.drawable.ic_exercise_chest)
        }
    }
}
