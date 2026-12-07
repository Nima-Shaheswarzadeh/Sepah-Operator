package com.example.util

import java.util.Calendar
import java.util.Date
import java.util.Locale

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    fun format(): String = String.format(Locale.US, "%04d/%02d/%02d", year, month, day)

    fun formatPersian(): String = toPersianDigits(format())

    fun formatReadable(): String {
        val monthName = JalaliCalendar.MONTH_NAMES.getOrElse(month - 1) { "" }
        return toPersianDigits("$day $monthName $year")
    }
}

object JalaliCalendar {
    val MONTH_NAMES = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    fun isLeapJalaliYear(jy: Int): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
        )
        var bl = breaks.size
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until bl) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            jp = jm
        }
        var n = jy - jp
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = ((n + 1) % 33 - 1) % 4
        if (leap == -1) leap = 4
        return leap == 0
    }

    fun daysInMonth(jy: Int, jm: Int): Int = when {
        jm in 1..6 -> 31
        jm in 7..11 -> 30
        jm == 12 -> if (isLeapJalaliYear(jy)) 30 else 29
        else -> 30
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun fromTimestamp(millis: Long): JalaliDate {
        val cal = Calendar.getInstance().apply { time = Date(millis) }
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatDateTimePersian(millis: Long): String {
        val cal = Calendar.getInstance().apply { time = Date(millis) }
        val jalali = fromTimestamp(millis)
        val hh = String.format(Locale.US, "%02d", cal.get(Calendar.HOUR_OF_DAY))
        val mm = String.format(Locale.US, "%02d", cal.get(Calendar.MINUTE))
        return toPersianDigits("${jalali.format()} • $hh:$mm")
    }

    fun today(): JalaliDate = fromTimestamp(System.currentTimeMillis())

    fun parseJalali(raw: String?): JalaliDate? {
        if (raw.isNullOrBlank()) return null
        val normalized = toEnglishDigits(raw.trim()).replace('-', '/')
        val parts = normalized.split("/")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return JalaliDate(y, m, d)
    }
}

fun toPersianDigits(input: String): String {
    val persian = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') {
            sb.append(persian[ch - '0'])
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

fun toEnglishDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
        when (ch) {
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

/**
 * Advisory Iranian National Code validation (never blocks optional saving).
 */
fun isValidIranianNationalCode(code: String): Boolean {
    val clean = toEnglishDigits(code.trim())
    if (clean.length != 10 || !clean.all { it.isDigit() }) return false
    if (clean.all { it == clean[0] }) return false
    val check = clean[9].digitToInt()
    val sum = (0..8).sumOf { idx -> clean[idx].digitToInt() * (10 - idx) }
    val rem = sum % 11
    return if (rem < 2) check == rem else check == (11 - rem)
}
