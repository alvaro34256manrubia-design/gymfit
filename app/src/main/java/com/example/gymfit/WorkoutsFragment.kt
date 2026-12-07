package com.example.gymfit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.gymfit.databinding.FragmentWorkoutsBinding
import kotlinx.coroutines.launch

class WorkoutsFragment : Fragment() {

    private var _binding: FragmentWorkoutsBinding? = null
    private val binding get() = _binding!!

    private lateinit var database: AppDatabase
    private lateinit var adapter: WorkoutAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWorkoutsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Connect to the database
        database = AppDatabase.getDatabase(requireContext())

        // Setup the RecyclerView adapter
        adapter = WorkoutAdapter(emptyList(),
            onEditClick = { workout -> showEditDialog(workout) },
            onDeleteClick = { workout -> deleteWorkout(workout) }
        )
        binding.rvWorkouts.adapter = adapter

        // Listen to the database for changes (Read)
        lifecycleScope.launch {
            database.workoutDao().getAllWorkouts().collect { workoutList ->
                adapter.updateList(workoutList)
                binding.tvSubtitle.text = "${workoutList.size} routines saved on your phone"
            }
        }

        // Add Workout Button click
        binding.btnAddWorkout.setOnClickListener {
            showAddDialog()
        }
    }

    private fun showAddDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("New Workout")

        val inputLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }
        val etName = EditText(requireContext()).apply { hint = "Workout name (e.g. Leg day)" }
        val etDetails = EditText(requireContext()).apply { hint = "Details (e.g. Squat 3x10)" }
        inputLayout.addView(etName)
        inputLayout.addView(etDetails)
        builder.setView(inputLayout)

        builder.setPositiveButton("Save") { _, _ ->
            val name = etName.text.toString()
            val details = etDetails.text.toString()
            if (name.isNotEmpty()) {
                lifecycleScope.launch {
                    database.workoutDao().insertWorkout(Workout(name = name, details = details))
                }
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun showEditDialog(workout: Workout) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Edit Workout")

        val inputLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }
        val etName = EditText(requireContext()).apply { setText(workout.name) }
        val etDetails = EditText(requireContext()).apply { setText(workout.details) }
        inputLayout.addView(etName)
        inputLayout.addView(etDetails)
        builder.setView(inputLayout)

        builder.setPositiveButton("Update") { _, _ ->
            val updated = workout.copy(name = etName.text.toString(), details = etDetails.text.toString())
            lifecycleScope.launch {
                database.workoutDao().updateWorkout(updated)
            }
        }
        builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun deleteWorkout(workout: Workout) {
        lifecycleScope.launch {
            database.workoutDao().deleteWorkout(workout)
            Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}