package com.example.myapplication.ui.profile

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.model.User
import com.example.myapplication.data.remote.FirebaseModule
import com.example.myapplication.ui.main.MainActivity

class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etAge: EditText
    private lateinit var etHeight: EditText
    private lateinit var etWeight: EditText
    private lateinit var spinnerGender: Spinner
    private lateinit var spinnerGoal: Spinner
    private lateinit var spinnerActivity: Spinner
    private lateinit var btnSaveProfile: Button

    private val handler = Handler(Looper.getMainLooper())
    private var isSavingProfile = false
    private var saveTimeoutShown = false

    private companion object {
        const val SAVE_PROFILE_TIMEOUT_MS = 20000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_setup)

        etName = findViewById(R.id.etName)
        etAge = findViewById(R.id.etAge)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)
        spinnerGender = findViewById(R.id.spinnerGender)
        spinnerGoal = findViewById(R.id.spinnerGoal)
        spinnerActivity = findViewById(R.id.spinnerActivity)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)

        setupSpinners()

        btnSaveProfile.setOnClickListener {
            saveProfile()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun setupSpinners() {
        val genderOptions = resources.getStringArray(R.array.gender_options)
        val goalOptions = resources.getStringArray(R.array.goal_options)
        val activityOptions = resources.getStringArray(R.array.activity_options)

        spinnerGender.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, genderOptions)

        spinnerGoal.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, goalOptions)

        spinnerActivity.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, activityOptions)
    }

    private fun saveProfile() {
        if (isSavingProfile) return

        val name = etName.text.toString().trim()
        val ageText = etAge.text.toString().trim()
        val heightText = etHeight.text.toString().trim()
        val weightText = etWeight.text.toString().trim()

        val gender = spinnerGender.selectedItem.toString()
        val goal = spinnerGoal.selectedItem.toString()
        val activityLevel = spinnerActivity.selectedItem.toString()

        if (name.isEmpty() || ageText.isEmpty() || heightText.isEmpty() || weightText.isEmpty()) {
            Toast.makeText(this, getString(R.string.complete_all_fields), Toast.LENGTH_SHORT).show()
            return
        }

        val age = ageText.toIntOrNull()
        val height = heightText.toDoubleOrNull()
        val weight = weightText.toDoubleOrNull()

        if (age == null || height == null || weight == null) {
            Toast.makeText(this, getString(R.string.enter_valid_numeric_values), Toast.LENGTH_SHORT).show()
            return
        }

        val currentUser = FirebaseModule.auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, getString(R.string.user_not_logged_in), Toast.LENGTH_SHORT).show()
            return
        }

        val user = User(
            userId = currentUser.uid,
            name = name,
            age = age,
            gender = gender,
            height = height,
            weight = weight,
            goal = goal,
            activityLevel = activityLevel,
            email = currentUser.email ?: ""
        )

        setSavingState(true)
        saveTimeoutShown = false

        val timeoutRunnable = Runnable {
            if (!isSavingProfile) return@Runnable

            saveTimeoutShown = true
            Toast.makeText(
                this,
                getString(R.string.save_profile_timeout),
                Toast.LENGTH_LONG
            ).show()
        }

        handler.postDelayed(timeoutRunnable, SAVE_PROFILE_TIMEOUT_MS)

        FirebaseModule.database.reference
            .child("users")
            .child(currentUser.uid)
            .setValue(user)
            .addOnCompleteListener { task ->
                handler.removeCallbacks(timeoutRunnable)

                if (!isSavingProfile) return@addOnCompleteListener

                if (task.isSuccessful) {
                    setSavingState(false)
                    getSharedPreferences("user_session", MODE_PRIVATE)
                        .edit()
                        .putBoolean("isLoggedIn", true)
                        .apply()

                    val successMessage = if (saveTimeoutShown) {
                        getString(R.string.profile_saved_after_delay)
                    } else {
                        getString(R.string.profile_saved)
                    }

                    Toast.makeText(this, successMessage, Toast.LENGTH_SHORT).show()
                    openMainActivity()
                } else {
                    setSavingState(false)
                    Toast.makeText(
                        this,
                        task.exception?.localizedMessage ?: getString(R.string.save_failed),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun setSavingState(isSaving: Boolean) {
        isSavingProfile = isSaving
        btnSaveProfile.isEnabled = !isSaving
        btnSaveProfile.text = getString(
            if (isSaving) R.string.saving_profile else R.string.save_profile_button
        )
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
