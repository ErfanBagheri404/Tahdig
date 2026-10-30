package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Elevation scale.
 *
 * Material's numbers (1/2/3/6/8dp) are flat grey shadows,
 * which look like a card on a spreadsheet. The house scale
 * reads warmer: the shadow is tinted toward the ink hue and
 * the values are softer, because the surfaces are warm too.
 *
 * The signature is [card]: the suggestion card sits a step
 * above a normal card and is the one place a shadow is
 * allowed to be *felt* rather than merely seen.
 */
object Elevation {
    /** List rows, pressed states. */
    val hairline = 1.dp
    /** Chips, tooltips, popup menus. */
    val chip = 2.dp
    /** Standard cards. */
    val card = 4.dp
    /** Suggestion card, dialogs, drag handles. */
    val lamp = 8.dp
    /** Bottom sheets, navigation bar. */
    val sheet = 12.dp
    /** FAB. */
    val fab = 16.dp
    /** Snackbars — above the sheet, never above a dialog. */
    val snackbar = 20.dp
}
