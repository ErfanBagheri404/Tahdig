package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The سفره palette's own contract.
 *
 * Palette.kt documents these numbers in comments; comments do not fail.
 * This turns every documented claim into an assertion, so a future edit
 * that swaps a hex for a "nicer" one ships red instead of silently
 * dropping a text pair below its bar.
 *
 * Bars: 7:1 for body ink, 4.5:1 for secondary/label text. Status colors
 * are excluded — they are M3 roles whose on-colors are chosen per surface
 * and are covered by ThemeTokensTest instead.
 */
class PaletteTest {

    private fun ratio(fg: Color, bg: Color) = ThemeTokens.contrastRatio(fg, bg)

    private fun clears(label: String, fg: Color, bg: Color, bar: Double) {
        assertTrue("$label: ${ratio(fg, bg)}:1 against ${ThemeTokens.toHex(bg)}", ratio(fg, bg) >= bar)
    }

    // ---- light ------------------------------------------------------------

    @Test
    fun `body ink clears seven to one on the paper`() {
        clears("ink/paper", Palette.Ink, Palette.Paper, 7.0)
        clears("ink/card", Palette.Ink, Palette.Card, 7.0)
    }

    @Test
    fun `secondary text clears four and a half to one`() {
        clears("ink2/paper", Palette.Ink2, Palette.Paper, 4.5)
        clears("ink2/card", Palette.Ink2, Palette.Card, 4.5)
        // ink3 is the design's "faint" token: decorative / AA-large only.
        // 3:1, and it must never be the sole carrier of small body text.
        clears("ink3/paper", Palette.Ink3, Palette.Paper, 3.0)
        clears("ink3/card", Palette.Ink3, Palette.Card, 3.0)
    }

    @Test
    fun `primary carries both white labels and dark text`() {
        // The primary is a button fill AND a linked-text colour, so it has
        // to clear the bar from both sides.
        clears("white/pomegranate", Color.White, Palette.Saffron, 4.5)
        clears("pomegranate/paper", Palette.Saffron, Palette.Paper, 4.5)
        clears("pomegranate/card", Palette.Saffron, Palette.Card, 4.5)
    }

    @Test
    fun `secondary and tertiary carry white labels`() {
        clears("white/herb", Color.White, Palette.Turquoise, 4.5)
        clears("white/turmeric", Color.White, Palette.Olive, 4.5)
    }

    @Test
    fun `every container text pair clears seven to one`() {
        // Container labels are the most-read small text in the app — the
        // ingredient chips, the aisle pills, the category dots.
        clears("onPomContainer", Palette.OnSaffronContainer, Palette.SaffronContainer, 7.0)
        clears("onHerbContainer", Palette.OnTurquoiseContainer, Palette.TurquoiseContainer, 7.0)
        clears("onTurmericContainer", Palette.OnOliveContainer, Palette.OliveContainer, 7.0)
    }

    @Test
    fun `primary containers stay distinguishable from the paper`() {
        // A wash that is invisible is a bug, not a subtle choice.
        assertTrue(Palette.SaffronContainer != Palette.Paper)
        assertTrue(Palette.TurquoiseContainer != Palette.Paper)
        assertTrue(Palette.OliveContainer != Palette.Paper)
    }

    // ---- dark -------------------------------------------------------------

    @Test
    fun `dark body ink clears seven to one on the night paper`() {
        clears("nightInk/nightPaper", Palette.NightInk, Palette.NightPaper, 7.0)
        clears("nightInk/nightCard", Palette.NightInk, Palette.NightCard, 7.0)
    }

    @Test
    fun `dark secondary text clears four and a half to one`() {
        clears("nightInk2/nightPaper", Palette.NightInk2, Palette.NightPaper, 4.5)
        clears("nightInk3/nightPaper", Palette.NightInk3, Palette.NightPaper, 4.5)
    }

    @Test
    fun `dark accents carry dark labels`() {
        // The night accents are light tints, so their labels are dark.
        val night = mapOf(
            "nightPomegranate" to Palette.Gold,
            "nightHerb" to Palette.NightTurquoise,
            "nightTurmeric" to Palette.NightOlive,
        )
        night.forEach { (name, tint) ->
            val best = ThemeTokens.bestAchievable(tint)
            assertTrue("$name has no readable label: $best", best >= 4.5)
        }
    }

    @Test
    fun `dark container text pairs clear seven to one`() {
        clears("onNightPomContainer", Palette.OnGoldContainer, Palette.GoldContainer, 7.0)
        clears("onNightHerbContainer", Palette.OnNightTurquoiseContainer, Palette.NightTurquoiseContainer, 7.0)
        clears("onNightTurmericContainer", Palette.OnNightOliveContainer, Palette.NightOliveContainer, 7.0)
    }

    // ---- the scheme as a whole -------------------------------------------

    @Test
    fun `the light scheme pairs text with the surface it sits on`() {
        // Same assertions ThemeTokensTest makes over synthetic bases, now
        // over the real palette: the scheme's own numbers must hold too.
        val base = lightColorScheme(
            primary = Palette.Saffron,
            onPrimary = Color.White,
            secondary = Palette.Turquoise,
            onSecondary = Color.White,
            tertiary = Palette.Olive,
            onTertiary = Color.White,
            background = Palette.Paper,
            onBackground = Palette.Ink,
            surface = Palette.Paper,
            onSurface = Palette.Ink,
            surfaceVariant = Color(0xFFEFE7DA),
            onSurfaceVariant = Palette.Ink2,
            outline = Color(0xFF86765C),
        )
        val out = buildScheme(base, accent = null, highContrast = false)
        assertTrue(ratio(out.onBackground, out.background) >= 7.0)
        assertTrue(ratio(out.onSurface, out.surface) >= 7.0)
        assertTrue(ratio(out.onSurfaceVariant, out.surfaceVariant) >= 4.5)
    }
}
