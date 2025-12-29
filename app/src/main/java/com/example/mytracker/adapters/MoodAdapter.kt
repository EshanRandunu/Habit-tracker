package com.example.mytracker.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mytracker.R
import com.example.mytracker.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.Locale

class MoodAdapter(
    private var moodEntries: MutableList<MoodEntry>,
    private val onEditClicked: (MoodEntry) -> Unit,
    private val onDeleteClicked: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val moodEmoji: TextView = itemView.findViewById(R.id.moodEmoji)
        private val moodNote: TextView = itemView.findViewById(R.id.moodNote)
        private val moodDate: TextView = itemView.findViewById(R.id.moodDate)
        private val editButton: ImageButton = itemView.findViewById(R.id.editMoodButton)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.deleteMoodButton)

        fun bind(moodEntry: MoodEntry) {
            moodEmoji.text = moodEntry.moodEmoji
            moodNote.text = moodEntry.note

            val dateFormat = SimpleDateFormat("MMM dd, yyyy - HH:mm", Locale.getDefault())
            moodDate.text = dateFormat.format(moodEntry.date)

            editButton.setOnClickListener { onEditClicked(moodEntry) }
            deleteButton.setOnClickListener { onDeleteClicked(moodEntry) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moodEntries[position])
    }

    override fun getItemCount(): Int = moodEntries.size

    // refresh the whole list
    fun updateMoodEntries(newMoodEntries: List<MoodEntry>) {
        moodEntries.clear()
        moodEntries.addAll(newMoodEntries)
        notifyDataSetChanged()
    }

    // update single mood
    fun updateMoodEntry(updated: MoodEntry) {
        val index = moodEntries.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            moodEntries[index] = updated
            notifyItemChanged(index)
        }
    }

    // remove single mood
    fun removeMoodEntry(deleted: MoodEntry) {
        val index = moodEntries.indexOfFirst { it.id == deleted.id }
        if (index != -1) {
            moodEntries.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}
