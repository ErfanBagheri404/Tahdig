package com.erfanbagheri.tahdig.util

import android.database.sqlite.SQLiteDatabase
import java.io.File

/**
 * #30 — merge-restore for the encrypted library bundle, adapted from Hesab
 * (Abolfazlrwm/hesab, MIT): its `importBackup` never replaces what is on the
 * phone. Backup rows that are missing locally are inserted; a row that
 * already exists locally is left alone, so edits made after the backup was
 * taken win.
 *
 * For Tahdig's `tahdig.db` that means:
 *
 * - Catalog tables (`categories`, `foods`) keep their ids — every other table
 *   points at foods by id — and only insert missing ids, so a locally edited
 *   dish is never overwritten by the backup's copy.
 * - Keyed state tables match on their natural key (`food_id` for favorites,
 *   ratings and cook progress; the slot for meal plan; `(foodId,
 *   ingredientHash)` for milestone checks; …): the local row wins, a backup
 *   row only lands where nothing exists locally.
 * - Log tables (journal, history, nutrition, shopping, caffeine, …) match on
 *   their natural key too, and the backup row is inserted with a fresh row id
 *   — never the backup's `id` — so an id collision with a local row cannot
 *   drop it or overwrite anything. A journal entry edited locally (same dish +
 *   timestamp) stays the local one.
 * - Tags and collections are matched by name; their join rows are re-pointed
 *   at the local id, so «سریع» on the backup and «سریع» on the phone are one
 *   tag, not two.
 * - A phone with no live database yet (fresh install) takes the backup DB as
 *   it is — there are no local edits to protect.
 *
 * The database merge is one transaction on the live DB: an error half way
 * leaves the library exactly as it was.
 */
object LibraryMerge {

    /**
     * A table the backup is merged into.
     *
     * [key] are natural-identity columns — matched with `IS` so a NULL key
     * still matches itself. [keepId] keeps the backup's `id` (only for the
     * catalog tables other rows reference).
     */
    private data class Rule(val table: String, val key: List<String>, val keepId: Boolean = false)

    private val RULES = listOf(
        // Catalog: ids are referenced by everything else; local rows win.
        Rule("categories", listOf("id"), keepId = true),
        Rule("foods", listOf("id"), keepId = true),
        // Keyed user state: the local row wins.
        Rule("favorites", listOf("food_id")),
        Rule("ratings", listOf("food_id")),
        Rule("cook_sessions", listOf("food_id")),
        Rule("recent_views", listOf("food_id")),
        Rule("milestone_checks", listOf("foodId", "ingredientHash")),
        Rule("meal_plan", listOf("weekStartEpochDay", "dayIndex", "mealSlot")),
        Rule("pantry", listOf("item")),
        Rule("barcode_scans", listOf("barcode")),
        Rule("water_log", listOf("epochDay")),
        Rule("weight_log", listOf("epochDay")),
        // Append logs: dedupe on the natural key, insert with a fresh row id.
        Rule("history", listOf("food_id", "timestamp", "meal_time")),
        Rule("journal", listOf("food_id", "timestamp")),
        Rule("nutrition_log", listOf("food_id", "day", "logged_at")),
        Rule("shopping_list", listOf("item")),
        Rule("shopping_trips", listOf("ended_at", "items_json")),
        Rule("caffeine_log", listOf("epochDay", "loggedAt", "mg", "label")),
    )

