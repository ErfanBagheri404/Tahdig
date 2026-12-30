# Full visual overhaul — design → app

Branch `design/review-overhaul`. Goal: every screen in the app matches the
approved design source, not approximately — geometry, type, colour, copy,
iconography, motion.

## 1. Source of truth

| Rank | Source | Use |
|---|---|---|
| 1 | `scripts/design/screens.py` | Exact composition. Values are dp at 390×844, RTL. |
| 2 | `scripts/design/kit.py` (LIGHT/NIGHT, header, tabbar, components) | Tokens + shell geometry. |
| 3 | `scripts/design/out/v_<frame>.png` | Visual reference for the rendered frame. |
| 4 | `docs/DESIGN.md` | House rules: motion, a11y, no stock M3, no tracking. |
| 5 | App code | Behaviour and real data only. Never invent product behaviour. |

All 34 frames exist. 32 content frames + `foundations` + `components`.

## 2. Audit — what is actually wrong

1. **Palette is the old pomegranate system.** `Palette.kt` has `Saffron = #A61E3C`
   (pink), green "turquoise" `#3E7A3B`, paper `#FBF7F0`. Design is saffron
   `#A84E06`, Persian teal `#0F6E67`, paper `#F6F0E4`. Every screen is off-brand
   at the token level. This is the root cause, not a per-screen problem.
2. **Theme slots drift.** `Theme.kt` hardcodes `surfaceContainer*`/`inverseSurface`
   values outside `Palette`, so cards and nav surfaces don't follow tokens.
3. **Type scale is Latin-sized.** Design uses 46/28/24/19/16/13/12/11/10 with
   Persian line heights. App scale runs 16 body / 30 line, so density and
   hierarchy don't match anywhere.
4. **Screens still use stock M3 surfaces/buttons/top bars** and ad-hoc spacing
   constants; kit exists but is not applied consistently.
5. **Motion is partial** (4 screens). Design contract requires spring feedback,
   staggered entrances, reduced-motion fallback everywhere.
6. **Shell mismatch:** tab bar is close but not the design capsule (inset, 64dp,
   90dp selected pill, 10sp labels); top bar differs in height/actions.
7. **Minor gaps:** no shared photo-card/hero primitive, no button variants,
   nutrition bars/rings/heatmap drawn ad hoc.

Mapping is 1:1. `FavoritesScreen`, `OccasionsScreen`, `CuisineMap` list state
have no dedicated frame: keep behaviour, inherit tokens/kit, no invention.

## 3. Work packages

### P0 — Tokens (blocks everything)

`ui/theme/Palette.kt`, `Theme.kt`, `ThemeTokens.kt`, `Shapes.kt`, `Fonts.kt`,
`Elevation.kt`, `NavItem.kt`.

Exact values (from `kit.py`):

```
LIGHT bg #F6F0E4  card #FFFCF6  card2 #EFE3CE  ink #2A1E10  muted #6B5F4A
      faint #93866C  hair #E2D2B2  primary #A84E06  onPrimary #FFF8ED
      soft #F4E1C3  accent #0F6E67  accentSoft #D9EBE7  danger #8F2D4A
      nav #FFFDF8  shadow 0.06 black
NIGHT bg #100C06  card #221B10  card2 #2C2415  ink #F7EEDC  muted #C4B69E
      faint #8F8067  hair #3B3120  primary #F2B23E  onPrimary #221803
      soft #3A2C13  accent #5FD0C4  accentSoft #12332F  danger #F08CA6
      nav #191307  shadow 0.50 black
```

- Map every M3 `colorScheme` slot to a palette value; zero literals in `Theme.kt`.
- Type: display 46, h1 28, h2 24, h3 19, title 16, body 13, meta 12, label 11,
  micro 10. Weights per script (Bold/SemiBold/Medium/Regular). Line height
  ≈1.55 body, 1.35 headings. No letterSpacing.
- Radii: cards 20, large photo 24–28, buttons 16, pills full, sheets 28 top.
- Lamp glow becomes gold alpha, not pink.
- Keep existing public names; screens must compile unchanged through P0.
- Update `docs/DESIGN.md` table if any value differs.

### P1 — Kit + shell

- `TahdigTopBar`: 40dp status area + 19sp title, optional 12sp sub, 36–38dp
  ghost icon actions on the left, back on the right, 20dp margins.
- Nav: floating 20dp side inset, 64dp height, 14dp bottom, selected 90×48 soft
  pill, active primary, inactive faint, icon 22, label 10. No M3 NavigationBar.
- Buttons: primary/secondary/ghost, 50dp, radius 16, icon+label, press spring.
  Adapt existing `TahdigControls.kt` without breaking call sites.
- Add only primitives screens actually need (photo card/hero scrim, ring,
  stat tile). Reuse `TahdigCard`, `TahdigListRow`, `TahdigSectionHeader`,
  `TahdigChip`, `TahdigSheet/Dialog`, switches, sliders, segmented tabs.
