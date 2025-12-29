package com.example.mytracker.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mytracker.R
import com.example.mytracker.adapters.MoodAdapter
import com.example.mytracker.models.MoodEntry
import com.example.mytracker.utils.SharedPreferencesHelper

class MoodFragment : Fragment() {

    private lateinit var moodRecyclerView: RecyclerView
    private lateinit var moodAdapter: MoodAdapter
    private lateinit var addMoodButton: Button
    private lateinit var addMoodEmptyButton: Button
    private lateinit var emptyStateView: View
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private lateinit var totalEntriesCount: TextView
    private lateinit var mostCommonMood: TextView
    private lateinit var averageMood: TextView

    private var moodEntries = mutableListOf<MoodEntry>()

    // Map for emoji → score
    private val moodScores = mapOf(
        "😊" to 5.0,
        "😐" to 3.0,
        "😔" to 2.0,
        "😠" to 1.0,
        "😴" to 4.0
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mood, container, false)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        moodEntries = sharedPreferencesHelper.getMoodEntries().toMutableList()

        initViews(view)
        setupRecyclerView()
        updateStatistics()
        checkEmptyState()

        return view
    }

    private fun initViews(view: View) {
        moodRecyclerView = view.findViewById(R.id.moodRecyclerView)
        addMoodButton = view.findViewById(R.id.addMoodButton)
        addMoodEmptyButton = view.findViewById(R.id.addMoodEmptyButton)
        emptyStateView = view.findViewById(R.id.emptyStateView)
        totalEntriesCount = view.findViewById(R.id.totalEntriesCount)
        mostCommonMood = view.findViewById(R.id.mostCommonMood)
        averageMood = view.findViewById(R.id.averageMood)

        addMoodButton.setOnClickListener { showAddMoodDialog() }
        addMoodEmptyButton.setOnClickListener { showAddMoodDialog() }
    }

    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(
            moodEntries,
            onEditClicked = { moodEntry -> showEditMoodDialog(moodEntry) },
            onDeleteClicked = { moodEntry -> showDeleteConfirmationDialog(moodEntry) }
        )
        moodRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        moodRecyclerView.adapter = moodAdapter
    }

    private fun showAddMoodDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_mood, null)
        val moodRadioGroup = dialogView.findViewById<RadioGroup>(R.id.moodRadioGroup)
        val noteEditText = dialogView.findViewById<EditText>(R.id.moodNoteEditText)

        moodRadioGroup.check(R.id.radioNeutral)

        AlertDialog.Builder(requireContext())
            .setTitle("How are you feeling?")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val selectedEmoji = when (moodRadioGroup.checkedRadioButtonId) {
                    R.id.radioHappy -> "😊"
                    R.id.radioNeutral -> "😐"
                    R.id.radioSad -> "😔"
                    R.id.radioAngry -> "😠"
                    R.id.radioTired -> "😴"
                    else -> "😐"
                }

                val note = noteEditText.text.toString()
                val newMoodEntry = MoodEntry(
                    id = System.currentTimeMillis(), // Safe ID
                    moodEmoji = selectedEmoji,
                    note = if (note.isNotEmpty()) note else "No notes"
                )

                moodEntries.add(0, newMoodEntry)
                saveMoodEntries()
                moodAdapter.updateMoodEntries(moodEntries)
                updateStatistics()
                checkEmptyState()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditMoodDialog(moodEntry: MoodEntry) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_mood, null)
        val moodRadioGroup = dialogView.findViewById<RadioGroup>(R.id.moodRadioGroup)
        val noteEditText = dialogView.findViewById<EditText>(R.id.moodNoteEditText)

        // Set current mood selection
        when (moodEntry.moodEmoji) {
            "😊" -> moodRadioGroup.check(R.id.radioHappy)
            "😐" -> moodRadioGroup.check(R.id.radioNeutral)
            "😔" -> moodRadioGroup.check(R.id.radioSad)
            "😠" -> moodRadioGroup.check(R.id.radioAngry)
            "😴" -> moodRadioGroup.check(R.id.radioTired)
        }

        noteEditText.setText(moodEntry.note)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Mood Entry")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val selectedEmoji = when (moodRadioGroup.checkedRadioButtonId) {
                    R.id.radioHappy -> "😊"
                    R.id.radioNeutral -> "😐"
                    R.id.radioSad -> "😔"
                    R.id.radioAngry -> "😠"
                    R.id.radioTired -> "😴"
                    else -> "😐"
                }

                val note = noteEditText.text.toString()

                moodEntry.moodEmoji = selectedEmoji
                moodEntry.note = if (note.isNotEmpty()) note else "No notes"

                saveMoodEntries()
                moodAdapter.updateMoodEntry(moodEntry)
                updateStatistics()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog(moodEntry: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                moodEntries.remove(moodEntry)
                saveMoodEntries()
                moodAdapter.removeMoodEntry(moodEntry)
                updateStatistics()
                checkEmptyState()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveMoodEntries() {
        sharedPreferencesHelper.saveMoodEntries(moodEntries)
    }

    private fun updateStatistics() {
        totalEntriesCount.text = moodEntries.size.toString()

        val moodCounts = moodEntries.groupingBy { it.moodEmoji }.eachCount()
        mostCommonMood.text = moodCounts.maxByOrNull { it.value }?.key ?: "😐"

        val averageScore = if (moodEntries.isNotEmpty()) {
            String.format("%.1f", moodEntries.map { moodScores[it.moodEmoji] ?: 3.0 }.average())
        } else "0.0"

        averageMood.text = averageScore
    }

    private fun checkEmptyState() {
        if (moodEntries.isEmpty()) {
            emptyStateView.visibility = View.VISIBLE
            moodRecyclerView.visibility = View.GONE
        } else {
            emptyStateView.visibility = View.GONE
            moodRecyclerView.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        moodEntries = sharedPreferencesHelper.getMoodEntries().toMutableList()
        moodAdapter.updateMoodEntries(moodEntries)
        updateStatistics()
        checkEmptyState()
    }
}
