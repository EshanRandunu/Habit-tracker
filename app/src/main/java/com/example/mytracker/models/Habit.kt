package com.example.mytracker.models

import java.util.Date

data class Habit(
    val id: Int,
    var title: String,
    var description: String,
    var completed: Boolean = false,
    var createdAt: Date = Date()
)