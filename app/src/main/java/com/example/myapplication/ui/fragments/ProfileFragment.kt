package com.example.myapplication.ui.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs
import com.example.myapplication.data.model.User
import com.example.myapplication.data.model.UserProgress
import com.example.myapplication.data.remote.FirebaseModule
import com.example.myapplication.ui.auth.LoginActivity

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var rootView: View? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rootView = view
        loadProfileData(view)
        loadProgressData(view)
        loadStepGoal(view)

        view.findViewById<View>(R.id.cardFitnessGoals).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, FitnessGoalsFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.cardFitnessProfile).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, FitnessProfileSetupFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.cardWorkoutFrequency).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, WorkoutFrequencyFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.cardEquipment).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EquipmentFragment())
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<View>(R.id.cardDailyStepGoal).setOnClickListener {
            showDailyStepGoalDialog()
        }

        view.findViewById<View>(R.id.btnSignOut).setOnClickListener {
            FirebaseModule.auth.signOut()

            requireContext()
                .getSharedPreferences("user_session", Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()

            UserProfilePrefs.clearAll(requireContext())

            Toast.makeText(requireContext(), getString(R.string.sign_out_successful), Toast.LENGTH_SHORT).show()

            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onResume() {
        super.onResume()
        rootView?.let {
            loadProfileData(it)
            loadProgressData(it)
            loadStepGoal(it)
        }
    }

    override fun onDestroyView() {
        rootView = null
        super.onDestroyView()
    }

    private fun showDailyStepGoalDialog() {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(UserProfilePrefs.getDailyStepGoal(requireContext()).toString())
            hint = getString(R.string.daily_step_goal_dialog_hint)
            setSelection(text.length)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.daily_step_goal_dialog_title))
            .setMessage(getString(R.string.daily_step_goal_dialog_message))
            .setView(input)
            .setPositiveButton(getString(R.string.save_profile_button)) { _, _ ->
                val newGoal = input.text.toString().trim().toIntOrNull()
                if (newGoal == null || newGoal !in MIN_STEP_GOAL..MAX_STEP_GOAL) {
                    Toast.makeText(requireContext(), getString(R.string.daily_step_goal_invalid), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                UserProfilePrefs.saveDailyStepGoal(requireContext(), newGoal)
                rootView?.let { loadStepGoal(it) }
                Toast.makeText(requireContext(), getString(R.string.daily_step_goal_saved), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun loadProfileData(view: View) {
        val currentUser = FirebaseModule.auth.currentUser

        view.findViewById<TextView>(R.id.tvProfileEmail)?.text =
            currentUser?.email ?: getString(R.string.profile_email_placeholder)

        if (currentUser == null) {
            view.findViewById<TextView>(R.id.tvProfileInitial)?.text =
                getString(R.string.profile_initial_placeholder)
            view.findViewById<TextView>(R.id.tvProfileName)?.text =
                getString(R.string.profile_name_placeholder)
            return
        }

        FirebaseModule.database.reference
            .child("users")
            .child(currentUser.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val user = snapshot.getValue(User::class.java)
                val name = user?.name?.takeIf { it.isNotBlank() }
                    ?: currentUser.displayName?.takeIf { it.isNotBlank() }
                    ?: currentUser.email?.substringBefore("@")
                    ?: getString(R.string.profile_name_placeholder)
                val email = user?.email?.takeIf { it.isNotBlank() }
                    ?: currentUser.email
                    ?: getString(R.string.profile_email_placeholder)

                view.findViewById<TextView>(R.id.tvProfileName)?.text = name
                view.findViewById<TextView>(R.id.tvProfileEmail)?.text = email
                view.findViewById<TextView>(R.id.tvProfileInitial)?.text =
                    name.firstOrNull()?.uppercaseChar()?.toString()
                        ?: getString(R.string.profile_initial_placeholder)
            }
            .addOnFailureListener {
                val fallbackName = currentUser.email?.substringBefore("@")
                    ?: getString(R.string.profile_name_placeholder)

                view.findViewById<TextView>(R.id.tvProfileName)?.text = fallbackName
                view.findViewById<TextView>(R.id.tvProfileInitial)?.text =
                    fallbackName.firstOrNull()?.uppercaseChar()?.toString()
                        ?: getString(R.string.profile_initial_placeholder)
            }
    }

    private fun loadProgressData(view: View) {
        val currentUser = FirebaseModule.auth.currentUser ?: run {
            setDefaultProgress(view)
            return
        }

        FirebaseModule.database.reference
            .child("progress")
            .child(currentUser.uid)
            .get()
            .addOnSuccessListener { snapshot ->
                val progress = snapshot.getValue(UserProgress::class.java)
                if (progress == null) {
                    setDefaultProgress(view)
                    return@addOnSuccessListener
                }

                view.findViewById<TextView>(R.id.tvWorkoutCount)?.text =
                    progress.weeklyWorkouts.toString()
                view.findViewById<TextView>(R.id.tvStreak)?.text =
                    getString(R.string.profile_streak_days_format, progress.streak)
                view.findViewById<TextView>(R.id.tvMinutes)?.text =
                    progress.todayActiveMinutes.toString()
            }
            .addOnFailureListener {
                setDefaultProgress(view)
            }
    }

    private fun loadStepGoal(view: View) {
        view.findViewById<TextView>(R.id.tvDailyStepGoalValue)?.text =
            UserProfilePrefs.getDailyStepGoalSummary(requireContext())
    }

    private fun setDefaultProgress(view: View) {
        view.findViewById<TextView>(R.id.tvWorkoutCount)?.text = getString(R.string.default_zero)
        view.findViewById<TextView>(R.id.tvStreak)?.text =
            getString(R.string.profile_streak_days_format, 0)
        view.findViewById<TextView>(R.id.tvMinutes)?.text = getString(R.string.default_zero)
    }

    companion object {
        private const val MIN_STEP_GOAL = 1000
        private const val MAX_STEP_GOAL = 50000
    }
}
