package com.example.mytracker.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.mytracker.MainActivity
import com.example.mytracker.R

class NotificationHelper(private val context: Context) {

    private val channelId = "hydration_reminder_channel"
    private val channelName = "Hydration Reminders"
    private val hydrationNotificationId = 1
    private val enabledNotificationId = 2 //ID for the confirmation notification

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        // Required for Android 8.0+ (Oreo)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = "Reminders to drink water regularly"
                // Enable sound for the channel
                setSound(Uri.parse("android.resource://" + context.packageName + "/" + R.raw.notification_sound), null)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Sends the recurring hydration reminder.
     */
    fun sendHydrationReminder() {
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.waterdrop)
            .setContentTitle("Time to Hydrate! ")
            .setContentText("Don't forget to drink some water.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setSound(Uri.parse("android.resource://" + context.packageName + "/" + R.raw.notification_sound))
            .build()

        notificationManager.notify(hydrationNotificationId, notification)
    }

    /**
     * Sends a one-time notification to confirm that reminders have been enabled.
     */
    fun sendNotificationEnabledNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.waterdrop) // Ensure this drawable exists
            .setContentTitle("Reminders are now ON!")
            .setContentText("Great! We'll help you stay hydrated.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setSound(Uri.parse("android.resource://" + context.packageName + "/" + R.raw.notification_sound))
            .build()

        notificationManager.notify(enabledNotificationId, notification)
    }
}
