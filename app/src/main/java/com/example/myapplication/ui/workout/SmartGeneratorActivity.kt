package com.example.myapplication.ui.workout

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs
import com.example.myapplication.data.model.User
import com.example.myapplication.data.model.UserProgress
import com.example.myapplication.data.remote.FirebaseModule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SmartGeneratorActivity : AppCompatActivity() {

    private lateinit var tvWorkoutTitle: TextView
    private lateinit var tvWorkoutSubtitle: TextView
    private lateinit var workoutContainer: LinearLayout
    private lateinit var btnCompleteWorkout: Button
    private lateinit var rgTrainingPlace: RadioGroup
    private lateinit var rbHomeWorkout: RadioButton
    private lateinit var rbGymWorkout: RadioButton

    private var currentUserProfile: User? = null
    private var currentWorkout: GeneratedWorkout = GeneratedWorkout()

    private data class GeneratedWorkout(
        val title: String = "",
        val subtitle: String = "",
        val exercises: List<String> = emptyList(),
        val durationMinutes: Int = 25,
        val estimatedCalories: Int = 160,
        val place: String = "home"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smart_generator)

        tvWorkoutTitle = findViewById(R.id.tvWorkoutTitle)
        tvWorkoutSubtitle = findViewById(R.id.tvWorkoutSubtitle)
        workoutContainer = findViewById(R.id.workoutContainer)
        btnCompleteWorkout = findViewById(R.id.btnCompleteWorkout)
        rgTrainingPlace = findViewById(R.id.rgTrainingPlace)
        rbHomeWorkout = findViewById(R.id.rbHomeWorkout)
        rbGymWorkout = findViewById(R.id.rbGymWorkout)

        setupTrainingPlace()
        loadWorkoutPlan()

        btnCompleteWorkout.setOnClickListener {
            completeWorkout()
        }
    }

    private fun setupTrainingPlace() {
        when (UserProfilePrefs.getTrainingPlace(this)) {
            "gym" -> rbGymWorkout.isChecked = true
            else -> rbHomeWorkout.isChecked = true
        }

        rgTrainingPlace.setOnCheckedChangeListener { _, checkedId ->
            val place = if (checkedId == R.id.rbGymWorkout) "gym" else "home"
            UserProfilePrefs.saveTrainingPlace(this, place)
            currentUserProfile?.let { showWorkoutForUser(it) } ?: showDefaultWorkout()
        }
    }

    private fun loadWorkoutPlan() {
        val currentUser = FirebaseModule.auth.currentUser ?: run {
            showDefaultWorkout()
            return
        }

        FirebaseModule.database.reference
            .child("users")
            .child(currentUser.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                currentUserProfile = snapshot.getValue(User::class.java)
                currentUserProfile?.let { showWorkoutForUser(it) } ?: showDefaultWorkout()
            }
            .addOnFailureListener {
                showDefaultWorkout()
            }
    }

    private fun showWorkoutForUser(user: User) {
        val place = selectedPlace()
        val goal = normalize(user.goal)
        val level = normalize(user.activityLevel)

        currentWorkout = buildWorkout(goal, level, place)
        renderWorkout(currentWorkout)
    }

    private fun showDefaultWorkout() {
        currentWorkout = buildWorkout(goal = "", level = "", place = selectedPlace())
        renderWorkout(currentWorkout)
    }

    private fun buildWorkout(goal: String, level: String, place: String): GeneratedWorkout {
        val isGym = place == "gym"
        val isWeightLoss = goal.contains("sl") || goal.contains("weight")
        val isMuscleGain = goal.contains("mus") || goal.contains("masa")
        val isAdvanced = level.contains("avans")
        val isIntermediate = level.contains("med") || level.contains("inter")

        return when {
            isWeightLoss && isGym -> GeneratedWorkout(
                title = getString(R.string.today_workout),
                subtitle = getString(R.string.workout_subtitle_weight_loss_gym),
                exercises = listOf(
                    getString(R.string.workout_ex_treadmill_intervals),
                    getString(R.string.workout_ex_leg_press),
                    getString(R.string.workout_ex_lat_pulldown),
                    getString(R.string.workout_ex_machine_chest_press),
                    getString(R.string.workout_ex_bike_cooldown)
                ),
                durationMinutes = if (isAdvanced) 45 else 35,
                estimatedCalories = if (isAdvanced) 380 else 280,
                place = place
            )

            isWeightLoss -> GeneratedWorkout(
                title = getString(R.string.today_workout),
                subtitle = getString(R.string.workout_subtitle_weight_loss_home),
                exercises = listOf(
                    getString(R.string.workout_ex_brisk_walk),
                    getString(R.string.workout_ex_bodyweight_squats),
                    getString(R.string.workout_ex_mountain_climbers),
                    getString(R.string.workout_ex_glute_bridge),
                    getString(R.string.workout_ex_stretching)
                ),
                durationMinutes = if (isIntermediate || isAdvanced) 35 else 25,
                estimatedCalories = if (isIntermediate || isAdvanced) 260 else 180,
                place = place
            )

            isMuscleGain && isGym -> GeneratedWorkout(
                title = getString(R.string.today_workout),
                subtitle = getString(R.string.workout_subtitle_muscle_gym),
                exercises = listOf(
                    getString(R.string.workout_ex_barbell_squat),
                    getString(R.string.workout_ex_bench_press),
                    getString(R.string.workout_ex_barbell_row),
                    getString(R.string.workout_ex_shoulder_press),
                    getString(R.string.workout_ex_cable_triceps)
                ),
                durationMinutes = if (isAdvanced) 60 else 45,
                estimatedCalories = if (isAdvanced) 420 else 320,
                place = place
            )

            isMuscleGain -> GeneratedWorkout(
                title = getString(R.string.today_workout),
                subtitle = getString(R.string.workout_subtitle_muscle_home),
                exercises = listOf(
                    getString(R.string.workout_ex_push_ups),
                    getString(R.string.workout_ex_split_squats),
                    getString(R.string.workout_ex_backpack_rows),
                    getString(R.string.workout_ex_pike_push_ups),
                    getString(R.string.workout_ex_plank)
                ),
                durationMinutes = if (isIntermediate || isAdvanced) 40 else 30,
                estimatedCalories = if (isIntermediate || isAdvanced) 240 else 180,
                place = place
            )

            isGym -> GeneratedWorkout(
                title = getString(R.string.today_workout),
                subtitle = getString(R.string.workout_subtitle_maintenance_gym),
                exercises = listOf(
                    getString(R.string.workout_ex_elliptical),
                    getString(R.string.workout_ex_goblet_squat),
                    getString(R.string.workout_ex_seated_row),
                    getString(R.string.workout_ex_dumbbell_press),
                    getString(R.string.workout_ex_core_finisher)
                ),
                durationMinutes = 40,
                estimatedCalories = 300,
                place = place
            )

            else -> GeneratedWorkout(
                title = getString(R.string.today_workout),
                subtitle = getString(R.string.simple_starter_routine),
                exercises = listOf(
                    getString(R.string.workout_ex_warmup_mobility),
                    getString(R.string.workout_ex_bodyweight_squats),
                    getString(R.string.workout_ex_push_ups),
                    getString(R.string.workout_ex_plank),
                    getString(R.string.workout_ex_stretching)
                ),
                durationMinutes = 25,
                estimatedCalories = 160,
                place = place
            )
        }
    }

    private fun renderWorkout(workout: GeneratedWorkout) {
        tvWorkoutTitle.text = workout.title
        tvWorkoutSubtitle.text = getString(
            R.string.workout_plan_subtitle_format,
            workout.subtitle,
            workout.durationMinutes,
            workout.estimatedCalories
        )

        workoutContainer.removeAllViews()
        workout.exercises.forEach { exercise ->
            val item = layoutInflater.inflate(R.layout.item_workout, workoutContainer, false)
            item.findViewById<TextView>(R.id.tvExercise).text = exercise
            workoutContainer.addView(item)
        }
    }

    private fun completeWorkout() {
        val currentUser = FirebaseModule.auth.currentUser ?: run {
            Toast.makeText(this, getString(R.string.login_required_for_progress), Toast.LENGTH_SHORT).show()
            return
        }

        btnCompleteWorkout.isEnabled = false
        btnCompleteWorkout.text = getString(R.string.saving_workout_progress)

        val progressRef = FirebaseModule.database.reference
            .child("progress")
            .child(currentUser.uid)

        progressRef.get()
            .addOnSuccessListener { snapshot ->
                val oldProgress = snapshot.getValue(UserProgress::class.java) ?: UserProgress()
                val newProgress = buildUpdatedProgress(oldProgress)

                progressRef.setValue(newProgress)
                    .addOnSuccessListener {
                        saveWorkoutHistory(currentUser.uid)
                        Toast.makeText(this, getString(R.string.workout_saved_success), Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener {
                        resetCompleteButton()
                        Toast.makeText(this, getString(R.string.workout_save_failed), Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener {
                resetCompleteButton()
                Toast.makeText(this, getString(R.string.workout_save_failed), Toast.LENGTH_LONG).show()
            }
    }

    private fun buildUpdatedProgress(oldProgress: UserProgress): UserProgress {
        val today = today()
        val completedToday = oldProgress.lastWorkoutDate == today
        val sameWeek = isSameWeek(oldProgress.lastWorkoutDate, today)

        return oldProgress.copy(
            xp = oldProgress.xp + 25,
            level = ((oldProgress.xp + 25) / 100) + 1,
            streak = calculateStreak(oldProgress.lastWorkoutDate, oldProgress.streak),
            lastWorkoutDate = today,
            weeklyWorkouts = if (sameWeek) oldProgress.weeklyWorkouts + 1 else 1,
            totalWorkouts = oldProgress.totalWorkouts + 1,
            totalCalories = oldProgress.totalCalories + currentWorkout.estimatedCalories,
            totalActiveMinutes = oldProgress.totalActiveMinutes + currentWorkout.durationMinutes,
            todayCalories = if (completedToday) {
                oldProgress.todayCalories + currentWorkout.estimatedCalories
            } else {
                currentWorkout.estimatedCalories
            },
            todayActiveMinutes = if (completedToday) {
                oldProgress.todayActiveMinutes + currentWorkout.durationMinutes
            } else {
                currentWorkout.durationMinutes
            }
        )
    }

    private fun saveWorkoutHistory(userId: String) {
        val history = mapOf(
            "title" to currentWorkout.title,
            "subtitle" to currentWorkout.subtitle,
            "place" to currentWorkout.place,
            "durationMinutes" to currentWorkout.durationMinutes,
            "estimatedCalories" to currentWorkout.estimatedCalories,
            "exercises" to currentWorkout.exercises,
            "completedAt" to System.currentTimeMillis(),
            "date" to today()
        )

        FirebaseModule.database.reference
            .child("workoutHistory")
            .child(userId)
            .push()
            .setValue(history)
    }

    private fun resetCompleteButton() {
        btnCompleteWorkout.isEnabled = true
        btnCompleteWorkout.text = getString(R.string.ui_mark_as_completed)
    }

    private fun selectedPlace(): String {
        return if (rbGymWorkout.isChecked) "gym" else "home"
    }

    private fun normalize(value: String): String {
        return value.lowercase(Locale.getDefault())
            .replace("ă", "a")
            .replace("â", "a")
            .replace("î", "i")
            .replace("ș", "s")
            .replace("ţ", "t")
            .replace("ț", "t")
    }

    private fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun calculateStreak(lastWorkoutDate: String, oldStreak: Int): Int {
        if (lastWorkoutDate.isBlank()) return 1
        if (lastWorkoutDate == today()) return oldStreak.coerceAtLeast(1)

        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayText = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(yesterday.time)

        return if (lastWorkoutDate == yesterdayText) oldStreak + 1 else 1
    }

    private fun isSameWeek(firstDate: String, secondDate: String): Boolean {
        if (firstDate.isBlank() || secondDate.isBlank()) return false

        return try {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val firstCalendar = Calendar.getInstance().apply { time = formatter.parse(firstDate) ?: Date(0) }
            val secondCalendar = Calendar.getInstance().apply { time = formatter.parse(secondDate) ?: Date() }

            firstCalendar.get(Calendar.YEAR) == secondCalendar.get(Calendar.YEAR) &&
                firstCalendar.get(Calendar.WEEK_OF_YEAR) == secondCalendar.get(Calendar.WEEK_OF_YEAR)
        } catch (e: Exception) {
            false
        }
    }
}
