package com.example.gymfit

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.gymfit.databinding.ItemClassBinding

// Simple data class for the class info
data class GymClass(val name: String, val details: String)

class ClassesAdapter(
    private val classes: List<GymClass>,
    private val onBookClick: (GymClass) -> Unit
) : RecyclerView.Adapter<ClassesAdapter.ClassViewHolder>() {

    inner class ClassViewHolder(val binding: ItemClassBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val binding = ItemClassBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ClassViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        val gymClass = classes[position]
        holder.binding.tvClassName.text = gymClass.name
        holder.binding.tvClassDetails.text = gymClass.details

        holder.binding.btnBook.setOnClickListener {
            onBookClick(gymClass)

            // Visually update the button to show it's booked
            holder.binding.btnBook.text = "Booked"
            holder.binding.btnBook.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#334A18"))
            holder.binding.btnBook.setTextColor(android.graphics.Color.parseColor("#B4F03A"))
            holder.binding.btnBook.isEnabled = false
        }
    }

    override fun getItemCount() = classes.size
}