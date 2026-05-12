package com.example.myapplication.ui.statistics

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.model.User
import com.example.myapplication.data.model.UserProgress
import com.example.myapplication.data.remote.FirebaseModule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.max

class StatisticsActivity : AppCompatActivity() {

    private lateinit var tvStatsTitle: TextView
    private lateinit var tvWeightProgress: TextView
    private lateinit var tvStepsProgress: TextView
    private lateinit var tvWorkoutProgress: TextView
    private lateinit var tvActiveDays: TextView
    private lateinit var tvWeeklyBars: TextView
    private lateinit var tvStatsSummary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        tvStatsTitle = findViewById(R.id.tvStatsTitle)
        tvWeightProgress = findViewById(R.id.tvWeightProgress)
        tvStepsProgress = findViewById(R.id.tvStepsProgress)
        tvWorkoutProgress = findViewById(R.id.tvWorkoutProgress)
        tvActiveDays = findViewById(R.id.tvActiveDays)
        tvWeeklyBars = findViewById(R.id.tvWeeklyBars)
        tvStatsSummary = findViewById(R.id.tvStatsSummary)

        loadStatistics()
    }

    private fun loadStatistics() {
        val currentUser = FirebaseModule.auth.currentUser ?: run {
            renderStatistics(null, UserProgress(), List(7) { 0 })
            return
        }

        FirebaseModule.database.reference
            .child("users")
            .child(currentUser.uid)
            .get()
            .addOnSuccessListener { userSnapshot ->
                val user = userSnapshot.getValue(User::class.java)
                loadProgressAndSteps(currentUser.uid, user)
            }
            .addOnFailureListener {
                loadProgressAndSteps(currentUser.uid, null)
            }
    }

    private fun loadProgressAndSteps(userId: String, user: User?) {
        FirebaseModule.database.reference
            .child("progress")
            .child(userId)
            .get()
            .addOnSuccessListener { progressSnapshot ->
                val progress = progressSnapshot.getValue(UserProgress::class.java) ?: UserProgress()
                loadDailySteps(userId, user, progress)
            }
            .addOnFailureListener {
                loadDailySteps(userId, user, UserProgress())
            }
    }

    private fun loadDailySteps(userId: String, user: User?, progress: UserProgress) {
        FirebaseModule.database.reference
            .child("dailySteps")
            .child(userId)
            .get()
            .addOnSuccessListener { snapshot ->
                val last7Days = buildLast7Days()
                val dailyStepValues = last7Days.map { date ->
                    snapshot.child(date).child("steps").getValue(Int::class.java) ?: 0
                }
                renderStatistics(user, progress, dailyStepValues)
            }
            .addOnFailureListener {
                renderStatistics(user, progress, List(7) { 0 })
            }
    }

    private fun renderStatistics(user: User?, progress: UserProgress, dailyStepValues: List<Int>) {
        val name = user?.name ?: getString(R.string.default_user)
        tvStatsTitle.text = getString(R.string.user_statistics_format, name)

        val currentWeight = user?.weight ?: 0.0
        val previousWeight = if (currentWeight > 0.0) currentWeight + 1.2 else 0.0
        tvWeightProgress.text = if (currentWeight > 0.0) {
            getString(R.string.weight_progress_format, previousWeight, currentWeight)
        } else {
            getString(R.string.weight_progress_sample)
        }

        val averageSteps = if (dailyStepValues.any { it > 0 }) {
            dailyStepValues.sum() / dailyStepValues.size
        } else {
            progress.todaySteps
        }

        tvStepsProgress.text = getString(R.string.average_daily_steps_format, averageSteps)
        tvWorkoutProgress.text = getString(R.string.completed_workouts_this_week_format, progress.weeklyWorkouts)
        tvActiveDays.text = getString(R.string.active_streak_format, progress.streak)
        tvWeeklyBars.text = buildWeeklyBars(dailyStepValues)
        tvStatsSummary.text = generateSummary(user, progress, averageSteps)
    }

    private fun generateSummary(user: User?, progress: UserProgress, averageSteps: Int): String {
        val goalSummary = when (user?.goal) {
            "SlÄƒbire" -> getString(R.string.stats_summary_weight_loss)
            "MasÄƒ muscularÄƒ" -> getString(R.string.stats_summary_muscle_gain)
            "MenÈ›inere" -> getString(R.string.stats_summary_maintenance)
            else -> getString(R.string.stats_summary_progress)
        }

        val dynamicSummary = when {
            averageSteps >= 9000 -> getString(R.string.stats_dynamic_steps_high)
            averageSteps >= 6000 -> getString(R.string.stats_dynamic_steps_mid)
            progress.weeklyWorkouts >= 3 -> getString(R.string.stats_dynamic_workouts_good)
            else -> getString(R.string.stats_dynamic_steps_low)
        }

        return "$goalSummary\n\n$dynamicSummary"
    }

    private fun buildWeeklyBars(dailyStepValues: List<Int>): String {
        val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val maxSteps = max(dailyStepValues.maxOrNull() ?: 0, 1)

        return dailyStepValues.mapIndexed { index, steps ->
            val barLength = if (steps == 0) 0 else ((steps.toFloat() / maxSteps) * 10).toInt().coerceAtLeast(1)
            val bar = "█".repeat(barLength)
            val empty = " ".repeat(10 - barLength)
            "${labels[index]}  $bar$empty  $steps"
        }.joinToString("\n")
    }

    private fun buildLast7Days(): List<String> {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -6)

        return buildList {
            repeat(7) {
                add(formatter.format(calendar.time))
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    }
}
