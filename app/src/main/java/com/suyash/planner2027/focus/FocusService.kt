package com.suyash.planner2027.focus

import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.suyash.planner2027.R
import com.suyash.planner2027.notif.CHANNEL_ID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Foreground service: watches usage and covers an app once its daily budget (or the shared cap) is hit. */
class FocusService : Service() {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var started = false

    // pkg -> budget minutes
    @Volatile private var limits: Map<String, Int> = emptyMap()
    @Volatile private var capMinutes: Int = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.getStringArrayListExtra(EXTRA_LIMITS)?.let { list ->
            limits = list.mapNotNull { entry ->
                val parts = entry.split("=")
                val m = parts.getOrNull(1)?.toIntOrNull()
                if (parts.size == 2 && m != null && m > 0) parts[0] to m else null
            }.toMap()
        }
        intent?.let { capMinutes = it.getIntExtra(EXTRA_CAP, capMinutes) }

        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("App limits on")
            .setContentText("Watching your daily limits")
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notif)
        }

        if (!started) { started = true; scope.launch { loop() } }
        return START_STICKY
    }

    private suspend fun loop() {
        val usm = getSystemService(UsageStatsManager::class.java)
        while (scope.isActive) {
            try {
                val pkg = foregroundApp(usm)
                if (pkg != null && pkg != packageName && limits.containsKey(pkg)) {
                    val usage = FocusManager.todayUsageMs(this)
                    val usedThis = usage[pkg] ?: 0L
                    val overApp = usedThis >= limits[pkg]!! * 60_000L
                    val usedTotal = limits.keys.sumOf { usage[it] ?: 0L }
                    val overTotal = capMinutes > 0 && usedTotal >= capMinutes * 60_000L
                    if (overApp || overTotal) {
                        val reason = if (overApp) "Daily limit reached" else "Screen-time cap reached"
                        startActivity(
                            Intent(this, BlockActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                .putExtra(BlockActivity.EXTRA_PKG, pkg)
                                .putExtra(BlockActivity.EXTRA_REASON, reason)
                        )
                    }
                }
            } catch (_: Throwable) { /* keep watching */ }
            delay(2500)
        }
    }

    private fun foregroundApp(usm: UsageStatsManager?): String? {
        usm ?: return null
        val end = System.currentTimeMillis()
        val events = usm.queryEvents(end - 10_000, end)
        val e = UsageEvents.Event()
        var pkg: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            if (e.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) pkg = e.packageName
        }
        return pkg
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_LIMITS = "limits"
        const val EXTRA_CAP = "cap"
        private const val NOTIF_ID = 4201
    }
}
