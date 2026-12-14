package dev.ell.pillora.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.preferences.PilloraPreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object ReminderScheduler {

    fun scheduleReminder(
        context: Context,
        medicine: Medicine,
    ) {
        if (!PilloraPreferences.isRemindersEnabled(context)) {
            cancelReminder(context, medicine.id)
            return
        }

        val (hour, minute) = parseTime(medicine.reminderTime) ?: return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(
            context,
            ReminderReceiver::class.java,
        ).apply {
            putExtra(ReminderReceiver.EXTRA_MEDICINE_ID, medicine.id)
            putExtra(ReminderReceiver.EXTRA_MEDICINE_NAME, medicine.name)
            putExtra(ReminderReceiver.EXTRA_MEDICINE_DOSAGE, medicine.dosage)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicine.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            if (
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent,
                )
            }
        } catch (e: Exception) {
            Log.e("PilloraAlarm", "Fallback alarm scheduling due to permission restriction", e)
            try {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent,
                )
            } catch (ex: Exception) {
                Log.e("PilloraAlarm", "Unable to schedule alarm", ex)
            }
        }
    }

    fun scheduleSnooze(
        context: Context,
        medicineId: Int,
        medicineName: String,
        dosage: String,
        minutes: Int,
    ) {
        if (!PilloraPreferences.isRemindersEnabled(context)) return

        val snoozeTimeMillis = System.currentTimeMillis() + (minutes * 60 * 1000L)

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_MEDICINE_ID, medicineId)
            putExtra(ReminderReceiver.EXTRA_MEDICINE_NAME, "$medicineName (Snoozed)")
            putExtra(ReminderReceiver.EXTRA_MEDICINE_DOSAGE, dosage)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId + 10000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        try {
            if (
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    snoozeTimeMillis,
                    pendingIntent,
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    snoozeTimeMillis,
                    pendingIntent,
                )
            }
        } catch (e: Exception) {
            Log.e("PilloraAlarm", "Fallback snooze scheduling", e)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                snoozeTimeMillis,
                pendingIntent,
            )
        }
    }

    fun cancelReminder(
        context: Context,
        medicineId: Int,
    ) {
        val intent = Intent(
            context,
            ReminderReceiver::class.java,
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            medicineId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }

    fun cancelAllReminders(context: Context, medicines: List<Medicine>) {
        medicines.forEach {
            cancelReminder(context, it.id)
        }
    }

    private fun parseTime(value: String): Pair<Int, Int>? {
        return try {
            val format12 = SimpleDateFormat("hh:mm a", Locale.US)
            format12.isLenient = false
            val date12 = format12.parse(value.trim())
            if (date12 != null) {
                val cal = Calendar.getInstance().apply { time = date12 }
                return Pair(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
            }

            val format24 = SimpleDateFormat("HH:mm", Locale.US)
            format24.isLenient = false
            val date24 = format24.parse(value.trim())
            if (date24 != null) {
                val cal = Calendar.getInstance().apply { time = date24 }
                return Pair(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
            }
            null
        } catch (_: Exception) {
            null
        }
    }
}
