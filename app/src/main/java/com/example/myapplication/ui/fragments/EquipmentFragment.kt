package com.example.myapplication.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs

class EquipmentFragment : Fragment(R.layout.fragment_equipment) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cbNoEquipment = view.findViewById<CheckBox>(R.id.cbNoEquipment)
        val cbDumbbells = view.findViewById<CheckBox>(R.id.cbDumbbells)
        val cbBarbell = view.findViewById<CheckBox>(R.id.cbBarbell)
        val cbBands = view.findViewById<CheckBox>(R.id.cbBands)
        val cbMachines = view.findViewById<CheckBox>(R.id.cbMachines)
        val cbFullGym = view.findViewById<CheckBox>(R.id.cbFullGym)

        val saved = UserProfilePrefs.getEquipment(requireContext())

        if (saved.isNotEmpty() && saved != "available_gear") {
            val selectedItems = saved.split(",").map { it.trim() }

            cbNoEquipment.isChecked = "no_equipment" in selectedItems
            cbDumbbells.isChecked = "dumbbells" in selectedItems
            cbBarbell.isChecked = "barbell" in selectedItems
            cbBands.isChecked = "resistance_bands" in selectedItems
            cbMachines.isChecked = "gym_machines" in selectedItems
            cbFullGym.isChecked = "full_gym" in selectedItems
        }

        view.findViewById<View>(R.id.btnSaveEquipment).setOnClickListener {
            val selected = mutableListOf<String>()

            if (cbNoEquipment.isChecked) selected.add("no_equipment")
            if (cbDumbbells.isChecked) selected.add("dumbbells")
            if (cbBarbell.isChecked) selected.add("barbell")
            if (cbBands.isChecked) selected.add("resistance_bands")
            if (cbMachines.isChecked) selected.add("gym_machines")
            if (cbFullGym.isChecked) selected.add("full_gym")

            val result = if (selected.isEmpty()) {
                "available_gear"
            } else {
                selected.joinToString(",")
            }

            UserProfilePrefs.saveEquipment(requireContext(), result)
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btnBackEquipment).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}