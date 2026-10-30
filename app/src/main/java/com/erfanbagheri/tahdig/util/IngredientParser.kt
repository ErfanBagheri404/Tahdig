package com.erfanbagheri.tahdig.util

/**
 * Parses a seed ingredient line into (quantity, unit, item) and merges duplicates.
 *
 * The seed stores ingredients as free text ("۲ پیمانه آرد", "پیاز", "۳ عدد تخم‌مرغ"),
 * so shopping-list entries inherit that mess: adding two dishes that both need onion
 * used to produce two separate "پیاز" rows.
 *
 * Handles ``(integer | decimal | ½ | ¼ | 1/2 | number word) + optional unit + item``.
 * Ranges and anything else that will not parse pass through as the item text
 * unchanged, which is the safe direction: an unparsed line still lands on the list,
 * just unmerged.
 */
object IngredientParser {

    /** Units that may follow a quantity. Longest first so "قاشق غذاخوری" wins over "قاشق". */
    private val UNITS = listOf(
        "قاشق غذاخوری", "قاشق چای‌خوری", "قاشق مرباخوری", "قاشق",
        "پیمانه", "فنجان", "لیوان",
        "کیلوگرم", "کیلو", "گرم",
        "میلی‌لیتر", "میلی لیتر", "میلی‌لیتر", "لیتر", "پوند", "اونس",
        "عدد", "حبه", "برگ", "شاخه", "دانه", "بسته", "قوطی", "ورق", "تکه",
        "مشت", "دسته", "چوب", "قطره", "نوک قاشق", "غرفه", "قلم",
        // ZWNJ-joined spellings — one token, so the split-word match above misses them.
        "نوک‌قاشق", "قاشق‌چای‌خوری", "قاشق‌غذاخوری", "قاشق‌مرباخوری",
    )

    /**
     * Shopping-list grouping buckets, matched against the item text.
     * First match wins, so order matters: more specific buckets first.
     */
    private val CATEGORIES: List<Pair<String, List<String>>> = listOf(
        "پروتئین" to listOf("گوشت", "مرغ", "ماهی", "تخم", "میگو", "کباب", "سوسیس", "کالباس", "جوجه"),
        "لبنیات" to listOf("شیر", "ماست", "پنیر", "کره", "خامه", "دوغ", "کشک", "سرشیر"),
        "سبزیجات" to listOf("پیاز", "سیر", "سیب‌زمینی", "گوجه", "خیار", "بادمجان", "کدو", "هویج", "فلفل دلمه", "قارچ", "کلم", "اسفناج", "سبزی", "نعنا", "جعفری", "شوید", "ریحان", "تره", "شنبلیله", "لیمو"),
        "حبوبات" to listOf("لوبیا", "نخود", "عدس", "ماش", "باقلا", "لپه"),
        "غلات" to listOf("برنج", "آرد", "نان", "ماکارونی", "رشته", "جو", "بلغور", "سمولینا"),
        "ادویه" to listOf("نمک", "زردچوبه", "زعفران", "دارچین", "زنجبیل", "فلفل", "سماق", "هل", "زیره", "آویشن", "ادویه", "رب"),
        "روغن و سس" to listOf("روغن", "سرکه", "سس", "آبلیمو", "عسل", "شکر", "قند"),
    )

    private const val OTHER = "سایر"

    /** One parsed ingredient line. `item` keeps its original spelling for display. */
    data class Parsed(
        val quantity: Double?,
        val unit: String?,
        val item: String,
    ) {
        /** Display form, e.g. "۳ پیمانه آرد" — quantity omitted when unknown. */
        fun display(): String {
            val q = quantity ?: return item
            val qty = if (q == q.toLong().toDouble()) q.toLong().toString() else q.toString()
            return listOf(PersianText.toPersianDigits(qty), unit.orEmpty(), item)
                .filter { it.isNotBlank() }
                .joinToString(" ")
        }
    }

    /**
     * Match key: normalized with all whitespace removed.
     *
     * [PersianText.normalize] strips ZWNJ but keeps the space it often stands for,
     * so "سیب‌زمینی" becomes one word and "سیب زمینی" two — they must still merge.
     */
    private fun key(raw: String): String =
        PersianText.normalize(raw).filterNot { it.isWhitespace() }

    /** Bucket name for grouping in the UI. Prefers the canonical aisle when known. */
    fun categoryOf(item: String): String {
        val k = PersianText.normalize(item)
        return CATEGORIES.firstOrNull { (_, words) -> words.any { k.contains(PersianText.normalize(it)) } }
            ?.first
            ?: OTHER
    }

    /**
     * Spelled-out quantities the international seed uses instead of digits —
     * «یک مشت گشنیز», «نصف پیمانه شکر». Without these the line never parses, so it
     * can never be resolved or merged and shows up as its own raw shopping row.
     */
    private val NUM_WORDS: Map<String, Double> = mapOf(
        "یک" to 1.0, "نیم" to 0.5, "نصف" to 0.5, "یک‌ونیم" to 1.5, "دو" to 2.0,
        "سه" to 3.0, "چهار" to 4.0, "پنج" to 5.0, "شش" to 6.0, "هفت" to 7.0,
        "هشت" to 8.0, "نه" to 9.0, "ده" to 10.0, "کمی" to 0.0, "مقداری" to 0.0,
    )

