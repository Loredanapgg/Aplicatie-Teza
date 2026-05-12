package com.example.myapplication.ui.fragments

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.data.UserProfilePrefs
import com.example.myapplication.ui.workout.ExerciseItem
import com.example.myapplication.ui.workout.WorkoutExerciseAdapter
import com.example.myapplication.ui.workout.WorkoutSession
import com.google.android.material.button.MaterialButton

class WorkoutFragment : Fragment(R.layout.fragment_workout_detail) {

    private lateinit var recyclerExercises: RecyclerView
    private lateinit var layoutTargetMuscles: LinearLayout
    private lateinit var btnStartWorkout: MaterialButton
    private lateinit var btnBack: View

    private lateinit var btnChest: MaterialButton
    private lateinit var btnBackCategory: MaterialButton
    private lateinit var btnLegs: MaterialButton
    private lateinit var btnShoulders: MaterialButton
    private lateinit var btnArms: MaterialButton
    private lateinit var btnCore: MaterialButton

    private lateinit var tvCategory: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var tvDifficulty: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvExerciseCount: TextView

    private var selectedCategory = R.string.chest
    private var currentExercises: List<ExerciseItem> = emptyList()
    private var currentWorkoutTitle: String = ""

    private enum class FitnessGoal {
        WeightLoss,
        MuscleGain,
        Maintenance,
        Strength
    }

    private enum class EquipmentProfile {
        Bodyweight,
        Portable,
        Gym
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerExercises = view.findViewById(R.id.recyclerExercises)
        layoutTargetMuscles = view.findViewById(R.id.layoutTargetMuscles)
        btnStartWorkout = view.findViewById(R.id.btnStartWorkout)
        btnBack = view.findViewById(R.id.btnBack)
        btnBackCategory = view.findViewById(R.id.btnBackCategory)
        btnChest = view.findViewById(R.id.btnChest)
        btnLegs = view.findViewById(R.id.btnLegs)
        btnShoulders = view.findViewById(R.id.btnShoulders)
        btnArms = view.findViewById(R.id.btnArms)
        btnCore = view.findViewById(R.id.btnCore)

        tvCategory = view.findViewById(R.id.tvCategory)
        tvTitle = view.findViewById(R.id.tvTitle)
        tvSubtitle = view.findViewById(R.id.tvSubtitle)
        tvDifficulty = view.findViewById(R.id.tvDifficulty)
        tvDuration = view.findViewById(R.id.tvDuration)
        tvExerciseCount = view.findViewById(R.id.tvExerciseCount)

        recyclerExercises.layoutManager = LinearLayoutManager(requireContext())

        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        btnStartWorkout.setOnClickListener {
            WorkoutSession.title = currentWorkoutTitle
            WorkoutSession.exercises = currentExercises
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ExercisePlayerFragment())
                .addToBackStack(null)
                .commit()
        }

        btnChest.setOnClickListener { selectCategory(R.string.chest) }
        btnBackCategory.setOnClickListener { selectCategory(R.string.back) }
        btnLegs.setOnClickListener { selectCategory(R.string.legs) }
        btnShoulders.setOnClickListener { selectCategory(R.string.shoulders) }
        btnArms.setOnClickListener { selectCategory(R.string.arms) }
        btnCore.setOnClickListener { selectCategory(R.string.core) }

