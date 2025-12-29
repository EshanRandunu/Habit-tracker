package com.example.mytracker.fragments

import android.app.AlertDialog
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mytracker.R
import com.example.mytracker.adapters.HabitsAdapter
import com.example.mytracker.models.Habit
import com.example.mytracker.utils.SharedPreferencesHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Date
import kotlin.collections.count
import kotlin.collections.toMutableList
import kotlin.text.indexOf
import kotlin.text.isNotEmpty

class HabitsFragment : Fragment() {
    private lateinit var habitsRecyclerView: RecyclerView
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var addHabitFab: FloatingActionButton
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var completionText: TextView
    private lateinit var emptyStateView: View
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private var habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habits, container, false)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        habits = sharedPreferencesHelper.getHabits().toMutableList()

        initViews(view)
        setupRecyclerView()
        updateProgress()
        checkEmptyState()

        return view
    }

    private fun initViews(view: View) {
        habitsRecyclerView = view.findViewById(R.id.habitsRecyclerView)
        addHabitFab = view.findViewById(R.id.addHabitFab)
        progressBar = view.findViewById(R.id.progressBar)
        progressText = view.findViewById(R.id.progressText)
        completionText = view.findViewById(R.id.completionText)
        emptyStateView = view.findViewById(R.id.emptyStateView)

        val addHabitButton: Button = view.findViewById(R.id.addHabitButton)

        addHabitFab.setOnClickListener {
            showAddHabitDialog()
        }

        addHabitButton.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter(
            habits,
            onHabitChecked = { habit, isChecked ->
                habit.completed = isChecked
                saveHabits()
                updateProgress()
            },
            onHabitDeleted = { habit ->
                habits.remove(habit)
                saveHabits()
                habitsAdapter.updateHabits(habits)
                updateProgress()
                checkEmptyState()
            },
            onHabitEdited = { habit ->
                showEditHabitDialog(habit)
            }
        )

        habitsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        habitsRecyclerView.adapter = habitsAdapter
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_habit, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.habitTitleEditText)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.habitDescriptionEditText)

        AlertDialog.Builder(requireContext())
            .setTitle("Add New Habit")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = titleEditText.text.toString()
                val description = descriptionEditText.text.toString()
                if (title.isNotEmpty()) {
                    val newHabit = Habit(
                        id = Date().time.toInt(),
                        title = title,
                        description = description
                    )
                    habits.add(newHabit)
                    saveHabits()
                    habitsAdapter.updateHabits(habits)
                    updateProgress()
                    checkEmptyState()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_edit_habit, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.habitTitleEditText)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.habitDescriptionEditText)

        titleEditText.setText(habit.title)
        descriptionEditText.setText(habit.description)

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Habit")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                habit.title = titleEditText.text.toString()
                habit.description = descriptionEditText.text.toString()
                saveHabits()
                habitsAdapter.updateHabits(habits)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveHabits() {
        sharedPreferencesHelper.saveHabits(habits)
    }

    private fun updateProgress() {
        val totalHabits = habits.size
        val completedHabits = habits.count { it.completed }
        val progress = if (totalHabits > 0) (completedHabits * 100 / totalHabits) else 0

        progressBar.progress = progress

        // Create styled text for progress
        val progressTextStr = "$progress% Complete"
        val spannableString = SpannableString(progressTextStr)

        // Make the percentage bold and colored
        val percentageIndex = progressTextStr.indexOf("%")
        spannableString.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(requireContext(), R.color.primary)),
            0, percentageIndex + 1, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            StyleSpan(Typeface.BOLD),
            0, percentageIndex + 1, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            RelativeSizeSpan(1.2f),
            0, percentageIndex + 1, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        progressText.text = spannableString

        // Update completion text
        val completionTextStr = "$completedHabits/$totalHabits habits completed"
        val completionSpannable = SpannableString(completionTextStr)

        // Make the numbers bold
        val slashIndex = completionTextStr.indexOf("/")
        completionSpannable.setSpan(
            StyleSpan(Typeface.BOLD),
            0, slashIndex, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        completionSpannable.setSpan(
            StyleSpan(Typeface.BOLD),
            slashIndex + 1, completionTextStr.length, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        completionText.text = completionSpannable
    }

    private fun checkEmptyState() {
        if (habits.isEmpty()) {
            emptyStateView.visibility = View.VISIBLE
            habitsRecyclerView.visibility = View.GONE
        } else {
            emptyStateView.visibility = View.GONE
            habitsRecyclerView.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when fragment is resumed
        habits = sharedPreferencesHelper.getHabits().toMutableList()
        habitsAdapter.updateHabits(habits)
        updateProgress()
        checkEmptyState()
    }
}