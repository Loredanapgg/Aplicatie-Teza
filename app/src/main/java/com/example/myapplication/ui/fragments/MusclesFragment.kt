package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.myapplication.R

class MusclesFragment : Fragment(R.layout.fragment_muscles) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View?>(R.id.cardChest)?.setOnClickListener {
            openMuscle("chest")
        }

        view.findViewById<View?>(R.id.cardBack)?.setOnClickListener {
            openMuscle("back")
        }

        view.findViewById<View?>(R.id.cardShoulders)?.setOnClickListener {
            openMuscle("shoulders")
        }

        view.findViewById<View?>(R.id.cardBiceps)?.setOnClickListener {
            openMuscle("biceps")
        }

        view.findViewById<View?>(R.id.cardTriceps)?.setOnClickListener {
            openMuscle("triceps")
        }

        view.findViewById<View?>(R.id.cardLegs)?.setOnClickListener {
            openMuscle("legs")
        }
    }

    private fun openMuscle(muscleId: String) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, MuscleDetailFragment.newInstance(muscleId))
            .addToBackStack(null)
            .commit()
    }
}