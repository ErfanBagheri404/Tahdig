package com.erfanbagheri.tahdig.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** #30 — Jalali calendar, reverse conversion, month walking and day/month grouping. */
class JalaliDateTest {

    @Test
    fun `known Gregorian days map to the right Jalali date`() {
        assertEquals(JalaliDate.JDate(1404, 1, 1), JalaliDate.toJalali(LocalDate.of(2025, 3, 21)))
        assertEquals(JalaliDate.JDate(1403, 1, 1), JalaliDate.toJalali(LocalDate.of(2024, 3, 20)))
        assertEquals(JalaliDate.JDate(1405, 1, 1), JalaliDate.toJalali(LocalDate.of(2026, 3, 21)))
        assertEquals(JalaliDate.JDate(1405, 10, 11), JalaliDate.toJalali(LocalDate.of(2027, 1, 1)))
        // 30 Esfand 1403 is the leap day right before Nowruz 1404.
        assertEquals(JalaliDate.JDate(1403, 12, 30), JalaliDate.toJalali(LocalDate.of(2025, 3, 20)))
    }

    @Test
    fun `Jalali dates convert back to the Gregorian day they came from`() {
        var d = LocalDate.of(2000, 1, 1)
        val end = LocalDate.of(2100, 12, 31)
        while (!d.isAfter(end)) {
            val j = JalaliDate.toJalali(d)
            assertEquals("round trip failed for $d → $j", d, j.toLocalDate())
            d = d.plusDays(1)
        }
    }

    @Test
    fun `fromEpochMillis uses Tehran by default and accepts another zone`() {
        // 2027-01-01 00:00 Tehran = 2026-12-31 20:30 UTC.
        val ms = Instant.parse("2026-12-31T20:30:00Z").toEpochMilli()
        assertEquals(JalaliDate.JDate(1405, 10, 11), JalaliDate.fromEpochMillis(ms))
        // The same instant is still 10 Dey in UTC.
        assertEquals(JalaliDate.JDate(1405, 10, 10), JalaliDate.fromEpochMillis(ms, ZoneOffset.UTC))
    }

    @Test
    fun `today and currentMonth follow the Tehran calendar`() {
        val instant = Instant.parse("2027-01-01T10:00:00Z")
        assertEquals(JalaliDate.JDate(1405, 10, 11), JalaliDate.today(instant))
        assertEquals(JalaliDate.JMonth(1405, 10), JalaliDate.currentMonth(instant))
        // One minute past midnight in Tehran is already the next day.
        val midnight = Instant.parse("2026-12-31T20:31:00Z")
        assertEquals(JalaliDate.JDate(1405, 10, 11), JalaliDate.today(midnight))
        assertEquals(JalaliDate.JDate(1405, 10, 10), JalaliDate.today(Instant.parse("2026-12-31T20:29:00Z")))
    }

    @Test
    fun `formatting uses Persian digits and month names`() {
        val j = JalaliDate.JDate(1405, 9, 17)
        assertEquals("آذر", j.monthName)
        assertEquals("۱۷ آذر ۱۴۰۵", j.format())
        assertEquals("۱۷ آذر", j.format(withYear = false))
        assertEquals("آذر ۱۴۰۵", j.toMonth().format())
        assertEquals(JalaliDate.JMonth(1405, 9), j.toMonth())
    }

    @Test
    fun `months walk across the year boundary`() {
        assertEquals(JalaliDate.JMonth(1405, 6), JalaliDate.JMonth(1405, 7).previous())
        assertEquals(JalaliDate.JMonth(1405, 8), JalaliDate.JMonth(1405, 7).next())
        assertEquals(JalaliDate.JMonth(1404, 12), JalaliDate.JMonth(1405, 1).previous())
        assertEquals(JalaliDate.JMonth(1406, 1), JalaliDate.JMonth(1405, 12).next())
        assertTrue(JalaliDate.JMonth(1405, 10) > JalaliDate.JMonth(1405, 9))
        assertTrue(JalaliDate.JMonth(1406, 1) > JalaliDate.JMonth(1405, 12))
    }

    @Test
    fun `month days cover 31 and 30 day months and leap Esfand`() {
        val azar = JalaliDate.JMonth(1405, 9)
        assertEquals(30, azar.days().size)
        assertEquals(LocalDate.of(2026, 11, 22), azar.days().first()) // 1 Azar 1405
        assertEquals(LocalDate.of(2026, 12, 21), azar.days().last()) // 30 Azar 1405
        assertEquals(31, JalaliDate.JMonth(1405, 1).days().size) // Farvardin
        assertEquals(30, JalaliDate.JMonth(1405, 7).days().size) // Mehr
        assertEquals(LocalDate.of(2025, 3, 21), JalaliDate.JMonth(1404, 1).days().first()) // Nowruz 1404
        // 1403 is a leap year (Esfand = 30 days); 1404 is not (29).
        assertEquals(30, JalaliDate.JMonth(1403, 12).days().size)
        assertEquals(LocalDate.of(2025, 3, 20), JalaliDate.JMonth(1403, 12).days().last())
        assertEquals(29, JalaliDate.JMonth(1404, 12).days().size)
    }

    @Test
    fun `groupByMonth puts newer months first and keeps item order inside a group`() {
        data class Note(val label: String, val date: LocalDate)
        val items = listOf(
            Note("a", LocalDate.of(2026, 12, 20)), // 1405/9/29
            Note("b", LocalDate.of(2026, 12, 1)), // 1405/9/10
            Note("c", LocalDate.of(2026, 11, 20)), // 1405/8/29
            Note("d", LocalDate.of(2026, 10, 1)), // 1405/7/9
            Note("e", LocalDate.of(2026, 9, 1)), // 1405/6/10
        )
        val groups = JalaliDate.groupByMonth(items) { it.date }
        assertEquals(
            listOf(JalaliDate.JMonth(1405, 9), JalaliDate.JMonth(1405, 8), JalaliDate.JMonth(1405, 7), JalaliDate.JMonth(1405, 6)),
            groups.map { it.first },
        )
        assertEquals(listOf("a", "b"), groups[0].second.map { it.label })
        assertEquals(listOf("c"), groups[1].second.map { it.label })
        assertEquals(listOf("d"), groups[2].second.map { it.label })
    }

    @Test
    fun `groupByDay puts newer days first and keeps item order inside a day`() {
        data class Note(val label: String, val date: LocalDate)
        val items = listOf(
            Note("a", LocalDate.of(2026, 12, 20)),
            Note("b", LocalDate.of(2026, 12, 20)),
            Note("c", LocalDate.of(2026, 12, 19)),
            Note("d", LocalDate.of(2026, 11, 22)),
        )
        val groups = JalaliDate.groupByDay(items) { it.date }
        assertEquals(3, groups.size)
        assertEquals(JalaliDate.JDate(1405, 9, 29), groups[0].first)
        assertEquals(listOf("a", "b"), groups[0].second.map { it.label })
        assertEquals(JalaliDate.JDate(1405, 9, 28), groups[1].first)
        assertEquals(listOf("c"), groups[1].second.map { it.label })
        assertEquals(JalaliDate.JDate(1405, 9, 1), groups[2].first)
        assertEquals(listOf("d"), groups[2].second.map { it.label })
    }

    @Test
    fun `grouping an empty list returns no groups`() {
        assertTrue(JalaliDate.groupByMonth(emptyList<String>()) { LocalDate.of(2026, 1, 1) }.isEmpty())
        assertTrue(JalaliDate.groupByDay(emptyList<String>()) { LocalDate.of(2026, 1, 1) }.isEmpty())
    }
}
