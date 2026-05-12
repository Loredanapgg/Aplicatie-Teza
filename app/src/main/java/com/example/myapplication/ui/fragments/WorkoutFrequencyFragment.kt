package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs

class WorkoutFrequencyFragment : Fragment(R.layout.fragment_workout_frequency) {

    private var selectedFrequency = "4"

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        selectedFrequency = UserProfilePrefs.getFrequency(requireContext()).ifBlank { "4" }

        val items = listOf(
            Triple(
                view.findViewById<View>(R.id.card2Days),
                view.findViewById<TextView>(R.id.tv2Days),
                "2"
            ),
            Triple(
                view.findViewById<View>(R.id.card3Days),
                view.findViewById<TextView>(R.id.tv3Days),
                "3"
            ),
            Triple(
                view.findViewById<View>(R.id.card4Days),
                view.findViewById<TextView>(R.id.tv4Days),
                "4"
            ),
            Triple(
                view.findViewById<View>(R.id.card5Days),
                view.findViewById<TextView>(R.id.tv5Days),
                "5"
            ),
            Triple(
                view.findViewById<View>(R.id.card6Days),
                view.findViewById<TextView>(R.id.tv6Days),
                "6"
            )
        )

        view.findViewById<TextView>(R.id.tv2Days).text = getString(R.string.freq_2_days)
        view.findViewById<TextView>(R.id.tv3Days).text = getString(R.string.freq_3_days)
        view.findViewById<TextView>(R.id.tv4Days).text = getString(R.string.freq_4_days)
        view.findViewById<TextView>(R.id.tv5Days).text = getString(R.string.freq_5_days)
        view.findViewById<TextView>(R.id.tv6Days).text = getString(R.string.freq_6_days)

        fun refreshSelection() {
            items.forEach { (card, _, value) ->
                card.setBackgroundResource(
                    if (value == selectedFrequency) {
                        R.drawable.bg_choice_card_selected_blue
                    } else {
                        R.drawable.bg_choice_card
                    }
                )
            }
        }

        items.forEach { (card, _, value) ->
            card.setOnClickListener {
                selectedFrequency = value
                refreshSelection()
            }
        }

        view.findViewById<View>(R.id.btnSaveFrequency).setOnClickListener {
            UserProfilePrefs.saveFrequency(requireContext(), selectedFrequency)
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btnBackFrequency).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        refreshSelection()
    }
}