package com.example.myapplication.ui.workout

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class WorkoutExerciseAdapter(
    private val items: List<ExerciseItem>
) : RecyclerView.Adapter<WorkoutExerciseAdapter.ExerciseViewHolder>() {

    inner class ExerciseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvExerciseNumber: TextView = itemView.findViewById(R.id.tvExerciseNumber)
        val tvExerciseName: TextView = itemView.findViewById(R.id.tvExerciseName)
        val tvSetsReps: TextView = itemView.findViewById(R.id.tvSetsReps)
        val tvRest: TextView = itemView.findViewById(R.id.tvRest)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvTip: TextView = itemView.findViewById(R.id.tvTip)
        val layoutMuscleTags: LinearLayout = itemView.findViewById(R.id.layoutMuscleTags)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_exercise_workout, parent, false)
        return ExerciseViewHolder(view)
    }

    override fun onBindViewHolder(holder: ExerciseViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        holder.tvExerciseNumber.text = item.number.toString()
        holder.tvExerciseName.text = item.name
        holder.tvSetsReps.text = context.getString(R.string.exercise_sets_reps, item.sets, item.reps)
        holder.tvRest.text = context.getString(R.string.exercise_rest_seconds, item.restSeconds)
        holder.tvDescription.text = item.description
        holder.tvTip.text = context.getString(R.string.exercise_tip_format, item.tip)

        holder.layoutMuscleTags.removeAllViews()
        item.muscles.forEach { muscle ->
            holder.layoutMuscleTags.addView(createTag(context, muscle))
        }
    }

    override fun getItemCount(): Int = items.size

    private fun createTag(context: Context, text: String): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = 13f
            setTextColor(ContextCompat.getColor(context, android.R.color.white))
            setPadding(20, 10, 20, 10)
            background = ContextCompat.getDrawable(context, R.drawable.bg_tag)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = 10
            layoutParams = params
        }
    }
}