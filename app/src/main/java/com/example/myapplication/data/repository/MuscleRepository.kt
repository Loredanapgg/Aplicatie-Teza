package com.example.myapplication.data.repository

import com.example.myapplication.R
import com.example.myapplication.data.model.Muscle
import com.example.myapplication.data.model.WorkoutPreview

object MuscleRepository {

    val muscles = listOf(

        Muscle(
            id = "chest",
            nameRes = R.string.muscle_chest,
            subtitleRes = R.string.chest_subtitle,
            emoji = "🏋️",
            introRes = R.string.chest_intro,
            whatItDoesRes = R.string.chest_what_it_does,
            whyItMattersRes = R.string.chest_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_barbell_bench_press,
                R.string.ex_incline_dumbbell_press,
                R.string.ex_dips_chest_focus,
                R.string.ex_cable_fly
            ),
            beginnerTipsRes = listOf(
                R.string.chest_tip_1,
                R.string.chest_tip_2,
                R.string.chest_tip_3,
                R.string.chest_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.chest_mistake_1,
                R.string.chest_mistake_2,
                R.string.chest_mistake_3,
                R.string.chest_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_chest_power_blast,
                    R.string.workout_chest_power_blast_meta
                ),
                WorkoutPreview(
                    R.string.workout_upper_chest_focus,
                    R.string.workout_upper_chest_focus_meta
                ),
                WorkoutPreview(
                    R.string.workout_chest_pump_burnout,
                    R.string.workout_chest_pump_burnout_meta
                )
            )
        ),

        Muscle(
            id = "back",
            nameRes = R.string.muscle_back,
            subtitleRes = R.string.back_subtitle,
            emoji = "🦍",
            introRes = R.string.back_intro,
            whatItDoesRes = R.string.back_what_it_does,
            whyItMattersRes = R.string.back_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_pull_ups,
                R.string.ex_barbell_row,
                R.string.ex_seated_cable_row,
                R.string.ex_lat_pulldown
            ),
            beginnerTipsRes = listOf(
                R.string.back_tip_1,
                R.string.back_tip_2,
                R.string.back_tip_3,
                R.string.back_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.back_mistake_1,
                R.string.back_mistake_2,
                R.string.back_mistake_3,
                R.string.back_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_back_width_builder,
                    R.string.workout_back_width_builder_meta
                ),
                WorkoutPreview(
                    R.string.workout_lat_focus_session,
                    R.string.workout_lat_focus_session_meta
                ),
                WorkoutPreview(
                    R.string.workout_thick_back_strength,
                    R.string.workout_thick_back_strength_meta
                )
            )
        ),

        Muscle(
            id = "shoulders",
            nameRes = R.string.muscle_shoulders,
            subtitleRes = R.string.shoulders_subtitle,
            emoji = "🔥",
            introRes = R.string.shoulders_intro,
            whatItDoesRes = R.string.shoulders_what_it_does,
            whyItMattersRes = R.string.shoulders_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_overhead_press,
                R.string.ex_lateral_raise,
                R.string.ex_rear_delt_fly,
                R.string.ex_arnold_press
            ),
            beginnerTipsRes = listOf(
                R.string.shoulders_tip_1,
                R.string.shoulders_tip_2,
                R.string.shoulders_tip_3,
                R.string.shoulders_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.shoulders_mistake_1,
                R.string.shoulders_mistake_2,
                R.string.shoulders_mistake_3,
                R.string.shoulders_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_shoulder_builder,
                    R.string.workout_shoulder_builder_meta
                ),
                WorkoutPreview(
                    R.string.workout_round_delts_basics,
                    R.string.workout_round_delts_basics_meta
                ),
                WorkoutPreview(
                    R.string.workout_3d_shoulder_attack,
                    R.string.workout_3d_shoulder_attack_meta
                )
            )
        ),

        Muscle(
            id = "biceps",
            nameRes = R.string.muscle_biceps,
            subtitleRes = R.string.biceps_subtitle,
            emoji = "💪",
            introRes = R.string.biceps_intro,
            whatItDoesRes = R.string.biceps_what_it_does,
            whyItMattersRes = R.string.biceps_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_barbell_curl,
                R.string.ex_incline_dumbbell_curl,
                R.string.ex_hammer_curl,
                R.string.ex_cable_curl
            ),
            beginnerTipsRes = listOf(
                R.string.biceps_tip_1,
                R.string.biceps_tip_2,
                R.string.biceps_tip_3,
                R.string.biceps_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.biceps_mistake_1,
                R.string.biceps_mistake_2,
                R.string.biceps_mistake_3,
                R.string.biceps_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_biceps_peak_session,
                    R.string.workout_biceps_peak_session_meta
                ),
                WorkoutPreview(
                    R.string.workout_arm_pump_builder,
                    R.string.workout_arm_pump_builder_meta
                ),
                WorkoutPreview(
                    R.string.workout_biceps_burn_set,
                    R.string.workout_biceps_burn_set_meta
                )
            )
        ),

        Muscle(
            id = "triceps",
            nameRes = R.string.muscle_triceps,
            subtitleRes = R.string.triceps_subtitle,
            emoji = "⚡",
            introRes = R.string.triceps_intro,
            whatItDoesRes = R.string.triceps_what_it_does,
            whyItMattersRes = R.string.triceps_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_triceps_pushdown,
                R.string.ex_overhead_dumbbell_extension,
                R.string.ex_close_grip_bench_press,
                R.string.ex_skull_crushers
            ),
            beginnerTipsRes = listOf(
                R.string.triceps_tip_1,
                R.string.triceps_tip_2,
                R.string.triceps_tip_3,
                R.string.triceps_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.triceps_mistake_1,
                R.string.triceps_mistake_2,
                R.string.triceps_mistake_3,
                R.string.triceps_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_triceps_power,
                    R.string.workout_triceps_power_meta
                ),
                WorkoutPreview(
                    R.string.workout_pressing_support_arms,
                    R.string.workout_pressing_support_arms_meta
                ),
                WorkoutPreview(
                    R.string.workout_big_arms_finish,
                    R.string.workout_big_arms_finish_meta
                )
            )
        ),

        Muscle(
            id = "legs",
            nameRes = R.string.muscle_legs,
            subtitleRes = R.string.legs_subtitle,
            emoji = "🦵",
            introRes = R.string.legs_intro,
            whatItDoesRes = R.string.legs_what_it_does,
            whyItMattersRes = R.string.legs_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_barbell_squat,
                R.string.ex_romanian_deadlift,
                R.string.ex_leg_press,
                R.string.ex_walking_lunges
            ),
            beginnerTipsRes = listOf(
                R.string.legs_tip_1,
                R.string.legs_tip_2,
                R.string.legs_tip_3,
                R.string.legs_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.legs_mistake_1,
                R.string.legs_mistake_2,
                R.string.legs_mistake_3,
                R.string.legs_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_leg_day_foundation,
                    R.string.workout_leg_day_foundation_meta
                ),
                WorkoutPreview(
                    R.string.workout_glutes_quads_focus,
                    R.string.workout_glutes_quads_focus_meta
                ),
                WorkoutPreview(
                    R.string.workout_lower_body_destroyer,
                    R.string.workout_lower_body_destroyer_meta
                )
            )
        ),

        Muscle(
            id = "abs",
            nameRes = R.string.muscle_abs,
            subtitleRes = R.string.abs_subtitle,
            emoji = "🧱",
            introRes = R.string.abs_intro,
            whatItDoesRes = R.string.abs_what_it_does,
            whyItMattersRes = R.string.abs_why_it_matters,
            bestExercisesRes = listOf(
                R.string.ex_cable_crunch,
                R.string.ex_hanging_leg_raise,
                R.string.ex_plank,
                R.string.ex_russian_twist
            ),
            beginnerTipsRes = listOf(
                R.string.abs_tip_1,
                R.string.abs_tip_2,
                R.string.abs_tip_3,
                R.string.abs_tip_4
            ),
            commonMistakesRes = listOf(
                R.string.abs_mistake_1,
                R.string.abs_mistake_2,
                R.string.abs_mistake_3,
                R.string.abs_mistake_4
            ),
            relatedWorkouts = listOf(
                WorkoutPreview(
                    R.string.workout_core_basics,
                    R.string.workout_core_basics_meta
                ),
                WorkoutPreview(
                    R.string.workout_abs_definition,
                    R.string.workout_abs_definition_meta
                ),
                WorkoutPreview(
                    R.string.workout_strong_core_circuit,
                    R.string.workout_strong_core_circuit_meta
                )
            )
        )
    )

    fun getMuscleById(id: String): Muscle? {
        return muscles.find { it.id == id }
    }
}