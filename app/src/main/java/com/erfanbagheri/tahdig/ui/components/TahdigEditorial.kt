package com.erfanbagheri.tahdig.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.erfanbagheri.tahdig.data.local.entity.FoodEntity
import com.erfanbagheri.tahdig.ui.theme.LocalHairline
import com.erfanbagheri.tahdig.ui.theme.LocalSkin
import com.erfanbagheri.tahdig.ui.theme.Radius
import com.erfanbagheri.tahdig.ui.theme.SkinType
import com.erfanbagheri.tahdig.ui.theme.pressScale
import com.erfanbagheri.tahdig.util.PersianText

/*
 * Editorial skin components for the redesign (Home / Dish detail / Cook mode).
 * Every piece is a Tahdig* component on LocalSkin tokens — no stock Material
 * widgets, no hardcoded colours, no bare dp radii.
 */

/** Persian difficulty label shared by the skin cards. */
fun difficultyFa(d: String): String = when (d.uppercase()) {
    "EASY" -> "آسان"
    "MEDIUM" -> "متوسط"
    "HARD" -> "سخت"
    else -> d
}

/** The two or three facts a listing card prints under its photo. */
fun dishFacts(food: FoodEntity): List<String> = buildList {
    if (food.prepTimeMin > 0) add(PersianText.toPersianDigits(food.prepTimeMin) + " دقیقه")
    if (food.difficulty.isNotBlank()) add(difficultyFa(food.difficulty))
    if (food.cuisine.isNotBlank()) add(cuisineFa(food.cuisine))
}

fun cuisineFa(c: String): String = when (c.uppercase()) {
    "IRANI" -> "ایرانی"
    "ITALIAN" -> "ایتالیایی"
    "CHINESE" -> "چینی"
    "TURKISH" -> "ترکی"
    "ARABIC" -> "عربی"
    "INDIAN" -> "هندی"
    "MEXICAN" -> "مکزیکی"
    "FRENCH" -> "فرانسوی"
    "JAPANESE" -> "ژاپنی"
    "AMERICAN" -> "آمریکایی"
    "MEDITERRANEAN" -> "مدیترانه‌ای"
    "INTERNATIONAL" -> "بین‌المللی"
    else -> c
}

/** Eyebrow + editorial headline, optional trailing action. No hairline — space does the work. */
@Composable
fun TahdigSectionHead(
    title: String,
    modifier: Modifier = Modifier,
    kicker: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val skin = LocalSkin.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            if (kicker != null) {
                Text(text = kicker, style = SkinType.kicker, color = skin.saffron)
            }
            Text(text = title, style = SkinType.headline, color = skin.ink)
        }
        if (trailing != null) trailing()
    }
}

/**
 * Listing card (Airbnb pattern): big photo, title and facts *under* the photo,
 * never text on top of the image. Whole card is one press-scale target.
 */
@Composable
fun TahdigListingCard(
    food: FoodEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 216.dp,
    badge: String? = null,
    overlay: (@Composable BoxScope.() -> Unit)? = null,
) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction),
    ) {
        Box {
            TahdigDishPhoto(
                foodId = food.id,
                imageUrl = food.imageUrl,
                categoryId = food.categoryId,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight),
                cornerRadius = Radius.xl,
                contentDescription = food.name,
            )
            if (badge != null) {
                Text(
                    text = badge,
                    style = SkinType.kicker,
                    color = skin.onSaffron,
                    modifier = Modifier
                        .padding(14.dp)
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(skin.saffron)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            overlay?.invoke(this)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = food.name,
            style = SkinType.headline,
            color = skin.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = dishFacts(food).joinToString("  ·  "),
            style = SkinType.meta,
            color = skin.ink2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Compact horizontal-rail card. */
@Composable
fun TahdigRailCard(
    food: FoodEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 164.dp,
) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .width(width)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction),
    ) {
        TahdigDishPhoto(
            foodId = food.id,
            imageUrl = food.imageUrl,
            categoryId = food.categoryId,
            modifier = Modifier
                .fillMaxWidth()
                .height(width * 0.74f),
            cornerRadius = Radius.md,
            contentDescription = food.name,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = food.name,
            style = SkinType.subhead,
            color = skin.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = dishFacts(food).take(2).joinToString("  ·  "),
            style = SkinType.meta,
            color = skin.ink2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Spotify-style quick tile: tonal circle + short label. */
@Composable
fun TahdigQuickTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.md))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(skin.paperDeep),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint ?: skin.saffron,
                modifier = Modifier.size(23.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = SkinType.kicker,
            color = skin.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Round control floating over a photograph. */
@Composable
fun TahdigOverlayButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    background: Color? = null,
) {
    val skin = LocalSkin.current
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(background ?: skin.paper.copy(alpha = 0.94f))
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: skin.ink,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Spotify-like "continue cooking" mini-player. */
@Composable
fun TahdigContinueBar(
    foodId: Long,
    foodName: String,
    imageUrl: String?,
    categoryId: Long,
    stepLabel: String,
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val skin = LocalSkin.current
    val hairline = LocalHairline.current
    val shape = RoundedCornerShape(Radius.lg)
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(skin.card)
            .border(hairline, skin.hairline, shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .pressScale(interaction)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TahdigDishPhoto(
            foodId = foodId,
            imageUrl = imageUrl,
            categoryId = categoryId,
            modifier = Modifier.size(54.dp),
            cornerRadius = Radius.md,
            contentDescription = null,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(text = "ادامهٔ پخت", style = SkinType.kicker, color = skin.saffron)
            Text(
                text = foodName,
                style = SkinType.subhead,
                color = skin.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(Radius.pill))
                    .background(skin.paperDeep),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                        .height(4.dp)
                        .clip(RoundedCornerShape(Radius.pill))
                        .background(skin.saffron),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(text = stepLabel, style = SkinType.meta, color = skin.ink2)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(skin.saffron),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = skin.onSaffron,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/** Streak badge — flame in a soft saffron disc, chain copy beside it. */
@Composable
fun TahdigStreakBadge(days: Int, modifier: Modifier = Modifier) {
    val skin = LocalSkin.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(skin.saffronSoft)
            .padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(skin.saffron),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                tint = skin.onSaffron,
                modifier = Modifier.size(17.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(text = "زنجیرهٔ پخت", style = SkinType.kicker, color = skin.onSaffronSoft)
            Text(
                text = PersianText.toPersianDigits(days) + " روز پشت‌سرهم",
                style = SkinType.meta,
                color = skin.onSaffronSoft,
            )
        }
    }
}

/** Small tonal "pill" used on the newspaper-style kickers. */
@Composable
fun TahdigKickerPill(text: String, modifier: Modifier = Modifier, color: Color? = null) {
    val skin = LocalSkin.current
    val tint = color ?: skin.saffron
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.pill))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(text = text, style = SkinType.kicker, color = tint)
    }
}

/** Stat block: big numeral over a muted caption. */
@Composable
fun TahdigFigure(value: String, label: String, modifier: Modifier = Modifier, tint: Color? = null) {
    val skin = LocalSkin.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = SkinType.headline, color = tint ?: skin.ink)
        Text(text = label, style = SkinType.kicker, color = skin.ink2)
    }
}

/** Convenience for screens that need a RowScope-filled decorative spacer. */
@Composable
fun RowScope.TahdigSpacer(weight: Float = 1f) = Spacer(Modifier.weight(weight))
