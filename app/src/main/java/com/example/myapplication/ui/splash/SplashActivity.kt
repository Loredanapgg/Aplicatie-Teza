package com.example.myapplication.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.data.remote.FirebaseModule
import com.example.myapplication.ui.auth.LoginActivity
import com.example.myapplication.ui.main.MainActivity
import com.example.myapplication.ui.profile.ProfileSetupActivity
import com.google.firebase.database.DataSnapshot

class SplashActivity : AppCompatActivity() {

    private companion object {
        const val PROFILE_NAME_KEY = "name"
        const val PROFILE_AGE_KEY = "age"
        const val PROFILE_HEIGHT_KEY = "height"
        const val PROFILE_WEIGHT_KEY = "weight"
        const val SPLASH_DELAY_MS = 1500L
        const val PROFILE_CHECK_TIMEOUT_MS = 5000L
    }

    private val handler = Handler(Looper.getMainLooper())
    private var hasNavigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        handler.postDelayed({
            val currentUser = FirebaseModule.auth.currentUser

            if (currentUser != null) {
                getSharedPreferences("user_session", MODE_PRIVATE)
                    .edit()
                    .putBoolean("isLoggedIn", true)
                    .apply()

                val timeoutRunnable = Runnable {
                    Toast.makeText(
                        this,
                        getString(R.string.profile_check_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                    openProfileSetup()
                }

                handler.postDelayed(timeoutRunnable, PROFILE_CHECK_TIMEOUT_MS)

                FirebaseModule.database.reference
                    .child("users")
                    .child(currentUser.uid)
                    .get()
                    .addOnCompleteListener { task ->
                        handler.removeCallbacks(timeoutRunnable)

                        if (task.isSuccessful) {
                            val snapshot = task.result
                            if (isProfileComplete(snapshot)) {
                                openMainActivity()
                            } else {
                                openProfileSetup()
                            }
                            return@addOnCompleteListener
                        }

                        Toast.makeText(
                            this,
                            getString(R.string.profile_check_failed),
                            Toast.LENGTH_SHORT
                        ).show()
                        openProfileSetup()
                    }
            } else {
                getSharedPreferences("user_session", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply()

                openLoginActivity()
            }
        }, SPLASH_DELAY_MS)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun isProfileComplete(snapshot: DataSnapshot): Boolean {
        val name = snapshot.child(PROFILE_NAME_KEY).getValue(String::class.java)
        val age = (snapshot.child(PROFILE_AGE_KEY).value as? Number)?.toInt() ?: 0
        val height = (snapshot.child(PROFILE_HEIGHT_KEY).value as? Number)?.toDouble() ?: 0.0
        val weight = (snapshot.child(PROFILE_WEIGHT_KEY).value as? Number)?.toDouble() ?: 0.0

        return !name.isNullOrBlank() && age > 0 && height > 0.0 && weight > 0.0
    }

    private fun openLoginActivity() {
        if (hasNavigated) return
        hasNavigated = true
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun openMainActivity() {
        if (hasNavigated) return
        hasNavigated = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun openProfileSetup() {
        if (hasNavigated) return
        hasNavigated = true
        startActivity(Intent(this, ProfileSetupActivity::class.java))
        finish()
    }
}