- Motion: spring press, 16–24ms stagger entrance, reduced-motion → snap.
- No screen-specific logic in the kit.

### P2 — Screens, two waves

Each task owns its files exclusively. No screen edits theme/ or kit/.
Preserve all ViewModel wiring, navigation, a11y (48dp targets, one stop per
row), RTL, and empty/loading/error states. Replace design demo data with the
screen's real state. Copy follows the design exactly; numerals Persian.

| # | Frame | Design fn | App file(s) |
|---|---|---|---|
| 1 | خانه / خانه — شب | `home` | `HomeScreen.kt` |
| 2 | جست‌وجو | `search` | `SearchScreen.kt` |
| 3 | کشف | `explore` | `ExploreScreen.kt` |
| 4 | دسته‌بندی‌ها | `categories` | `CategoryBrowseScreen.kt` |
| 5 | غذاهای منطقه‌ای | `regions` | `RegionDishesScreen.kt` |
| 6 | نقشهٔ آشپزی | `cookmap` | `CuisineMapScreen.kt` |
| 7 | تکنیک‌ها | `techniques` | `TechniquesScreen.kt` |
| 8 | جزئیات تکنیک | `technique_detail` | `TechniqueDetailScreen.kt` |
| 9 | جزئیات غذا / — شب | `food_detail` | `FoodDetailScreen.kt` |
| 10 | برچسب تغذیه | `nutrition_bars`, `nutrition_label` | `NutritionLabelPanel.kt` |
| 11 | حالت پخت — شب | `step_mode` | `StepModeScreen.kt` |
| 12 | تایمرها | `timers` | `TimerCenter.kt` |
| 13 | برنامهٔ هفتگی | `meal_plan` | `MealPlanScreen.kt` |
| 14 | لیست خرید | `shopping` | `ShoppingListScreen.kt` |
| 15 | آشپزخانهٔ من | `pantry` | `PantryScreen.kt` |
| 16 | باقی‌مانده‌ها | `leftovers` | `LeftoverScreen.kt` |
| 17 | دفتر خوراک | `diary` | `DiaryScreen.kt` |
| 18 | نقشهٔ پخت | `cookheatmap` | `CookHeatmapScreen.kt` |
| 19 | نشان‌ها | `badges` | `BadgesScreen.kt` |
| 20 | من | `profile` | `ProfileScreen.kt` |
| 21 | تنظیمات | `settings` | `SettingsScreen.kt` |
| 22 | برچسب‌ها | `tags` | `TagsManagerScreen.kt` |
| 23 | مجموعه‌ها | `collections` | `CollectionsScreen.kt` |
| 24 | مجموعه — جزئیات | `collection_detail` | `CollectionsScreen.kt` |
| 25 | افزودن به مجموعه | `add_to_collection` | `AddToCollectionSheet.kt` |
| 26 | وارد کردن دستور | `import_hub` | `ImportHubScreen.kt` |
| 27 | از لینک | `import_link` | `RecipeImportScreen.kt` |
| 28 | عکس از کتاب | `ocr_camera` | `OcrCapture.kt` |
| 29 | بارکد محصول | `barcode` | `BarcodeScreen.kt`, `BarcodeScanner.kt` |
| 30 | دفتر خاطرات | `journal` | `JournalList.kt` |
| 31 | ثبت خاطره | `journal_capture` | `JournalCaptureDialog.kt` |
| 32 | خوش‌آمد و سلیقه | `onboarding` | `OnboardingPager.kt`, `TastePickerPage.kt` |

Wave 1: 1–10. Wave 2: 11–32. Foundation ships before wave 1 merges; both run
in parallel because P0 keeps public APIs stable.

### P3 — Verification

- `./gradlew :app:compileDebugKotlin` per task; full `assembleDebug` per wave.
- Emulator 390×844-class: light + dark, RTL, long Persian text, font scale 1.3.
- Frame-by-frame screenshot compare against `out/v_*.png`; spacing tolerance 2dp.
- TalkBack: content descriptions, focus order, 48dp targets, no duplicate stops.
- Reduced Motion (animator scale 0): no entrance/fade remains.
- Contrast AA on every text/surface pair; danger only for destructive.
- No stock `Scaffold` top bars, `Card`, `Button`, `OutlinedTextField`,
  `NavigationBar` visible to users; no hardcoded colours/radii/type sizes.
- `rgba` shadows only via `Elevation`; lamp glow at most once per screen.

## 4. Definition of done (per screen)

1. Composition, order, spacing, copy, icons, and photo treatment match the
   design function. 2. All colours/type/radii come from theme tokens. 3. Press
   + entrance motion, reduced-motion safe. 4. Real state only. 5. Dark theme
   verified. 6. Compiles; no other file touched; no commit.

## 5. Out of scope

Product behaviour, new features, data model, backend, image sourcing (remote
URLs already exist), app icon, store assets. No dependency additions.
