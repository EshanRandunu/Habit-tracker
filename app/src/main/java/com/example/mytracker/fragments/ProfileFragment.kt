package com.example.mytracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mytracker.R
import com.example.mytracker.models.UserProfile
import com.example.mytracker.utils.SharedPreferencesHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.collections.average
import kotlin.collections.count
import kotlin.collections.firstOrNull
import kotlin.collections.isNotEmpty
import kotlin.collections.map
import kotlin.let
import kotlin.run
import kotlin.text.format

class ProfileFragment : Fragment() {
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    // TextViews for displaying data
    private lateinit var userName: TextView
    private lateinit var userEmail: TextView
    private lateinit var todayHabitsCompleted: TextView
    private lateinit var todayWaterIntake: TextView
    private lateinit var todayMood: TextView
    private lateinit var totalHabitsCount: TextView
    private lateinit var totalMoodEntries: TextView
    private lateinit var completionRate: TextView
    private lateinit var weeklyConsistency: TextView
    private lateinit var weeklyMoodAverage: TextView
    private lateinit var consistencyProgressBar: ProgressBar
    private lateinit var moodProgressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())
        initViews(view)
        loadUserData()

        return view
    }

    private fun initViews(view: View) {
        userName = view.findViewById(R.id.userName)
        userEmail = view.findViewById(R.id.userEmail)
        todayHabitsCompleted = view.findViewById(R.id.todayHabitsCompleted)
        todayWaterIntake = view.findViewById(R.id.todayWaterIntake)
        todayMood = view.findViewById(R.id.todayMood)
        totalHabitsCount = view.findViewById(R.id.totalHabitsCount)
        totalMoodEntries = view.findViewById(R.id.totalMoodEntries)
        completionRate = view.findViewById(R.id.completionRate)

        weeklyConsistency = view.findViewById(R.id.weeklyConsistency)
        weeklyMoodAverage = view.findViewById(R.id.weeklyMoodAverage)
        consistencyProgressBar = view.findViewById(R.id.consistencyProgressBar)
        moodProgressBar = view.findViewById(R.id.moodProgressBar)
    }

    private fun loadUserData() {
        // Load user profile
        val userProfile = sharedPreferencesHelper.getUserProfile()
        userProfile?.let {
            userName.text = it.name
            userEmail.text = it.email
        } ?: run {
            userName.text = "Guest User"
            userEmail.text = "Set up your profile"
        }

        // Load habits data
        val habits = sharedPreferencesHelper.getHabits()
        val totalHabits = habits.size
        val completedToday = habits.count { habit ->
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            habit.completed // Simple check for demo - in real app, check by date
        }

        totalHabitsCount.text = totalHabits.toString()
        todayHabitsCompleted.text = "$completedToday/$totalHabits"

        // Calculate completion rate
        val completionPercentage = if (totalHabits > 0) (completedToday * 100) / totalHabits else 0
        completionRate.text = "$completionPercentage%"
        consistencyProgressBar.progress = completionPercentage

        // Load mood data
        val moodEntries = sharedPreferencesHelper.getMoodEntries()
        totalMoodEntries.text = moodEntries.size.toString()

        // Get today's mood if available
        val todayMoodEntry = moodEntries.firstOrNull()
        todayMood.text = todayMoodEntry?.moodEmoji ?: "😐"

        // Calculate weekly mood average (simplified)
        val moodAverage = if (moodEntries.isNotEmpty()) {
            val moodValues = moodEntries.map { entry ->
                when (entry.moodEmoji) {
                    "😊" -> 5.0
                    "😐" -> 3.0
                    "😔" -> 2.0
                    "😠" -> 1.0
                    "😴" -> 4.0
                    else -> 3.0
                }
            }
            moodValues.average()
        } else 0.0

        weeklyMoodAverage.text = "%.1f/5".format(moodAverage)
        moodProgressBar.progress = (moodAverage * 20).toInt() // Convert to percentage

        // Load water intake
        val waterIntake = sharedPreferencesHelper.sharedPreferences.getInt("daily_water_intake", 0)
        val waterGoal = userProfile?.dailyWaterGoal ?: 2000
        val waterInLiters = waterIntake * 0.25 // Assuming 250ml per glass
        val goalInLiters = waterGoal / 1000.0

        todayWaterIntake.text = "%.1fL/%.1fL".format(waterInLiters, goalInLiters)


        // Weekly consistency
        weeklyConsistency.text = "$completionPercentage%"
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when fragment is resumed
        loadUserData()
    }
}