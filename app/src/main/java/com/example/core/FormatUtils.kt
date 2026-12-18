package com.example.core

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object FormatUtils {
    private val istZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val inLocale: Locale = Locale("en", "IN")

    fun formatInr(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(inLocale)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatInrCompact(amount: Long): String {
        val absVal = abs(amount)
        val prefix = if (amount < 0) "-" else ""
        return when {
            absVal >= 10_000_000L -> String.format(inLocale, "%s₹%.2f Cr", prefix, absVal / 10_000_000.0)
            absVal >= 100_000L -> String.format(inLocale, "%s₹%.2f L", prefix, absVal / 100_000.0)
            absVal >= 1_000L -> String.format(inLocale, "%s₹%.1fK", prefix, absVal / 1_000.0)
            else -> "${prefix}₹$absVal"
        }
    }

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = istZone
        return sdf.format(Date())
    }

    fun todayDisplayDate(): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        sdf.timeZone = istZone
        return sdf.format(Date())
    }

    fun currentYear(): Int = Calendar.getInstance(istZone).get(Calendar.YEAR)

    fun yearStartDisplayDate(year: Int = currentYear()): String = "01-01-$year"

    fun yearEndDisplayDate(year: Int = currentYear()): String = "31-12-$year"

    fun currentMonthKey(year: Int = currentYear()): String {
        val cal = Calendar.getInstance(istZone)
        val month = cal.get(Calendar.MONTH) + 1
        return String.format(Locale.US, "%04d-%02d", year, month)
    }

    fun daysRemainingInYear(year: Int = currentYear()): Int {
        val nowCal = Calendar.getInstance(istZone)
        val endYear = Calendar.getInstance(istZone).apply {
            set(year, Calendar.DECEMBER, 31, 23, 59, 59)
        }
        val diffMillis = endYear.timeInMillis - nowCal.timeInMillis
        val days = (diffMillis / (1000L * 60L * 60L * 24L)).toInt()
        return days.coerceIn(0, 3660)
    }

    fun greetingForCurrentHour(isHindi: Boolean): String {
        val hour = Calendar.getInstance(istZone).get(Calendar.HOUR_OF_DAY)
        return if (isHindi) {
            when (hour) {
                in 4..11 -> "सुप्रभात"
                in 12..16 -> "नमस्कार"
                in 17..20 -> "शुभ संध्या"
                else -> "शुभ रात्रि"
            }
        } else {
            when (hour) {
                in 4..11 -> "Good Morning"
                in 12..16 -> "Good Afternoon"
                in 17..20 -> "Good Evening"
                else -> "Good Night"
            }
        }
    }

    fun monthsOfYear(year: Int = currentYear()): List<Pair<String, String>> = listOf(
        "$year-01" to "Jan $year",
        "$year-02" to "Feb $year",
        "$year-03" to "Mar $year",
        "$year-04" to "Apr $year",
        "$year-05" to "May $year",
        "$year-06" to "Jun $year",
        "$year-07" to "Jul $year",
        "$year-08" to "Aug $year",
        "$year-09" to "Sep $year",
        "$year-10" to "Oct $year",
        "$year-11" to "Nov $year",
        "$year-12" to "Dec $year"
    )

    fun calculateSmartProgress(start: Double, target: Double, current: Double): Int {
        if (target == start) return if (current >= target) 100 else 0
        val ratio = if (target > start) {
            (current - start) / (target - start)
        } else {
            // Decreasing goal (e.g., weight loss or debt reduction)
            (start - current) / (start - target)
        }
        return (ratio * 100.0).toInt().coerceIn(0, 100)
    }

    fun computeHabitStreak(completedDates: List<String>): Pair<Int, Int> {
        if (completedDates.isEmpty()) return 0 to 0
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = istZone }
        val sorted = completedDates.distinct().sorted()
        val dateSet = sorted.toSet()

        // Current streak ending today or yesterday
        val cal = Calendar.getInstance(istZone)
        var currentStreak = 0
        if (!dateSet.contains(sdf.format(cal.time))) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (dateSet.contains(sdf.format(cal.time))) {
            currentStreak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Longest streak across history
        var longest = 0
        var run = 0
        var prevMillis: Long? = null
        for (dateStr in sorted) {
            val parsed = runCatching { sdf.parse(dateStr)?.time }.getOrNull() ?: continue
            if (prevMillis != null && abs(parsed - prevMillis - 86_400_000L) < 7_200_000L) {
                run++
            } else {
                run = 1
            }
            if (run > longest) longest = run
            prevMillis = parsed
        }
        return currentStreak to longest
    }
}
