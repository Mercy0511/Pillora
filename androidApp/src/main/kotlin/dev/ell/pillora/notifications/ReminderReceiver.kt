package dev.ell.pillora.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dev.ell.pillora.MainActivity
import dev.ell.pillora.R
import dev.ell.pillora.preferences.PilloraPreferences

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "pillora_medicine_reminders"

        const val EXTRA_MEDICINE_ID = "medicine_id"
        const val EXTRA_MEDICINE_NAME = "medicine_name"
        const val EXTRA_MEDICINE_DOSAGE = "medicine_dosage"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (!PilloraPreferences.isRemindersEnabled(context)) {
            Log.d("PilloraReminder", "Reminders master switch is disabled")
            return
        }

        val medicineId = intent.getIntExtra(EXTRA_MEDICINE_ID, -1)
        val medicineName = intent.getStringExtra(EXTRA_MEDICINE_NAME) ?: "Your medicine"
        val dosage = intent.getStringExtra(EXTRA_MEDICINE_DOSAGE) ?: ""

        if (medicineId <= 0) {
            Log.e("PilloraReminder", "Invalid medicine ID")
            return
        }

        val soundEnabled = PilloraPreferences.isSoundEnabled(context)
        val vibrationEnabled = PilloraPreferences.isVibrationEnabled(context)
        val soundUri = PilloraPreferences.getSelectedSoundUri(context)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            CHANNEL_ID,
            "Medicine Reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Pillora medicine reminder notifications"
            enableVibration(vibrationEnabled)
            if (vibrationEnabled) {
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }
            if (soundEnabled && soundUri != null) {
                setSound(
                    soundUri,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
            } else {
                setSound(null, null)
            }
        }

        manager.createNotificationChannel(channel)

        if (
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) &&
            (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED)
        ) {
            Log.d("PilloraReminder", "Notification permission not granted")
            return
        }

        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            Log.d("PilloraReminder", "Notifications are disabled in system settings")
            return
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            medicineId,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val message = if (dosage.isNotBlank()) {
            "It's time to take $medicineName. Dosage: $dosage"
        } else {
            "It's time to take $medicineName."
        }

        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Medicine Reminder")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)

        if (soundEnabled && soundUri != null) {
            notificationBuilder.setSound(soundUri)
        } else {
            notificationBuilder.setSound(null)
        }

        if (vibrationEnabled) {
            notificationBuilder.setVibrate(longArrayOf(0, 500, 200, 500))
        } else {
            notificationBuilder.setVibrate(longArrayOf(0))
        }

        try {
            NotificationManagerCompat.from(context)
                .notify(medicineId, notificationBuilder.build())
        } catch (e: SecurityException) {
            Log.e("PilloraReminder", "Unable to show notification", e)
        }
    }
}
