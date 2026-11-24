package com.biblehymn.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.biblehymn.app.data.model.AppSettings
import com.biblehymn.app.data.model.AppThemeMode
import com.biblehymn.app.data.model.BibleVersion
import com.biblehymn.app.data.model.HymnType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bible_hymn_settings")

class AppPreferences(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val PRIMARY_VERSION = stringPreferencesKey("primary_version")
        val PARALLEL_VERSION = stringPreferencesKey("parallel_version")
        val INVERT_SCORE_DARK = booleanPreferencesKey("invert_score_dark")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val LAST_BOOK_ID = intPreferencesKey("last_book_id")
        val LAST_CHAPTER = intPreferencesKey("last_chapter")
        val LAST_HYMN_TYPE = stringPreferencesKey("last_hymn_type")
        val LAST_HYMN_NUMBER = intPreferencesKey("last_hymn_number")
        val HYMN_SHOW_SCORE = booleanPreferencesKey("hymn_show_score")
        val HAS_LAUNCHED_BEFORE = booleanPreferencesKey("has_launched_before")
        val LAST_TAB = stringPreferencesKey("last_tab")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        val parallelCode = p[Keys.PARALLEL_VERSION] ?: ""
        AppSettings(
            themeMode = AppThemeMode.fromCode(p[Keys.THEME_MODE] ?: "light"),
            fontSizeSp = p[Keys.FONT_SIZE] ?: 18f,
            lineHeightMultiplier = p[Keys.LINE_HEIGHT] ?: 1.6f,
            primaryVersion = BibleVersion.fromCode(p[Keys.PRIMARY_VERSION] ?: "kr0"),
            parallelVersion = if (parallelCode.isEmpty()) null else BibleVersion.fromCode(parallelCode),
            invertScoreInDark = p[Keys.INVERT_SCORE_DARK] ?: true,
            keepScreenOn = p[Keys.KEEP_SCREEN_ON] ?: true,
            lastBookId = p[Keys.LAST_BOOK_ID] ?: 1,
            lastChapter = p[Keys.LAST_CHAPTER] ?: 1,
            lastHymnType = HymnType.fromCode(p[Keys.LAST_HYMN_TYPE] ?: "new"),
            lastHymnNumber = p[Keys.LAST_HYMN_NUMBER] ?: 1,
            hymnShowScore = p[Keys.HYMN_SHOW_SCORE] ?: true,
            hasLaunchedBefore = p[Keys.HAS_LAUNCHED_BEFORE] ?: false,
            lastTabCode = p[Keys.LAST_TAB] ?: "HOME"
        )
    }

    suspend fun updateTheme(mode: AppThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun updateFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = sizeSp.coerceIn(12f, 34f) }
    }

    suspend fun updateLineHeight(mult: Float) {
        context.dataStore.edit { it[Keys.LINE_HEIGHT] = mult.coerceIn(1.2f, 2.2f) }
    }

    suspend fun updatePrimaryVersion(version: BibleVersion) {
        context.dataStore.edit { it[Keys.PRIMARY_VERSION] = version.code }
    }

    suspend fun updateParallelVersion(version: BibleVersion?) {
        context.dataStore.edit { it[Keys.PARALLEL_VERSION] = version?.code ?: "" }
    }

    suspend fun updateInvertScoreInDark(invert: Boolean) {
        context.dataStore.edit { it[Keys.INVERT_SCORE_DARK] = invert }
    }

    suspend fun updateKeepScreenOn(keepOn: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = keepOn }
    }

    suspend fun updateLastBibleLocation(bookId: Int, chapter: Int) {
        context.dataStore.edit {
            it[Keys.LAST_BOOK_ID] = bookId
            it[Keys.LAST_CHAPTER] = chapter
        }
    }

    suspend fun updateLastHymn(type: HymnType, number: Int) {
        context.dataStore.edit {
            it[Keys.LAST_HYMN_TYPE] = type.code
            it[Keys.LAST_HYMN_NUMBER] = number
        }
    }

    suspend fun updateHymnShowScore(showScore: Boolean) {
        context.dataStore.edit { it[Keys.HYMN_SHOW_SCORE] = showScore }
    }

    suspend fun updateLastTab(tabCode: String) {
        context.dataStore.edit {
            it[Keys.HAS_LAUNCHED_BEFORE] = true
            it[Keys.LAST_TAB] = tabCode
        }
    }
}
