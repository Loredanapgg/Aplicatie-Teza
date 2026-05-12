package com.example.myapplication.ui.workout

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class WorkoutPlansActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var plansContainer: LinearLayout

    data class WorkoutPlanUi(
        val title: String,
        val level: String,
        val duration: String,
        val muscleGroup: String,
        val goal: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_plans)

        tvTitle = findViewById(R.id.tvPlansTitle)
        plansContainer = findViewById(R.id.plansContainer)

        tvTitle.text = getString(R.string.workout_plans_title)

        val plans = listOf(
            WorkoutPlanUi(
                title = getString(R.string.plan_beginner_chest),
                level = getString(R.string.level_beginner),
                duration = getString(R.string.duration_20_min),
                muscleGroup = getString(R.string.muscle_group_chest),
                goal = getString(R.string.goal_muscle_gain)
            ),
            WorkoutPlanUi(
                title = getString(R.string.plan_full_body_fat_burn),
                level = getString(R.string.level_beginner),
                duration = getString(R.string.duration_15_min),
                muscleGroup = getString(R.string.muscle_group_full_body),
                goal = getString(R.string.goal_weight_loss)
            ),
            WorkoutPlanUi(
                title = getString(R.string.plan_arms_builder),
                level = getString(R.string.level_intermediate),
                duration = getString(R.string.duration_25_min),
                muscleGroup = getString(R.string.muscle_group_arms),
                goal = getString(R.string.goal_muscle_gain)
            ),
            WorkoutPlanUi(
                title = getString(R.string.plan_home_abs_15_min),
                level = getString(R.string.level_beginner),
                duration = getString(R.string.duration_15_min),
                muscleGroup = getString(R.string.muscle_group_abs),
                goal = getString(R.string.goal_core_strength)
            )
        )

        showPlans(plans)
    }

    private fun showPlans(plans: List<WorkoutPlanUi>) {
        plansContainer.removeAllViews()

        plans.forEach { plan ->
            val item = layoutInflater.inflate(R.layout.item_workout_plan, plansContainer, false)

            val tvPlanTitle = item.findViewById<TextView>(R.id.tvPlanTitle)
            val tvPlanLevel = item.findViewById<TextView>(R.id.tvPlanLevel)
            val tvPlanDuration = item.findViewById<TextView>(R.id.tvPlanDuration)
            val tvPlanMuscle = item.findViewById<TextView>(R.id.tvPlanMuscle)
            val tvPlanGoal = item.findViewById<TextView>(R.id.tvPlanGoal)

            tvPlanTitle.text = plan.title
            tvPlanLevel.text = getString(R.string.label_level, plan.level)
            tvPlanDuration.text = getString(R.string.label_duration, plan.duration)
            tvPlanMuscle.text = getString(R.string.label_muscle_group, plan.muscleGroup)
            tvPlanGoal.text = getString(R.string.label_goal, plan.goal)

            plansContainer.addView(item)
        }
    }
}