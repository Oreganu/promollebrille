package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.BacSnapshot
import com.example.data.UserProfile

/**
 * Schedules battery-friendly local notifications (setAndAllowWhileIdle, no exact-alarm special permission)
 * whenever the user's calculated curve drops under 0.5‰ or reaches 0.0‰.
 */
class BacAlertScheduler(private val context: Context) {

    private val alarmManager: AlarmManager?
        get() = context.getSystemService(AlarmManager::class.java)

    fun syncAlerts(snapshot: BacSnapshot, profile: UserProfile) {
        BacAlertReceiver.ensureNotificationChannel(context)
        val now = System.currentTimeMillis()

        val time05 = snapshot.fallsUnder05Millis
        if (profile.notifyAt05 && time05 != null && time05 > now + 30_000L) {
            schedule(BacAlertReceiver.TYPE_UNDER_05, BacAlertReceiver.NOTIFICATION_ID_05, time05)
        } else {
            cancel(BacAlertReceiver.TYPE_UNDER_05, BacAlertReceiver.NOTIFICATION_ID_05)
        }

        val time00 = snapshot.reaches00Millis
        if (profile.notifyAt00 && time00 != null && time00 > now + 30_000L) {
            schedule(BacAlertReceiver.TYPE_ZERO_00, BacAlertReceiver.NOTIFICATION_ID_00, time00)
        } else {
            cancel(BacAlertReceiver.TYPE_ZERO_00, BacAlertReceiver.NOTIFICATION_ID_00)
        }
    }

    fun cancelAll() {
        cancel(BacAlertReceiver.TYPE_UNDER_05, BacAlertReceiver.NOTIFICATION_ID_05)
        cancel(BacAlertReceiver.TYPE_ZERO_00, BacAlertReceiver.NOTIFICATION_ID_00)
    }

    private fun schedule(type: String, requestCode: Int, triggerAtMillis: Long) {
        val intent = Intent(context, BacAlertReceiver::class.java).apply {
            putExtra(BacAlertReceiver.EXTRA_ALERT_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager?.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    private fun cancel(type: String, requestCode: Int) {
        val intent = Intent(context, BacAlertReceiver::class.java).apply {
            putExtra(BacAlertReceiver.EXTRA_ALERT_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager?.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}
