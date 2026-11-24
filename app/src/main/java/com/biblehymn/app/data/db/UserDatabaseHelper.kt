package com.biblehymn.app.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.biblehymn.app.data.model.BibleBookmark
import com.biblehymn.app.data.model.BibleHighlight
import com.biblehymn.app.data.model.BibleNote
import com.biblehymn.app.data.model.HymnBookmark
import com.biblehymn.app.data.model.HymnType

class UserDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "user_data.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE bible_bookmarks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                book_name TEXT NOT NULL,
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                verse_text TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                UNIQUE(book_id, chapter, verse)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE bible_highlights (
                book_id INTEGER NOT NULL,
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                color_index INTEGER NOT NULL,
                PRIMARY KEY (book_id, chapter, verse)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE bible_notes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                book_id INTEGER NOT NULL,
                book_name TEXT NOT NULL,
                chapter INTEGER NOT NULL,
                verse INTEGER NOT NULL,
                verse_text TEXT NOT NULL,
                note_content TEXT NOT NULL,
                updated_at INTEGER NOT NULL,
                UNIQUE(book_id, chapter, verse)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE bible_read_progress (
                book_id INTEGER NOT NULL,
                chapter INTEGER NOT NULL,
                read_at INTEGER NOT NULL,
                PRIMARY KEY (book_id, chapter)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE hymn_bookmarks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                hymn_type TEXT NOT NULL,
                number INTEGER NOT NULL,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                UNIQUE(hymn_type, number)
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}

    // --- Bible Bookmarks ---
    fun toggleBibleBookmark(
        bookId: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        verseText: String
    ): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM bible_bookmarks WHERE book_id=? AND chapter=? AND verse=?",
            arrayOf(bookId.toString(), chapter.toString(), verse.toString())
        ).use { it.moveToFirst() }

        return if (exists) {
            db.delete(
                "bible_bookmarks",
                "book_id=? AND chapter=? AND verse=?",
                arrayOf(bookId.toString(), chapter.toString(), verse.toString())
            )
            false
        } else {
            val cv = ContentValues().apply {
                put("book_id", bookId)
                put("book_name", bookName)
                put("chapter", chapter)
                put("verse", verse)
                put("verse_text", verseText)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("bible_bookmarks", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun deleteBibleBookmark(id: Long) {
        writableDatabase.delete("bible_bookmarks", "id=?", arrayOf(id.toString()))
    }

    fun getAllBibleBookmarks(): List<BibleBookmark> {
        val list = mutableListOf<BibleBookmark>()
        readableDatabase.rawQuery(
            "SELECT id, book_id, book_name, chapter, verse, verse_text, created_at FROM bible_bookmarks ORDER BY created_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    BibleBookmark(
                        id = c.getLong(0),
                        bookId = c.getInt(1),
                        bookName = c.getString(2),
                        chapter = c.getInt(3),
                        verse = c.getInt(4),
                        verseText = c.getString(5),
                        createdAt = c.getLong(6)
                    )
                )
            }
        }
        return list
    }

    // --- Bible Highlights ---
    fun setHighlight(bookId: Int, chapter: Int, verse: Int, colorIndex: Int?) {
        val db = writableDatabase
        if (colorIndex == null) {
            db.delete(
                "bible_highlights",
                "book_id=? AND chapter=? AND verse=?",
                arrayOf(bookId.toString(), chapter.toString(), verse.toString())
            )
        } else {
            val cv = ContentValues().apply {
                put("book_id", bookId)
                put("chapter", chapter)
                put("verse", verse)
                put("color_index", colorIndex)
            }
            db.insertWithOnConflict("bible_highlights", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    fun getChapterHighlights(bookId: Int, chapter: Int): Map<Int, Int> {
        val map = mutableMapOf<Int, Int>()
        readableDatabase.rawQuery(
            "SELECT verse, color_index FROM bible_highlights WHERE book_id=? AND chapter=?",
            arrayOf(bookId.toString(), chapter.toString())
        ).use { c ->
            while (c.moveToNext()) {
                map[c.getInt(0)] = c.getInt(1)
            }
        }
        return map
    }

    fun getAllHighlights(): List<BibleHighlight> {
        val list = mutableListOf<BibleHighlight>()
        readableDatabase.rawQuery(
            "SELECT book_id, chapter, verse, color_index FROM bible_highlights ORDER BY book_id, chapter, verse",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(BibleHighlight(c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3)))
            }
        }
        return list
    }

    // --- Bible Notes ---
    fun saveNote(
        bookId: Int,
        bookName: String,
        chapter: Int,
        verse: Int,
        verseText: String,
        noteContent: String
    ) {
        val db = writableDatabase
        if (noteContent.isBlank()) {
            db.delete(
                "bible_notes",
                "book_id=? AND chapter=? AND verse=?",
                arrayOf(bookId.toString(), chapter.toString(), verse.toString())
            )
        } else {
            val cv = ContentValues().apply {
                put("book_id", bookId)
                put("book_name", bookName)
                put("chapter", chapter)
                put("verse", verse)
                put("verse_text", verseText)
                put("note_content", noteContent.trim())
                put("updated_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("bible_notes", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    fun deleteNote(id: Long) {
        writableDatabase.delete("bible_notes", "id=?", arrayOf(id.toString()))
    }

    fun getAllNotes(): List<BibleNote> {
        val list = mutableListOf<BibleNote>()
        readableDatabase.rawQuery(
            "SELECT id, book_id, book_name, chapter, verse, verse_text, note_content, updated_at FROM bible_notes ORDER BY updated_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    BibleNote(
                        id = c.getLong(0),
                        bookId = c.getInt(1),
                        bookName = c.getString(2),
                        chapter = c.getInt(3),
                        verse = c.getInt(4),
                        verseText = c.getString(5),
                        noteContent = c.getString(6),
                        updatedAt = c.getLong(7)
                    )
                )
            }
        }
        return list
    }

    // --- Bible Read Progress ---
    fun toggleChapterRead(bookId: Int, chapter: Int): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM bible_read_progress WHERE book_id=? AND chapter=?",
            arrayOf(bookId.toString(), chapter.toString())
        ).use { it.moveToFirst() }

        return if (exists) {
            db.delete("bible_read_progress", "book_id=? AND chapter=?", arrayOf(bookId.toString(), chapter.toString()))
            false
        } else {
            val cv = ContentValues().apply {
                put("book_id", bookId)
                put("chapter", chapter)
                put("read_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("bible_read_progress", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun getAllReadChapters(): Set<Pair<Int, Int>> {
        val set = mutableSetOf<Pair<Int, Int>>()
        readableDatabase.rawQuery("SELECT book_id, chapter FROM bible_read_progress", null).use { c ->
            while (c.moveToNext()) {
                set.add(c.getInt(0) to c.getInt(1))
            }
        }
        return set
    }

    // --- Hymn Bookmarks ---
    fun toggleHymnBookmark(type: HymnType, number: Int, title: String): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM hymn_bookmarks WHERE hymn_type=? AND number=?",
            arrayOf(type.code, number.toString())
        ).use { it.moveToFirst() }

        return if (exists) {
            db.delete("hymn_bookmarks", "hymn_type=? AND number=?", arrayOf(type.code, number.toString()))
            false
        } else {
            val cv = ContentValues().apply {
                put("hymn_type", type.code)
                put("number", number)
                put("title", title)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("hymn_bookmarks", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun getAllHymnBookmarks(): List<HymnBookmark> {
        val list = mutableListOf<HymnBookmark>()
        readableDatabase.rawQuery(
            "SELECT id, hymn_type, number, title, created_at FROM hymn_bookmarks ORDER BY number ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    HymnBookmark(
                        id = c.getLong(0),
                        hymnType = HymnType.fromCode(c.getString(1)),
                        number = c.getInt(2),
                        title = c.getString(3),
                        createdAt = c.getLong(4)
                    )
                )
            }
        }
        return list
    }
}
