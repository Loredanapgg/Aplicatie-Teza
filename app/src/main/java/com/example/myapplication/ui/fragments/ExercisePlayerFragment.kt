package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.ui.workout.WorkoutSession
import com.google.android.material.button.MaterialButton

class ExercisePlayerFragment : Fragment(R.layout.fragment_exercise_player) {

    private lateinit var tvWorkoutTitle: TextView
    private lateinit var tvProgress: TextView
    private lateinit var tvElapsed: TextView

    private lateinit var progressBar: ProgressBar

    private lateinit var tvExerciseName: TextView
    private lateinit var tvSetNumber: TextView
    private lateinit var tvReps: TextView
    private lateinit var tvRest: TextView
    private lateinit var tvInstructions: TextView
    private lateinit var tvFormTip: TextView

    private lateinit var btnCompleteSet: MaterialButton
    private lateinit var btnPrev: MaterialButton
    private lateinit var btnNext: MaterialButton
    private lateinit var btnPlayPause: MaterialButton
    private lateinit var btnBack: ImageView

    private var currentExerciseIndex = 0
    private var currentSet = 1
    private var isRunning = false

    private var timer: CountDownTimer? = null
    private var elapsedSeconds = 0

    data class Exercise(
        val name: String,
        val sets: Int,
        val reps: String,
        val rest: Int,
        val instructions: String,
        val tip: String
    )

    private val defaultExercises = listOf(
        Exercise(
            "\u00cempins cu bara la piept",
            4,
            "6-8",
            90,
            "\u00centinde-te pe banc\u0103. Coboar\u0103 bara spre piept, apoi \u00eempinge.",
            "\u021aine omopla\u021bii retra\u0219i."
        ),
        Exercise(
            "\u00cempins \u00eenclinat cu gantere",
            3,
            "10-12",
            75,
            "\u00cempinge ganterele \u00een sus pe banca \u00eenclinat\u0103.",
            "Don’t lock elbows."
        )
    )

    private var exercises = defaultExercises

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Header
        tvWorkoutTitle = view.findViewById(R.id.tvWorkoutTitleSmall)
        tvProgress = view.findViewById(R.id.tvProgress)
        tvElapsed = view.findViewById(R.id.tvElapsed)

        progressBar = view.findViewById(R.id.progressWorkout)

        // Exercise
        tvExerciseName = view.findViewById(R.id.tvMainExerciseName)
        tvSetNumber = view.findViewById(R.id.tvSetNumber)
        tvReps = view.findViewById(R.id.tvReps)
        tvRest = view.findViewById(R.id.tvRestSeconds)
        tvInstructions = view.findViewById(R.id.tvInstructions)
        tvFormTip = view.findViewById(R.id.tvFormTip)

        // Buttons
        btnCompleteSet = view.findViewById(R.id.btnCompleteSet)
        btnPrev = view.findViewById(R.id.btnPrev)
        btnNext = view.findViewById(R.id.btnNext)
        btnPlayPause = view.findViewById(R.id.btnPlayPause)
        btnBack = view.findViewById(R.id.btnBackExercise)

        exercises = WorkoutSession.exercises.takeIf { it.isNotEmpty() }?.map { item ->
            Exercise(
                item.name,
                item.sets,
                item.reps,
                item.restSeconds,
                item.description,
                item.tip
            )
        } ?: defaultExercises

        updateUI()

        btnPlayPause.setOnClickListener {
            if (isRunning) pauseTimer() else startTimer()
        }

        btnNext.setOnClickListener { nextExercise() }
        btnPrev.setOnClickListener { prevExercise() }

        btnCompleteSet.setOnClickListener {
            completeSet()
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun updateUI() {
        val ex = exercises[currentExerciseIndex]

        tvWorkoutTitle.text = WorkoutSession.title.ifBlank { getString(R.string.workout_title) }
        tvProgress.text = getString(R.string.exercise_progress, currentExerciseIndex + 1, exercises.size)

        tvExerciseName.text = ex.name
        tvSetNumber.text = currentSet.toString()
        tvReps.text = ex.reps
        tvRest.text = getString(R.string.rest_seconds_format, ex.rest)
        tvInstructions.text = ex.instructions
        tvFormTip.text = getString(R.string.form_tip_format, ex.tip)

        progressBar.progress =
            ((currentExerciseIndex + 1) * 100) / exercises.size
    }

    private fun startTimer() {
        isRunning = true
        btnPlayPause.text = getString(R.string.btn_pause)

        timer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                elapsedSeconds++
                val min = elapsedSeconds / 60
                val sec = elapsedSeconds % 60
                tvElapsed.text = String.format("%02d:%02d", min, sec)
            }

            override fun onFinish() {}
        }.start()
    }

    private fun pauseTimer() {
        isRunning = false
        btnPlayPause.text = getString(R.string.btn_play)
        timer?.cancel()
    }

    private fun completeSet() {
        val ex = exercises[currentExerciseIndex]

        if (currentSet < ex.sets) {
            currentSet++
            tvSetNumber.text = currentSet.toString()
        } else {
            nextExercise()
        }
    }

    private fun nextExercise() {
        if (currentExerciseIndex < exercises.size - 1) {
            currentExerciseIndex++
            currentSet = 1
            updateUI()
        } else {
            tvExerciseName.text = getString(R.string.workout_complete)
        }
    }

    private fun prevExercise() {
        if (currentExerciseIndex > 0) {
            currentExerciseIndex--
            currentSet = 1
            updateUI()
        }
    }
}
