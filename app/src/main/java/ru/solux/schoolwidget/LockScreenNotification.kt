package ru.solux.schoolwidget

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

object ScheduleLockScreenNotification {
    private const val CHANNEL_ID = "school_schedule_lock_screen"
    private const val NOTIFICATION_ID = 806

    fun update(context: Context, state: ScheduleSnapshot) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Расписание уроков",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Текущий урок и время до следующего события"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }

        val line1 = when (state.mode) {
            ScheduleMode.LESSON -> "Сейчас: ${state.headline}"
            ScheduleMode.BREAK -> "Сейчас: перемена · ${state.nextText}"
            ScheduleMode.BEFORE_SCHOOL -> "До начала: ${state.nextText}"
            ScheduleMode.FINISHED -> "Уроки закончились"
            ScheduleMode.WEEKEND -> "Сегодня уроков нет"
        }
        val details = "$line1\n${state.timerText}\nСледующий: ${state.nextText}"
        val openIntent = Intent(context, MainActivity::class.java)
        val contentIntent = PendingIntent.getActivity(
            context,
            4109,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder: Notification.Builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            legacyBuilder(context)
        }
        val notification = builder
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("📚 ${state.dayName} · Моё расписание")
            .setContentText(line1)
            .setStyle(Notification.BigTextStyle().bigText(details))
            .setContentIntent(contentIntent)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }

    @Suppress("DEPRECATION")
    private fun legacyBuilder(context: Context): Notification.Builder = Notification.Builder(context)
}
