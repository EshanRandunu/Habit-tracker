package com.example.mytracker.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mytracker.utils.NotificationHelper

class HydrationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationHelper(context).sendHydrationReminder()
    }
}