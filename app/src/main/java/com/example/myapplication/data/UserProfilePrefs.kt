package com.example.myapplication.data

import android.content.Context
import com.example.myapplication.R

object UserProfilePrefs {

    private const val PREFS_NAME = "fitness_profile_prefs"

    private const val KEY_GOAL = "goal"
    private const val KEY_AGE = "age"
    private const val KEY_HEIGHT = "height"
    private const val KEY_WEIGHT = "weight"
    private const val KEY_GENDER = "gender"
    private const val KEY_FREQUENCY = "frequency"
    private const val KEY_EQUIPMENT = "equipment"
    private const val KEY_TRAINING_PLACE = "training_place"
    private const val KEY_DAILY_STEP_GOAL = "daily_step_goal"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveGoal(context: Context, goal: String) {
        prefs(context).edit().putString(KEY_GOAL, goal).apply()
    }

    fun getGoal(context: Context): String {
        val fallback = context.getString(R.string.set_your_targets)
        return prefs(context).getString(KEY_GOAL, fallback) ?: fallback
    }

    fun saveProfile(context: Context, age: String, height: String, weight: String, gender: String) {
        prefs(context).edit()
            .putString(KEY_AGE, age)
            .putString(KEY_HEIGHT, height)
            .putString(KEY_WEIGHT, weight)
            .putString(KEY_GENDER, gender)
            .apply()
    }

    fun getProfileSummary(context: Context): String {
        val age = prefs(context).getString(KEY_AGE, "") ?: ""
        val height = prefs(context).getString(KEY_HEIGHT, "") ?: ""
        val weight = prefs(context).getString(KEY_WEIGHT, "") ?: ""
        val gender = prefs(context).getString(KEY_GENDER, "") ?: ""

        val parts = mutableListOf<String>()
        if (age.isNotBlank()) parts.add(context.getString(R.string.age_years_format, age))
        if (height.isNotBlank()) parts.add("${height}cm")
        if (weight.isNotBlank()) parts.add("${weight}kg")
        if (gender.isNotBlank()) parts.add(gender)

        return if (parts.isEmpty()) context.getString(R.string.age_height_weight) else parts.joinToString(", ")
    }

    fun getAge(context: Context): String = prefs(context).getString(KEY_AGE, "") ?: ""
    fun getHeight(context: Context): String = prefs(context).getString(KEY_HEIGHT, "") ?: ""
    fun getWeight(context: Context): String = prefs(context).getString(KEY_WEIGHT, "") ?: ""
    fun getGender(context: Context): String = prefs(context).getString(KEY_GENDER, "") ?: ""

    fun saveFrequency(context: Context, frequency: String) {
        prefs(context).edit().putString(KEY_FREQUENCY, frequency).apply()
    }

    fun getFrequency(context: Context): String {
        val fallback = context.getString(R.string.days_per_week)
        return prefs(context).getString(KEY_FREQUENCY, fallback) ?: fallback
    }

    fun saveEquipment(context: Context, equipment: String) {
        prefs(context).edit().putString(KEY_EQUIPMENT, equipment).apply()
    }

    fun getEquipment(context: Context): String {
        val fallback = context.getString(R.string.available_gear)
        return prefs(context).getString(KEY_EQUIPMENT, fallback) ?: fallback
    }

    fun saveTrainingPlace(context: Context, place: String) {
        prefs(context).edit().putString(KEY_TRAINING_PLACE, place).apply()
    }

    fun getTrainingPlace(context: Context): String {
        return prefs(context).getString(KEY_TRAINING_PLACE, "home") ?: "home"
    }

    fun saveDailyStepGoal(context: Context, goal: Int) {
        prefs(context).edit().putInt(KEY_DAILY_STEP_GOAL, goal).apply()
    }

    fun getDailyStepGoal(context: Context): Int {
        return prefs(context).getInt(KEY_DAILY_STEP_GOAL, DEFAULT_DAILY_STEP_GOAL)
    }

    fun getDailyStepGoalSummary(context: Context): String {
        return context.getString(R.string.daily_step_goal_value_format, getDailyStepGoal(context))
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private const val DEFAULT_DAILY_STEP_GOAL = 8000
}
