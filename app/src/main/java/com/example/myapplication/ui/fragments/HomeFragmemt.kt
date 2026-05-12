package com.example.myapplication.ui.fragments

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Build
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs
import com.example.myapplication.data.model.UserProgress
import com.example.myapplication.data.remote.FirebaseModule
import com.example.myapplication.ui.workout.SmartGeneratorActivity
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class HomeFragment : Fragment(R.layout.fragment_home), SensorEventListener {

    private lateinit var tvHomeTitle: TextView

    private lateinit var tvTodaySteps: TextView
    private lateinit var tvStepGoal: TextView
    private lateinit var tvStepPercent: TextView
    private lateinit var tvGoalSummary: TextView
    private lateinit var progressStepsCircle: CircularProgressIndicator
    private lateinit var progressStepsBar: LinearProgressIndicator
    private lateinit var tvDistanceValue: TextView
    private lateinit var tvCaloriesEstimateValue: TextView
    private lateinit var tvActiveMinutesValue: TextView
    private lateinit var tvInsightMessage: TextView

    private lateinit var tvWorkoutsThisWeek: TextView
    private lateinit var tvCaloriesBurned: TextView
    private lateinit var tvMinutesTrained: TextView
    private lateinit var tvWeekStreak: TextView

    private lateinit var tvMotivationQuote: TextView
    private lateinit var imgDailyChallenge: ImageView
    private lateinit var tvDailyChallengeTitle: TextView
    private lateinit var tvDailyChallengeDescription: TextView
    private lateinit var tvDailyChallengeTimer: TextView
    private lateinit var tvDailyChallengeStatus: TextView
    private lateinit var btnChallengeStart: Button
    private lateinit var btnChallengePause: Button
    private lateinit var btnChallengeStop: Button

    private var dailyChallenge = DailyChallenge()
    private var challengeTimer: CountDownTimer? = null
    private var challengeRemainingSeconds = 0
    private var challengeRunning = false
    private var challengeCompletedToday = false
    private var currentWorkoutProgress: UserProgress? = null

    private lateinit var sensorManager: SensorManager
    private var stepCounterSensor: Sensor? = null
    private lateinit var stepPrefs: SharedPreferences
    private var currentDailySteps = 0
    private var lastSavedSteps = -1

    private val activityRecognitionPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startStepTrackingIfPossible()
            } else {
                bindStepDashboard(stepDashboardUnavailable(getString(R.string.home_steps_permission_required)))
            }
        }

    private val decimalFormat = DecimalFormat("0.0")

    private data class DailyChallenge(
        val title: String = "",
        val description: String = "",
        val durationSeconds: Int = 60,
        val calories: Int = 25,
        val imageResId: Int = R.drawable.bg_challenge_plank
    )

    private data class StepDashboardUi(
        val stepsText: String,
        val goalText: String,
        val percentText: String,
        val goalSummary: String,
        val progressPercent: Int,
        val distanceText: String,
        val caloriesText: String,
        val activeTimeText: String,
        val insightText: String
    )

    private val motivationQuotes by lazy {
        listOf(
            getString(R.string.motivation_1),
            getString(R.string.motivation_2),
            getString(R.string.motivation_3),
            getString(R.string.motivation_4),
            getString(R.string.motivation_5)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sensorManager = requireContext().getSystemService(SensorManager::class.java)
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepPrefs = requireContext().getSharedPreferences(STEP_PREFS_NAME, 0)

        bindViews(view)
        setupHeader()
        setupStaticContent()
        setupDailyChallenge()
        bindStepDashboard(stepDashboardUnavailable(getString(R.string.home_steps_loading)))
        loadProgressFromFirebase()
        loadDailyChallengeStatus()

        view.findViewById<View>(R.id.cardSmartGeneratorHome).setOnClickListener {
            startActivity(Intent(requireContext(), SmartGeneratorActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        startStepTrackingIfPossible()
        if (::tvWorkoutsThisWeek.isInitialized) {
            loadProgressFromFirebase()
            loadDailyChallengeStatus()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::sensorManager.isInitialized) {
            sensorManager.unregisterListener(this)
        }
    }

    override fun onDestroyView() {
        challengeTimer?.cancel()
        if (::sensorManager.isInitialized) {
            sensorManager.unregisterListener(this)
        }
        super.onDestroyView()
    }

    private fun bindViews(view: View) {
        tvHomeTitle = view.findViewById(R.id.tvHomeTitle)

        tvTodaySteps = view.findViewById(R.id.tvTodaySteps)
        tvStepGoal = view.findViewById(R.id.tvStepGoal)
        tvStepPercent = view.findViewById(R.id.tvStepPercent)
        tvGoalSummary = view.findViewById(R.id.tvGoalSummary)
        progressStepsCircle = view.findViewById(R.id.progressStepsCircle)
        progressStepsBar = view.findViewById(R.id.progressStepsBar)
        tvDistanceValue = view.findViewById(R.id.tvDistanceValue)
        tvCaloriesEstimateValue = view.findViewById(R.id.tvCaloriesEstimateValue)
        tvActiveMinutesValue = view.findViewById(R.id.tvActiveMinutesValue)
        tvInsightMessage = view.findViewById(R.id.tvInsightMessage)

        tvWorkoutsThisWeek = view.findViewById(R.id.tvWorkoutsThisWeek)
        tvCaloriesBurned = view.findViewById(R.id.tvCaloriesBurned)
        tvMinutesTrained = view.findViewById(R.id.tvMinutesTrained)
        tvWeekStreak = view.findViewById(R.id.tvWeekStreak)

        tvMotivationQuote = view.findViewById(R.id.tvMotivationQuote)
        imgDailyChallenge = view.findViewById(R.id.imgDailyChallenge)
        tvDailyChallengeTitle = view.findViewById(R.id.tvDailyChallengeTitle)
        tvDailyChallengeDescription = view.findViewById(R.id.tvDailyChallengeDescription)
        tvDailyChallengeTimer = view.findViewById(R.id.tvDailyChallengeTimer)
        tvDailyChallengeStatus = view.findViewById(R.id.tvDailyChallengeStatus)
        btnChallengeStart = view.findViewById(R.id.btnChallengeStart)
        btnChallengePause = view.findViewById(R.id.btnChallengePause)
        btnChallengeStop = view.findViewById(R.id.btnChallengeStop)
    }

    private fun setupHeader() {
        tvHomeTitle.text = getString(R.string.dashboard_title)
    }

    private fun setupStaticContent() {
        tvMotivationQuote.text = getString(R.string.quoted_text_format, motivationQuotes.random())
    }

    private fun setupDailyChallenge() {
        dailyChallenge = todayChallenge()
        challengeRemainingSeconds = dailyChallenge.durationSeconds

        tvDailyChallengeTitle.text = dailyChallenge.title
        tvDailyChallengeDescription.text = dailyChallenge.description
        updateChallengeTimerText()
        imgDailyChallenge.setImageResource(dailyChallenge.imageResId)

        btnChallengeStart.setOnClickListener { startChallengeTimer() }
        btnChallengePause.setOnClickListener { pauseChallengeTimer() }
        btnChallengeStop.setOnClickListener { stopChallengeTimer() }
    }

    private fun loadProgressFromFirebase() {
        val currentUser = FirebaseModule.auth.currentUser ?: run {
            setDefaultStats()
            currentWorkoutProgress = UserProgress()
            refreshStepDashboard()
            return
        }

        FirebaseModule.database.reference
            .child("progress")
            .child(currentUser.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val progress = snapshot.getValue(UserProgress::class.java)

                if (progress == null) {
                    setDefaultStats()
                    currentWorkoutProgress = UserProgress()
                    refreshStepDashboard()
                    return@addOnSuccessListener
                }

                tvWorkoutsThisWeek.text = progress.weeklyWorkouts.toString()
                tvCaloriesBurned.text = progress.todayCalories.toString()
                tvMinutesTrained.text = progress.todayActiveMinutes.toString()
                tvWeekStreak.text = progress.streak.toString()
                currentWorkoutProgress = progress
                refreshStepDashboard()
            }
            .addOnFailureListener {
                setDefaultStats()
                currentWorkoutProgress = UserProgress()
                refreshStepDashboard()
            }
    }

    private fun setDefaultStats() {
        tvWorkoutsThisWeek.text = getString(R.string.default_zero)
        tvCaloriesBurned.text = getString(R.string.default_zero)
        tvMinutesTrained.text = getString(R.string.default_zero)
        tvWeekStreak.text = getString(R.string.default_zero)
    }

    private fun stepDashboardFromProgress(progress: UserProgress, measuredSteps: Int): StepDashboardUi {
        val steps = measuredSteps
        val calories = estimateCalories(steps)
        val activeMinutes = estimateActiveMinutes(steps)
        val goalSteps = UserProfilePrefs.getDailyStepGoal(requireContext())
        val progressPercent = ((steps.toFloat() / goalSteps) * 100).roundToInt().coerceIn(0, 100)
        val remainingSteps = max(goalSteps - steps, 0)
        val distanceText = getString(R.string.home_distance_value_format, decimalFormat.format(estimateDistanceKm(steps)))
        val averageSteps = max(DEFAULT_AVERAGE_STEPS, progress.weeklyWorkouts * 1800)

        return StepDashboardUi(
            stepsText = formatNumber(steps),
            goalText = getString(R.string.home_goal_format, formatNumber(goalSteps)),
            percentText = getString(R.string.home_percent_format, progressPercent),
            goalSummary = if (remainingSteps == 0) {
                getString(R.string.home_goal_completed)
            } else {
                getString(R.string.home_goal_remaining_format, formatNumber(remainingSteps))
            },
            progressPercent = progressPercent,
            distanceText = distanceText,
            caloriesText = getString(R.string.home_calories_value_format, calories),
            activeTimeText = getString(R.string.home_active_minutes_value_format, activeMinutes),
            insightText = buildInsight(steps, goalSteps, averageSteps)
        )
    }

    private fun stepDashboardUnavailable(message: String): StepDashboardUi {
        val goalSteps = UserProfilePrefs.getDailyStepGoal(requireContext())
        return StepDashboardUi(
            stepsText = getString(R.string.default_zero),
            goalText = getString(R.string.home_goal_format, formatNumber(goalSteps)),
            percentText = getString(R.string.home_percent_format, 0),
            goalSummary = message,
            progressPercent = 0,
            distanceText = getString(R.string.home_distance_value_format, decimalFormat.format(0.0)),
            caloriesText = getString(R.string.home_calories_value_format, 0),
            activeTimeText = getString(R.string.home_active_minutes_value_format, 0),
            insightText = message
        )
    }

    private fun bindStepDashboard(ui: StepDashboardUi) {
        tvTodaySteps.text = ui.stepsText
        tvStepGoal.text = ui.goalText
        tvStepPercent.text = ui.percentText
        tvGoalSummary.text = ui.goalSummary
        progressStepsCircle.progress = ui.progressPercent
        progressStepsBar.progress = ui.progressPercent
        tvDistanceValue.text = ui.distanceText
        tvCaloriesEstimateValue.text = ui.caloriesText
        tvActiveMinutesValue.text = ui.activeTimeText
        tvInsightMessage.text = ui.insightText
    }

    private fun buildInsight(steps: Int, goalSteps: Int, averageSteps: Int): String {
        val remainingSteps = goalSteps - steps
        return when {
            steps >= goalSteps -> getString(R.string.home_insight_goal_reached)
            remainingSteps in 1..1500 -> getString(R.string.home_insight_almost_there, formatNumber(remainingSteps))
            steps < averageSteps -> getString(R.string.home_insight_below_average)
            else -> getString(R.string.home_insight_great_pace)
        }
    }

    private fun startStepTrackingIfPossible() {
        if (!::sensorManager.isInitialized) return

        if (stepCounterSensor == null) {
            bindStepDashboard(stepDashboardUnavailable(getString(R.string.home_steps_sensor_unavailable)))
            return
        }

        if (needsActivityRecognitionPermission() && !hasActivityRecognitionPermission()) {
            bindStepDashboard(stepDashboardUnavailable(getString(R.string.home_steps_permission_required)))
            activityRecognitionPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            return
        }

        sensorManager.unregisterListener(this)
        sensorManager.registerListener(stepCounterSensor?.let { this }, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
    }

    private fun refreshStepDashboard() {
        val progress = currentWorkoutProgress ?: UserProgress()

        if (stepCounterSensor == null) {
            bindStepDashboard(stepDashboardUnavailable(getString(R.string.home_steps_sensor_unavailable)))
            return
        }

        if (needsActivityRecognitionPermission() && !hasActivityRecognitionPermission()) {
            bindStepDashboard(stepDashboardUnavailable(getString(R.string.home_steps_permission_required)))
            return
        }

        bindStepDashboard(stepDashboardFromProgress(progress, currentDailySteps))
    }

    private fun needsActivityRecognitionPermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
    }

    private fun hasActivityRecognitionPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val totalStepsSinceBoot = event?.values?.firstOrNull() ?: return
        val todayKey = today()
        val savedDate = stepPrefs.getString(PREF_KEY_STEP_DATE, null)

        if (savedDate != todayKey) {
            stepPrefs.edit()
                .putString(PREF_KEY_STEP_DATE, todayKey)
                .putFloat(PREF_KEY_STEP_BASELINE, totalStepsSinceBoot)
                .apply()
        }

        val baseline = stepPrefs.getFloat(PREF_KEY_STEP_BASELINE, totalStepsSinceBoot)
        currentDailySteps = max((totalStepsSinceBoot - baseline).roundToInt(), 0)
        refreshStepDashboard()
        persistStepsIfNeeded()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun persistStepsIfNeeded() {
        val currentUser = FirebaseModule.auth.currentUser ?: return
        if (currentDailySteps < 0) return

        val shouldSave = lastSavedSteps == -1 ||
            currentDailySteps == 0 ||
            kotlin.math.abs(currentDailySteps - lastSavedSteps) >= STEP_SAVE_THRESHOLD

        if (!shouldSave) return

        lastSavedSteps = currentDailySteps

        val distanceKm = estimateDistanceKm(currentDailySteps)
        val estimatedCalories = estimateCalories(currentDailySteps)
        val estimatedActiveMinutes = estimateActiveMinutes(currentDailySteps)
        val todayKey = today()

        val dailyStepsData = mapOf(
            "date" to todayKey,
            "steps" to currentDailySteps,
            "distanceKm" to distanceKm,
            "estimatedCalories" to estimatedCalories,
            "estimatedActiveMinutes" to estimatedActiveMinutes,
            "updatedAt" to System.currentTimeMillis()
        )

        FirebaseModule.database.reference
            .child("dailySteps")
            .child(currentUser.uid)
            .child(todayKey)
            .setValue(dailyStepsData)

        FirebaseModule.database.reference
            .child("progress")
            .child(currentUser.uid)
            .child("todaySteps")
            .setValue(currentDailySteps)
    }

    private fun todayChallenge(): DailyChallenge {
        val challenges = listOf(
            DailyChallenge(
                title = getString(R.string.challenge_plank_title),
                description = getString(R.string.challenge_plank_description),
                durationSeconds = 60,
                calories = 25,
                imageResId = R.drawable.bg_challenge_plank
            ),
            DailyChallenge(
                title = getString(R.string.challenge_squats_title),
                description = getString(R.string.challenge_squats_description),
                durationSeconds = 90,
                calories = 35,
                imageResId = R.drawable.bg_challenge_squats
            ),
            DailyChallenge(
                title = getString(R.string.challenge_jumping_jacks_title),
                description = getString(R.string.challenge_jumping_jacks_description),
                durationSeconds = 120,
                calories = 45,
                imageResId = R.drawable.bg_challenge_jumping_jacks
            )
        )

        return challenges[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % challenges.size]
    }

    private fun startChallengeTimer() {
        if (challengeCompletedToday || challengeRunning) return

        if (challengeRemainingSeconds <= 0) {
            challengeRemainingSeconds = dailyChallenge.durationSeconds
        }

        challengeRunning = true
        tvDailyChallengeStatus.text = getString(R.string.challenge_running_status)
        btnChallengeStart.isEnabled = false
        btnChallengePause.isEnabled = true
        btnChallengeStop.isEnabled = true

        challengeTimer = object : CountDownTimer(challengeRemainingSeconds * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                challengeRemainingSeconds = (millisUntilFinished / 1000L).toInt()
                updateChallengeTimerText()
            }

            override fun onFinish() {
                challengeRunning = false
                challengeRemainingSeconds = 0
                updateChallengeTimerText()
                saveDailyChallengeCompletion()
            }
        }.start()
    }

    private fun pauseChallengeTimer() {
        if (!challengeRunning || challengeCompletedToday) return

        challengeTimer?.cancel()
        challengeRunning = false
        tvDailyChallengeStatus.text = getString(R.string.challenge_paused_status)
        btnChallengeStart.isEnabled = true
        btnChallengePause.isEnabled = false
    }

    private fun stopChallengeTimer() {
        if (challengeCompletedToday) return

        challengeTimer?.cancel()
        challengeRunning = false
        challengeRemainingSeconds = dailyChallenge.durationSeconds
        updateChallengeTimerText()
        tvDailyChallengeStatus.text = getString(R.string.challenge_ready_status)
        btnChallengeStart.isEnabled = true
        btnChallengePause.isEnabled = false
        btnChallengeStop.isEnabled = true
    }

    private fun updateChallengeTimerText() {
        val minutes = challengeRemainingSeconds / 60
        val seconds = challengeRemainingSeconds % 60
        tvDailyChallengeTimer.text = getString(R.string.challenge_timer_format, minutes, seconds)
    }

    private fun loadDailyChallengeStatus() {
        val currentUser = FirebaseModule.auth.currentUser ?: run {
            applyChallengeCompletedState(false)
            return
        }

        FirebaseModule.database.reference
            .child("dailyChallenges")
            .child(currentUser.uid)
            .child(today())
            .get()
            .addOnSuccessListener { snapshot ->
                applyChallengeCompletedState(snapshot.exists())
            }
            .addOnFailureListener {
                applyChallengeCompletedState(false)
            }
    }

    private fun applyChallengeCompletedState(completed: Boolean) {
        challengeCompletedToday = completed
        challengeRunning = false

        if (completed) {
            challengeTimer?.cancel()
            challengeRemainingSeconds = 0
            updateChallengeTimerText()
            tvDailyChallengeStatus.text = getString(R.string.challenge_completed_status)
            btnChallengeStart.isEnabled = false
            btnChallengePause.isEnabled = false
            btnChallengeStop.isEnabled = false
        } else {
            if (challengeRemainingSeconds <= 0) {
                challengeRemainingSeconds = dailyChallenge.durationSeconds
                updateChallengeTimerText()
            }
            tvDailyChallengeStatus.text = getString(R.string.challenge_ready_status)
            btnChallengeStart.isEnabled = true
            btnChallengePause.isEnabled = false
            btnChallengeStop.isEnabled = true
        }
    }

    private fun saveDailyChallengeCompletion() {
        if (challengeCompletedToday) return

        val currentUser = FirebaseModule.auth.currentUser ?: run {
            Toast.makeText(requireContext(), getString(R.string.login_required_for_progress), Toast.LENGTH_SHORT).show()
            applyChallengeCompletedState(false)
            return
        }

        tvDailyChallengeStatus.text = getString(R.string.challenge_saving_status)
        btnChallengeStart.isEnabled = false
        btnChallengePause.isEnabled = false
        btnChallengeStop.isEnabled = false

        val today = today()
        val challengeData = mapOf(
            "title" to dailyChallenge.title,
            "durationSeconds" to dailyChallenge.durationSeconds,
            "calories" to dailyChallenge.calories,
            "completedAt" to System.currentTimeMillis(),
            "date" to today
        )

        FirebaseModule.database.reference
            .child("dailyChallenges")
            .child(currentUser.uid)
            .child(today)
            .setValue(challengeData)
            .addOnSuccessListener {
                updateProgressAfterChallenge(currentUser.uid)
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), getString(R.string.challenge_save_failed), Toast.LENGTH_LONG).show()
                applyChallengeCompletedState(false)
            }
    }

    private fun updateProgressAfterChallenge(userId: String) {
        val progressRef = FirebaseModule.database.reference
            .child("progress")
            .child(userId)

        progressRef.get()
            .addOnSuccessListener { snapshot ->
                val oldProgress = snapshot.getValue(UserProgress::class.java) ?: UserProgress()
                val newXp = oldProgress.xp + 15
                val updatedProgress = oldProgress.copy(
                    xp = newXp,
                    level = (newXp / 100) + 1,
                    dailyChallengeCompleted = true,
                    lastChallengeDate = today(),
                    todayCalories = oldProgress.todayCalories + dailyChallenge.calories,
                    totalCalories = oldProgress.totalCalories + dailyChallenge.calories
                )

                progressRef.setValue(updatedProgress)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), getString(R.string.challenge_completed_toast), Toast.LENGTH_SHORT).show()
                        applyChallengeCompletedState(true)
                        loadProgressFromFirebase()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), getString(R.string.challenge_save_failed), Toast.LENGTH_LONG).show()
                        applyChallengeCompletedState(false)
                    }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), getString(R.string.challenge_save_failed), Toast.LENGTH_LONG).show()
                applyChallengeCompletedState(false)
            }
    }

    private fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun estimateDistanceKm(steps: Int): Double {
        return steps * 0.00078
    }

    private fun estimateCalories(steps: Int): Int {
        return max((steps * 0.04).roundToInt(), 0)
    }

    private fun estimateActiveMinutes(steps: Int): Int {
        return min(max((steps / 160f).roundToInt(), 12), 180)
    }

    private fun formatNumber(value: Int): String {
        return "%,d".format(value)
    }

    companion object {
        private const val DEFAULT_AVERAGE_STEPS = 7_600
        private const val STEP_PREFS_NAME = "step_tracking_prefs"
        private const val PREF_KEY_STEP_DATE = "step_date"
        private const val PREF_KEY_STEP_BASELINE = "step_baseline"
        private const val STEP_SAVE_THRESHOLD = 20
    }
}
