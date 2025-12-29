package com.example.mytracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mytracker.R
import com.example.mytracker.models.Habit

class HabitsAdapter(
    private var habits: List<Habit>,
    private val onHabitChecked: (Habit, Boolean) -> Unit,
    private val onHabitDeleted: (Habit) -> Unit,
    private val onHabitEdited: (Habit) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleTextView: TextView = itemView.findViewById(R.id.habitTitle)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.habitDescription)
        private val checkBox: CheckBox = itemView.findViewById(R.id.habitCheckBox)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteButton)
        private val editButton: ImageButton = itemView.findViewById(R.id.editButton)

        fun bind(habit: Habit) {
            titleTextView.text = habit.title
            descriptionTextView.text = habit.description
            checkBox.isChecked = habit.completed

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                onHabitChecked(habit, isChecked)
            }

            deleteButton.setOnClickListener {
                onHabitDeleted(habit)
            }

            editButton.setOnClickListener {
                onHabitEdited(habit)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }
}