    /**
     * Words that describe how much without naming a unit — «مشت», «دسته». A line may
     * carry one before the ingredient («یک مشت گشنیز») or after the unit
     * («۱ دسته کوچک گشنیز»), so both passes check for them.
     */
    private val MEASURE_WORDS = setOf("مشت", "دسته", "بوته", "شاخه کوچک", "مشت کوچک")
    private val MEASURE_KEYS: Set<String> = MEASURE_WORDS.map { key(it) }.toSet()

    /**
     * Parse one line. A leading quantity — digits or a number word — becomes the
     * quantity; a following known unit word is split off; everything else is the item.
     *
     * The item is returned in its ORIGINAL spelling — normalization is only for
     * matching, and would otherwise turn "آرد" into "ارد" on screen.
     */
    /**
     * Unicode and written fractions. The seed writes half a teaspoon as
     * «½ قاشق چای‌خوری نمک»; if the fraction is not a quantity the whole line stays one
     * unparsed string and resolves as nothing — that alone was most of the seed's
     * unresolved vocabulary.
     */
    private val FRACTIONS = mapOf(
        "\u00bd" to 0.5, "\u2153" to 1.0 / 3.0, "\u2154" to 2.0 / 3.0,
        "\u00bc" to 0.25, "\u00be" to 0.75, "\u215b" to 0.125,
        "\u215c" to 0.375, "\u215d" to 0.625, "\u215e" to 0.875,
    )
    private val SLASH_FRACTION = Regex("""^(\d+)\s*/\s*(\d+)$""")

    /** Quantity of a leading token: digits, a unicode fraction, or «۱/۲». */
    private fun quantityOf(token: String): Double? {
        val t = PersianText.toAsciiDigits(token)
        if (t.isEmpty()) return null
        t.toDoubleOrNull()?.let { return it }
        FRACTIONS[t]?.let { return it }
        val m = SLASH_FRACTION.matchEntire(t) ?: return null
        val num = m.groupValues[1].toDoubleOrNull() ?: return null
        val den = m.groupValues[2].toDoubleOrNull() ?: return null
        return if (den == 0.0) null else num / den
    }

    /** Words that say how finely something was cut — never the ingredient. */
    private val ADVERB_WORDS = setOf("ریز", "درشت", "کوچک", "بزرگ", "متوسط", "خردشده", "کوبیده")
    private val ADVERB_KEYS: Set<String> = ADVERB_WORDS.map { key(it) }.toSet()

    /** Words that can precede a name and describe how it came — «بو تازه». */
    private val MODIFIER_WORDS = setOf("تازه", "خشک", "مانده", "مزه")
    private val MODIFIER_KEYS: Set<String> = MODIFIER_WORDS.map { key(it) }.toSet()

    /**
     * Names whose first word is also a unit — «برگ بو» (bay leaf), «چوب دارچین»
     * (cinnamon stick), «حبه سیر» (a garlic clove). Splitting the unit off would leave
     * the meaningless fragment «بو» / «دارچین» as the item, so these match whole,
     * before the unit pass.
     */
    private val NAME_COMPOUNDS = listOf("برگ بو", "چوب دارچین", "برگ مو", "برگ موز")
    private val COMPOUND_KEYS: List<List<String>> =
        NAME_COMPOUNDS.map { c -> c.split(' ').map { key(it) } }

