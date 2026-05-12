package com.example.myapplication.ui.fragments

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.model.Muscle
import com.example.myapplication.data.repository.MuscleRepository

class MuscleDetailFragment : Fragment(R.layout.fragment_muscle_detail) {

    companion object {
        private const val ARG_MUSCLE_ID = "muscle_id"

        fun newInstance(muscleId: String): MuscleDetailFragment {
            return MuscleDetailFragment().apply {
                arguments = bundleOf(ARG_MUSCLE_ID to muscleId)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val muscleId = arguments?.getString(ARG_MUSCLE_ID) ?: "chest"
        val muscle = MuscleRepository.getMuscleById(muscleId) ?: MuscleRepository.muscles.first()

        bindHeader(view, muscle)
        bindText(view, muscle)
        bindExercises(view, muscle.bestExercisesRes)
        bindTips(view, muscle.beginnerTipsRes)
        bindMistakes(view, muscle.commonMistakesRes)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun bindHeader(view: View, muscle: Muscle) {
        view.findViewById<TextView>(R.id.tvEmoji).text = muscle.emoji
        view.findViewById<TextView>(R.id.tvTitle).text = getString(muscle.nameRes)
        view.findViewById<TextView>(R.id.tvSubtitle).text = getString(muscle.subtitleRes)
    }

    private fun bindText(view: View, muscle: Muscle) {
        view.findViewById<TextView>(R.id.tvIntro).text = getString(muscle.introRes)
        view.findViewById<TextView>(R.id.tvWhatItDoes).text = getString(muscle.whatItDoesRes)
        view.findViewById<TextView>(R.id.tvWhyItMatters).text = getString(muscle.whyItMattersRes)
    }

    private fun bindExercises(view: View, exercises: List<Int>) {
        val container = view.findViewById<LinearLayout>(R.id.layoutExercises)
        container.removeAllViews()

        exercises.forEachIndexed { index, exerciseRes ->
            val exerciseTitle = getString(exerciseRes)
            container.addView(createExerciseRow(index + 1, exerciseTitle))
        }
    }

    private fun bindTips(view: View, tips: List<Int>) {
        val container = view.findViewById<LinearLayout>(R.id.layoutTips)
        container.removeAllViews()

        tips.forEach { tipRes ->
            container.addView(createBulletRow(getString(tipRes), true))
        }
    }

    private fun bindMistakes(view: View, mistakes: List<Int>) {
        val container = view.findViewById<LinearLayout>(R.id.layoutMistakes)
        container.removeAllViews()

        mistakes.forEach { mistakeRes ->
            container.addView(createBulletRow(getString(mistakeRes), false))
        }
    }

    private fun createExerciseRow(number: Int, exerciseTitle: String): View {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = requireContext().getDrawable(R.drawable.bg_related_workout)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(14)
            }
            isClickable = true
            isFocusable = true
        }

        val badge = TextView(requireContext()).apply {
            text = number.toString()
            setTextColor(Color.WHITE)
            textSize = 15f
            gravity = Gravity.CENTER
            setTypeface(typeface, Typeface.BOLD)
            background = requireContext().getDrawable(R.drawable.bg_exercise_number)
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
        }

        val titleView = TextView(requireContext()).apply {
            text = exerciseTitle
            setTextColor(Color.parseColor("#F6F8FB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            setTypeface(typeface, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(16)
            }
        }

        val arrowView = TextView(requireContext()).apply {
            text = "›"
            setTextColor(Color.parseColor("#50627A"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 28f)
        }

        row.addView(badge)
        row.addView(titleView)
        row.addView(arrowView)

        row.setOnClickListener {
            val exerciseKey = mapExerciseToKey(exerciseTitle)

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ExerciseDetailFragment.newInstance(exerciseKey))
                .addToBackStack(null)
                .commit()
        }

        return row
    }

    private fun createBulletRow(content: String, isBlue: Boolean): View {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(18)
            }
        }

        val dot = View(requireContext()).apply {
            background = requireContext().getDrawable(
                if (isBlue) R.drawable.bg_bullet_dot_blue else R.drawable.bg_bullet_dot_red
            )
            layoutParams = LinearLayout.LayoutParams(dp(8), dp(8)).apply {
                topMargin = dp(9)
            }
        }

        val textView = TextView(requireContext()).apply {
            text = content
            setTextColor(Color.parseColor("#EAF0F8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setLineSpacing(dp(4).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dp(14)
            }
        }

        row.addView(dot)
        row.addView(textView)
        return row
    }

    private fun mapExerciseToKey(exercise: String): String {
        return when (exercise) {
            getString(R.string.ex_barbell_bench_press) -> "barbell_bench_press"
            getString(R.string.ex_incline_dumbbell_press) -> "incline_dumbbell_press"
            getString(R.string.ex_dips_chest_focus) -> "dips_chest_focus"
            getString(R.string.ex_cable_fly) -> "cable_fly"
            getString(R.string.ex_pull_ups) -> "pull_ups"
            getString(R.string.ex_barbell_row) -> "barbell_row"
            getString(R.string.ex_seated_cable_row) -> "seated_cable_row"
            getString(R.string.ex_lat_pulldown) -> "lat_pulldown"
            getString(R.string.ex_overhead_press) -> "overhead_press"
            getString(R.string.ex_lateral_raise) -> "lateral_raise"
            getString(R.string.ex_rear_delt_fly) -> "rear_delt_fly"
            getString(R.string.ex_arnold_press) -> "arnold_press"
            getString(R.string.ex_barbell_curl) -> "barbell_curl"
            getString(R.string.ex_incline_dumbbell_curl) -> "incline_dumbbell_curl"
            getString(R.string.ex_hammer_curl) -> "hammer_curl"
            getString(R.string.ex_cable_curl) -> "cable_curl"
            getString(R.string.ex_triceps_pushdown) -> "triceps_pushdown"
            getString(R.string.ex_overhead_dumbbell_extension) -> "overhead_dumbbell_extension"
            getString(R.string.ex_close_grip_bench_press) -> "close_grip_bench_press"
            getString(R.string.ex_skull_crushers) -> "skull_crushers"
            getString(R.string.ex_barbell_squat) -> "barbell_squat"
            getString(R.string.ex_romanian_deadlift) -> "romanian_deadlift"
            getString(R.string.ex_leg_press) -> "leg_press"
            getString(R.string.ex_walking_lunges) -> "walking_lunges"
            getString(R.string.ex_cable_crunch) -> "cable_crunch"
            getString(R.string.ex_hanging_leg_raise) -> "hanging_leg_raise"
            getString(R.string.ex_plank) -> "plank"
            getString(R.string.ex_russian_twist) -> "russian_twist"
            else -> "exercise"
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}