package ru.solux.schoolwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        ScheduleWidgetUpdater.refresh(context)
    }

    override fun onEnabled(context: Context) {
        ScheduleWidgetUpdater.refresh(context)
    }

    override fun onDisabled(context: Context) {
        ScheduleWidgetUpdater.cancel(context)
    }
}

object ScheduleWidgetUpdater {
    private const val REQUEST_CODE = 4107
    private const val ACTION_REFRESH = "ru.solux.schoolwidget.REFRESH"

    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val component = ComponentName(context, ScheduleWidgetProvider::class.java)
        val ids = manager.getAppWidgetIds(component)
        if (ids.isNotEmpty()) {
            val snapshot = ScheduleEngine.snapshot()
            ids.forEach { id -> manager.updateAppWidget(id, makeViews(context, snapshot)) }
            ScheduleLockScreenNotification.update(context, snapshot)
        } else {
            ScheduleLockScreenNotification.update(context, ScheduleEngine.snapshot())
        }
        scheduleNext(context)
    }

    private fun makeViews(context: Context, state: ScheduleSnapshot): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_schedule)
        views.setTextViewText(R.id.widget_day, "📅 ${state.dayName}")
        views.setTextViewText(R.id.widget_status, when (state.mode) {
            ScheduleMode.LESSON -> "● СЕЙЧАС"
            ScheduleMode.BREAK -> "☕ ПЕРЕМЕНА"
            ScheduleMode.BEFORE_SCHOOL -> "🌅 ДО УРОКОВ"
            ScheduleMode.FINISHED -> "✅ ГОТОВО"
            ScheduleMode.WEEKEND -> "😴 ВЫХОДНОЙ"
        })
        views.setTextViewText(R.id.widget_subject, state.headline)
        views.setTextViewText(R.id.widget_teacher, state.teacher)
        views.setTextViewText(R.id.widget_timer, state.timerText)
        views.setTextViewText(R.id.widget_next, state.nextText)
        views.setTextViewText(R.id.widget_progress_text, if (state.showProgress) "📊 ${state.progress}% урока" else "")
        views.setViewVisibility(R.id.widget_progress_text, if (state.showProgress) View.VISIBLE else View.GONE)

        val openIntent = Intent(context, MainActivity::class.java)
        val openPendingIntent = PendingIntent.getActivity(
            context, 4108, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)
        return views
    }

    fun scheduleNext(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, RefreshReceiver::class.java).setAction(ACTION_REFRESH)
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + 60_000L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            // Без разрешения точных будильников Android может объединять обновления ради экономии батареи.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val intent = Intent(context, RefreshReceiver::class.java).setAction(ACTION_REFRESH)
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pendingIntent)
    }
}
