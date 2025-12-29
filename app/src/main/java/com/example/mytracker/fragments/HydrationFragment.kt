package com.example.mytracker.fragments

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CompoundButton
import android.widget.Switch
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mytracker.R
import com.example.mytracker.receivers.HydrationReminderReceiver
import com.example.mytracker.utils.SharedPreferencesHelper
import java.util.Calendar
import kotlin.apply
import kotlin.jvm.java

class HydrationFragment : Fragment() {
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private lateinit var reminderSwitch: Switch
    private lateinit var intervalTextView: TextView
    private lateinit var decreaseIntervalButton: Button
    private lateinit var increaseIntervalButton: Button
    private lateinit var sharedPreferencesHelper: SharedPreferencesHelper
    private var reminderInterval: Long = 3600000 // 1 hour in milliseconds

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_hydration, container, false)

        sharedPreferencesHelper = SharedPreferencesHelper(requireContext())

        initViews(view)
        loadSettings()

        return view
    }

    private fun initViews(view: View) {
        reminderSwitch = view.findViewById(R.id.reminderSwitch)
        intervalTextView = view.findViewById(R.id.intervalTextView)
        decreaseIntervalButton = view.findViewById(R.id.decreaseIntervalButton)
        increaseIntervalButton = view.findViewById(R.id.increaseIntervalButton)

        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                startHydrationReminders()
            } else {
                stopHydrationReminders()
            }
            saveSettings()
        }

        decreaseIntervalButton.setOnClickListener {
            if (reminderInterval > 1800000) { // Minimum 30 minutes
                reminderInterval -= 1800000 // Decrease by 30 minutes
                updateIntervalText()
                if (reminderSwitch.isChecked) {
                    restartHydrationReminders()
                }
                saveSettings()
            }
        }

        increaseIntervalButton.setOnClickListener {
            if (reminderInterval < 21600000) { // Maximum 6 hours
                reminderInterval += 1800000 // Increase by 30 minutes
                updateIntervalText()
                if (reminderSwitch.isChecked) {
                    restartHydrationReminders()
                }
                saveSettings()
            }
        }
    }

    private fun loadSettings() {
        reminderInterval = sharedPreferencesHelper.getHydrationReminderInterval()
        reminderSwitch.isChecked = sharedPreferencesHelper.getHydrationReminderEnabled()
        updateIntervalText()
    }

    private fun saveSettings() {
        sharedPreferencesHelper.setHydrationReminder(
            reminderSwitch.isChecked,
            reminderInterval
        )
    }

    private fun updateIntervalText() {
        val hours = (reminderInterval / 3600000).toInt()
        val minutes = ((reminderInterval % 3600000) / 60000).toInt()

        intervalTextView.text = if (hours > 0) {
            if (minutes > 0) {
                "$hours hr $minutes min"
            } else {
                "$hours hr"
            }
        } else {
            "$minutes min"
        }
    }

    private fun startHydrationReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            add(Calendar.MILLISECOND, reminderInterval.toInt())
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            reminderInterval,
            pendingIntent
        )
    }

    private fun stopHydrationReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), HydrationReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }

    private fun restartHydrationReminders() {
        stopHydrationReminders()
        startHydrationReminders()
    }
}