    fun parse(raw: String): Parsed {
        val text = raw.trim()
        if (text.isEmpty()) return Parsed(null, null, "")

        val tokens = text.split(' ').filter { it.isNotBlank() }
        var qty = quantityOf(tokens.firstOrNull().orEmpty())
        var rest = tokens.drop(1)
        if (qty == null) {
            if (key(tokens.first()) in NUM_WORDS) {
                // «یک مشت گشنیز»: spelled-out quantity, keep going instead of bailing out.
                qty = NUM_WORDS[key(tokens.first())]
                // rest already dropped the number word, so the ingredient follows directly;
                // a measure word may sit between them («یک مشت گشنیز»).
                if (rest.size > 1 && key(rest.first()) in MEASURE_KEYS) {
                    rest = rest.drop(1)
                }
            } else {
                // A NAME_COMPOUND with no quantity in front («برگ بو», «چوب دارچین») is a
                // whole ingredient — never peel the first word off it.
                val wholeCompound = COMPOUND_KEYS.any { ct ->
                    tokens.size >= ct.size && tokens.take(ct.size).map { key(it) } == ct
                }
                if (wholeCompound) return Parsed(null, null, text)

                // Bare measure/unit word as the lead, no quantity in front
                // («نوک‌قاشق جوزِ هندی»، «مشت برگ موز»): drop the lead word so the
                // ingredient behind it can resolve. Otherwise bail out unchanged.
                val leadIsMeasure = key(tokens.first()) in MEASURE_KEYS
                    || key(tokens.first()) in ADVERB_KEYS
                    || UNITS.any { u -> key(u) == key(tokens.first()) }
                if (!leadIsMeasure || rest.isEmpty()) return Parsed(null, null, text)
                // rest already excludes the lead token (dropped from tokens above).
            }
        }
        if (rest.isEmpty()) return Parsed(null, null, text)


        // «۲ برگ بو»: the unit word belongs to the name. Recognised only when the
        // compound is the whole item (or is followed just by a parenthesised note), so
        // a real «۲ برگ نعنا» still splits into unit + item as before.
        val compound = COMPOUND_KEYS.firstOrNull { ct ->
            rest.size >= ct.size && rest.take(ct.size).map { key(it) } == ct &&
                (rest.size == ct.size || rest[ct.size].startsWith("(") ||
                    // «شاخه برگ بو تازه» — the compound is still the whole ingredient when
                    // only prep/measure qualifiers trail it.
                    rest.drop(ct.size).all { key(it) in MODIFIER_KEYS || key(it) in ADVERB_KEYS })
        }
        if (compound != null) return Parsed(qty, null, rest.take(compound.size).joinToString(" "))

        // Longest unit match wins, so "قاشق غذاخوری" is not truncated to "قاشق".
        val unit = UNITS.firstOrNull { u ->
            val uTokens = u.split(' ')
            rest.size >= uTokens.size &&
                rest.take(uTokens.size).map { key(it) } == uTokens.map { key(it) }
        }
        var itemTokens = if (unit != null) rest.drop(unit.split(' ').size) else rest
        // «۱ دسته کوچک گشنیز», «بسته کوچک ریحان ریز»: measure and fineness words
        // describe the ingredient, they are not it. Strip them from the front.
        // Trailing qualifiers stay in the item (they are useful on screen — «جعفری
        // درشت») and are peeled by IngredientRegistry.resolve for matching.
        while (itemTokens.size > 1 && (key(itemTokens.first()) in MEASURE_KEYS
                || key(itemTokens.first()) in ADVERB_KEYS)) {
            itemTokens = itemTokens.drop(1)
        }
        val item = itemTokens.joinToString(" ").trim()
        // "۲" alone is a quantity with no item — keep the original text instead of
        // producing an empty row.
        return if (item.isEmpty()) Parsed(null, null, text) else Parsed(qty, unit, item)
    }

    /** Identity of a merged entry: unit + item, normalized. Used to match existing rows. */
    fun mergeKey(unit: String?, item: String): String = key(unit.orEmpty()) + "|" + key(item)

    /**
     * Merge duplicates across every input line, summing quantities of the same
     * (unit, item). Lines that parsed to no quantity still dedupe by item text.
     *
     * Identity goes through [IngredientRegistry] so alias variants of one ingredient
     * («پیاز» / «پیاز قرمز» / "Red Onion") fold into a single row. Unknown items fall
     * back to the raw normalized key and behave exactly as before.
     *
     * Rows only combine when their units are compatible — equal, or one side stating
     * none. "۲ پیمانه آرد" and "۱۰۰ گرم آرد" are the same ingredient but not a summable
     * quantity, so they stay two rows rather than becoming an invented "۱۰۲ پیمانه".
     */
    fun merge(lines: List<String>): List<Parsed> {
        val parsed = lines.map { parse(it) }.filter { it.item.isNotBlank() }
        val result = mutableListOf<Parsed>()
        // Canonical group -> indices of the rows already emitted for it, so a later
        // line can find a compatible row to fold into.
        val groups = LinkedHashMap<String, MutableList<Int>>()

        for (p in parsed) {
            val group = IngredientRegistry.resolve(p.item)?.let { "id:" + it.id }
                ?: key(p.unit.orEmpty()) + "|" + key(p.item)
            val slot = groups[group]?.firstOrNull { idx ->
                val row = result[idx]
                row.unit == null || p.unit == null || key(row.unit) == key(p.unit)
            }
            if (slot == null) {
                result += p
                groups.getOrPut(group) { mutableListOf() } += result.lastIndex
                continue
            }
            val row = result[slot]
            // Only sum when both sides actually carry a quantity; otherwise the sum
            // would invent numbers the source never stated.
            val sum = if (row.quantity != null && p.quantity != null)
                row.quantity + p.quantity else row.quantity
            // First-seen unit and spelling win; they are the ones already on screen.
            result[slot] = row.copy(quantity = sum, unit = row.unit ?: p.unit)
        }
        return result
    }

    /** Group merged entries into display buckets, preserving insertion order within each. */
    fun group(entries: List<Parsed>): List<Pair<String, List<Parsed>>> {
        val buckets = linkedMapOf<String, MutableList<Parsed>>()
        for (e in entries) {
            buckets.getOrPut(categoryOf(e.item)) { mutableListOf() }.add(e)
        }
        // "سایر" always last so the meaningful buckets lead.
        return buckets.entries
            .sortedBy { if (it.key == OTHER) 1 else 0 }
            .map { it.key to it.value.toList() }
    }
}
