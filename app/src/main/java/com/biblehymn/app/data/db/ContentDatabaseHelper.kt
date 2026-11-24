package com.biblehymn.app.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.biblehymn.app.data.model.BibleVersion
import com.biblehymn.app.data.model.Book
import com.biblehymn.app.data.model.DictionaryEntry
import com.biblehymn.app.data.model.Hymn
import com.biblehymn.app.data.model.HymnTheme
import com.biblehymn.app.data.model.HymnType
import com.biblehymn.app.data.model.Verse
import com.biblehymn.app.data.model.VerseSearchResult
import com.biblehymn.app.data.model.Versicle
import com.biblehymn.app.data.model.WorshipDoc
import java.io.File
import java.io.FileOutputStream

class ContentDatabaseHelper(private val context: Context) {

    companion object {
        private const val DB_NAME = "bible_hymn.db"
        private const val ASSET_DB_VERSION = 1
        private const val PREF_NAME = "content_db_meta"
        private const val KEY_DB_VERSION = "db_version"
    }

    @Volatile
    private var database: SQLiteDatabase? = null

    private fun getReadableDb(): SQLiteDatabase {
        database?.let { if (it.isOpen) return it }
        synchronized(this) {
            database?.let { if (it.isOpen) return it }
            ensureDatabaseCopied()
            val dbFile = context.getDatabasePath(DB_NAME)
            val db = SQLiteDatabase.openDatabase(
                dbFile.path,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
            database = db
            return db
        }
    }

    private fun ensureDatabaseCopied() {
        val dbFile = context.getDatabasePath(DB_NAME)
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val installedVer = prefs.getInt(KEY_DB_VERSION, 0)
        if (dbFile.exists() && dbFile.length() > 1024 * 1024 && installedVer == ASSET_DB_VERSION) {
            return
        }
        dbFile.parentFile?.mkdirs()
        val tmpFile = File(dbFile.parentFile, "$DB_NAME.tmp")
        context.assets.open(DB_NAME).use { input ->
            FileOutputStream(tmpFile).use { output ->
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    output.write(buffer, 0, read)
                }
                output.flush()
            }
        }
        if (dbFile.exists()) dbFile.delete()
        tmpFile.renameTo(dbFile)
        prefs.edit().putInt(KEY_DB_VERSION, ASSET_DB_VERSION).apply()
    }

