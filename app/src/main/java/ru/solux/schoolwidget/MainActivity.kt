package ru.solux.schoolwidget

import android.Manifest
import android.app.Activity
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btn_exact_alarm).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:$packageName")
                }
                runCatching { startActivity(intent) }
            }
        }
        findViewById<Button>(R.id.btn_lock_notification).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 501)
            } else {
                ScheduleWidgetUpdater.refresh(this)
            }
        }
        updatePermissionInfo()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 501 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            ScheduleWidgetUpdater.refresh(this)
        }
    }

    override fun onResume() {
        super.onResume()
        updatePermissionInfo()
        ScheduleWidgetUpdater.refresh(this)
    }

    private fun updatePermissionInfo() {
        val button = findViewById<Button>(R.id.btn_exact_alarm)
        val info = findViewById<TextView>(R.id.tv_permission_info)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(ALARM_SERVICE) as AlarmManager
            val allowed = manager.canScheduleExactAlarms()
            button.visibility = if (allowed) View.GONE else View.VISIBLE
            info.text = if (allowed) {
                "Точное обновление включено. Виджет будет стараться обновлять таймер каждую минуту."
            } else {
                "Для обновления таймера примерно раз в минуту разреши точные будильники. Без этого Android может задерживать обновления."
            }
        } else {
            button.visibility = View.GONE
            info.text = "Виджет будет обновляться примерно раз в минуту. Android может немного задерживать обновления для экономии батареи."
        }
    }
}
