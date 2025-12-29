package com.example.mytracker.models

data class UserProfile(
    val name: String,
    val email: String,
    val age: Int,
    val weight: Double, // in kg
    val height: Double, // in cm
    val dailyWaterGoal: Int, // in ml
    val wakeUpTime: String,
    val sleepTime: String,
    val profileImageUri: String? = null
)