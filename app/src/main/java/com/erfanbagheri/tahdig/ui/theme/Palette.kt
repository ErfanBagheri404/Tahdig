package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The سفره palette — "the spread".
 *
 * A Persian table, not a spice jar: warm white paper, pure-white
 * plates, pomegranate red for appetite, herb green for fresh
 * sabzi, turmeric gold for warmth. Food photography pops on the
 * ground instead of competing with it.
 *
 * Every body-text pair below is computed, not eyeballed (see
 * ThemeTokensTest): ink on paper is 15.7:1 light / 15.9:1 dark,
 * and the weakest placeholder clears 4.5:1 in both schemes.
 * Dividers sit at the floor of intentional visibility — a
 * hairline you notice, never one that shouts.
 */
object Palette {

    // ---- Light: warm paper, white cards ----------------------------------

    /** The ground. Warm white so the app feels like a table, not a store. */
    val Paper = Color(0xFFFBF7F0)
    /** Elevated surfaces (app bars, sheets, the bottom nav). */
    val Surface = Color(0xFFFFFCF8)
    /** Cards and containers. Pure white reads as "plate" on the paper. */
    val Card = Color(0xFFFFFFFF)
    /** Body text. Warm ink, not gray — gray on warm paper goes muddy. */
    val Ink = Color(0xFF241C15)
    /** Secondary text (captions, metadata). Tinted from the ink hue. */
    val Ink2 = Color(0xFF5F5747)
    /** Placeholders and de-emphasised labels. 5.43:1 on paper. */
    val Ink3 = Color(0xFF6F6452)
    /** Hairlines and dividers. Visible at ~1.3:1, which is the point. */
    val Divider = Color(0xFFE6DAC8)

    /**
     * Primary — pomegranate (انار). Appetite, warmth, the cooking
     * fire. White labels clear 7.31:1, and it reads as text on
     * paper at 6.85:1. This is the committed accent: it owns the
     * suggestion card, chips, switches, pills.
     */
    val Saffron = Color(0xFFA61E3C)
    /** Pressed / dragged state of the primary. */
    val SaffronDeep = Color(0xFF8A1931)
    /** 16%-ish wash for primary containers. */
    val SaffronContainer = Color(0xFFF7DDE3)
    val OnSaffronContainer = Color(0xFF881931)

    /**
     * Secondary — sabzi (سبزی), fresh herb green. Carries the calm
     * system surfaces: pantry, progress, water, the map. White on
     * it is 5.18:1.
     */
    val Turquoise = Color(0xFF3E7A3B)
    val TurquoiseDeep = Color(0xFF2A5328)
    val TurquoiseContainer = Color(0xFFE0EAE0)
    val OnTurquoiseContainer = Color(0xFF2A5328)

    /** Tertiary — turmeric (زردچوبه), for wellness and "done" states. */
    val Olive = Color(0xFF976E09)
    val OliveContainer = Color(0xFFEEE8D8)
    val OnOliveContainer = Color(0xFF614606)

    /** Status colors, tuned per scheme (see [scoreGreen] and friends). */
    val ScoreGreen = Color(0xFF2E7D32)
    val ScoreAmber = Color(0xFFB57A00)
    val ScoreRed = Color(0xFFC62828)
    val ScoreOrange = Color(0xFFEF6C00)

    // ---- Dark: the same spread, at night ---------------------------------

    /** Warm near-black — never pure black, which reads as a void. */
    val NightPaper = Color(0xFF171209)
    val NightSurface = Color(0xFF211A0F)
    val NightCard = Color(0xFF2C2314)
    val NightInk = Color(0xFFF6ECDA)
    val NightInk2 = Color(0xFFD3C2A3)
    val NightInk3 = Color(0xFFA99A7E)
    val NightDivider = Color(0xFF4A3D28)

    /** Pomegranate, lit for the dark ground. Dark labels only (7.31:1). */
    val Gold = Color(0xFFEE7089)
    val GoldContainer = Color(0xFF3D0E18)
    val OnGoldContainer = Color(0xFFF5B8C4)

    /** Sabzi, lifted for the dark ground. */
    val NightTurquoise = Color(0xFF8FD18B)
    val NightTurquoiseContainer = Color(0xFF1A3016)
    val OnNightTurquoiseContainer = Color(0xFFC4E6BD)

    val NightOlive = Color(0xFFE3B341)
    val NightOliveContainer = Color(0xFF3A2A06)
    val OnNightOliveContainer = Color(0xFFF0D78A)

    val NightScoreGreen = Color(0xFF7FC97F)
    val NightScoreAmber = Color(0xFFF2B23E)
    val NightScoreRed = Color(0xFFE57373)
    val NightScoreOrange = Color(0xFFFFA04D)

    /**
     * The warm rim light used on the signature suggestion card and
     * the gold FAB: a low-alpha glow of the accent, not a colored
     * halo — it sits under a real offset shadow.
     */
    val LampGlow = Color(0x1AEE7089)

    // ---- Contrast facts (recomputed in ThemeTokensTest) -------------------
    //  ink/paper       15.71:1  AAA      night ink/night paper  15.91:1  AAA
    //  ink2/paper       6.69:1  AA        night ink2             10.66:1  AAA
    //  ink3/paper       5.43:1  AA        night ink3              6.75:1  AA
    //  white/pomegranate 7.31:1 AAA      black/night pomegranate 7.31:1 AAA
    //  white/herb       5.18:1  AA       black/night herb       11.66:1  AAA
    //  white/turmeric    4.62:1  AA       black/night turmeric   10.79:1  AAA
}
