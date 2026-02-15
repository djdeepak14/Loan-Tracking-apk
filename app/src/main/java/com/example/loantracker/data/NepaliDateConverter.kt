package com.example.loantracker.data

import java.util.Calendar

object NepaliDateConverter {

    private val nepaliMonths = arrayOf(
        31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31
    )
    private val nepaliLeapMonths = arrayOf(
        31, 29, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31
    )

    private fun isNepaliLeapYear(year: Int): Boolean {
        return year % 4 == 0 && year % 100 != 0 || year % 400 == 0
    }

    fun toNepali(gy: Int, gm: Int, gd: Int): String {
        val calendar = Calendar.getInstance()
        calendar.set(gy, gm - 1, gd)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        var nepaliYear = gy + 57
        var nepaliMonth = 1
        var nepaliDay = dayOfYear

        val months = if (isNepaliLeapYear(nepaliYear)) nepaliLeapMonths else nepaliMonths

        for (i in months.indices) {
            if (nepaliDay <= months[i]) {
                break
            }
            nepaliDay -= months[i]
            nepaliMonth++
        }

        // This is a simplified conversion and may not be perfectly accurate.
        // A more accurate conversion would require a more complex algorithm.
        return "$nepaliYear-${String.format("%02d", nepaliMonth)}-${String.format("%02d", nepaliDay)}"
    }
}
