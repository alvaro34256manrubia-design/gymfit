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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.gymfit.databinding.FragmentWorkoutsBinding
import kotlinx.coroutines.launch

class WorkoutsFragment : Fragment() {

    private var _binding: FragmentWorkoutsBinding? = null
    private val binding get() = _binding!!

    private val repository = WorkoutRepository()
    private lateinit var adapter: WorkoutAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentWorkoutsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = WorkoutAdapter(
            emptyList(),
            onEditClick = { workout -> showEditDialog(workout) },
        ) { workout -> deleteWorkout(workout) }
        binding.rvWorkouts.adapter = adapter

        // Escuchar cambios en Firestore (Read). Ligado a la vista para no tocar un binding nulo.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                repository.getAll().collect { workoutList ->
                    adapter.updateList(workoutList)
                    binding.tvSubtitle.text =
                        getString(R.string.routines_saved_count, workoutList.size)
                }
            }
        }

        binding.btnAddWorkout.setOnClickListener { showAddDialog() }
    }

    private fun showAddDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(getString(R.string.new_workout))

        val inputLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }
        val etName = EditText(requireContext()).apply {
            hint = getString(R.string.workout_name_hint)
        }
        val etDetails = EditText(requireContext()).apply {
            hint = getString(R.string.workout_details_hint)
        }
        inputLayout.addView(etName)
        inputLayout.addView(etDetails)
        builder.setView(inputLayout)

        builder.setPositiveButton(getString(R.string.save)) { _, _ ->
            val name = etName.text.toString().trim()
            val details = etDetails.text.toString().trim()
            if (name.isNotEmpty()) {
                repository.insert(Workout(name = name, details = details))
            }
        }
        builder.setNegativeButton(getString(R.string.cancel), null)
        builder.show()
    }

    private fun showEditDialog(workout: Workout) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(getString(R.string.edit_workout))

        val inputLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }
        val etName = EditText(requireContext()).apply { setText(workout.name) }
        val etDetails = EditText(requireContext()).apply { setText(workout.details) }
        inputLayout.addView(etName)
        inputLayout.addView(etDetails)
        builder.setView(inputLayout)

        builder.setPositiveButton(getString(R.string.update)) { _, _ ->
            repository.update(
                workout.copy(name = etName.text.toString(), details = etDetails.text.toString())
            )
        }
        builder.setNegativeButton(getString(R.string.cancel), null)
        builder.show()
    }

    private fun deleteWorkout(workout: Workout) {
        repository.delete(workout)
        Toast.makeText(requireContext(), getString(R.string.deleted), Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
