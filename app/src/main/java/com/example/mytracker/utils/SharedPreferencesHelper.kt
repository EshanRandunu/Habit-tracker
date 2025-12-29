package com.example.mytracker.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.mytracker.models.Habit
import com.example.mytracker.models.MoodEntry
import com.example.mytracker.models.UserProfile
import com.google.gson.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type

class SharedPreferencesHelper(context: Context) {
    val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("mytrackerPrefs", Context.MODE_PRIVATE)

    private val gson = Gson()

    // Save habits list
    fun saveHabits(habits: List<Habit>) {
        val json = gson.toJson(habits)
        sharedPreferences.edit().putString("habits", json).apply()
    }

    // Get habits list
    fun getHabits(): List<Habit> {
        val json = sharedPreferences.getString("habits", null)
        val type: Type = object : TypeToken<List<Habit>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    // Save mood entries
    fun saveMoodEntries(moodEntries: List<MoodEntry>) {
        val json = gson.toJson(moodEntries)
        sharedPreferences.edit().putString("mood_entries", json).apply()
    }

    // Get mood entries
    fun getMoodEntries(): List<MoodEntry> {
        val json = sharedPreferences.getString("mood_entries", null)
        val type: Type = object : TypeToken<List<MoodEntry>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    // Save hydration reminder settings
    fun setHydrationReminder(enabled: Boolean, interval: Long) {
        sharedPreferences.edit()
            .putBoolean("hydration_reminder_enabled", enabled)
            .putLong("hydration_reminder_interval", interval)
            .apply()
    }

    // Get hydration reminder settings
    fun getHydrationReminderEnabled(): Boolean {
        return sharedPreferences.getBoolean("hydration_reminder_enabled", false)
    }

    fun getHydrationReminderInterval(): Long {
        return sharedPreferences.getLong("hydration_reminder_interval", 3600000) // 1 hour default
    }

    // Save user profile
    fun saveUserProfile(userProfile: UserProfile) {
        val json = gson.toJson(userProfile)
        sharedPreferences.edit().putString("user_profile", json).apply()
    }

    // Get user profile
    fun getUserProfile(): UserProfile? {
        val json = sharedPreferences.getString("user_profile", null)
        return if (json != null) {
            gson.fromJson(json, UserProfile::class.java)
        } else {
            null
        }
    }

    // Save user's daily water intake
    fun saveDailyWaterIntake(date: String, intake: Int) {
        val key = "water_intake_$date"
        sharedPreferences.edit().putInt(key, intake).apply()
    }

    // Get user's daily water intake
    fun getDailyWaterIntake(date: String): Int {
        val key = "water_intake_$date"
        return sharedPreferences.getInt(key, 0)
    }

}