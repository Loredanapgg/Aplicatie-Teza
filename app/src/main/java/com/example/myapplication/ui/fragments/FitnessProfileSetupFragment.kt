package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs
class FitnessProfileSetupFragment : Fragment(R.layout.fragment_fitness_profile_setup) {

    private var selectedGender = "Female"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etAge = view.findViewById<EditText>(R.id.etAge)
        val etHeight = view.findViewById<EditText>(R.id.etHeight)
        val etWeight = view.findViewById<EditText>(R.id.etWeight)

        val cardFemale = view.findViewById<View>(R.id.cardFemale)
        val cardMale = view.findViewById<View>(R.id.cardMale)

        etAge.setText(UserProfilePrefs.getAge(requireContext()))
        etHeight.setText(UserProfilePrefs.getHeight(requireContext()))
        etWeight.setText(UserProfilePrefs.getWeight(requireContext()))
        selectedGender = UserProfilePrefs.getGender(requireContext()).ifBlank { "Female" }

        fun refreshGender() {
            cardFemale.setBackgroundResource(
                if (selectedGender == "Female") R.drawable.bg_choice_card_selected_green
                else R.drawable.bg_choice_card
            )
            cardMale.setBackgroundResource(
                if (selectedGender == "Male") R.drawable.bg_choice_card_selected_green
                else R.drawable.bg_choice_card
            )
        }

        cardFemale.setOnClickListener {
            selectedGender = "Female"
            refreshGender()
        }

        cardMale.setOnClickListener {
            selectedGender = "Male"
            refreshGender()
        }

        view.findViewById<View>(R.id.btnSaveProfile).setOnClickListener {
            UserProfilePrefs.saveProfile(
                requireContext(),
                etAge.text.toString().trim(),
                etHeight.text.toString().trim(),
                etWeight.text.toString().trim(),
                selectedGender
            )
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btnBackProfileSetup).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        refreshGender()
    }
}