package com.example.mytracker

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.example.mytracker.databinding.ActivityMainBinding
import com.example.mytracker.fragments.HabitsFragment
import com.example.mytracker.fragments.HydrationFragment
import com.example.mytracker.fragments.MoodFragment
import com.example.mytracker.fragments.ProfileFragment
import com.example.mytracker.utils.NotificationHelper

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    // Permission launcher for Android 13+
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // Permission granted → you can safely show notifications
            NotificationHelper(this).sendHydrationReminder()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Request notification permission for Android 13+
        requestNotificationPermissionIfNeeded()

        // ✅ Ensure notification channel is created early
        NotificationHelper(this) // Just initializing ensures the channel exists

        // ✅ Load default fragment (Habits)
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HabitsFragment())
                .commit()
        }

        setupBottomNavigation()
        binding.bottomNavigationView.selectedItemId = R.id.nav_habits
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits -> replaceFragment(HabitsFragment())
                R.id.nav_mood -> replaceFragment(MoodFragment())
                R.id.nav_hydration -> replaceFragment(HydrationFragment())
                R.id.nav_profile -> replaceFragment(ProfileFragment())
                else -> false
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                R.anim.slide_in_right,
                R.anim.slide_out_left,
                R.anim.slide_in_left,
                R.anim.slide_out_right
            )
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        if (binding.bottomNavigationView.selectedItemId == R.id.nav_habits) {
            finish()
        } else {
            binding.bottomNavigationView.selectedItemId = R.id.nav_habits 
        }
    }

    // 🔒 Request runtime permission for Android 13+ notifications
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
