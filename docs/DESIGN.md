# Tahdig design contract — «دستکنی / فانوس»

This file is the single source of truth for the app's visual language.
If a value isn't here or in `ui/theme/`, it's a bug.

## Direction

A Persian home-cooking app should feel like a kitchen at dusk: warm
lantern light on worn paper, hand-thrown tile underfoot. Not a tech
dashboard — a table set for dinner. The palette is built from three
real materials: molten saffron crust, Persian-tile turquoise, and ink
on warm paper. In the dark theme the lantern is lit — near-black
paper, molten gold, lifted turquoise.

## Non-negotiables

- **No stock Material defaults.** Every widget a user sees is a
  `Tahdig*` component (`ui/components/`). Stock M3 widgets may only
  appear inside those components, never in screens.
- **Persian connected script never carries negative letterSpacing.**
  Tracking breaks the joins; `Fonts.kt` carries none.
- **Farsi-only, forced RTL.**
- **Every animation respects Reduced Motion.** `LocalReduceMotion`
  (reads `Settings.Global.ANIMATOR_DURATION_SCALE == 0`) switches all
  motion tokens to `snap()`. No exception for "small" animations.
- **Springs, not tweens**, for anything a finger causes: presses,
  checks, chips, sheet and dialog entrances, tab indicators.

## Palette (contrast-verified)

| Role | Light | Dark («فانوس») |
|---|---|---|
| Paper (background) | `#F6F0E4` warm paper | `#120E07` warm near-black |
| Card / surface | white | `#241D11` |
| Primary (saffron / molten gold) | `#A84E06` | `#F2B23E` |
| Secondary (Persian-tile turquoise) | `#0F6E67` | `#5FD0C4` |
| Tertiary (olive) | olive | olive |
| Ink (on paper) | `#2A1E10` | `#F4EAD6` |
| Hairline / divider | `#D8C49E` | `#463A24` |

All text/background pairs meet WCAG AA. Category colors in
`FoodVisuals` and the user accent swatches are intentional domain
data, exempt from the palette.

## Signature moves

- **The lamp card.** The suggestion card is the one glowing object on
  the screen: gold container, lamp-glow shadow (`Elevation.lamp`),
  spring entrance. Nothing else glows.
- **Content swap.** Bottom-tab switches crossfade via `ContentSwap`,
  never jump-cut.
- **Sliding indicator.** `TahdigNavItem` and `TahdigSegmentedTabs`
  slide a single rounded indicator under the selection — no per-item
  pill flashing.

## Component kit (`ui/components/`)

`TahdigDialog` (spring entrance, hairline separators) ·
`TahdigSheet` (house radius, hairline pill handle) ·
`TahdigSwitch` (52×32 track, 26dp thumb, spring travel) ·
`TahdigSlider` · `TahdigChip` · `TahdigCheckbox` (fill-only, pop-in
tick) · `TahdigProgressBar` (linear, rounded) · `TahdigTopBar` ·
`TahdigSegmentedTabs` · `TahdigNavItem`.

## Motion tokens (`Motion.kt`, `AppMotion.kt`)

Critically damped springs (`dampingRatio = 1f`), stiffness
MediumLow→200f, interruptible. `Motion.snappy()` for finger-caused
state changes, `Motion.appear()` for entrances. Reduced Motion →
`snap()` everywhere via `LocalReduceMotion`.

## Shape / elevation

Radii come only from `Radius` tokens (`Shapes.kt`); no bare dp
radii. Shadows only from `Elevation` tokens; the lamp-glow is the
only large one.
