package com.erfanbagheri.tahdig.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Jalali (Shamsi) calendar utilities.
 *
 * Gregorian → Jalali came first for date-window rules (#88). The calendar
 * shape around it — month names, «۱۷ آذر ۱۴۰۵» formatting, reverse
 * conversion, a [JMonth] that can walk months and list its days, and the
 * day/month grouping helpers — is adapted from Hesab (Abolfazlrwm/hesab, MIT),
 * so screens can group by Jalali day/month instead of hand-rolling it per
 * screen (#30).
 *
 * Arithmetic is the jalaali-js / Birashk family, valid well past our range.
 */
object JalaliDate {

    /** Farvardin … Esfand, in calendar order. */
    val MONTHS = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )

    /** Persian dates default to Iran's zone, regardless of the phone's zone. */
    val TEHRAN: ZoneId = ZoneId.of("Asia/Tehran")

    data class JDate(val year: Int, val month: Int, val day: Int) : Comparable<JDate> {
        /** Comparison key: month*100+day, year ignored — windows compare within one Jalali year. */
        val key: Int get() = month * 100 + day

        val monthName: String get() = MONTHS[month - 1]

        override fun compareTo(other: JDate): Int =
            compareValuesBy(this, other, JDate::year, JDate::month, JDate::day)

        fun toMonth(): JMonth = JMonth(year, month)

        /** Reverse conversion — the Gregorian day this Jalali date names. */
        fun toLocalDate(): LocalDate {
            val (gy, gm, gd) = jalaliToGregorian(year, month, day)
            return LocalDate.of(gy, gm, gd)
        }

        /** «۱۷ آذر ۱۴۰۵» (or «۱۷ آذر» without the year). */
        fun format(withYear: Boolean = true): String =
            "${PersianText.toPersianDigits(day)} $monthName" +
                if (withYear) " ${PersianText.toPersianDigits(year)}" else ""
    }

    /** A Jalali month — the unit monthly summaries and journal headers group by. */
    data class JMonth(val year: Int, val month: Int) : Comparable<JMonth> {
        fun previous(): JMonth = if (month == 1) JMonth(year - 1, 12) else JMonth(year, month - 1)

        fun next(): JMonth = if (month == 12) JMonth(year + 1, 1) else JMonth(year, month + 1)

        private val firstDay: LocalDate get() = JDate(year, month, 1).toLocalDate()

        /** Every Gregorian day in this Jalali month — 29, 30 or 31 days, leap Esfand included. */
        fun days(): List<LocalDate> {
            val end = next().firstDay
            return generateSequence(firstDay) { it.plusDays(1) }.takeWhile { it < end }.toList()
        }

        /** «آذر ۱۴۰۵» */
        fun format(): String = "${MONTHS[month - 1]} ${PersianText.toPersianDigits(year)}"

        override fun compareTo(other: JMonth): Int =
            compareValuesBy(this, other, JMonth::year, JMonth::month)
    }

    /** March-based cumulative days, jalaali-js `g_d_m` — deliberately WITHOUT a leap-day adjustment; the `(gy2+3)/4` term below carries leap days. */
    private val G_MONTH_DAYS = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)

    /**
     * Convert a Gregorian date to Jalali.
     * jalaali-js `toJalali`, ported line-for-line (breakpoints 12053/1461 cycles).
     */
    fun toJalali(date: LocalDate): JDate {
        var gy = date.year
        val gm = date.monthValue
        val gd = date.dayOfMonth
        val gDays = G_MONTH_DAYS[gm - 1] + gd

        var jy: Int
        if (gy > 1600) {
            jy = 979
            gy -= 1600
        } else {
            jy = 0
            gy -= 621
        }
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 - 80 + gDays

        jy += 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
        val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
        return JDate(jy, jm, jd)
    }

    /** Alias matching [JDate.toLocalDate]'s naming, so both directions read the same. */
    fun fromLocalDate(date: LocalDate): JDate = toJalali(date)

    fun fromEpochMillis(millis: Long, zone: ZoneId = TEHRAN): JDate =
        toJalali(Instant.ofEpochMilli(millis).atZone(zone).toLocalDate())

    fun today(now: Instant = Instant.now()): JDate = toJalali(now.atZone(TEHRAN).toLocalDate())

    fun currentMonth(now: Instant = Instant.now()): JMonth = today(now).toMonth()

    /** True when [day] (month*100+day) falls inside window [from, to], wrapping across the new year. */
    fun inWindow(from: Int, to: Int, day: Int): Boolean =
        if (from <= to) day in from..to else day >= from || day <= to

    /**
     * Group [items] by the Jalali month of [dateOf], newest month first.
     * Item order inside a group is the caller's order (e.g. a DESC Dao query),
     * so a list needs no re-sort to get «آذر ۱۴۰۵» / «آبان ۱۴۰۵» headers.
     */
    fun <T> groupByMonth(items: Iterable<T>, dateOf: (T) -> LocalDate): List<Pair<JMonth, List<T>>> {
        val groups = LinkedHashMap<JMonth, MutableList<T>>()
        for (item in items) {
            val month = toJalali(dateOf(item)).toMonth()
            groups.getOrPut(month) { mutableListOf() }.add(item)
        }
        return groups.entries.sortedByDescending { it.key }.map { it.key to it.value }
    }

    /** Group [items] by the Jalali day of [dateOf], newest day first; item order inside a day is kept. */
    fun <T> groupByDay(items: Iterable<T>, dateOf: (T) -> LocalDate): List<Pair<JDate, List<T>>> {
        val groups = LinkedHashMap<JDate, MutableList<T>>()
        for (item in items) {
            val day = toJalali(dateOf(item))
            groups.getOrPut(day) { mutableListOf() }.add(item)
        }
        return groups.entries.sortedByDescending { it.key }.map { it.key to it.value }
    }

    // -- reverse conversion (jalaali-js `jalCal` / `j2d` / `d2g`) -------------

    /** jalaali-js break years; any Jalali year in (first, last) converts exactly. */
    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
        1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
    )

    /**
     * jalaali-js `jalCal(jy, true)`: returns (gregorianYear, marchDay) where
     * 1 Farvardin falls on `marchDay` of March in `gregorianYear`.
     */
    private fun jalCal(jy: Int): Pair<Int, Int> {
        require(jy > BREAKS.first() && jy < BREAKS.last()) { "Jalali year out of range: $jy" }
        val gy = jy + 621
        var leapJ = -14
        var jp = BREAKS[0]
        var jump = 0
        for (i in 1 until BREAKS.size) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + ((jump % 33) / 4)
            jp = jm
        }
        val n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33 + 3) / 4)
        if (jump % 33 == 4 && jump - n == 4) leapJ += 1
        val leapG = (gy / 4) - (((gy / 100) + 1) * 3 / 4) - 150
        val march = 20 + leapJ - leapG
        return gy to march
    }

    /** Gregorian → Julian day number (jalaali-js `g2d`). */
    private fun g2d(gy: Int, gm: Int, gd: Int): Int {
        var d = ((gy + (gm - 8) / 6 + 100100) * 1461) / 4 +
            (153 * ((gm + 9) % 12) + 2) / 5 + gd - 34840408
        d = d - (((gy + 100100 + (gm - 8) / 6) / 100) * 3) / 4 + 752
        return d
    }

    /** Julian day number → Gregorian (jalaali-js `d2g`). */
    private fun d2g(jdn: Int): Triple<Int, Int, Int> {
        var j = 4 * jdn + 139361631
        j += (((4 * jdn + 183187720) / 146097) * 3) / 4 * 4 - 3908
        val i = ((j % 1461) / 4) * 5 + 308
        val gd = ((i % 153) / 5) + 1
        val gm = ((i / 153) % 12) + 1
        val gy = j / 1461 - 100100 + (8 - gm) / 6
        return Triple(gy, gm, gd)
    }

    /** Jalali date → Julian day number (jalaali-js `j2d`). */
    private fun j2d(jy: Int, jm: Int, jd: Int): Int {
        val (gy, march) = jalCal(jy)
        return g2d(gy, 3, march) + (jm - 1) * 31 - (jm / 7) * (jm - 7) + jd - 1
    }

    private fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): Triple<Int, Int, Int> = d2g(j2d(jy, jm, jd))
}
