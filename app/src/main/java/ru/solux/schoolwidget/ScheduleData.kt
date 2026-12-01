package ru.solux.schoolwidget

import java.time.DayOfWeek
import java.time.LocalTime

/** Расписание звонков, присланное пользователем. */
data class LessonSlot(
    val start: LocalTime,
    val end: LocalTime,
    val subject: String,
    val teacher: String? = null
)

private fun slot(start: String, end: String, subject: String, teacher: String? = null) =
    LessonSlot(LocalTime.parse(start), LocalTime.parse(end), subject, teacher)

/**
 * Данные переписаны с фото.
 * Пять вертикальных блоков на обрезанном фото приняты за Пн–Пт сверху вниз.
 * У физкультуры и ОБЗР учитель на фото в этой колонке не читается — поэтому не указан.
 */
object ScheduleData {
    val bellTimes: List<Pair<LocalTime, LocalTime>> = listOf(
        LocalTime.parse("08:00") to LocalTime.parse("08:40"),
        LocalTime.parse("08:45") to LocalTime.parse("09:25"),
        LocalTime.parse("09:30") to LocalTime.parse("10:10"),
        LocalTime.parse("10:20") to LocalTime.parse("11:00"),
        LocalTime.parse("11:05") to LocalTime.parse("11:45"),
        LocalTime.parse("11:50") to LocalTime.parse("12:30"),
        LocalTime.parse("12:35") to LocalTime.parse("13:15")
    )

    val week: Map<DayOfWeek, List<LessonSlot>> = mapOf(
        DayOfWeek.MONDAY to listOf(
            slot("08:00", "08:40", "Чеченский язык", "Папаев Х.Дж."),
            slot("08:45", "09:25", "Химия", "Хаджиев С-Х."),
            slot("09:30", "10:10", "Английский язык", "Арсункаева Х.А."),
            slot("10:20", "11:00", "Русский язык", "Эльмурзаева З.И."),
            slot("11:05", "11:45", "Литература", "Эльмурзаева З.И."),
            slot("11:50", "12:30", "Биология", "Кукаева М.М."),
            slot("12:35", "13:15", "Алгебра", "Бангарова И.М.")
        ),
        DayOfWeek.TUESDAY to listOf(
            slot("08:00", "08:40", "Геометрия", "Бангарова И.М."),
            slot("08:45", "09:25", "Английский язык", "Арсункаева Х.А."),
            slot("09:30", "10:10", "Физика", "Мурдалов З.А."),
            slot("10:20", "11:00", "Химия", "Хаджиев С-Х."),
            slot("11:05", "11:45", "История", "Амадаева Ж.У."),
            slot("11:50", "12:30", "Физкультура"),
            slot("12:35", "13:15", "Русский язык", "Эльмурзаева З.И.")
        ),
        DayOfWeek.WEDNESDAY to listOf(
            slot("08:00", "08:40", "Литература", "Эльмурзаева З.И."),
            slot("08:45", "09:25", "География", "Исраилова З.Д."),
            slot("09:30", "10:10", "Алгебра", "Бангарова И.М."),
            slot("10:20", "11:00", "История", "Амадаева Ж.У."),
            slot("11:05", "11:45", "Физика", "Мурдалов З.А."),
            slot("11:50", "12:30", "Физкультура"),
            slot("12:35", "13:15", "Алгебра", "Бангарова И.М.")
        ),
        DayOfWeek.THURSDAY to listOf(
            slot("08:00", "08:40", "Чеченский язык", "Папаев Х.Дж."),
            slot("08:45", "09:25", "Чеченская литература", "Папаев Х.Дж."),
            slot("09:30", "10:10", "Информатика", "Гадаева С.З."),
            slot("10:20", "11:00", "История", "Амадаева Ж.У."),
            slot("11:05", "11:45", "РМГ 8Б", "Папаев Х.Дж."),
            slot("11:50", "12:30", "ОБЗР"),
            slot("12:35", "13:15", "География", "Исраилова З.Д.")
        ),
        DayOfWeek.FRIDAY to listOf(
            slot("08:00", "08:40", "Труд (технология)", "Джантамирова Л.С."),
            slot("08:45", "09:25", "Чеченская литература", "Папаев Х.Дж."),
            slot("09:30", "10:10", "Геометрия", "Бангарова И.М."),
            slot("10:20", "11:00", "Вероятность и статистика", "Бангарова И.М."),
            slot("11:05", "11:45", "Русский язык", "Эльмурзаева З.И."),
            slot("11:50", "12:30", "Биология", "Кукаева М.М.")
        )
    )

    fun dayName(day: DayOfWeek): String = when (day) {
        DayOfWeek.MONDAY -> "ПОНЕДЕЛЬНИК"
        DayOfWeek.TUESDAY -> "ВТОРНИК"
        DayOfWeek.WEDNESDAY -> "СРЕДА"
        DayOfWeek.THURSDAY -> "ЧЕТВЕРГ"
        DayOfWeek.FRIDAY -> "ПЯТНИЦА"
        DayOfWeek.SATURDAY -> "СУББОТА"
        DayOfWeek.SUNDAY -> "ВОСКРЕСЕНЬЕ"
    }
}
