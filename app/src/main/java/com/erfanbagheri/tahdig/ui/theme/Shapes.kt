package com.erfanbagheri.tahdig.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape scale. Material's baseline is 4/8/12/16/28dp, which reads as
 * generic Android; these are tuned to a warmer, rounder silhouette
 * that suits a kitchen app — a plate, a tagine, a rolled flatbread.
 *
 * The rule the scale encodes: the bigger the surface, the softer the
 * corner, but nothing reaches a pill unless it is a chip or a button.
 * A 28dp card would look like a bubble; a 4dp sheet like a spreadsheet.
 */
val TahdigShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/**
 * Named radii for the cases the five-step scale cannot express.
 *
 * These exist because "rounded" and "pill" are different ideas and
 * both are used constantly: a 999dp pill is a shape, not a size, and
 * picking it off the scale would be a lie.
 *
 * Call sites that need a full [androidx.compose.ui.graphics.Shape] wrap
 * these in RoundedCornerShape(...) — the token is the radius, not the
 * shape, which keeps `Radius.pill` usable for both corners and
 * CircleShape-ish cases without a second set of names.
 */
object Radius {
    /** Hairline-level: progress bars, tag corners, thumbnails. */
    val xs = 6.dp
    /** Small controls: badges, segmented items. */
    val sm = 10.dp
    /** Buttons, text fields, list rows. */
    val md = 16.dp
    /** The default card. */
    val lg = 20.dp
    /** Hero cards, photos, bottom sheets, the suggestion lamp. */
    val xl = 28.dp
    /** Full pill — chips, the FAB, switches. */
    val pill = 999.dp
}
