package com.example.myapplication.ui.auth

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.remote.FirebaseModule
import com.example.myapplication.ui.main.MainActivity
import com.example.myapplication.ui.profile.ProfileSetupActivity
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.database.DataSnapshot

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvGoToRegister: TextView

    private companion object {
        const val PROFILE_NAME_KEY = "name"
        const val PROFILE_AGE_KEY = "age"
        const val PROFILE_HEIGHT_KEY = "height"
        const val PROFILE_WEIGHT_KEY = "weight"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvGoToRegister = findViewById(R.id.tvGoToRegister)

        btnLogin.setOnClickListener {
            Log.d("LOGIN_DEBUG", "Login button pressed")
            loginUser()
        }

        tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun loginUser() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        Log.d("LOGIN_DEBUG", "Email: $email")

        if (email.isEmpty()) {
            Toast.makeText(this, getString(R.string.email_required), Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Toast.makeText(this, getString(R.string.password_required), Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseModule.auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                Log.d("LOGIN_DEBUG", "Firebase login success")

                val currentUser = authResult.user
                if (currentUser == null) {
                    Toast.makeText(this, getString(R.string.user_not_found), Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val preferences = getSharedPreferences("user_session", MODE_PRIVATE)
                preferences.edit()
                    .putBoolean("isLoggedIn", true)
                    .apply()

                FirebaseModule.database.reference
                    .child("users")
                    .child(currentUser.uid)
                    .get()
                    .addOnSuccessListener { snapshot ->
                        Log.d("LOGIN_DEBUG", "Profile check success")

                        Toast.makeText(this, getString(R.string.login_successful), Toast.LENGTH_SHORT).show()

                        if (isProfileIncomplete(snapshot)) {
                            openProfileSetup()
                        } else {
                            openMainActivity()
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e("LOGIN_DEBUG", "Profile check failed", e)
                        Toast.makeText(this, getString(R.string.login_successful), Toast.LENGTH_SHORT).show()
                        openMainActivity()
                    }
            }
            .addOnFailureListener { e ->
                Log.e("LOGIN_DEBUG", "Firebase login failed", e)
                Toast.makeText(this, getLoginErrorMessage(e), Toast.LENGTH_LONG).show()
            }
    }

    private fun showForgotPasswordDialog() {
        val emailInput = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            hint = getString(R.string.email)
            setText(etEmail.text.toString().trim())
            setSingleLine(true)
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.reset_password_title))
            .setMessage(getString(R.string.reset_password_message))
            .setView(emailInput)
            .setPositiveButton(getString(R.string.send_reset_email), null)
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
            .apply {
                setOnShowListener {
                    getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val email = emailInput.text.toString().trim()
                        if (email.isEmpty()) {
                            emailInput.error = getString(R.string.email_required)
                            return@setOnClickListener
                        }
                        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            emailInput.error = getString(R.string.invalid_email)
                            return@setOnClickListener
                        }
                        sendPasswordResetEmail(email)
                        dismiss()
                    }
                }
            }
            .show()
    }

    private fun sendPasswordResetEmail(email: String) {
        FirebaseModule.auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                Toast.makeText(this, getString(R.string.reset_email_sent), Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getResetPasswordErrorMessage(e), Toast.LENGTH_LONG).show()
            }
    }

    private fun isProfileIncomplete(snapshot: DataSnapshot): Boolean {
        val name = snapshot.child(PROFILE_NAME_KEY).getValue(String::class.java)
        val age = (snapshot.child(PROFILE_AGE_KEY).value as? Number)?.toInt() ?: 0
        val height = (snapshot.child(PROFILE_HEIGHT_KEY).value as? Number)?.toDouble() ?: 0.0
        val weight = (snapshot.child(PROFILE_WEIGHT_KEY).value as? Number)?.toDouble() ?: 0.0

        return name.isNullOrBlank() || age <= 0 || height <= 0.0 || weight <= 0.0
    }

    private fun getLoginErrorMessage(error: Exception): String {
        return when (error) {
            is FirebaseAuthInvalidUserException -> getString(R.string.login_error_user_not_found)
            is FirebaseAuthInvalidCredentialsException -> getString(R.string.login_error_invalid_credentials)
            else -> getString(R.string.login_failed)
        }
    }

    private fun getResetPasswordErrorMessage(error: Exception): String {
        return when (error) {
            is FirebaseAuthInvalidUserException -> getString(R.string.login_error_user_not_found)
            is FirebaseAuthInvalidCredentialsException -> getString(R.string.invalid_email)
            else -> getString(R.string.reset_email_failed)
        }
    }

    private fun openMainActivity() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun openProfileSetup() {
        val intent = Intent(this, ProfileSetupActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
