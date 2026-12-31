package com.erfanbagheri.tahdig.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.erfanbagheri.tahdig.data.prefs.SettingsStore

/**
 * Every Material 3 role is named explicitly, on purpose.
 *
 * A role left unset falls back to the M3 baseline — the lavender-grey
 * scheme Google ships — and that fallback is exactly the "default
 * stuff" the redesign is here to remove. Naming all of them means a
 * component nobody has looked at yet is still on-palette.
 */
private val LightColors = lightColorScheme(
    primary = Palette.Saffron,
    onPrimary = Palette.OnSaffron,
    primaryContainer = Palette.SaffronContainer,
    onPrimaryContainer = Palette.OnSaffronContainer,
    inversePrimary = Palette.Gold,

    secondary = Palette.Turquoise,
    onSecondary = Palette.OnTurquoise,
    secondaryContainer = Palette.TurquoiseContainer,
    onSecondaryContainer = Palette.OnTurquoiseContainer,

    tertiary = Palette.Olive,
    onTertiary = Palette.OnTurquoise,
    tertiaryContainer = Palette.OliveContainer,
    onTertiaryContainer = Palette.OnOliveContainer,

    background = Palette.Paper,
    onBackground = Palette.Ink,
    surface = Palette.Paper,
    onSurface = Palette.Ink,

    // The container ladder is the elevation story: cards are white
    // (a plate on the paper), and each step up warms rather than greys.
    surfaceContainerLowest = Palette.Card,
    surfaceContainerLow = Palette.Card,
    surfaceContainer = Palette.Surface,
    surfaceContainerHigh = Palette.Card2,
    surfaceContainerHighest = Palette.Card2,
    surfaceVariant = Palette.Card2,
    onSurfaceVariant = Palette.Ink2,
    surfaceDim = Palette.Paper,
    surfaceBright = Palette.Card,
    surfaceTint = Palette.Saffron,

    inverseSurface = Palette.Ink,
    inverseOnSurface = Palette.Nav,

    error = Palette.ScoreRed,
    onError = Palette.OnSaffron,
    errorContainer = Palette.ErrorContainer,
    onErrorContainer = Palette.OnErrorContainer,

    outline = Palette.Ink3,
    outlineVariant = Palette.Divider,
    scrim = Palette.Scrim,
)

private val DarkColors = darkColorScheme(
    primary = Palette.Gold,
    onPrimary = Palette.OnGold,
    primaryContainer = Palette.GoldContainer,
    onPrimaryContainer = Palette.OnGoldContainer,
    inversePrimary = Palette.Saffron,

    secondary = Palette.NightTurquoise,
    onSecondary = Palette.OnGold,
    secondaryContainer = Palette.NightTurquoiseContainer,
    onSecondaryContainer = Palette.OnNightTurquoiseContainer,

    tertiary = Palette.NightOlive,
    onTertiary = Palette.OnGold,
    tertiaryContainer = Palette.NightOliveContainer,
    onTertiaryContainer = Palette.OnNightOliveContainer,

    background = Palette.NightPaper,
    onBackground = Palette.NightInk,
    surface = Palette.NightPaper,
    onSurface = Palette.NightInk,

    surfaceContainerLowest = Palette.NightNav,
    surfaceContainerLow = Palette.NightCard,
    surfaceContainer = Palette.NightCard,
    surfaceContainerHigh = Palette.NightCard2,
    surfaceContainerHighest = Palette.NightCard2,
    surfaceVariant = Palette.NightCard2,
    onSurfaceVariant = Palette.NightInk2,
    surfaceDim = Palette.NightNav,
    surfaceBright = Palette.NightCard2,
    surfaceTint = Palette.Gold,

    inverseSurface = Palette.NightInk,
    inverseOnSurface = Palette.OnGold,

    error = Palette.NightScoreRed,
    onError = Palette.OnGold,
    errorContainer = Palette.NightErrorContainer,
    onErrorContainer = Palette.OnNightErrorContainer,

    outline = Palette.NightInk3,
    outlineVariant = Palette.NightDivider,
    scrim = Palette.Scrim,
)

/**
 * Hairline weight in dp. Components read this instead of hard-coding `1.dp`,
 * which is what makes the high-contrast switch (#128) reach them all at once —
 * a second value per site would drift the first time anyone edits one.
 */
val LocalHairline = staticCompositionLocalOf { 1.dp }

/**
 * The chosen accent, or null for the app default. Components that paint their
 * own category color (FoodVisuals) override it when this is set.
 */
val LocalAccent = staticCompositionLocalOf<Color?> { null }

/**
 * Screens that paint their own dark room (cook mode) flag this so the status
 * and nav bar icons flip to light even in the day theme; without it the dark
 * icons vanish on the espresso ground.
 */
