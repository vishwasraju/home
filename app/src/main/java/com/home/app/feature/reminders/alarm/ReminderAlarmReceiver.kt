package com.home.app.feature.reminders.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.home.app.MainActivity
import com.home.app.R

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra("EXTRA_REMINDER_ID") ?: return
        val title = intent.getStringExtra("EXTRA_REMINDER_TITLE") ?: "Reminder Alert!"
        val playSound = intent.getBooleanExtra("EXTRA_REMINDER_SOUND", true)

        showNotification(context, reminderId, title, playSound)

        if (playSound) {
            playLongAlarmSound(context)
        }
    }

    private fun showNotification(
        context: Context,
        reminderId: String,
        title: String,
        playSound: Boolean
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "reminders_long_alarm_channel_v2"

        // Use Alarm tone (longer sound) instead of short notification tone
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // Long vibration pattern: 1s vibrate, 0.5s pause, 1s vibrate, 0.5s pause, 1s vibrate (3 seconds total)
        val vibrationPattern = longArrayOf(0, 1000, 500, 1000, 500, 1000)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()

            val channel = NotificationChannel(
                channelId,
                "Reminders Long Alarm Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = "Channel for high priority long alarm reminders"
                enableVibration(true)
                this.vibrationPattern = vibrationPattern
                if (playSound) {
                    setSound(soundUri, audioAttributes)
                } else {
                    setSound(null, null)
                }
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            reminderId.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("🔔 $title")
            .setContentText("Scheduled Reminder Time Arrived!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setVibrate(vibrationPattern)
            .setContentIntent(pendingIntent)

        if (playSound) {
            builder.setSound(soundUri)
        }

        notificationManager.notify(reminderId.hashCode(), builder.build())
    }

    /**
     * Plays a long alarm sound for 3.5 seconds to guarantee an audible, sustained alert sound.
     */
    private fun playLongAlarmSound(context: Context) {
        try {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val ringtone: Ringtone? = RingtoneManager.getRingtone(context.applicationContext, alarmUri)
            if (ringtone != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ringtone.isLooping = false
                }
                ringtone.play()

                // Stop the ringtone sound after 3.5 seconds (at least 2+ seconds duration)
                Handler(Looper.getMainLooper()).postDelayed({
                    try {
                        if (ringtone.isPlaying) {
                            ringtone.stop()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, 3500)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
