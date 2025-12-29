package com.example.mytracker.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.mytracker.MainActivity
import com.example.mytracker.R
import com.example.mytracker.utils.SharedPreferencesHelper
import kotlin.jvm.java

class SplashActivity : AppCompatActivity() {
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        sharedPreferencesHelper = SharedPreferencesHelper(this)

        // Wait for 2 seconds then launch appropriate activity
        Handler(Looper.getMainLooper()).postDelayed({
            if (isFirstLaunch()) {
                // Show onboarding if first launch
                val intent = Intent(this, OnboardingActivity::class.java)
                startActivity(intent)
            } else {
                // Go directly to main activity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
            finish()
        }, 2000)
    }

    private fun isFirstLaunch(): Boolean {
        val isFirstLaunch = sharedPreferencesHelper.sharedPreferences.getBoolean("is_first_launch", true)
        if (isFirstLaunch) {
            sharedPreferencesHelper.sharedPreferences.edit().putBoolean("is_first_launch", false).apply()
            return true
        }
        return false
    }
}