        selectCategory(R.string.chest)
    }

    private fun selectCategory(categoryResId: Int) {
        selectedCategory = categoryResId
        updateCategoryButtons()
        val goal = currentGoal()
        val equipment = currentEquipmentProfile()
        val frequency = currentFrequency()

        when (categoryResId) {
            R.string.chest -> bindWorkout(
                category = getString(R.string.chest),
                title = getString(R.string.chest_title),
                subtitle = equipmentSubtitle(equipment, goalSubtitle(goal, getString(R.string.chest_subtitle))),
                difficulty = goalDifficulty(goal, getString(R.string.intermediate)),
                duration = frequencyDuration(frequency, goalDuration(goal, getString(R.string.minutes_45))),
                targetMuscles = listOf(
                    getString(R.string.chest_muscle),
                    getString(R.string.triceps),
                    getString(R.string.front_delts)
                ),
                exercises = getChestExercises(goal, equipment).applyFrequency(frequency)
            )

            R.string.back -> bindWorkout(
                category = getString(R.string.back),
                title = getString(R.string.back_title),
                subtitle = equipmentSubtitle(equipment, goalSubtitle(goal, getString(R.string.back_subtitle))),
                difficulty = goalDifficulty(goal, getString(R.string.intermediate)),
                duration = frequencyDuration(frequency, goalDuration(goal, getString(R.string.minutes_50))),
                targetMuscles = listOf(
                    getString(R.string.lats),
                    getString(R.string.mid_back),
                    getString(R.string.biceps)
                ),
                exercises = getBackExercises(goal, equipment).applyFrequency(frequency)
            )

            R.string.legs -> bindWorkout(
                category = getString(R.string.legs),
                title = getString(R.string.legs_title),
                subtitle = equipmentSubtitle(equipment, goalSubtitle(goal, getString(R.string.legs_subtitle))),
                difficulty = goalDifficulty(goal, getString(R.string.hard)),
                duration = frequencyDuration(frequency, goalDuration(goal, getString(R.string.minutes_55))),
                targetMuscles = listOf(
                    getString(R.string.quads),
                    getString(R.string.glutes),
                    getString(R.string.hamstrings)
                ),
                exercises = getLegsExercises(goal, equipment).applyFrequency(frequency)
            )

            R.string.shoulders -> bindWorkout(
                category = getString(R.string.shoulders),
                title = getString(R.string.shoulders_title),
                subtitle = equipmentSubtitle(equipment, goalSubtitle(goal, getString(R.string.shoulders_subtitle))),
                difficulty = goalDifficulty(goal, getString(R.string.intermediate)),
                duration = frequencyDuration(frequency, goalDuration(goal, getString(R.string.minutes_40))),
                targetMuscles = listOf(
                    getString(R.string.front_delts),
                    getString(R.string.side_delts),
                    getString(R.string.rear_delts)
                ),
                exercises = getShouldersExercises(goal, equipment).applyFrequency(frequency)
            )

            R.string.arms -> bindWorkout(
                category = getString(R.string.arms),
                title = getString(R.string.arms_title),
                subtitle = equipmentSubtitle(equipment, goalSubtitle(goal, getString(R.string.arms_subtitle))),
                difficulty = goalDifficulty(goal, getString(R.string.beginner)),
                duration = frequencyDuration(frequency, goalDuration(goal, getString(R.string.minutes_35))),
                targetMuscles = listOf(
                    getString(R.string.biceps),
                    getString(R.string.triceps),
                    getString(R.string.forearms)
                ),
                exercises = getArmsExercises(goal, equipment).applyFrequency(frequency)
            )

            R.string.core -> bindWorkout(
                category = getString(R.string.core),
                title = getString(R.string.core_title),
                subtitle = equipmentSubtitle(equipment, goalSubtitle(goal, getString(R.string.core_subtitle))),
                difficulty = goalDifficulty(goal, getString(R.string.beginner)),
                duration = frequencyDuration(frequency, goalDuration(goal, getString(R.string.minutes_25))),
                targetMuscles = listOf(
                    getString(R.string.abs),
                    getString(R.string.obliques),
                    getString(R.string.core_muscle)
                ),
                exercises = getCoreExercises(goal, equipment).applyFrequency(frequency)
            )
        }
    }

    private fun bindWorkout(
        category: String,
        title: String,
        subtitle: String,
        difficulty: String,
        duration: String,
        targetMuscles: List<String>,
        exercises: List<ExerciseItem>
    ) {
        currentWorkoutTitle = title
        currentExercises = exercises

        tvCategory.text = category
        tvTitle.text = title
        tvSubtitle.text = subtitle
        tvDifficulty.text = difficulty
        tvDuration.text = duration
        tvExerciseCount.text = getString(R.string.exercise_count, exercises.size)

        layoutTargetMuscles.removeAllViews()
        targetMuscles.forEach { muscle ->
            layoutTargetMuscles.addView(createTag(muscle))
        }

        recyclerExercises.adapter = WorkoutExerciseAdapter(exercises)
    }

    private fun currentGoal(): FitnessGoal {
        val normalizedGoal = UserProfilePrefs.getGoal(requireContext())
            .lowercase()
            .replace("ă", "a")
            .replace("â", "a")
            .replace("î", "i")
            .replace("ș", "s")
            .replace("ş", "s")
            .replace("ț", "t")
            .replace("ţ", "t")

        return when {
            normalizedGoal == "lose_weight" || normalizedGoal.contains("slab") -> FitnessGoal.WeightLoss
            normalizedGoal == "maintain_fitness" || normalizedGoal.contains("mentin") -> FitnessGoal.Maintenance
            normalizedGoal == "get_stronger" || normalizedGoal.contains("fort") -> FitnessGoal.Strength
            else -> FitnessGoal.MuscleGain
        }
    }

    private fun currentEquipmentProfile(): EquipmentProfile {
        val selectedEquipment = UserProfilePrefs.getEquipment(requireContext())
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return when {
            selectedEquipment.contains("full_gym") ||
                selectedEquipment.contains("gym_machines") ||
                selectedEquipment.contains("barbell") -> EquipmentProfile.Gym
            selectedEquipment.contains("dumbbells") ||
                selectedEquipment.contains("resistance_bands") -> EquipmentProfile.Portable
            selectedEquipment.contains("no_equipment") -> EquipmentProfile.Bodyweight
            else -> EquipmentProfile.Gym
        }
    }

    private fun currentFrequency(): Int {
        return UserProfilePrefs.getFrequency(requireContext()).toIntOrNull() ?: 4
    }

    private fun goalSubtitle(goal: FitnessGoal, defaultSubtitle: String): String {
        return when (goal) {
            FitnessGoal.WeightLoss -> "Circuit metabolic pentru ardere calorică"
            FitnessGoal.MuscleGain -> defaultSubtitle
            FitnessGoal.Maintenance -> "Rutină echilibrată pentru tonus și mobilitate"
            FitnessGoal.Strength -> "Mișcări grele pentru progres în forță"
        }
    }

    private fun goalDifficulty(goal: FitnessGoal, defaultDifficulty: String): String {
        return when (goal) {
            FitnessGoal.WeightLoss -> getString(R.string.intermediate)
            FitnessGoal.MuscleGain -> defaultDifficulty
            FitnessGoal.Maintenance -> getString(R.string.beginner)
            FitnessGoal.Strength -> getString(R.string.hard)
        }
    }

    private fun goalDuration(goal: FitnessGoal, defaultDuration: String): String {
        return when (goal) {
            FitnessGoal.WeightLoss -> getString(R.string.minutes_35)
            FitnessGoal.MuscleGain -> defaultDuration
            FitnessGoal.Maintenance -> getString(R.string.minutes_40)
            FitnessGoal.Strength -> getString(R.string.minutes_55)
        }
    }

    private fun updateCategoryButtons() {
        styleButton(btnChest, selectedCategory == R.string.chest, "#FF7C7C")
        styleButton(btnBackCategory, selectedCategory == R.string.back, "#FFD166")
        styleButton(btnLegs, selectedCategory == R.string.legs, "#FFD166")
        styleButton(btnShoulders, selectedCategory == R.string.shoulders, "#FFD166")
        styleButton(btnArms, selectedCategory == R.string.arms, "#FFD166")
        styleButton(btnCore, selectedCategory == R.string.core, "#FFD166")
    }

    private fun styleButton(button: MaterialButton, selected: Boolean, selectedTextColor: String) {
        if (selected) {
            button.setBackgroundColor(Color.parseColor("#2A1620"))
            button.setTextColor(Color.parseColor(selectedTextColor))
            button.strokeColor = ColorStateList.valueOf(Color.parseColor("#7A3140"))
        } else {
            button.setBackgroundColor(Color.parseColor("#121D2B"))
            button.setTextColor(Color.parseColor("#AEB7C6"))
            button.strokeColor = ColorStateList.valueOf(Color.parseColor("#24374B"))
        }
    }

    private fun createTag(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 15f
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
            setPadding(26, 12, 26, 12)
            background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_tag)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = 12
            layoutParams = params
        }
    }

    private fun equipmentSubtitle(equipment: EquipmentProfile, baseSubtitle: String): String {
        return when (equipment) {
            EquipmentProfile.Bodyweight -> "$baseSubtitle • fără echipament"
            EquipmentProfile.Portable -> "$baseSubtitle • gantere / benzi"
            EquipmentProfile.Gym -> "$baseSubtitle • sală"
        }
    }

    private fun frequencyDuration(frequency: Int, defaultDuration: String): String {
        return when {
            frequency <= 2 -> getString(R.string.minutes_55)
            frequency >= 5 -> getString(R.string.minutes_35)
            else -> defaultDuration
        }
    }

    private fun List<ExerciseItem>.applyFrequency(frequency: Int): List<ExerciseItem> {
        val adjusted = when {
            frequency <= 2 -> this
            frequency >= 5 -> take(3)
            else -> this
        }

        return adjusted.map { item ->
            val sets = when {
                frequency <= 2 -> item.sets + 1
                frequency >= 5 -> (item.sets - 1).coerceAtLeast(2)
                else -> item.sets
            }
            item.copy(sets = sets)
        }
    }

    private fun getChestExercises(goal: FitnessGoal, equipment: EquipmentProfile): List<ExerciseItem> {
        if (equipment == EquipmentProfile.Bodyweight) {
            return listOf(
                exercise(1, "Flotări clasice", 4, "10-15", 45, "Coboară pieptul controlat spre podea și împinge ferm în sus.", "Ține corpul drept pe tot parcursul mișcării.", getString(R.string.chest_muscle), getString(R.string.triceps)),
                exercise(2, "Flotări declinate", 3, "8-12", 60, getString(R.string.ex_decline_push_up_desc), getString(R.string.ex_decline_push_up_tip), getString(R.string.upper_chest), getString(R.string.triceps)),
                exercise(3, "Flotări cu pauză jos", 3, "8-10", 60, "Oprește o secundă jos, apoi împinge exploziv.", "Nu lăsa umerii să cadă înainte.", getString(R.string.chest_muscle)),
                exercise(4, "Burpee cu flotare", 3, "8-10", 60, "Execută o flotare, revino în picioare și sari ușor.", "Păstrează ritmul potrivit obiectivului tău.", getString(R.string.chest_muscle), getString(R.string.core_muscle))
            )
        }
        if (equipment == EquipmentProfile.Portable) {
            return listOf(
                exercise(1, "Împins cu gantere pe podea", 4, "8-12", 75, "Stai întins pe podea și împinge ganterele deasupra pieptului.", "Oprește coatele ușor pe podea, fără să pierzi tensiunea.", getString(R.string.chest_muscle), getString(R.string.triceps)),
                exercise(2, getString(R.string.ex_incline_dumbbell_press), 3, "10-12", 60, getString(R.string.ex_incline_dumbbell_press_desc), getString(R.string.ex_incline_dumbbell_press_tip), getString(R.string.upper_chest), getString(R.string.triceps)),
                exercise(3, "Fluturări cu gantere", 3, "12-15", 60, "Deschide brațele lent și apropie ganterele deasupra pieptului.", "Ține coatele ușor flexate.", getString(R.string.chest_muscle)),
                exercise(4, "Presă cu bandă elastică", 3, "12-15", 45, "Prinde banda în spate și împinge brațele înainte.", "Controlează revenirea.", getString(R.string.chest_muscle), getString(R.string.triceps))
            )
        }
        if (goal == FitnessGoal.WeightLoss) {
            return listOf(
                exercise(1, "Flotări tempo", 4, "12-15", 45, "Coboară controlat și împinge rapid. Păstrează corpul drept.", "Ține pauzele scurte pentru ritm cardio.", getString(R.string.chest_muscle), getString(R.string.triceps)),
                exercise(2, "Mountain climbers", 4, "30s", 30, "Din poziție de flotare, alternează genunchii spre piept.", "Menține umerii deasupra palmelor.", getString(R.string.core_muscle), getString(R.string.chest_muscle)),
                exercise(3, "Flotări cu atingere umăr", 3, "10/parte", 40, "După fiecare flotare atinge umărul opus.", "Evită rotirea bazinului.", getString(R.string.chest_muscle), getString(R.string.front_delts)),
                exercise(4, "Burpee cu flotare", 3, "8-10", 60, "Coboară în flotare, revino și sari ușor.", "Alege un ritm pe care îl poți susține.", getString(R.string.chest_muscle), getString(R.string.core_muscle))
            )
        }
        if (goal == FitnessGoal.Maintenance) {
            return listOf(
                exercise(1, "Flotări clasice", 3, "10-12", 60, getString(R.string.ex_decline_push_up_desc), "Păstrează execuția curată, fără grabă.", getString(R.string.chest_muscle), getString(R.string.triceps)),
                exercise(2, getString(R.string.ex_incline_dumbbell_press), 3, "10", 60, getString(R.string.ex_incline_dumbbell_press_desc), getString(R.string.ex_incline_dumbbell_press_tip), getString(R.string.upper_chest), getString(R.string.triceps)),
                exercise(3, getString(R.string.ex_cable_chest_flye), 2, "12-15", 45, getString(R.string.ex_cable_chest_flye_desc), getString(R.string.ex_cable_chest_flye_tip), getString(R.string.chest_muscle)),
                exercise(4, "Stretch activ pentru piept", 2, "40s", 30, "Deschide brațele controlat și respiră profund.", "Nu forța amplitudinea.", getString(R.string.chest_muscle))
            )
        }
        if (goal == FitnessGoal.Strength) {
            return listOf(
                exercise(1, getString(R.string.ex_barbell_bench_press), 5, "3-5", 120, getString(R.string.ex_barbell_bench_press_desc), getString(R.string.ex_barbell_bench_press_tip), getString(R.string.chest_muscle), getString(R.string.triceps)),
                exercise(2, "Împins cu pauză la piept", 4, "4-6", 120, "Oprește bara o secundă pe piept, apoi împinge exploziv.", "Nu pierde tensiunea în pauză.", getString(R.string.chest_muscle)),
                exercise(3, "Dips cu greutate", 4, "5-8", 90, "Coboară controlat și împinge ferm în sus.", "Ține pieptul ușor în față.", getString(R.string.lower_chest), getString(R.string.triceps)),
                exercise(4, "Împins cu priză îngustă", 3, "5-6", 90, "Prinde bara mai îngust și împinge concentrându-te pe triceps.", "Ține coatele aproape de trunchi.", getString(R.string.triceps), getString(R.string.chest_muscle))
            )
        }
        return listOf(
            ExerciseItem(
                1,
                getString(R.string.ex_barbell_bench_press),
                4,
                "6-8",
                90,
                getString(R.string.ex_barbell_bench_press_desc),
                getString(R.string.ex_barbell_bench_press_tip),
                listOf(
                    getString(R.string.chest_muscle),
                    getString(R.string.triceps),
                    getString(R.string.front_delts)
                )
            ),
            ExerciseItem(
                2,
                getString(R.string.ex_incline_dumbbell_press),
                3,
                "10-12",
                75,
                getString(R.string.ex_incline_dumbbell_press_desc),
                getString(R.string.ex_incline_dumbbell_press_tip),
                listOf(
                    getString(R.string.upper_chest),
                    getString(R.string.triceps)
                )
            ),
            ExerciseItem(
                3,
                getString(R.string.ex_cable_chest_flye),
                3,
                "12-15",
                60,
                getString(R.string.ex_cable_chest_flye_desc),
                getString(R.string.ex_cable_chest_flye_tip),
                listOf(getString(R.string.chest_muscle))
            ),
            ExerciseItem(
                4,
                getString(R.string.ex_decline_push_up),
                3,
                "15-20",
                60,
                getString(R.string.ex_decline_push_up_desc),
                getString(R.string.ex_decline_push_up_tip),
                listOf(
                    getString(R.string.lower_chest),
                    getString(R.string.triceps)
                )
            )
        )
    }

    private fun getBackExercises(goal: FitnessGoal, equipment: EquipmentProfile): List<ExerciseItem> {
        if (equipment == EquipmentProfile.Bodyweight) {
            return listOf(
                exercise(1, "Superman", 4, "12-15", 45, "Ridică brațele și picioarele controlat din poziție întinsă.", "Nu forța zona lombară.", getString(R.string.upper_back)),
                exercise(2, "Reverse snow angels", 3, "12-15", 45, "Din poziție întinsă, mișcă brațele larg în spate.", "Ține pieptul ușor ridicat.", getString(R.string.upper_back), getString(R.string.rear_delts)),
                exercise(3, "Ramat la masă", 3, "8-12", 60, "Trage pieptul spre marginea mesei, dacă ai un sprijin stabil.", "Folosește doar un suport sigur.", getString(R.string.lats), getString(R.string.biceps)),
                exercise(4, "Plank cu retracție scapulară", 3, "12", 45, "Din plank, apropie și depărtează omoplații fără să îndoi coatele.", "Mișcarea este mică și controlată.", getString(R.string.upper_back), getString(R.string.core_muscle))
            )
        }
        if (equipment == EquipmentProfile.Portable) {
            return listOf(
                exercise(1, "Ramat cu gantere", 4, "8-12", 75, "Apleacă-te din șold și trage ganterele spre coastă.", "Ține spatele neutru.", getString(R.string.mid_back), getString(R.string.lats)),
                exercise(2, "Ramat unilateral cu ganteră", 3, "10-12/parte", 60, "Sprijină o mână și trage gantera spre șold.", "Condu mișcarea din cot.", getString(R.string.lats), getString(R.string.mid_back)),
                exercise(3, "Ramat cu bandă elastică", 3, "15", 45, "Trage banda spre abdomen și apropie omoplații.", "Nu ridica umerii.", getString(R.string.mid_back)),
                exercise(4, getString(R.string.ex_rear_delt_fly), 3, "12-15", 45, getString(R.string.ex_rear_delt_fly_desc), getString(R.string.ex_rear_delt_fly_tip), getString(R.string.rear_delts))
            )
        }
        if (goal == FitnessGoal.WeightLoss) {
            return listOf(
                exercise(1, "Ramat cu bandă elastică", 4, "15-20", 40, "Trage banda spre abdomen și contractă spatele.", "Lucrează fără pauze lungi.", getString(R.string.mid_back), getString(R.string.lats)),
                exercise(2, "Superman alternat", 3, "14/parte", 30, "Ridică brațul și piciorul opus controlat.", "Ține gâtul relaxat.", getString(R.string.upper_back)),
                exercise(3, "Ramat din plank", 3, "10/parte", 45, "Din plank, trage greutatea spre coastă alternativ.", "Stabilizează bazinul.", getString(R.string.lats), getString(R.string.core_muscle)),
                exercise(4, "Jumping jacks", 4, "40s", 30, "Execută sărituri ritmate pentru final cardio.", "Aterizează ușor.", getString(R.string.core_muscle))
            )
        }
        if (goal == FitnessGoal.Maintenance) {
            return listOf(
                exercise(1, getString(R.string.ex_lat_pulldown), 3, "10-12", 60, getString(R.string.ex_lat_pulldown_desc), getString(R.string.ex_lat_pulldown_tip), getString(R.string.lats), getString(R.string.biceps)),
                exercise(2, getString(R.string.ex_seated_cable_row), 3, "12", 60, getString(R.string.ex_seated_cable_row_desc), getString(R.string.ex_seated_cable_row_tip), getString(R.string.mid_back)),
                exercise(3, "Face pull", 3, "15", 45, "Trage cablul spre față cu coatele sus.", "Concentrează-te pe deltoizii posteriori.", getString(R.string.rear_delts), getString(R.string.upper_back)),
                exercise(4, "Extensii spate", 2, "12-15", 45, "Ridică trunchiul controlat până la linie neutră.", "Nu hiperextinde lombarul.", getString(R.string.mid_back))
            )
        }
        if (goal == FitnessGoal.Strength) {
            return listOf(
                exercise(1, "Tracțiuni cu greutate", 5, "3-5", 120, getString(R.string.ex_pull_up_desc), "Pornește fiecare repetare din control.", getString(R.string.lats), getString(R.string.biceps)),
                exercise(2, getString(R.string.ex_barbell_row), 5, "5", 120, getString(R.string.ex_barbell_row_desc), getString(R.string.ex_barbell_row_tip), getString(R.string.mid_back), getString(R.string.lats)),
                exercise(3, "Îndreptări", 4, "3-5", 150, "Ridică bara păstrând spatele neutru și bara aproape.", "Împinge podeaua cu picioarele.", getString(R.string.mid_back), getString(R.string.hamstrings)),
                exercise(4, "Ramat Pendlay", 4, "5-6", 100, "Pornește fiecare repetare de pe sol și trage exploziv.", "Ține trunchiul ferm.", getString(R.string.mid_back), getString(R.string.lats))
            )
        }
        return listOf(
            ExerciseItem(
                1,
                getString(R.string.ex_pull_up),
                4,
                "6-10",
                90,
                getString(R.string.ex_pull_up_desc),
                getString(R.string.ex_pull_up_tip),
                listOf(
                    getString(R.string.lats),
                    getString(R.string.upper_back),
                    getString(R.string.biceps)
                )
            ),
            ExerciseItem(
                2,
                getString(R.string.ex_barbell_row),
                4,
                "8-10",
                75,
                getString(R.string.ex_barbell_row_desc),
                getString(R.string.ex_barbell_row_tip),
                listOf(
                    getString(R.string.mid_back),
                    getString(R.string.lats)
                )
            ),
            ExerciseItem(
                3,
                getString(R.string.ex_lat_pulldown),
                3,
                "10-12",
                60,
                getString(R.string.ex_lat_pulldown_desc),
                getString(R.string.ex_lat_pulldown_tip),
                listOf(
                    getString(R.string.lats),
                    getString(R.string.biceps)
                )
            ),
            ExerciseItem(
                4,
                getString(R.string.ex_seated_cable_row),
                3,
                "12-15",
                60,
                getString(R.string.ex_seated_cable_row_desc),
                getString(R.string.ex_seated_cable_row_tip),
                listOf(
                    getString(R.string.mid_back),
                    getString(R.string.rear_delts)
                )
            )
        )
    }

    private fun getLegsExercises(goal: FitnessGoal, equipment: EquipmentProfile): List<ExerciseItem> {
        if (equipment == EquipmentProfile.Bodyweight) {
            return listOf(
                exercise(1, "Genuflexiuni cu greutatea corpului", 4, "15-20", 45, "Coboară controlat și împinge prin călcâie.", "Ține genunchii în direcția vârfurilor.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(2, "Fandări inverse", 3, "10-12/picior", 60, "Pășește înapoi și coboară până aproape de sol.", "Menține trunchiul drept.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(3, "Pod pentru fesieri", 4, "15", 45, "Ridică bazinul și contractă fesierii sus.", "Nu arcui spatele.", getString(R.string.glutes), getString(R.string.hamstrings)),
                exercise(4, "Wall sit", 3, "40-60s", 45, "Stai cu spatele pe perete și genunchii flexați.", "Respiră constant.", getString(R.string.quads))
            )
        }
        if (equipment == EquipmentProfile.Portable) {
            return listOf(
                exercise(1, "Goblet squat", 4, "10-12", 75, "Ține gantera la piept și coboară în genuflexiune.", "Ține pieptul sus.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(2, "Îndreptări românești cu gantere", 4, "10-12", 75, getString(R.string.ex_romanian_deadlift_desc), getString(R.string.ex_romanian_deadlift_tip), getString(R.string.hamstrings), getString(R.string.glutes)),
                exercise(3, getString(R.string.ex_walking_lunges), 3, "10/picior", 60, getString(R.string.ex_walking_lunges_desc), getString(R.string.ex_walking_lunges_tip), getString(R.string.quads), getString(R.string.glutes)),
                exercise(4, "Hip thrust cu ganteră", 3, "12-15", 60, "Sprijină spatele și ridică bazinul cu gantera pe șolduri.", "Strânge fesierii sus.", getString(R.string.glutes))
            )
        }
        if (goal == FitnessGoal.WeightLoss) {
            return listOf(
                exercise(1, "Genuflexiuni cu săritură", 4, "12-15", 45, "Coboară în genuflexiune și sari controlat.", "Aterizează moale.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(2, "Fandări alternante rapide", 4, "12/picior", 40, "Alternează fandările păstrând postura dreaptă.", "Ține ritmul constant.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(3, "Step-up pe bancă", 3, "12/picior", 45, "Urcă pe bancă împingând prin călcâi.", "Controlează coborârea.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(4, "Wall sit", 3, "45s", 35, "Stai cu spatele pe perete și genunchii la 90 de grade.", "Respiră constant.", getString(R.string.quads))
            )
        }
        if (goal == FitnessGoal.Maintenance) {
            return listOf(
                exercise(1, "Goblet squat", 3, "12", 60, "Ține gantera la piept și coboară controlat.", "Ține pieptul sus.", getString(R.string.quads), getString(R.string.glutes)),
                exercise(2, getString(R.string.ex_walking_lunges), 3, "10/picior", 60, getString(R.string.ex_walking_lunges_desc), getString(R.string.ex_walking_lunges_tip), getString(R.string.quads), getString(R.string.glutes)),
                exercise(3, "Hip thrust", 3, "12-15", 60, "Ridică bazinul și contractă fesierii sus.", "Nu arcui lombarul.", getString(R.string.glutes), getString(R.string.hamstrings)),
                exercise(4, "Ridicări pe vârfuri", 3, "15-20", 45, "Ridică-te pe vârfuri și coboară lent.", "Păstrează mișcarea completă.", getString(R.string.quads))
            )
        }
        if (goal == FitnessGoal.Strength) {
            return listOf(
                exercise(1, getString(R.string.ex_barbell_squat), 5, "3-5", 150, getString(R.string.ex_barbell_squat_desc), getString(R.string.ex_barbell_squat_tip), getString(R.string.quads), getString(R.string.glutes)),
                exercise(2, "Îndreptări clasice", 4, "3-5", 150, "Ridică bara de pe sol cu spatele neutru.", "Ține bara aproape de tibii.", getString(R.string.hamstrings), getString(R.string.glutes)),
                exercise(3, getString(R.string.ex_leg_press), 4, "5-8", 120, getString(R.string.ex_leg_press_desc), getString(R.string.ex_leg_press_tip), getString(R.string.quads), getString(R.string.glutes)),
                exercise(4, "Fandări bulgărești grele", 3, "6-8/picior", 90, "Coboară vertical cu piciorul din spate pe bancă.", "Menține controlul pe toată mișcarea.", getString(R.string.quads), getString(R.string.glutes))
            )
        }
        return listOf(
            ExerciseItem(
                1,
                getString(R.string.ex_barbell_squat),
                4,
                "6-8",
                90,
                getString(R.string.ex_barbell_squat_desc),
                getString(R.string.ex_barbell_squat_tip),
                listOf(
                    getString(R.string.quads),
                    getString(R.string.glutes),
                    getString(R.string.hamstrings)
                )
            ),
            ExerciseItem(
                2,
                getString(R.string.ex_romanian_deadlift),
                4,
                "8-10",
                75,
                getString(R.string.ex_romanian_deadlift_desc),
                getString(R.string.ex_romanian_deadlift_tip),
                listOf(
                    getString(R.string.hamstrings),
                    getString(R.string.glutes)
                )
            ),
            ExerciseItem(
                3,
                getString(R.string.ex_walking_lunges),
                3,
                "10/leg",
                60,
                getString(R.string.ex_walking_lunges_desc),
                getString(R.string.ex_walking_lunges_tip),
                listOf(
                    getString(R.string.quads),
                    getString(R.string.glutes)
                )
            ),
            ExerciseItem(
                4,
                getString(R.string.ex_leg_press),
                3,
                "12-15",
                60,
                getString(R.string.ex_leg_press_desc),
                getString(R.string.ex_leg_press_tip),
                listOf(
                    getString(R.string.quads),
                    getString(R.string.glutes)
                )
            )
        )
    }

    private fun getShouldersExercises(goal: FitnessGoal, equipment: EquipmentProfile): List<ExerciseItem> {
        if (equipment == EquipmentProfile.Bodyweight) {
            return listOf(
                exercise(1, "Flotări pike", 4, "8-12", 60, "Ridică bazinul și coboară capul spre podea.", "Ține presiunea în umeri.", getString(R.string.shoulders_muscle), getString(R.string.triceps)),
                exercise(2, "Plank shoulder taps", 3, "12/parte", 45, "Atinge alternativ umărul opus din plank.", "Ține bazinul stabil.", getString(R.string.front_delts), getString(R.string.core_muscle)),
                exercise(3, "Y-T-W la sol", 3, "8 fiecare", 45, "Ridică brațele în formele Y, T și W controlat.", "Concentrează-te pe spatele umerilor.", getString(R.string.rear_delts), getString(R.string.upper_back)),
                exercise(4, "Hold pike", 3, "30-45s", 45, "Menține poziția pike cu umerii activi.", "Împinge podeaua cu palmele.", getString(R.string.shoulders_muscle))
            )
        }
        if (equipment == EquipmentProfile.Portable) {
            return listOf(
                exercise(1, "Împins cu gantere pentru umeri", 4, "8-12", 75, "Împinge ganterele deasupra capului controlat.", "Nu arcui zona lombară.", getString(R.string.shoulders_muscle), getString(R.string.triceps)),
                exercise(2, getString(R.string.ex_lateral_raise), 3, "12-15", 45, getString(R.string.ex_lateral_raise_desc), getString(R.string.ex_lateral_raise_tip), getString(R.string.side_delts)),
                exercise(3, getString(R.string.ex_rear_delt_fly), 3, "12-15", 45, getString(R.string.ex_rear_delt_fly_desc), getString(R.string.ex_rear_delt_fly_tip), getString(R.string.rear_delts)),
                exercise(4, "Ridicări frontale cu bandă", 3, "12-15", 45, "Ridică banda până la nivelul umerilor.", "Controlează revenirea.", getString(R.string.front_delts))
            )
        }
        if (goal == FitnessGoal.WeightLoss) {
            return listOf(
                exercise(1, "Flotări pike", 4, "8-12", 45, "Ridică bazinul și coboară capul spre podea.", "Ține presiunea în umeri.", getString(R.string.shoulders_muscle), getString(R.string.triceps)),
                exercise(2, "Ridicări laterale rapide", 3, "15-20", 35, getString(R.string.ex_lateral_raise_desc), "Folosește greutăți mici și ritm curat.", getString(R.string.side_delts)),
                exercise(3, "Plank shoulder taps", 3, "16/parte", 35, "Atinge alternativ umărul opus din plank.", "Nu balansa șoldurile.", getString(R.string.front_delts), getString(R.string.core_muscle)),
                exercise(4, "Shadow boxing", 4, "40s", 30, "Lovește în aer controlat, cu ritm cardio.", "Ține abdomenul activ.", getString(R.string.shoulders_muscle))
            )
        }
        if (goal == FitnessGoal.Maintenance) {
            return listOf(
                exercise(1, "Împins cu gantere așezat", 3, "10-12", 60, "Împinge ganterele deasupra capului controlat.", "Nu bloca violent coatele.", getString(R.string.shoulders_muscle), getString(R.string.triceps)),
                exercise(2, getString(R.string.ex_lateral_raise), 3, "12-15", 45, getString(R.string.ex_lateral_raise_desc), getString(R.string.ex_lateral_raise_tip), getString(R.string.side_delts)),
                exercise(3, getString(R.string.ex_rear_delt_fly), 3, "12-15", 45, getString(R.string.ex_rear_delt_fly_desc), getString(R.string.ex_rear_delt_fly_tip), getString(R.string.rear_delts)),
                exercise(4, "Rotiri externe cu bandă", 2, "15/parte", 30, "Rotește antebrațul spre exterior cu cotul lângă corp.", "Mișcare lentă, fără balans.", getString(R.string.shoulders_muscle))
            )
        }
        if (goal == FitnessGoal.Strength) {
            return listOf(
                exercise(1, getString(R.string.ex_overhead_press), 5, "3-5", 120, getString(R.string.ex_overhead_press_desc), getString(R.string.ex_overhead_press_tip), getString(R.string.shoulders_muscle), getString(R.string.triceps)),
                exercise(2, "Push press", 4, "3-5", 120, "Folosește o mică împingere din picioare și blochează greutatea sus.", "Ține trunchiul rigid.", getString(R.string.front_delts), getString(R.string.triceps)),
                exercise(3, getString(R.string.ex_arnold_press), 4, "6-8", 90, getString(R.string.ex_arnold_press_desc), getString(R.string.ex_arnold_press_tip), getString(R.string.front_delts), getString(R.string.side_delts)),
                exercise(4, "Ridicări laterale grele", 3, "8-10", 75, getString(R.string.ex_lateral_raise_desc), "Nu transforma mișcarea în balans.", getString(R.string.side_delts))
            )
        }
        return listOf(
            ExerciseItem(
                1,
                getString(R.string.ex_overhead_press),
                4,
                "6-8",
                90,
                getString(R.string.ex_overhead_press_desc),
                getString(R.string.ex_overhead_press_tip),
                listOf(
                    getString(R.string.shoulders_muscle),
                    getString(R.string.triceps)
                )
            ),
            ExerciseItem(
                2,
                getString(R.string.ex_lateral_raise),
                3,
                "12-15",
                60,
                getString(R.string.ex_lateral_raise_desc),
                getString(R.string.ex_lateral_raise_tip),
                listOf(getString(R.string.side_delts))
            ),
            ExerciseItem(
                3,
                getString(R.string.ex_rear_delt_fly),
                3,
                "12-15",
                60,
                getString(R.string.ex_rear_delt_fly_desc),
                getString(R.string.ex_rear_delt_fly_tip),
                listOf(
                    getString(R.string.rear_delts),
                    getString(R.string.upper_back)
                )
            ),
            ExerciseItem(
                4,
                getString(R.string.ex_arnold_press),
                3,
                "10-12",
                75,
                getString(R.string.ex_arnold_press_desc),
                getString(R.string.ex_arnold_press_tip),
                listOf(
                    getString(R.string.front_delts),
                    getString(R.string.side_delts)
                )
            )
        )
    }

    private fun getArmsExercises(goal: FitnessGoal, equipment: EquipmentProfile): List<ExerciseItem> {
        if (equipment == EquipmentProfile.Bodyweight) {
            return listOf(
                exercise(1, "Dips pe bancă", 4, "10-15", 60, "Coboară cu spatele aproape de bancă și împinge în sus.", "Ține coatele orientate în spate.", getString(R.string.triceps)),
                exercise(2, "Flotări diamant", 3, "8-12", 60, "Apropie palmele și execută flotări controlate.", "Nu deschide coatele prea mult.", getString(R.string.triceps), getString(R.string.chest_muscle)),
                exercise(3, "Tracțiune izometrică cu prosop", 3, "30s", 45, "Trage de prosop cu ambele brațe pentru tensiune izometrică.", "Ține umerii relaxați.", getString(R.string.biceps), getString(R.string.forearms)),
                exercise(4, "Plank sus-jos", 3, "10/parte", 45, "Treci din plank pe coate în plank pe palme.", "Schimbă brațul de pornire.", getString(R.string.triceps), getString(R.string.core_muscle))
            )
        }
        if (equipment == EquipmentProfile.Portable) {
            return listOf(
                exercise(1, getString(R.string.ex_hammer_curl), 4, "10-12", 60, getString(R.string.ex_hammer_curl_desc), getString(R.string.ex_hammer_curl_tip), getString(R.string.biceps), getString(R.string.forearms)),
                exercise(2, "Flexii cu gantere", 3, "10-12", 60, "Ridică ganterele fără să duci coatele înainte.", "Controlează coborârea.", getString(R.string.biceps)),
                exercise(3, "Extensii triceps cu ganteră", 3, "10-12", 60, getString(R.string.ex_overhead_tricep_extension_desc), getString(R.string.ex_overhead_tricep_extension_tip), getString(R.string.triceps)),
                exercise(4, "Extensii triceps cu bandă", 3, "15", 45, "Împinge banda în jos până întinzi brațele.", "Ține coatele lângă corp.", getString(R.string.triceps))
            )
        }
        if (goal == FitnessGoal.WeightLoss) {
            return listOf(
                exercise(1, "Flotări diamant", 3, "8-12", 45, "Apropie palmele și execută flotări pentru triceps.", "Ține coatele controlate.", getString(R.string.triceps), getString(R.string.chest_muscle)),
                exercise(2, "Curl cu bandă în circuit", 4, "15-20", 30, "Flexează brațele cu bandă elastică fără pauze lungi.", "Ține coatele fixe.", getString(R.string.biceps)),
                exercise(3, "Dips pe bancă", 3, "12-15", 40, "Coboară cu spatele aproape de bancă și împinge în sus.", "Nu ridica umerii spre urechi.", getString(R.string.triceps)),
                exercise(4, "Battle rope imaginar", 4, "30s", 30, "Mișcă brațele alternativ rapid, ca la frânghii.", "Păstrează abdomenul activ.", getString(R.string.forearms), getString(R.string.shoulders_muscle))
            )
        }
        if (goal == FitnessGoal.Maintenance) {
            return listOf(
                exercise(1, getString(R.string.ex_hammer_curl), 3, "10-12", 50, getString(R.string.ex_hammer_curl_desc), getString(R.string.ex_hammer_curl_tip), getString(R.string.biceps), getString(R.string.forearms)),
                exercise(2, getString(R.string.ex_tricep_pushdown), 3, "12", 50, getString(R.string.ex_tricep_pushdown_desc), getString(R.string.ex_tricep_pushdown_tip), getString(R.string.triceps)),
                exercise(3, "Flexii concentrate", 2, "12/parte", 45, "Sprijină brațul și ridică gantera controlat.", "Strânge bicepsul sus.", getString(R.string.biceps)),
                exercise(4, "Extensii triceps cu bandă", 2, "15", 45, "Întinde coatele împotriva benzii.", "Mișcă doar antebrațele.", getString(R.string.triceps))
            )
        }
        if (goal == FitnessGoal.Strength) {
            return listOf(
                exercise(1, "Împins priză îngustă", 4, "4-6", 100, "Împinge bara cu priză mai îngustă pentru triceps.", "Ține coatele aproape.", getString(R.string.triceps), getString(R.string.chest_muscle)),
                exercise(2, getString(R.string.ex_barbell_curl), 4, "5-8", 90, getString(R.string.ex_barbell_curl_desc), getString(R.string.ex_barbell_curl_tip), getString(R.string.biceps)),
                exercise(3, "Tracțiuni priză supinație", 4, "5-8", 90, "Trage corpul cu palmele spre tine.", "Controlează coborârea.", getString(R.string.biceps), getString(R.string.lats)),
                exercise(4, "Skull crushers", 3, "6-8", 75, "Coboară greutatea spre frunte cu coatele stabile.", "Nu deschide coatele lateral.", getString(R.string.triceps))
            )
        }
        return listOf(
            ExerciseItem(
                1,
                getString(R.string.ex_barbell_curl),
                4,
                "8-10",
                60,
                getString(R.string.ex_barbell_curl_desc),
                getString(R.string.ex_barbell_curl_tip),
                listOf(getString(R.string.biceps))
            ),
            ExerciseItem(
                2,
                getString(R.string.ex_hammer_curl),
                3,
                "10-12",
                60,
                getString(R.string.ex_hammer_curl_desc),
                getString(R.string.ex_hammer_curl_tip),
                listOf(
                    getString(R.string.biceps),
                    getString(R.string.forearms)
                )
            ),
            ExerciseItem(
                3,
                getString(R.string.ex_tricep_pushdown),
                3,
                "12-15",
                60,
                getString(R.string.ex_tricep_pushdown_desc),
                getString(R.string.ex_tricep_pushdown_tip),
                listOf(getString(R.string.triceps))
            ),
            ExerciseItem(
                4,
                getString(R.string.ex_overhead_tricep_extension),
                3,
                "10-12",
                60,
                getString(R.string.ex_overhead_tricep_extension_desc),
                getString(R.string.ex_overhead_tricep_extension_tip),
                listOf(getString(R.string.triceps))
            )
        )
    }

    private fun getCoreExercises(goal: FitnessGoal, equipment: EquipmentProfile): List<ExerciseItem> {
        if (equipment == EquipmentProfile.Bodyweight) {
            return listOf(
                exercise(1, getString(R.string.ex_plank), 4, "35-60s", 45, getString(R.string.ex_plank_desc), getString(R.string.ex_plank_tip), getString(R.string.core_muscle)),
                exercise(2, "Dead bug", 3, "10/parte", 45, "Întinde brațul și piciorul opus păstrând lombarul stabil.", "Mișcă lent.", getString(R.string.abs)),
                exercise(3, getString(R.string.ex_russian_twist), 3, "16-20", 45, getString(R.string.ex_russian_twist_desc), getString(R.string.ex_russian_twist_tip), getString(R.string.obliques)),
                exercise(4, "Mountain climbers", 4, "30s", 30, "Adu genunchii alternativ spre piept din plank.", "Ține ritmul constant.", getString(R.string.core_muscle), getString(R.string.abs))
            )
        }
        if (equipment == EquipmentProfile.Portable) {
            return listOf(
                exercise(1, "Russian twist cu ganteră", 3, "16-20", 45, getString(R.string.ex_russian_twist_desc), "Rotește controlat, nu doar brațele.", getString(R.string.obliques)),
                exercise(2, "Plank cu tragere de ganteră", 3, "10/parte", 60, "Din plank, trage gantera de pe o parte pe cealaltă.", "Ține bazinul stabil.", getString(R.string.core_muscle)),
                exercise(3, "Crunch cu bandă", 3, "12-15", 45, "Folosește banda pentru rezistență suplimentară.", "Expiră la contracție.", getString(R.string.abs)),
                exercise(4, "Suitcase carry", 4, "30m/parte", 60, "Mergi cu o ganteră într-o mână, trunchiul drept.", "Nu te înclina lateral.", getString(R.string.core_muscle), getString(R.string.forearms))
            )
        }
        if (goal == FitnessGoal.WeightLoss) {
            return listOf(
                exercise(1, "Mountain climbers", 4, "35s", 30, "Adu genunchii alternativ spre piept din plank.", "Ține ritmul intens.", getString(R.string.core_muscle), getString(R.string.abs)),
                exercise(2, "Bicycle crunch", 4, "20", 30, "Rotește trunchiul spre genunchiul opus.", "Nu trage de gât.", getString(R.string.abs), getString(R.string.obliques)),
                exercise(3, "Plank jack", 3, "30s", 30, "Din plank, depărtează și apropie picioarele prin sărituri mici.", "Ține spatele drept.", getString(R.string.core_muscle)),
                exercise(4, "High knees", 4, "35s", 30, "Ridică genunchii rapid spre șold.", "Menține postura înaltă.", getString(R.string.abs))
            )
        }
        if (goal == FitnessGoal.Maintenance) {
            return listOf(
                exercise(1, getString(R.string.ex_plank), 3, "40s", 45, getString(R.string.ex_plank_desc), getString(R.string.ex_plank_tip), getString(R.string.core_muscle)),
                exercise(2, "Dead bug", 3, "10/parte", 45, "Întinde brațul și piciorul opus păstrând lombarul stabil.", "Mișcă lent.", getString(R.string.abs)),
                exercise(3, getString(R.string.ex_russian_twist), 3, "16", 45, getString(R.string.ex_russian_twist_desc), getString(R.string.ex_russian_twist_tip), getString(R.string.obliques)),
                exercise(4, "Bird dog", 2, "12/parte", 35, "Ridică brațul și piciorul opus din patrupedie.", "Nu roti trunchiul.", getString(R.string.core_muscle))
            )
        }
        if (goal == FitnessGoal.Strength) {
            return listOf(
                exercise(1, "Plank cu greutate", 4, "45-60s", 75, getString(R.string.ex_plank_desc), "Adaugă greutate doar dacă forma rămâne perfectă.", getString(R.string.core_muscle)),
                exercise(2, getString(R.string.ex_hanging_knee_raise), 4, "8-12", 75, getString(R.string.ex_hanging_knee_raise_desc), getString(R.string.ex_hanging_knee_raise_tip), getString(R.string.abs), getString(R.string.hip_flexors)),
                exercise(3, getString(R.string.ex_cable_crunch), 4, "8-10", 75, getString(R.string.ex_cable_crunch_desc), getString(R.string.ex_cable_crunch_tip), getString(R.string.abs)),
                exercise(4, "Farmer carry", 4, "30m", 90, "Mergi cu greutăți mari în mâini, trunchiul drept.", "Nu te înclina lateral.", getString(R.string.core_muscle), getString(R.string.forearms))
            )
        }
        return listOf(
            ExerciseItem(
                1,
                getString(R.string.ex_plank),
                3,
                "45s",
                45,
                getString(R.string.ex_plank_desc),
                getString(R.string.ex_plank_tip),
                listOf(getString(R.string.core_muscle))
            ),
            ExerciseItem(
                2,
                getString(R.string.ex_hanging_knee_raise),
                3,
                "12-15",
                60,
                getString(R.string.ex_hanging_knee_raise_desc),
                getString(R.string.ex_hanging_knee_raise_tip),
                listOf(
                    getString(R.string.abs),
                    getString(R.string.hip_flexors)
                )
            ),
            ExerciseItem(
                3,
                getString(R.string.ex_cable_crunch),
                3,
                "12-15",
                60,
                getString(R.string.ex_cable_crunch_desc),
                getString(R.string.ex_cable_crunch_tip),
                listOf(getString(R.string.abs))
            ),
            ExerciseItem(
                4,
                getString(R.string.ex_russian_twist),
                3,
                "20",
                45,
                getString(R.string.ex_russian_twist_desc),
                getString(R.string.ex_russian_twist_tip),
                listOf(getString(R.string.obliques))
            )
        )
    }

    private fun exercise(
        number: Int,
        name: String,
        sets: Int,
        reps: String,
        restSeconds: Int,
        description: String,
        tip: String,
        vararg muscles: String
    ): ExerciseItem {
        return ExerciseItem(number, name, sets, reps, restSeconds, description, tip, muscles.toList())
    }
}
