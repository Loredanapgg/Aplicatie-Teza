package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs

class FitnessGoalsFragment : Fragment(R.layout.fragment_fitness_goals) {

    private var selectedGoal = "build_muscle"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedGoal = UserProfilePrefs.getGoal(requireContext()).takeIf {
            it.isNotEmpty() && it != "set_your_targets"
        } ?: "build_muscle"

        val cardLoseWeight = view.findViewById<View>(R.id.cardLoseWeight)
        val cardBuildMuscle = view.findViewById<View>(R.id.cardBuildMuscle)
        val cardMaintain = view.findViewById<View>(R.id.cardMaintain)
        val cardGetStronger = view.findViewById<View>(R.id.cardGetStronger)

        val tvLoseWeight = view.findViewById<TextView>(R.id.tvLoseWeight)
        val tvBuildMuscle = view.findViewById<TextView>(R.id.tvBuildMuscle)
        val tvMaintain = view.findViewById<TextView>(R.id.tvMaintain)
        val tvGetStronger = view.findViewById<TextView>(R.id.tvGetStronger)

        fun refreshSelection() {
            setSelected(cardLoseWeight, tvLoseWeight, selectedGoal == "lose_weight")
            setSelected(cardBuildMuscle, tvBuildMuscle, selectedGoal == "build_muscle")
            setSelected(cardMaintain, tvMaintain, selectedGoal == "maintain_fitness")
            setSelected(cardGetStronger, tvGetStronger, selectedGoal == "get_stronger")
        }

        cardLoseWeight.setOnClickListener {
            selectedGoal = "lose_weight"
            refreshSelection()
        }

        cardBuildMuscle.setOnClickListener {
            selectedGoal = "build_muscle"
            refreshSelection()
        }

        cardMaintain.setOnClickListener {
            selectedGoal = "maintain_fitness"
            refreshSelection()
        }

        cardGetStronger.setOnClickListener {
            selectedGoal = "get_stronger"
            refreshSelection()
        }

        view.findViewById<View>(R.id.btnSaveGoals).setOnClickListener {
            UserProfilePrefs.saveGoal(requireContext(), selectedGoal)
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btnBackGoals).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        refreshSelection()
    }

    private fun setSelected(card: View, text: TextView, isSelected: Boolean) {
        card.setBackgroundResource(
            if (isSelected) R.drawable.bg_choice_card_selected_green
            else R.drawable.bg_choice_card
        )
        text.setTextColor(requireContext().getColor(android.R.color.white))
    }
}