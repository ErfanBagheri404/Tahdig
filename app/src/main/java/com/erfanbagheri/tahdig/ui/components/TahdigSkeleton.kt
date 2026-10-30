package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.ShimmerBox

/**
 * Loading skeletons.
 *
 * The app's slow screens used to render plain text («در حال انتخاب…») or
 * nothing at all, so content arrived with a visible pop — that pop *is* the
 * perceived delay. A placeholder shaped like the thing that is coming keeps
 * the layout stable, so the screen reads as loaded and simply sharpens.
 *
 * Heights are fixed on purpose: matching the real rows is what removes the
 * jump. When a screen's real content grows taller than its skeleton the
 * difference shows, so each layout here mirrors its screen's spacing rhythm.
 */
object TahdigSkeleton {

    /** A single shimmering bar. */
    @Composable
    fun Bar(
        width: Dp,
        height: Dp,
        modifier: Modifier = Modifier,
        shape: Shape = RoundedCornerShape(Radius.xs),
    ) {
        ShimmerBox(
            modifier = modifier.size(width, height),
            shape = shape,
        )
    }

    /** A circle placeholder — avatars, dish thumbs, category glyphs. */
    @Composable
    fun Circle(size: Dp, modifier: Modifier = Modifier) {
        ShimmerBox(
            modifier = modifier.size(size),
            shape = RoundedCornerShape(Radius.pill),
        )
    }

    /** A block placeholder — the hero photo / a card. */
    @Composable
    fun Block(
        height: Dp,
        modifier: Modifier = Modifier,
        shape: Shape = RoundedCornerShape(Radius.md),
    ) {
        ShimmerBox(
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            shape = shape,
        )
    }

    /**
     * A list row: circle + two text bars, matching the 44–56dp rows used
     * across the app's lists.
     */
    @Composable
    fun ListRow(
        modifier: Modifier = Modifier,
        leading: Dp = 44.dp,
        titleWidth: Dp = 140.dp,
        subtitleWidth: Dp = 90.dp,
    ) {
        Row(
            modifier = modifier.padding(vertical = 10.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Circle(size = leading)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Bar(width = titleWidth, height = 14.dp)
                if (subtitleWidth > 0.dp) {
                    Bar(width = subtitleWidth, height = 11.dp)
                }
            }
        }
    }

    /**
     * A hero card skeleton — title bar, subtitle bar, and a block of body,
     * for the one card a screen is really about.
     */
    @Composable
    fun HeroCard(
        modifier: Modifier = Modifier,
        titleWidth: Dp = 160.dp,
        bodyHeight: Dp = 96.dp,
    ) {
        Column(modifier) {
            Bar(width = titleWidth, height = 20.dp)
            Spacer(Modifier.height(10.dp))
            Block(height = bodyHeight)
        }
    }

    /** A grid of dish cards, for screens that open onto a gallery. */
    @Composable
    fun Grid(columns: Int = 2, rows: Int = 4, modifier: Modifier = Modifier) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(rows) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    repeat(columns) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Block(height = 96.dp)
                            Bar(width = 100.dp, height = 13.dp)
                            Bar(width = 64.dp, height = 10.dp)
                        }
                    }
                }
            }
        }
    }

    /** A stack of shimmering rows — the default "loading a list" layout. */
    @Composable
    fun Rows(
        count: Int,
        modifier: Modifier = Modifier,
        leading: Dp = 44.dp,
    ) {
        Column(modifier) {
            repeat(count) { ListRow(modifier = Modifier.fillMaxWidth(), leading = leading) }
        }
    }

}

/** Convenience for `ColumnScope`: a shimmering vertical rhythm of N rows. */
@Composable
fun ColumnScope.SkeletonRows(count: Int, leading: Dp = 44.dp) {
    TahdigSkeleton.Rows(
        count = count,
        modifier = Modifier.fillMaxWidth(),
        leading = leading,
    )
}

/** Convenience for `RowScope`: a shimmering pair of chips. */
@Composable
fun RowScope.SkeletonChip(width: Dp = 76.dp) {
    TahdigSkeleton.Bar(
        width = width,
        height = 32.dp,
        shape = RoundedCornerShape(Radius.pill),
        modifier = Modifier,
    )
}