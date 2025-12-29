package com.example.mytracker.models

import java.util.Date

data class MoodEntry(
    val id: Long,              // Changed from Int to Long
    var moodEmoji: String,
    var note: String,
    val date: Date = Date()
)