object TahdigChrome {
    var cookMode by mutableStateOf(false)
}

@Composable
fun TahdigTheme(content: @Composable () -> Unit) {
    val themeMode by SettingsStore.themeMode.collectAsState()
    val accentHex by SettingsStore.accentHex.collectAsState()
    val highContrast by SettingsStore.highContrast.collectAsState()
    val systemDark = isSystemInDarkTheme()

    val darkTheme = when (themeMode) {
        ThemeTokens.LIGHT -> false
        ThemeTokens.DARK -> true
        else -> systemDark // system, or dynamic (darkness still follows the user)
    }

    val context = LocalContext.current
    val colorScheme = when {
        // #128: dynamic is a *mode*, not the default — below API 31 it falls
        // back to the fixed palettes rather than pretending the wallpaper was
        // read, and the settings row says so.
        ThemeTokens.isDynamic(themeMode) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else      -> LightColors
    }

    val accent = ThemeTokens.parseHex(accentHex)
    val finalScheme = buildScheme(colorScheme, accent, highContrast)
    val reduceMotion = rememberReduceMotion()

    // Status/nav bar icons follow the in-app skin, not the system uiMode:
    // forcing dark inside a light system otherwise leaves dark icons on the
    // night ground, unreadable. Cook mode is dark in every skin.
    val cookMode = TahdigChrome.cookMode
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val lightBars = !darkTheme && !cookMode
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = lightBars
                isAppearanceLightNavigationBars = lightBars
            }
        }
    }

    CompositionLocalProvider(
        LocalHairline provides ThemeTokens.hairlineDp(highContrast).dp,
        LocalAccent provides accent,
        LocalReduceMotion provides reduceMotion,
        LocalSkin provides if (darkTheme) NightSkin else LightSkin,
    ) {
        MaterialTheme(
            colorScheme = finalScheme,
            typography = TahdigTypography,
            shapes = TahdigShapes,
            content = content,
        )
    }
}

/**
 * Accent + high-contrast overlay, kept out of the composable so the issue's
 * acceptance («7:1 computed in test over theme tokens») has something to call.
 *
 * Accent recolors the primary family — switches, chips and pills all read
 * primary/primaryContainer, so they follow the swatch. High contrast then lifts
 * the text tokens above [ThemeTokens.TARGET_CONTRAST] against the surface they
 * sit on. Order matters: lifting first and recoloring after would undo it.
 */
fun buildScheme(
    base: ColorScheme,
    accent: Color?,
    highContrast: Boolean,
): ColorScheme {
    // primaryContainer is a 16% wash of the accent, so onPrimaryContainer is
    // lifted against that wash and not against the surface — reading it against
    // the surface would compute a ratio for a pairing that never appears.
    val container = accent?.copy(alpha = 0.16f) ?: base.primaryContainer
    val withAccent = if (accent == null) base else base.copy(
        primary = accent,
        onPrimary = ThemeTokens.readableOn(accent, listOf(Color.White, Color.Black)),
        primaryContainer = container,
        onPrimaryContainer = ThemeTokens.ensureContrast(accent, container),
    )
    if (!highContrast) return withAccent

    // Two different bars, deliberately:
    //  · text on surfaces aims at 7:1 — the surfaces are near-black/near-white,
    //    so the number is reachable and the issue's acceptance holds there;
    //  · labels on primary/secondary/tertiary aim at what the color actually
    //    admits (see ThemeTokens.achievableTarget) — no hand-picked brand color
    //    can deliver 7:1 to both a light and a dark label at once.
    return withAccent.copy(
        onBackground = ThemeTokens.ensureContrast(withAccent.onBackground, withAccent.background),
        onSurface = ThemeTokens.ensureContrast(withAccent.onSurface, withAccent.surface),
        onSurfaceVariant = ThemeTokens.ensureContrast(withAccent.onSurfaceVariant, withAccent.surfaceVariant),
        onPrimary = ThemeTokens.ensureContrast(
            withAccent.onPrimary, withAccent.primary,
            ThemeTokens.achievableTarget(withAccent.primary),
        ),
        onSecondary = ThemeTokens.ensureContrast(
            withAccent.onSecondary, withAccent.secondary,
            ThemeTokens.achievableTarget(withAccent.secondary),
        ),
        onTertiary = ThemeTokens.ensureContrast(
            withAccent.onTertiary, withAccent.tertiary,
            ThemeTokens.achievableTarget(withAccent.tertiary),
        ),
        outline = ThemeTokens.ensureContrast(withAccent.outline, withAccent.surface),
        outlineVariant = ThemeTokens.ensureContrast(withAccent.outlineVariant, withAccent.surfaceVariant),
    )
}
