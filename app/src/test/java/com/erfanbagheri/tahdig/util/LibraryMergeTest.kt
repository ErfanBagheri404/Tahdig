package com.erfanbagheri.tahdig.util

import android.database.sqlite.SQLiteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * #30 — merge-restore: the Hesab rule («never overwrite what is on the phone;
 * only fill what is missing») applied to tahdig.db and its prefs XML.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LibraryMergeTest {

    @get:Rule
    val temp = TemporaryFolder()

    // -- helpers -------------------------------------------------------------

    private fun createDb(name: String, setup: SQLiteDatabase.() -> Unit): File {
        val file = File(temp.root, name)
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.execSQL("CREATE TABLE foods (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
            db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
            db.setup()
        }
        return file
    }

    private fun SQLiteDatabase.journalTable() {
        execSQL(
            "CREATE TABLE journal (id INTEGER PRIMARY KEY AUTOINCREMENT, food_id INTEGER, " +
                "timestamp INTEGER, note TEXT, photo BLOB)",
        )
    }

    private fun SQLiteDatabase.tagsTables() {
        execSQL("CREATE TABLE user_tags (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        execSQL("CREATE UNIQUE INDEX index_user_tags_name ON user_tags (name)")
        execSQL(
            "CREATE TABLE food_tags (food_id INTEGER NOT NULL, tag_id INTEGER NOT NULL, " +
                "PRIMARY KEY (food_id, tag_id))",
        )
    }

    private fun SQLiteDatabase.collectionsTables() {
        execSQL("CREATE TABLE collections (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, created_at INTEGER)")
        execSQL("CREATE UNIQUE INDEX index_collections_name ON collections (name)")
        execSQL(
            "CREATE TABLE collection_food (collection_id INTEGER NOT NULL, food_id INTEGER NOT NULL, " +
                "PRIMARY KEY (collection_id, food_id))",
        )
    }

    private fun read(file: File, sql: String): List<String> =
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.rawQuery(sql, null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0) ?: "NULL") }
            }
        }

    // -- database ------------------------------------------------------------

    @Test
    fun `backup rows missing locally are added while local rows and edits are kept`() {
        val live = createDb("live.db") {
            journalTable()
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 10, 100, 'یادداشت محلی')")
        }
        val backup = createDb("backup.db") {
            journalTable()
            // Same dish + timestamp as the local row, but the older note: local edit wins.
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 10, 100, 'یادداشت قدیمی')")
            // A cook the phone never saw.
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (2, 11, 200, 'بکاپ')")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["journal"])
        assertEquals(
            listOf("10|یادداشت محلی", "11|بکاپ"),
            read(live, "SELECT food_id || '|' || note FROM journal ORDER BY food_id"),
        )
    }

    @Test
    fun `a backup row added next to a local row gets a fresh id`() {
        val live = createDb("live.db") {
            journalTable()
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 99, 999, 'بعدی')")
        }
        val backup = createDb("backup.db") {
            journalTable()
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 10, 100, 'بکاپ')")
        }

        LibraryMerge.mergeDatabase(live, backup)

        val ids = read(live, "SELECT id || ':' || food_id FROM journal ORDER BY id")
        assertEquals(listOf("1:99", "2:10"), ids)
    }

    @Test
    fun `a phone with no live database takes the backup as it is`() {
        val backup = createDb("backup.db") {
            journalTable()
            execSQL("INSERT INTO foods (id, name) VALUES (7, 'قورمه سبزی')")
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (3, 7, 100, 'بکاپ')")
        }
        val live = File(temp.root, "fresh/databases/tahdig.db")

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertTrue(added.isEmpty())
        assertTrue(live.isFile)
        assertEquals(listOf("7|قورمه سبزی"), read(live, "SELECT id || '|' || name FROM foods"))
        assertEquals(listOf("3|بکاپ"), read(live, "SELECT id || '|' || note FROM journal"))
    }

    @Test
    fun `keyed state keeps the local row and adds only missing keys`() {
        val live = createDb("live.db") {
            execSQL("CREATE TABLE favorites (food_id INTEGER PRIMARY KEY, is_blocked INTEGER NOT NULL)")
            execSQL("CREATE TABLE ratings (id INTEGER PRIMARY KEY AUTOINCREMENT, food_id INTEGER, stars INTEGER, note TEXT, updated_at INTEGER)")
            execSQL("CREATE TABLE cook_sessions (food_id INTEGER PRIMARY KEY, step_index INTEGER, remaining_ms INTEGER, paused INTEGER, updated_at INTEGER)")
            execSQL("CREATE TABLE meal_plan (id INTEGER PRIMARY KEY AUTOINCREMENT, weekStartEpochDay INTEGER, dayIndex INTEGER, mealSlot TEXT, foodId INTEGER)")
            execSQL("CREATE TABLE water_log (epochDay INTEGER PRIMARY KEY, ml INTEGER)")
            execSQL("CREATE TABLE weight_log (epochDay INTEGER PRIMARY KEY, kg REAL)")
            execSQL("INSERT INTO favorites VALUES (5, 1)")
            execSQL("INSERT INTO ratings (id, food_id, stars, note, updated_at) VALUES (1, 5, 5, 'عالی', 500)")
            execSQL("INSERT INTO cook_sessions VALUES (5, 2, 1000, 1, 600)")
            execSQL("INSERT INTO meal_plan (id, weekStartEpochDay, dayIndex, mealSlot, foodId) VALUES (1, 100, 0, 'lunch', 5)")
            execSQL("INSERT INTO water_log VALUES (20000, 500)")
            execSQL("INSERT INTO weight_log VALUES (20000, 71.5)")
        }
        val backup = createDb("backup.db") {
            execSQL("CREATE TABLE favorites (food_id INTEGER PRIMARY KEY, is_blocked INTEGER NOT NULL)")
            execSQL("CREATE TABLE ratings (id INTEGER PRIMARY KEY AUTOINCREMENT, food_id INTEGER, stars INTEGER, note TEXT, updated_at INTEGER)")
            execSQL("CREATE TABLE cook_sessions (food_id INTEGER PRIMARY KEY, step_index INTEGER, remaining_ms INTEGER, paused INTEGER, updated_at INTEGER)")
            execSQL("CREATE TABLE meal_plan (id INTEGER PRIMARY KEY AUTOINCREMENT, weekStartEpochDay INTEGER, dayIndex INTEGER, mealSlot TEXT, foodId INTEGER)")
            execSQL("CREATE TABLE water_log (epochDay INTEGER PRIMARY KEY, ml INTEGER)")
            execSQL("CREATE TABLE weight_log (epochDay INTEGER PRIMARY KEY, kg REAL)")
            // Older local values that must NOT overwrite the phone's.
            execSQL("INSERT INTO favorites VALUES (5, 0)")
            execSQL("INSERT INTO ratings (id, food_id, stars, note, updated_at) VALUES (1, 5, 2, 'قدیمی', 400)")
            execSQL("INSERT INTO cook_sessions VALUES (5, 0, 9000, 0, 100)")
            execSQL("INSERT INTO meal_plan (id, weekStartEpochDay, dayIndex, mealSlot, foodId) VALUES (1, 100, 0, 'lunch', 9)")
            execSQL("INSERT INTO water_log VALUES (20000, 900)")
            execSQL("INSERT INTO weight_log VALUES (20000, 80.0)")
            // Backup-only keys.
            execSQL("INSERT INTO favorites VALUES (6, 0)")
            execSQL("INSERT INTO favorites VALUES (7, 1)")
            execSQL("INSERT INTO ratings (id, food_id, stars, note, updated_at) VALUES (2, 6, 4, 'خوب', 450)")
            execSQL("INSERT INTO cook_sessions VALUES (6, 1, 3000, 0, 700)")
            execSQL("INSERT INTO meal_plan (id, weekStartEpochDay, dayIndex, mealSlot, foodId) VALUES (2, 100, 0, 'dinner', 7)")
            execSQL("INSERT INTO meal_plan (id, weekStartEpochDay, dayIndex, mealSlot, foodId) VALUES (3, 107, 0, 'lunch', 8)")
            execSQL("INSERT INTO water_log VALUES (20001, 300)")
            execSQL("INSERT INTO weight_log VALUES (20001, 70.0)")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(2, added["favorites"])
        assertEquals(1, added["ratings"])
        assertEquals(1, added["cook_sessions"])
        assertEquals(2, added["meal_plan"])
        assertEquals(1, added["water_log"])
        assertEquals(1, added["weight_log"])
        // Local values untouched.
        assertEquals(listOf("5|1", "6|0", "7|1"), read(live, "SELECT food_id || '|' || is_blocked FROM favorites ORDER BY food_id"))
        assertEquals(listOf("5|5|عالی", "6|4|خوب"), read(live, "SELECT food_id || '|' || stars || '|' || note FROM ratings ORDER BY food_id"))
        assertEquals(listOf("5:2:1000", "6:1:3000"), read(live, "SELECT food_id || ':' || step_index || ':' || remaining_ms FROM cook_sessions ORDER BY food_id"))
        assertEquals(
            listOf("100:0:lunch:5", "100:0:dinner:7", "107:0:lunch:8"),
            read(live, "SELECT weekStartEpochDay || ':' || dayIndex || ':' || mealSlot || ':' || foodId FROM meal_plan ORDER BY id"),
        )
        assertEquals(listOf("20000:500", "20001:300"), read(live, "SELECT epochDay || ':' || ml FROM water_log ORDER BY epochDay"))
        assertEquals(listOf("20000:71.5", "20001:70.0"), read(live, "SELECT epochDay || ':' || kg FROM weight_log ORDER BY epochDay"))
    }

    @Test
    fun `milestone checks match on food and ingredient hash`() {
        val live = createDb("live.db") {
            execSQL("CREATE TABLE milestone_checks (id INTEGER PRIMARY KEY AUTOINCREMENT, foodId INTEGER, ingredientHash TEXT, checkedAt INTEGER)")
            execSQL("INSERT INTO milestone_checks (foodId, ingredientHash, checkedAt) VALUES (5, 'h1', 600)")
        }
        val backup = createDb("backup.db") {
            execSQL("CREATE TABLE milestone_checks (id INTEGER PRIMARY KEY AUTOINCREMENT, foodId INTEGER, ingredientHash TEXT, checkedAt INTEGER)")
            execSQL("INSERT INTO milestone_checks (foodId, ingredientHash, checkedAt) VALUES (5, 'h1', 100)")
            execSQL("INSERT INTO milestone_checks (foodId, ingredientHash, checkedAt) VALUES (5, 'h2', 200)")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["milestone_checks"])
        assertEquals(listOf("h2:200", "h1:600"), read(live, "SELECT ingredientHash || ':' || checkedAt FROM milestone_checks ORDER BY checkedAt"))
    }

    @Test
    fun `history is deduped by content and new rows are appended`() {
        val live = createDb("live.db") {
            execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY AUTOINCREMENT, food_id INTEGER, timestamp INTEGER, meal_time TEXT)")
            execSQL("INSERT INTO history (id, food_id, timestamp, meal_time) VALUES (1, 5, 100, 'lunch')")
        }
        val backup = createDb("backup.db") {
            execSQL("CREATE TABLE history (id INTEGER PRIMARY KEY AUTOINCREMENT, food_id INTEGER, timestamp INTEGER, meal_time TEXT)")
            execSQL("INSERT INTO history (id, food_id, timestamp, meal_time) VALUES (9, 5, 100, 'lunch')")
            execSQL("INSERT INTO history (id, food_id, timestamp, meal_time) VALUES (10, 5, 200, 'dinner')")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["history"])
        assertEquals(listOf("100:lunch", "200:dinner"), read(live, "SELECT timestamp || ':' || meal_time FROM history ORDER BY timestamp"))
    }

    @Test
    fun `a backup from an older schema merges its shared columns and skips missing tables`() {
        val live = createDb("live.db") {
            journalTable()
            execSQL("CREATE TABLE barcode_scans (barcode TEXT PRIMARY KEY, name TEXT, image_url TEXT)")
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 10, 100, 'محلی')")
            execSQL("INSERT INTO barcode_scans VALUES ('111', 'قدیمی', 'u1')")
        }
        // Backup journal has no `photo` column and no barcode_scans table at all.
        val backup = createDb("backup.db") {
            execSQL("CREATE TABLE journal (id INTEGER PRIMARY KEY AUTOINCREMENT, food_id INTEGER, timestamp INTEGER, note TEXT)")
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (2, 11, 200, 'بکاپ')")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["journal"])
        assertFalse(added.containsKey("barcode_scans"))
        assertEquals(listOf("10:محلی:none", "11:بکاپ:none"), read(live, "SELECT food_id || ':' || note || ':' || IFNULL(photo, 'none') FROM journal ORDER BY food_id"))
        assertEquals(listOf("111:قدیمی"), read(live, "SELECT barcode || ':' || name FROM barcode_scans"))
    }

    @Test
    fun `tags are matched by name and joins point at the local tag id`() {
        val live = createDb("live.db") {
            tagsTables()
            execSQL("INSERT INTO foods (id, name) VALUES (1, 'A'), (2, 'B')")
            execSQL("INSERT INTO user_tags (id, name) VALUES (1, 'سریع')")
            execSQL("INSERT INTO food_tags VALUES (1, 1)")
        }
        val backup = createDb("backup.db") {
            tagsTables()
            execSQL("INSERT INTO foods (id, name) VALUES (1, 'A'), (2, 'B')")
            // Backup ids are shifted: تند=1, سریع=2 — the backup's 1 is NOT the local 1.
            execSQL("INSERT INTO user_tags (id, name) VALUES (1, 'تند')")
            execSQL("INSERT INTO user_tags (id, name) VALUES (2, 'سریع')")
            execSQL("INSERT INTO food_tags VALUES (2, 1), (2, 2)")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["user_tags"])
        assertEquals(2, added["food_tags"])
        assertEquals(listOf("1:سریع", "2:تند"), read(live, "SELECT id || ':' || name FROM user_tags ORDER BY id"))
        assertEquals(
            setOf("1:سریع", "2:سریع", "2:تند"),
            read(
                live,
                "SELECT ft.food_id || ':' || ut.name FROM food_tags ft JOIN user_tags ut ON ut.id = ft.tag_id",
            ).toSet(),
        )
    }

    @Test
    fun `collections are matched by name and joins point at the local collection id`() {
        val live = createDb("live.db") {
            collectionsTables()
            execSQL("INSERT INTO foods (id, name) VALUES (1, 'A'), (2, 'B')")
            execSQL("INSERT INTO collections (id, name, created_at) VALUES (1, 'عید', 10)")
            execSQL("INSERT INTO collection_food VALUES (1, 1)")
        }
        val backup = createDb("backup.db") {
            collectionsTables()
            execSQL("INSERT INTO foods (id, name) VALUES (1, 'A'), (2, 'B')")
            execSQL("INSERT INTO collections (id, name, created_at) VALUES (1, 'ناهار سریع', 50)")
            execSQL("INSERT INTO collections (id, name, created_at) VALUES (2, 'عید', 99)")
            execSQL("INSERT INTO collection_food VALUES (1, 2), (2, 1), (2, 2)")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["collections"])
        // (عید, food 1) already exists locally; the other two backup joins are new.
        assertEquals(2, added["collection_food"])
        // Local «عید» keeps its id=1 and created_at=10; the new one is added next.
        assertEquals(listOf("1:عید:10", "2:ناهار سریع:50"), read(live, "SELECT id || ':' || name || ':' || created_at FROM collections ORDER BY id"))
        assertEquals(
            listOf(
                "1:عید",
                "2:عید",
                "2:ناهار سریع",
            ),
            read(
                live,
                "SELECT cf.food_id || ':' || c.name FROM collection_food cf JOIN collections c ON c.id = cf.collection_id ORDER BY cf.food_id, c.name",
            ),
        )
    }

    @Test
    fun `joining a tag or a collection that points at a food missing locally adds nothing`() {
        val live = createDb("live.db") {
            tagsTables()
            execSQL("INSERT INTO foods (id, name) VALUES (1, 'A')")
            execSQL("INSERT INTO user_tags (id, name) VALUES (1, 'سریع')")
        }
        val backup = createDb("backup.db") {
            tagsTables()
            execSQL("INSERT INTO user_tags (id, name) VALUES (1, 'سریع'), (2, 'تند')")
            // Food 42 is not part of the backup's foods table either (dangling row).
            execSQL("INSERT INTO food_tags VALUES (42, 1), (42, 2)")
        }

        val added = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(1, added["user_tags"])
        assertFalse(added.containsKey("food_tags"))
        assertTrue(read(live, "SELECT food_id || ':' || tag_id FROM food_tags").isEmpty())
    }

    @Test
    fun `merging the same backup twice adds nothing the second time`() {
        val live = createDb("live.db") {
            journalTable()
            execSQL("INSERT INTO foods (id, name) VALUES (5, 'A')")
        }
        val backup = createDb("backup.db") {
            journalTable()
            execSQL("INSERT INTO foods (id, name) VALUES (5, 'A'), (6, 'B')")
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 5, 100, 'x'), (2, 5, 200, 'y')")
        }

        val first = LibraryMerge.mergeDatabase(live, backup)
        val second = LibraryMerge.mergeDatabase(live, backup)

        assertEquals(3, first.values.sum()) // foods 1, journal 2
        assertTrue(second.isEmpty())
        assertEquals(listOf("5", "6"), read(live, "SELECT id FROM foods ORDER BY id"))
        assertEquals(listOf("100", "200"), read(live, "SELECT timestamp FROM journal ORDER BY timestamp"))
    }

    // -- prefs ---------------------------------------------------------------

    @Test
    fun `prefs merge keeps local keys and adds only missing backup keys`() {
        val local = """<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="skin">night</string>
    <boolean name="vibrate" value="true" />
</map>
"""
        val backup = """<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="skin">day</string>
    <int name="streak" value="4" />
    <set name="allergens">
        <string>nuts</string>
        <string>dairy</string>
    </set>
</map>
"""

        val (merged, added) = LibraryMerge.mergePrefsXml(local, backup)

        assertEquals(2, added)
        assertTrue(merged.contains("<string name=\"skin\">night</string>"))
        assertFalse(merged.contains(">day<"))
        assertTrue(merged.contains("<int name=\"streak\" value=\"4\" />"))
        assertTrue(merged.contains("<set name=\"allergens\">"))
        assertTrue(merged.contains("<string>dairy</string>"))
        assertTrue(merged.trimEnd().endsWith("</map>"))

        // Idempotent: merging the same bundle again adds nothing.
        val (again, secondAdded) = LibraryMerge.mergePrefsXml(merged, backup)
        assertEquals(0, secondAdded)
        assertEquals(merged, again)
    }

    @Test
    fun `prefs merge upgrades an empty self-closed map tag`() {
        val local = """<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map />
"""
        val backup = """<map><string name="theme">dark</string></map>"""

        val (merged, added) = LibraryMerge.mergePrefsXml(local, backup)

        assertEquals(1, added)
        assertTrue(merged.contains("<string name=\"theme\">dark</string>"))
        assertTrue(merged.contains("</map>"))
        assertEquals(0, LibraryMerge.mergePrefsXml(merged, backup).second)
    }

    @Test
    fun `prefs merge returns the local file untouched when nothing is missing`() {
        val local = "<map>\n    <string name=\"a\">1</string>\n</map>\n"
        val backup = "<map><string name=\"a\">2</string></map>"
        val (merged, added) = LibraryMerge.mergePrefsXml(local, backup)
        assertEquals(0, added)
        assertEquals(local, merged)
    }

    @Test
    fun `mergePrefs merges existing files and copies new ones from the stage`() {
        val shared = File(temp.root, "shared_prefs").apply { mkdirs() }
        File(shared, "tahdig_settings.xml").writeText(
            "<map>\n    <string name=\"skin\">night</string>\n</map>\n",
        )
        val stage = File(temp.root, "stage").apply { mkdirs() }
        File(stage, "prefs").mkdirs()
        File(stage, "prefs/tahdig_settings.xml").writeText(
            "<map><string name=\"skin\">day</string><int name=\"streak\" value=\"4\" /></map>",
        )
        File(stage, "prefs/tahdig_widget.xml").writeText(
            "<map><int name=\"widget_bg\">2</int></map>",
        )

        val added = LibraryMerge.mergePrefs(shared, stage)

        assertEquals(2, added) // streak + widget_bg
        val settings = File(shared, "tahdig_settings.xml").readText()
        assertTrue(settings.contains(">night<"))
        assertTrue(settings.contains("name=\"streak\""))
        assertFalse(settings.contains(">day<"))
        assertEquals("<map><int name=\"widget_bg\">2</int></map>", File(shared, "tahdig_widget.xml").readText())
        // A pref file the bundle does not carry is left alone (timers absent here).
        assertFalse(File(shared, "tahdig_timers.xml").exists())
    }

    @Test
    fun `mergeDatabase does not touch the backup file`() {
        val live = createDb("live.db") { journalTable() }
        val backup = createDb("backup.db") {
            journalTable()
            execSQL("INSERT INTO journal (id, food_id, timestamp, note) VALUES (1, 10, 100, 'بکاپ')")
        }
        val before = backup.length()

        LibraryMerge.mergeDatabase(live, backup)

        assertEquals(before, backup.length())
        assertEquals(listOf("1:10"), read(backup, "SELECT id || ':' || food_id FROM journal"))
    }
}
