package com.mytodo.app.util

import java.time.DayOfWeek
import java.time.LocalDate

data class Jalali(val year: Int, val month: Int, val day: Int)

object JalaliCalendar {

    val monthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    fun weekDayName(d: LocalDate): String = when (d.dayOfWeek) {
        DayOfWeek.SATURDAY -> "شنبه"
        DayOfWeek.SUNDAY -> "یکشنبه"
        DayOfWeek.MONDAY -> "دوشنبه"
        DayOfWeek.TUESDAY -> "سه‌شنبه"
        DayOfWeek.WEDNESDAY -> "چهارشنبه"
        DayOfWeek.THURSDAY -> "پنجشنبه"
        DayOfWeek.FRIDAY -> "جمعه"
        else -> ""
    }

    fun toJalali(date: LocalDate): Jalali {
        val gy = date.year
        val gm = date.monthValue
        val gd = date.dayOfMonth
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
        return Jalali(jy, jm, jd)
    }

    fun toGregorian(j: Jalali): LocalDate {
        val jy = j.year + 1595
        var days = -355668 + 365 * jy + (jy / 33) * 8 + ((jy % 33) + 3) / 4 + j.day +
            if (j.month < 7) (j.month - 1) * 31 else (j.month - 7) * 30 + 186
        var gy = 400 * (days / 146097)
        days %= 146097
        if (days > 36524) {
            days--
            gy += 100 * (days / 36524)
            days %= 36524
            if (days >= 365) days++
        }
        gy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            gy += (days - 1) / 365
            days = (days - 1) % 365
        }
        var gd = days + 1
        val leap = (gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0
        val sal = intArrayOf(0, 31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 13) {
            if (gd <= sal[gm]) break
            gd -= sal[gm]
            gm++
        }
        return LocalDate.of(gy, gm, gd)
    }

    fun isLeap(year: Int): Boolean {
        val back = toJalali(toGregorian(Jalali(year, 12, 30)))
        return back.year == year && back.month == 12 && back.day == 30
    }

    fun daysInMonth(year: Int, month: Int): Int = when {
        month <= 6 -> 31
        month <= 11 -> 30
        else -> if (isLeap(year)) 30 else 29
    }
}

fun String.toFa(): String = map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

fun Int.fa(): String = toString().toFa()

/** 1405/09/15 -> ۱۴۰۵/۰۹/۱۵ */
fun LocalDate.jalaliShort(): String {
    val j = JalaliCalendar.toJalali(this)
    return "%04d/%02d/%02d".format(j.year, j.month, j.day).toFa()
}

/** یکشنبه ۱۵ آذر ۱۴۰۵ */
fun LocalDate.jalaliLong(): String {
    val j = JalaliCalendar.toJalali(this)
    return "${JalaliCalendar.weekDayName(this)} ${j.day.fa()} ${JalaliCalendar.monthNames[j.month - 1]} ${j.year.fa()}"
}
