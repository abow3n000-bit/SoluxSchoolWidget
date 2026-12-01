package ru.solux.schoolwidget

import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.ceil

enum class ScheduleMode { LESSON, BREAK, BEFORE_SCHOOL, FINISHED, WEEKEND }

data class ScheduleSnapshot(
    val dayName: String,
    val mode: ScheduleMode,
    val headline: String,
    val teacher: String,
    val timerText: String,
    val nextText: String,
    val progress: Int,
    val showProgress: Boolean
)

object ScheduleEngine {
    private val clockFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun snapshot(now: LocalDateTime = LocalDateTime.now()): ScheduleSnapshot {
        val day = now.dayOfWeek
        val dayName = ScheduleData.dayName(day)
        val lessons = ScheduleData.week[day].orEmpty()

        if (lessons.isEmpty()) {
            return ScheduleSnapshot(dayName, ScheduleMode.WEEKEND, "Сегодня уроков нет", "Отдыхай!", "😴 Хорошего дня", "Расписание появится в понедельник", 0, false)
        }

        val currentTime = now.toLocalTime()
        val currentIndex = lessons.indexOfFirst { !currentTime.isBefore(it.start) && currentTime.isBefore(it.end) }
        if (currentIndex >= 0) {
            val lesson = lessons[currentIndex]
            val remaining = minutesCeil(currentTime, lesson.end)
            val next = lessons.getOrNull(currentIndex + 1)
            return ScheduleSnapshot(
                dayName = dayName,
                mode = ScheduleMode.LESSON,
                headline = lesson.subject,
                teacher = lesson.teacher?.let { "👩‍🏫 $it" } ?: "Удачного урока!",
                timerText = "⏳ До конца урока: $remaining мин",
                nextText = next?.let { "${it.start.format(clockFormat)} · ${it.subject}" } ?: "Это последний урок 🎉",
                progress = (((Duration.between(lesson.start, currentTime).seconds.toDouble() / Duration.between(lesson.start, lesson.end).seconds) * 100).toInt()).coerceIn(0, 100),
                showProgress = true
            )
        }

        val nextIndex = lessons.indexOfFirst { currentTime.isBefore(it.start) }
        if (nextIndex >= 0) {
            val next = lessons[nextIndex]
            val isBeforeSchool = nextIndex == 0
            val minutes = minutesCeil(currentTime, next.start)
            return ScheduleSnapshot(
                dayName = dayName,
                mode = if (isBeforeSchool) ScheduleMode.BEFORE_SCHOOL else ScheduleMode.BREAK,
                headline = if (isBeforeSchool) "Уроки ещё не начались" else "Перемена ☕",
                teacher = if (isBeforeSchool) "Первый урок сегодня" else "Можно немного отдохнуть",
                timerText = if (isBeforeSchool) "⏳ До начала: $minutes мин" else "⏳ До следующего урока: $minutes мин",
                nextText = "${next.start.format(clockFormat)} · ${next.subject}",
                progress = 0,
                showProgress = false
            )
        }

        return ScheduleSnapshot(dayName, ScheduleMode.FINISHED, "Уроки закончились!", "На сегодня всё", "🏠 Можно отдыхать", "До завтра!", 100, false)
    }

    private fun minutesCeil(from: LocalTime, to: LocalTime): Long {
        val seconds = Duration.between(from, to).seconds.coerceAtLeast(0)
        return ceil(seconds / 60.0).toLong()
    }
}