    fun getAllBooks(): List<Book> {
        val db = getReadableDb()
        val list = mutableListOf<Book>()
        db.rawQuery(
            "SELECT id, testament, book_order, name_kr, name_kr_short, name_en, name_jp, name_cn, chapter_count, chosung FROM books ORDER BY id",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Book(
                        id = c.getInt(0),
                        testament = c.getInt(1),
                        bookOrder = c.getInt(2),
                        nameKr = c.getString(3),
                        nameKrShort = c.getString(4),
                        nameEn = c.getString(5),
                        nameJp = c.getString(6),
                        nameCn = c.getString(7),
                        chapterCount = c.getInt(8),
                        chosung = c.getString(9)
                    )
                )
            }
        }
        return list
    }

    fun getChapterVerses(
        version: BibleVersion,
        bookId: Int,
        chapter: Int,
        parallelVersion: BibleVersion? = null
    ): List<Verse> {
        val db = getReadableDb()
        val primary = mutableListOf<Pair<Int, String>>()
        db.rawQuery(
            "SELECT verse, text FROM verses WHERE version = ? AND book_id = ? AND chapter = ? ORDER BY verse",
            arrayOf(version.code, bookId.toString(), chapter.toString())
        ).use { c ->
            while (c.moveToNext()) {
                primary.add(c.getInt(0) to c.getString(1))
            }
        }

        val parallelMap = if (parallelVersion != null && parallelVersion != version) {
            val map = HashMap<Int, String>()
            db.rawQuery(
                "SELECT verse, text FROM verses WHERE version = ? AND book_id = ? AND chapter = ? ORDER BY verse",
                arrayOf(parallelVersion.code, bookId.toString(), chapter.toString())
            ).use { c ->
                while (c.moveToNext()) {
                    map[c.getInt(0)] = c.getString(1)
                }
            }
            map
        } else null

        return primary.map { (v, t) ->
            Verse(
                bookId = bookId,
                chapter = chapter,
                verse = v,
                text = t,
                parallelText = parallelMap?.get(v)
            )
        }
    }

    /**
     * scope: 0 = 전체, 1 = 구약, 2 = 신약, >100 = 특정 bookId (scope - 100)
     */
    fun searchBible(
        version: BibleVersion,
        query: String,
        scope: Int = 0,
        limit: Int = 300
    ): List<VerseSearchResult> {
        val tokens = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()

        val db = getReadableDb()
        val whereParts = mutableListOf("v.version = ?")
        val args = mutableListOf(version.code)

        when {
            scope == 1 -> whereParts.add("b.testament = 0")
            scope == 2 -> whereParts.add("b.testament = 1")
            scope > 100 -> {
                whereParts.add("v.book_id = ?")
                args.add((scope - 100).toString())
            }
        }

        for (tok in tokens) {
            whereParts.add("v.text LIKE ?")
            args.add("%$tok%")
        }

        val sql = """
            SELECT v.book_id, b.name_kr, b.name_kr_short, v.chapter, v.verse, v.text
            FROM verses v
            JOIN books b ON b.id = v.book_id
            WHERE ${whereParts.joinToString(" AND ")}
            ORDER BY v.book_id, v.chapter, v.verse
            LIMIT $limit
        """.trimIndent()

        val results = mutableListOf<VerseSearchResult>()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) {
                results.add(
                    VerseSearchResult(
                        bookId = c.getInt(0),
                        bookName = c.getString(1),
                        bookShort = c.getString(2),
                        chapter = c.getInt(3),
                        verse = c.getInt(4),
                        text = c.getString(5)
                    )
                )
            }
        }
        return results
    }

    fun getHymn(type: HymnType, number: Int): Hymn? {
        val db = getReadableDb()
        db.rawQuery(
            "SELECT id, number, title, title_chosung, lyrics, has_score FROM hymns WHERE type = ? AND number = ? LIMIT 1",
            arrayOf(type.code, number.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                return Hymn(
                    id = c.getInt(0),
                    type = type,
                    number = c.getInt(1),
                    title = c.getString(2),
                    titleChosung = c.getString(3),
                    lyrics = c.getString(4),
                    hasScore = c.getInt(5) == 1
                )
            }
        }
        return null
    }

    fun getAllHymns(type: HymnType): List<Hymn> {
        val db = getReadableDb()
        val list = mutableListOf<Hymn>()
        db.rawQuery(
            "SELECT id, number, title, title_chosung, lyrics, has_score FROM hymns WHERE type = ? ORDER BY number",
            arrayOf(type.code)
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Hymn(
                        id = c.getInt(0),
                        type = type,
                        number = c.getInt(1),
                        title = c.getString(2),
                        titleChosung = c.getString(3),
                        lyrics = c.getString(4),
                        hasScore = c.getInt(5) == 1
                    )
                )
            }
        }
        return list
    }

    /**
     * mode: "all" (번호+제목+가사), "title" (제목+초성), "lyrics" (가사)
     */
    fun searchHymns(type: HymnType, query: String, mode: String = "all"): List<Hymn> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val db = getReadableDb()
        val num = trimmed.toIntOrNull()

        val (whereClause, args) = when (mode) {
            "title" -> {
                if (num != null) {
                    "type = ? AND (number = ? OR title LIKE ? OR title_chosung LIKE ?)" to
                        arrayOf(type.code, num.toString(), "%$trimmed%", "%$trimmed%")
                } else {
                    "type = ? AND (title LIKE ? OR title_chosung LIKE ?)" to
                        arrayOf(type.code, "%$trimmed%", "%$trimmed%")
                }
            }
            "lyrics" -> {
                val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
                val conds = mutableListOf("type = ?")
                val argList = mutableListOf(type.code)
                for (tok in tokens) {
                    conds.add("lyrics LIKE ?")
                    argList.add("%$tok%")
                }
                conds.joinToString(" AND ") to argList.toTypedArray()
            }
            else -> {
                if (num != null) {
                    "type = ? AND (number = ? OR title LIKE ? OR lyrics LIKE ?)" to
                        arrayOf(type.code, num.toString(), "%$trimmed%", "%$trimmed%")
                } else {
                    "type = ? AND (title LIKE ? OR title_chosung LIKE ? OR lyrics LIKE ?)" to
                        arrayOf(type.code, "%$trimmed%", "%$trimmed%", "%$trimmed%")
                }
            }
        }

        val list = mutableListOf<Hymn>()
        db.rawQuery(
            "SELECT id, number, title, title_chosung, lyrics, has_score FROM hymns WHERE $whereClause ORDER BY number LIMIT 200",
            args
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Hymn(
                        id = c.getInt(0),
                        type = type,
                        number = c.getInt(1),
                        title = c.getString(2),
                        titleChosung = c.getString(3),
                        lyrics = c.getString(4),
                        hasScore = c.getInt(5) == 1
                    )
                )
            }
        }
        return list
    }

    fun getHymnThemes(type: HymnType): List<HymnTheme> {
        val db = getReadableDb()
        val list = mutableListOf<HymnTheme>()
        db.rawQuery(
            "SELECT id, theme, area, start_num, end_num, count FROM hymn_themes WHERE type = ? ORDER BY id",
            arrayOf(type.code)
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    HymnTheme(
                        id = c.getInt(0),
                        type = type,
                        theme = c.getString(1),
                        area = c.getString(2),
                        startNum = c.getInt(3),
                        endNum = c.getInt(4),
                        count = c.getInt(5)
                    )
                )
            }
        }
        return list
    }

    fun getHymnsInRange(type: HymnType, startNum: Int, endNum: Int): List<Hymn> {
        val db = getReadableDb()
        val list = mutableListOf<Hymn>()
        db.rawQuery(
            "SELECT id, number, title, title_chosung, lyrics, has_score FROM hymns WHERE type = ? AND number BETWEEN ? AND ? ORDER BY number",
            arrayOf(type.code, startNum.toString(), endNum.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Hymn(
                        id = c.getInt(0),
                        type = type,
                        number = c.getInt(1),
                        title = c.getString(2),
                        titleChosung = c.getString(3),
                        lyrics = c.getString(4),
                        hasScore = c.getInt(5) == 1
                    )
                )
            }
        }
        return list
    }

    fun getVersicles(type: String): List<Versicle> {
        val db = getReadableDb()
        val list = mutableListOf<Versicle>()
        db.rawQuery(
            "SELECT id, number, title, content FROM versicles WHERE type = ? ORDER BY number",
            arrayOf(type)
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Versicle(
                        id = c.getInt(0),
                        type = type,
                        number = c.getInt(1),
                        title = c.getString(2),
                        content = c.getString(3)
                    )
                )
            }
        }
        return list
    }

    fun getWorshipDocs(): List<WorshipDoc> {
        val db = getReadableDb()
        val list = mutableListOf<WorshipDoc>()
        db.rawQuery(
            "SELECT doc_key, title, content FROM worship_docs ORDER BY id",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    WorshipDoc(
                        key = c.getString(0),
                        title = c.getString(1),
                        content = c.getString(2)
                    )
                )
            }
        }
        return list
    }

    fun searchDictionary(query: String, limit: Int = 100): List<DictionaryEntry> {
        val db = getReadableDb()
        val trimmed = query.trim()
        val list = mutableListOf<DictionaryEntry>()
        val cursor = if (trimmed.isEmpty()) {
            db.rawQuery("SELECT id, word, content FROM dictionary ORDER BY id LIMIT $limit", null)
        } else {
            db.rawQuery(
                "SELECT id, word, content FROM dictionary WHERE word LIKE ? OR word_chosung LIKE ? OR content LIKE ? ORDER BY CASE WHEN word = ? THEN 0 WHEN word LIKE ? THEN 1 ELSE 2 END, id LIMIT $limit",
                arrayOf("%$trimmed%", "%$trimmed%", "%$trimmed%", trimmed, "$trimmed%")
            )
        }
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(DictionaryEntry(c.getInt(0), c.getString(1), c.getString(2)))
            }
        }
        return list
    }
}
