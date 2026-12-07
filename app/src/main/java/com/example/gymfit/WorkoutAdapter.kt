package com.example.gymfit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gymfit.databinding.ItemWorkoutBinding

class WorkoutAdapter(
    private var workouts: List<Workout>,
    private val onEditClick: (Workout) -> Unit,
    private val onDeleteClick: (Workout) -> Unit
) : RecyclerView.Adapter<WorkoutAdapter.WorkoutViewHolder>() {

    inner class WorkoutViewHolder(val binding: ItemWorkoutBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        val binding = ItemWorkoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return WorkoutViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        val workout = workouts[position]
        holder.binding.workout = workout

        holder.binding.btnEdit.setOnClickListener { onEditClick(workout) }
        holder.binding.btnDelete.setOnClickListener { onDeleteClick(workout) }

        holder.binding.executePendingBindings()
    }

    override fun getItemCount() = workouts.size

    fun updateList(newList: List<Workout>) {
        workouts = newList
        notifyDataSetChanged()
    }
}