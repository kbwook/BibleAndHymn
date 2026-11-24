package com.biblehymn.app.data.model

enum class BibleVersion(val code: String, val displayName: String, val shortName: String) {
    KR0("kr0", "개역개정", "개역개정"),
    KR1("kr1", "개역한글", "개역한글"),
    EN0("en0", "영어 NIV", "NIV"),
    JP0("jp0", "일본어", "일어"),
    CN0("cn0", "중국어 번체", "중국어");

    companion object {
        fun fromCode(code: String): BibleVersion =
            entries.firstOrNull { it.code == code } ?: KR0
    }
}

enum class AppThemeMode(val code: String, val label: String) {
    LIGHT("light", "라이트"),
    SEPIA("sepia", "세피아"),
    DARK("dark", "다크");

    companion object {
        fun fromCode(code: String): AppThemeMode =
            entries.firstOrNull { it.code == code } ?: LIGHT
    }
}

enum class HymnType(val code: String, val label: String, val maxNumber: Int) {
    NEW("new", "새찬송가", 645);

    companion object {
        fun fromCode(code: String): HymnType = NEW
    }
}

data class Book(
    val id: Int,
    val testament: Int, // 0 = Old, 1 = New
    val bookOrder: Int,
    val nameKr: String,
    val nameKrShort: String,
    val nameEn: String,
    val nameJp: String,
    val nameCn: String,
    val chapterCount: Int,
    val chosung: String
) {
    fun displayName(version: BibleVersion): String = when (version) {
        BibleVersion.KR0, BibleVersion.KR1 -> nameKr
        BibleVersion.EN0 -> nameEn
        BibleVersion.JP0 -> nameJp
        BibleVersion.CN0 -> nameCn
    }
}

data class Verse(
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val parallelText: String? = null
)

data class VerseSearchResult(
    val bookId: Int,
    val bookName: String,
    val bookShort: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)

data class Hymn(
    val id: Int,
    val type: HymnType,
    val number: Int,
    val title: String,
    val titleChosung: String,
    val lyrics: String,
    val hasScore: Boolean
)

data class HymnTheme(
    val id: Int,
    val type: HymnType,
    val theme: String,
    val area: String,
    val startNum: Int,
    val endNum: Int,
    val count: Int
)

data class Versicle(
    val id: Int,
    val type: String, // "new" or "old"
    val number: Int,
    val title: String,
    val content: String
)

data class WorshipDoc(
    val key: String,
    val title: String,
    val content: String
)

data class DictionaryEntry(
    val id: Int,
    val word: String,
    val content: String
)

data class BibleBookmark(
    val id: Long,
    val bookId: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseText: String,
    val createdAt: Long
)

data class BibleHighlight(
    val bookId: Int,
    val chapter: Int,
    val verse: Int,
    val colorIndex: Int // 0..4
)

data class BibleNote(
    val id: Long,
    val bookId: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val verseText: String,
    val noteContent: String,
    val updatedAt: Long
)

data class HymnBookmark(
    val id: Long,
    val hymnType: HymnType,
    val number: Int,
    val title: String,
    val createdAt: Long
)

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val fontSizeSp: Float = 18f,
    val lineHeightMultiplier: Float = 1.6f,
    val primaryVersion: BibleVersion = BibleVersion.KR0,
    val parallelVersion: BibleVersion? = null,
    val invertScoreInDark: Boolean = true,
    val keepScreenOn: Boolean = true,
    val lastBookId: Int = 1,
    val lastChapter: Int = 1,
    val lastHymnType: HymnType = HymnType.NEW,
    val lastHymnNumber: Int = 1,
    val hymnShowScore: Boolean = true,
    val hasLaunchedBefore: Boolean = false,
    val lastTabCode: String = "HOME"
)