    /**
     * Merge the staged [backup] database into [live].
     *
     * @return rows added per table; tables that gained nothing are omitted,
     *   and an empty map means the bundle was taken wholesale (no live DB yet).
     */
    fun mergeDatabase(live: File, backup: File): Map<String, Int> {
        if (!live.isFile || !hasTable(live, "foods")) {
            // Nothing local to protect (fresh install): the bundle is the library.
            live.parentFile?.mkdirs()
            backup.copyTo(live, overwrite = true)
            File(live.path + "-wal").delete()
            File(live.path + "-shm").delete()
            return emptyMap()
        }
        val added = LinkedHashMap<String, Int>()
        SQLiteDatabase.openDatabase(live.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
            db.execSQL("ATTACH DATABASE ? AS bak", arrayOf(backup.path))
            db.beginTransaction()
            try {
                for (rule in RULES) {
                    val n = mergeByKey(db, rule)
                    if (n > 0) added[rule.table] = n
                }
                added += mergeTags(db)
                added += mergeCollections(db)
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            db.execSQL("DETACH DATABASE bak")
        }
        return added
    }

    /**
     * Merge `prefs/<name>` files from [stageDir] into the live `shared_prefs`
     * directory. Existing local keys are left untouched; a key the backup has
     * and the phone does not is copied verbatim.
     *
     * @return how many keys were added across all files.
     */
    fun mergePrefs(sharedPrefsDir: File, stageDir: File): Int {
        var added = 0
        for (name in LibraryBundle.PREF_FILES) {
            val staged = File(stageDir, "prefs/$name")
            if (!staged.isFile) continue
            val live = File(sharedPrefsDir, name)
            if (!live.isFile) {
                live.parentFile?.mkdirs()
                staged.copyTo(live, overwrite = true)
                added += prefsEntries(staged.readText()).size
                continue
            }
            val (merged, n) = mergePrefsXml(live.readText(), staged.readText())
            if (n > 0) {
                live.writeText(merged)
                added += n
            }
        }
        return added
    }

    /**
     * Merge one SharedPreferences XML file: backup entries whose key is
     * missing locally are appended verbatim before `</map>`; local entries are
     * never changed or removed.
     *
     * @return merged XML and the number of keys added.
     */
    fun mergePrefsXml(localXml: String, backupXml: String): Pair<String, Int> {
        val backupEntries = prefsEntries(backupXml)
        if (backupEntries.isEmpty()) return localXml to 0
        val localKeys = prefsEntries(localXml).mapTo(HashSet()) { it.first }
        val missing = backupEntries.filter { it.first !in localKeys }
        if (missing.isEmpty()) return localXml to 0
        val added = missing.joinToString("\n") { it.second }
        val close = localXml.lastIndexOf("</map>")
        val merged = if (close >= 0) {
            localXml.substring(0, close) + added + "\n" + localXml.substring(close)
        } else {
            // `<map />` (an empty prefs file) has no closing tag to insert before.
            val selfClosed = Regex("""<map\s*/>""").find(localXml) ?: return localXml to 0
            localXml.substring(0, selfClosed.range.first) + "<map>\n" + added + "\n</map>" +
                localXml.substring(selfClosed.range.last + 1)
        }
        return merged to missing.size
    }

    // -- internals -----------------------------------------------------------

    private fun mergeByKey(db: SQLiteDatabase, rule: Rule): Int {
        val localCols = columns(db, "main", rule.table) ?: return 0
        val backupCols = columns(db, "bak", rule.table) ?: return 0
        // Shared columns only: an older backup that lacks a newer column still
        // merges what it has, and the local schema is never touched.
        val common = localCols.filter { it in backupCols && (rule.keepId || it != "id") }
        val keys = rule.key.filter { it in common }
        if (common.isEmpty() || keys.isEmpty()) return 0
        val cols = common.joinToString(", ") { quote(it) }
        val select = common.joinToString(", ") { "b.${quote(it)}" }
        val match = keys.joinToString(" AND ") { "l.${quote(it)} IS b.${quote(it)}" }
        db.execSQL(
            "INSERT INTO main.${quote(rule.table)} ($cols) SELECT $select FROM bak.${quote(rule.table)} b " +
                "WHERE NOT EXISTS (SELECT 1 FROM main.${quote(rule.table)} l WHERE $match)",
        )
        return changes(db)
    }

    /** Tags by name, then food_tags re-pointed at the local tag id. */
    private fun mergeTags(db: SQLiteDatabase): Map<String, Int> {
        val out = LinkedHashMap<String, Int>()
        if (!hasColumns(db, "bak", "user_tags", "id", "name") ||
            !hasColumns(db, "main", "user_tags", "id", "name")
        ) {
            return out
        }
        db.execSQL(
            "INSERT INTO main.user_tags (name) SELECT b.name FROM bak.user_tags b " +
                "WHERE NOT EXISTS (SELECT 1 FROM main.user_tags l WHERE l.name = b.name)",
        )
        changes(db).takeIf { it > 0 }?.let { out["user_tags"] = it }
        if (hasColumns(db, "bak", "food_tags", "food_id", "tag_id") &&
            hasColumns(db, "main", "food_tags", "food_id", "tag_id")
        ) {
            db.execSQL(
                "INSERT INTO main.food_tags (food_id, tag_id) " +
                    "SELECT b.food_id, mt.id FROM bak.food_tags b " +
                    "JOIN bak.user_tags bt ON bt.id = b.tag_id " +
                    "JOIN main.user_tags mt ON mt.name = bt.name " +
                    "WHERE EXISTS (SELECT 1 FROM main.foods f WHERE f.id = b.food_id) " +
                    "AND NOT EXISTS (SELECT 1 FROM main.food_tags l " +
                    "WHERE l.food_id = b.food_id AND l.tag_id = mt.id)",
            )
            changes(db).takeIf { it > 0 }?.let { out["food_tags"] = it }
        }
        return out
    }

    /** Collections by name, then collection_food re-pointed at the local collection id. */
    private fun mergeCollections(db: SQLiteDatabase): Map<String, Int> {
        val out = LinkedHashMap<String, Int>()
        if (!hasColumns(db, "bak", "collections", "id", "name", "created_at") ||
            !hasColumns(db, "main", "collections", "id", "name", "created_at")
        ) {
            return out
        }
        db.execSQL(
            "INSERT INTO main.collections (name, created_at) " +
                "SELECT b.name, b.created_at FROM bak.collections b " +
                "WHERE NOT EXISTS (SELECT 1 FROM main.collections l WHERE l.name = b.name)",
        )
        changes(db).takeIf { it > 0 }?.let { out["collections"] = it }
        if (hasColumns(db, "bak", "collection_food", "collection_id", "food_id") &&
            hasColumns(db, "main", "collection_food", "collection_id", "food_id")
        ) {
            db.execSQL(
                "INSERT INTO main.collection_food (collection_id, food_id) " +
                    "SELECT mc.id, b.food_id FROM bak.collection_food b " +
                    "JOIN bak.collections bc ON bc.id = b.collection_id " +
                    "JOIN main.collections mc ON mc.name = bc.name " +
                    "WHERE EXISTS (SELECT 1 FROM main.foods f WHERE f.id = b.food_id) " +
                    "AND NOT EXISTS (SELECT 1 FROM main.collection_food l " +
                    "WHERE l.collection_id = mc.id AND l.food_id = b.food_id)",
            )
            changes(db).takeIf { it > 0 }?.let { out["collection_food"] = it }
        }
        return out
    }

    private fun hasTable(file: File, table: String): Boolean = runCatching {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
                arrayOf(table),
            ).use { it.moveToFirst() }
        }
    }.getOrDefault(false)

    private fun columns(db: SQLiteDatabase, schema: String, table: String): List<String>? {
        val cols = mutableListOf<String>()
        db.rawQuery("PRAGMA $schema.table_info(${quote(table)})", null).use { c ->
            val nameAt = c.getColumnIndex("name")
            while (c.moveToNext()) cols += c.getString(nameAt)
        }
        return cols.ifEmpty { null }
    }

    private fun hasColumns(db: SQLiteDatabase, schema: String, table: String, vararg names: String): Boolean {
        val cols = columns(db, schema, table) ?: return false
        return names.all { it in cols }
    }

    private fun changes(db: SQLiteDatabase): Int =
        db.rawQuery("SELECT changes()", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    private fun quote(id: String): String = "\"" + id.replace("\"", "\"\"") + "\""

    /**
     * Top-level entries inside `<map>` as (key, raw XML) pairs. The raw slice
     * is copied into the merged file verbatim, so every SharedPreferences type
     * (`string`, `int`, `boolean`, `set`, …) survives without re-encoding.
     */
    private fun prefsEntries(xml: String): List<Pair<String, String>> {
        val open = Regex("""<map\b[^>]*>""").find(xml) ?: return emptyList()
        if (open.value.endsWith("/>")) return emptyList()
        val bodyStart = open.range.last + 1
        val end = xml.lastIndexOf("</map>")
        if (end <= bodyStart) return emptyList()
        val entries = mutableListOf<Pair<String, String>>()
        var i = bodyStart
        while (i < end) {
            val lt = xml.indexOf('<', i)
            if (lt < 0 || lt >= end) break
            val tagEnd = tagClose(xml, lt)
            if (tagEnd < 0 || tagEnd >= end) break
            val tag = xml.substring(lt + 1, tagEnd)
            val selfClosing = tag.trimEnd().endsWith("/")
            val name = tag.substringBefore(' ').substringBefore('/').trim()
            val elementEnd = if (selfClosing) {
                tagEnd + 1
            } else {
                val close = xml.indexOf("</$name>", tagEnd)
                if (close < 0) break
                close + name.length + 3
            }
            if (elementEnd > end) break
            val key = Regex("""name="([^"]*)"""").find(tag)?.groupValues?.get(1)
            if (key != null) entries += key to xml.substring(lt, elementEnd)
            i = elementEnd
        }
        return entries
    }

    /** Index of the `>` closing the tag that starts at [start], honouring quoted attributes. */
    private fun tagClose(xml: String, start: Int): Int {
        var quote = '\u0000'
        for (i in start + 1 until xml.length) {
            val c = xml[i]
            if (quote != '\u0000') {
                if (c == quote) quote = '\u0000'
            } else when (c) {
                '"', '\'' -> quote = c
                '>' -> return i
            }
        }
        return -1
    }
}
