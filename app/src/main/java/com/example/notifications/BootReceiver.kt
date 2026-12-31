package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.PegelApplication
import com.example.domain.BacCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Re-schedules pending 0.5‰ and 0.0‰ milestone alarms after a device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val app = context.applicationContext as? PegelApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = app.container.repository
                val profile = repo.userProfile.first()
                if (!profile.notifyAt05 && !profile.notifyAt00) return@launch

                val drinks = repo.allDrinks.first()
                if (drinks.isEmpty()) return@launch

                val now = System.currentTimeMillis()
                val snapshot = BacCalculator.calculateLiveSnapshot(drinks, profile, now)
                app.container.alertScheduler.syncAlerts(snapshot, profile)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
