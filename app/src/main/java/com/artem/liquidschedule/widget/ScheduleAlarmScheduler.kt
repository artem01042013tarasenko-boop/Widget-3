package com.artem.liquidschedule.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object ScheduleAlarmScheduler {
    const val ACTION_MINUTE_TICK = "com.artem.liquidschedule.widget.ACTION_TICK"

    fun scheduleNextBell(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, ScheduleAlarmReceiver::class.java).apply {
                action = ACTION_MINUTE_TICK
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                1003,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val nowMs = System.currentTimeMillis()
            val nextMinuteMs = ((nowMs / 60_000L) + 1L) * 60_000L + 500L
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, nextMinuteMs, pendingIntent)
        } catch (_: Exception) {
        }
    }

    suspend fun refreshWidgets(context: Context) {
        try {
            ScheduleGlanceWidget().updateAll(context)
        } catch (_: Exception) {
        }
    }
}

class ScheduleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                ScheduleGlanceWidget().updateAll(context)
                ScheduleAlarmScheduler.scheduleNextBell(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
