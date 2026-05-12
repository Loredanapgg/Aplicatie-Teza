package com.example.myapplication.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.model.User
import com.example.myapplication.data.remote.FirebaseModule
import com.example.myapplication.ui.profile.ProfileSetupActivity
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class RegisterActivity : AppCompatActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegister: Button
    private lateinit var tvGoToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegister = findViewById(R.id.btnRegister)
        tvGoToLogin = findViewById(R.id.tvGoToLogin)

        btnRegister.setOnClickListener {
            registerUser()
        }

        tvGoToLogin.setOnClickListener {
            finish()
        }
    }

    private fun registerUser() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, getString(R.string.complete_all_required_fields), Toast.LENGTH_SHORT).show()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, getString(R.string.invalid_email), Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, getString(R.string.password_min_length), Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, getString(R.string.passwords_do_not_match), Toast.LENGTH_SHORT).show()
            return
        }

        FirebaseModule.auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val firebaseUser = FirebaseModule.auth.currentUser
                val uid = firebaseUser?.uid

                if (uid == null) {
                    Toast.makeText(this, getString(R.string.user_id_not_found), Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val user = User(
                    userId = uid,
                    name = fullName,
                    email = email
                )

                FirebaseModule.database.reference
                    .child("users")
                    .child(uid)
                    .setValue(user)
                    .addOnSuccessListener {
                        val preferences = getSharedPreferences("user_session", MODE_PRIVATE)
                        preferences.edit()
                            .putBoolean("isLoggedIn", true)
                            .apply()

                        Toast.makeText(this, getString(R.string.register_successful), Toast.LENGTH_SHORT).show()
                        val intent = Intent(this, ProfileSetupActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this,
                            getString(R.string.save_user_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, getRegisterErrorMessage(e), Toast.LENGTH_LONG).show()
            }
    }

    private fun getRegisterErrorMessage(error: Exception): String {
        return when (error) {
            is FirebaseAuthUserCollisionException -> getString(R.string.register_error_email_exists)
            is FirebaseAuthWeakPasswordException -> getString(R.string.password_min_length)
            is FirebaseAuthInvalidCredentialsException -> getString(R.string.invalid_email)
            else -> getString(R.string.register_failed)
        }
    }
}
