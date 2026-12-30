package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The سفره palette — "the spread".
 *
 * A Persian table, not a spice jar: warm paper, cream plates, saffron
 * for appetite, tea-green for fresh sabzi, turmeric for warmth.
 *
 * Values are the design source of truth — scripts/design/kit.py
 * `LIGHT` / `NIGHT` — copied verbatim, not eyeballed. Contrast pairs
 * are asserted in PaletteTest.
 */
object Palette {

    // ---- Light: warm paper, cream cards ----------------------------------

    /** The ground. Warm paper so the app feels like a table, not a store. */
    val Paper = Color(0xFFF6F0E4)
    /** Elevated surfaces (cards, sheets, app chrome). */
    val Surface = Color(0xFFFFFCF6)
    /** Cards and containers — the "plate" on the paper. */
    val Card = Color(0xFFFFFCF6)
    /** Second card tone: chips, wells, inset groups. */
    val Card2 = Color(0xFFEFE3CE)
    /** Navigation bar / bottom bar ground. */
    val Nav = Color(0xFFFFFDF8)
    /** Body text. Warm ink, not gray — gray on warm paper goes muddy. */
    val Ink = Color(0xFF2A1E10)
    /** Secondary text (captions, metadata). 5.51:1 on paper. */
    val Ink2 = Color(0xFF6B5F4A)
    /**
     * Faint / de-emphasised. Decorative and AA-large only (3.15:1 on
     * paper) — never the sole carrier of small body text.
     */
    val Ink3 = Color(0xFF93866C)
    /** Hairlines and dividers. Visible, never shouting. */
    val Divider = Color(0xFFE2D2B2)

    /**
     * Primary — saffron. The cooking fire. White labels clear 5.59:1,
     * and it reads as text on paper at 4.92:1.
     */
    val Saffron = Color(0xFFA84E06)
    /** Pressed / dragged state of the primary. */
    val SaffronDeep = Color(0xFF8A3F04)
    /** Text/icon on the primary fill. */
    val OnSaffron = Color(0xFFFFF8ED)
    /** Soft wash for primary containers. */
    val SaffronContainer = Color(0xFFF4E1C3)
    /** Label on the primary wash — 10.1:1. */
    val OnSaffronContainer = Color(0xFF4A2A05)

    /**
     * Secondary — tea green. Carries the calm surfaces: pantry,
     * progress, water, the map. White on it is 6.09:1.
     */
    val Turquoise = Color(0xFF0F6E67)
    val TurquoiseDeep = Color(0xFF0A524C)
    val OnTurquoise = Color(0xFFFFF8ED)
    val TurquoiseContainer = Color(0xFFD9EBE7)
    val OnTurquoiseContainer = Color(0xFF0B4A45)

    /** Tertiary — turmeric, for wellness and "done" states. */
    val Olive = Color(0xFF976E09)
    val OliveContainer = Color(0xFFEEE8D8)
    val OnOliveContainer = Color(0xFF614606)

    /** Status colors. Light scheme; the night variants are scored separately. */
    val ScoreGreen = Color(0xFF0F6E67)
    val ScoreAmber = Color(0xFFA84E06)
    val ScoreRed = Color(0xFF8F2D4A)
    val ScoreOrange = Color(0xFFB85C1A)

    val ErrorContainer = Color(0xFFF3DCE2)
    val OnErrorContainer = Color(0xFF4A1226)
    val Scrim = Color(0xFF000000)

    // ---- Dark: the same spread, at night ---------------------------------

    /** Warm near-black — never pure black, which reads as a void. */
    val NightPaper = Color(0xFF100C06)
    /** Cards and raised surfaces. */
    val NightSurface = Color(0xFF221B10)
    val NightCard = Color(0xFF221B10)
    /** Second card tone: chips, wells, inset groups. */
    val NightCard2 = Color(0xFF2C2415)
    /** Navigation bar / bottom bar ground. */
    val NightNav = Color(0xFF191307)
    val NightInk = Color(0xFFF7EEDC)
    val NightInk2 = Color(0xFFC4B69E)
    val NightInk3 = Color(0xFF8F8067)
    val NightDivider = Color(0xFF3B3120)

    /** Saffron, lit for the dark ground. Dark labels: 11.21:1. */
    val Gold = Color(0xFFF2B23E)
    /** Text/icon on the gold fill. */
    val OnGold = Color(0xFF221803)
    val GoldContainer = Color(0xFF3A2C13)
    val OnGoldContainer = Color(0xFFF7EEDC)

    /** Tea green, lifted for the dark ground. */
    val NightTurquoise = Color(0xFF5FD0C4)
    val NightTurquoiseContainer = Color(0xFF12332F)
    val OnNightTurquoiseContainer = Color(0xFF5FD0C4)

    val NightOlive = Color(0xFFE3B341)
    val NightOliveContainer = Color(0xFF3A2A06)
    val OnNightOliveContainer = Color(0xFFF0D78A)

    val NightScoreGreen = Color(0xFF5FD0C4)
    val NightScoreAmber = Color(0xFFF2B23E)
    val NightScoreRed = Color(0xFFF08CA6)
    val NightScoreOrange = Color(0xFFE8854A)

    val NightErrorContainer = Color(0xFF4A1B2A)
    val OnNightErrorContainer = Color(0xFFF7D6DE)

    /**
     * The warm rim light used on the signature suggestion card and
     * the gold FAB: a low-alpha glow of the accent, not a colored
     * halo — it sits under a real offset shadow.
     */
    val LampGlow = Color(0x1AF2B23E)

    // ---- Contrast facts (asserted in PaletteTest) -------------------------
    //  ink/paper       14.33:1  AAA      night ink/night paper  16.91:1  AAA
    //  ink2/paper       5.51:1  AA        night ink2              9.78:1  AAA
    //  ink3/paper       3.15:1  AA-large  night ink3              5.06:1  AA
    //  white/saffron    5.59:1  AA        black/night gold       11.21:1  AAA
    //  white/tea        6.09:1  AA        black/night tea        11.31:1  AAA
    //  white/turmeric   4.62:1  AA        black/night turmeric   10.79:1  AAA
}
