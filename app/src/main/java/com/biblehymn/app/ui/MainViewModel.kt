package com.biblehymn.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.biblehymn.app.BibleHymnApp
import com.biblehymn.app.data.model.AppSettings
import com.biblehymn.app.data.model.AppThemeMode
import com.biblehymn.app.data.model.BibleBookmark
import com.biblehymn.app.data.model.BibleHighlight
import com.biblehymn.app.data.model.BibleNote
import com.biblehymn.app.data.model.BibleVersion
import com.biblehymn.app.data.model.Book
import com.biblehymn.app.data.model.DictionaryEntry
import com.biblehymn.app.data.model.Hymn
import com.biblehymn.app.data.model.HymnBookmark
import com.biblehymn.app.data.model.HymnTheme
import com.biblehymn.app.data.model.HymnType
import com.biblehymn.app.data.model.Verse
import com.biblehymn.app.data.model.VerseSearchResult
import com.biblehymn.app.data.model.Versicle
import com.biblehymn.app.data.model.WorshipDoc
import com.biblehymn.app.update.AppUpdater
import com.biblehymn.app.update.UpdateCheckResult
import com.biblehymn.app.update.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab(val label: String) {
    HOME("홈"),
    BIBLE("성경"),
    HYMN("찬송가"),
    SEARCH("찾기"),
    MORE("더보기");

    companion object {
        fun fromCode(code: String): MainTab =
            entries.firstOrNull { it.name == code } ?: HOME
    }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as BibleHymnApp
    private val contentDb = app.contentDb
    private val userDb = app.userDb
    private val prefs = app.prefs

    val settings: StateFlow<AppSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    private val _isDbReady = MutableStateFlow(false)
    val isDbReady: StateFlow<Boolean> = _isDbReady.asStateFlow()

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _isFullScreen = MutableStateFlow(false)
    val isFullScreen: StateFlow<Boolean> = _isFullScreen.asStateFlow()

    // App Update State
    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _isDownloadingUpdate = MutableStateFlow(false)
    val isDownloadingUpdate: StateFlow<Boolean> = _isDownloadingUpdate.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _updateStatusMessage = MutableStateFlow<String?>(null)
    val updateStatusMessage: StateFlow<String?> = _updateStatusMessage.asStateFlow()

    // Pending sub-section request when jumping from Home to More (e.g. Library, Versicle, Worship, Dictionary)
    private val _pendingMoreSection = MutableStateFlow<String?>(null)
    val pendingMoreSection: StateFlow<String?> = _pendingMoreSection.asStateFlow()

    // Bible State
    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    private val _allChapters = MutableStateFlow<List<Pair<Int, Int>>>(emptyList())
    val allChapters: StateFlow<List<Pair<Int, Int>>> = _allChapters.asStateFlow()

    private val _currentBookId = MutableStateFlow(1)
    val currentBookId: StateFlow<Int> = _currentBookId.asStateFlow()

    private val _currentChapter = MutableStateFlow(1)
    val currentChapter: StateFlow<Int> = _currentChapter.asStateFlow()

    private val _targetVerse = MutableStateFlow<Int?>(null)
    val targetVerse: StateFlow<Int?> = _targetVerse.asStateFlow()

    // Hymn State (새찬송가 645곡 단일 지원)
    private val _currentHymnNumber = MutableStateFlow(1)
    val currentHymnNumber: StateFlow<Int> = _currentHymnNumber.asStateFlow()

    private val _newHymns = MutableStateFlow<List<Hymn>>(emptyList())
    val newHymns: StateFlow<List<Hymn>> = _newHymns.asStateFlow()

    private val _newThemes = MutableStateFlow<List<HymnTheme>>(emptyList())
    val newThemes: StateFlow<List<HymnTheme>> = _newThemes.asStateFlow()

    // User Data
    private val _bibleBookmarks = MutableStateFlow<List<BibleBookmark>>(emptyList())
    val bibleBookmarks: StateFlow<List<BibleBookmark>> = _bibleBookmarks.asStateFlow()

    private val _bibleHighlights = MutableStateFlow<List<BibleHighlight>>(emptyList())
    val bibleHighlights: StateFlow<List<BibleHighlight>> = _bibleHighlights.asStateFlow()

    private val _bibleNotes = MutableStateFlow<List<BibleNote>>(emptyList())
    val bibleNotes: StateFlow<List<BibleNote>> = _bibleNotes.asStateFlow()

    private val _readChapters = MutableStateFlow<Set<Pair<Int, Int>>>(emptySet())
    val readChapters: StateFlow<Set<Pair<Int, Int>>> = _readChapters.asStateFlow()

    private val _hymnBookmarks = MutableStateFlow<List<HymnBookmark>>(emptyList())
    val hymnBookmarks: StateFlow<List<HymnBookmark>> = _hymnBookmarks.asStateFlow()

    // Extra Data
    private val _newVersicles = MutableStateFlow<List<Versicle>>(emptyList())
    val newVersicles: StateFlow<List<Versicle>> = _newVersicles.asStateFlow()

    private val _oldVersicles = MutableStateFlow<List<Versicle>>(emptyList())
    val oldVersicles: StateFlow<List<Versicle>> = _oldVersicles.asStateFlow()

    private val _worshipDocs = MutableStateFlow<List<WorshipDoc>>(emptyList())
    val worshipDocs: StateFlow<List<WorshipDoc>> = _worshipDocs.asStateFlow()

    // Search State
    private val _bibleSearchQuery = MutableStateFlow("")
    val bibleSearchQuery: StateFlow<String> = _bibleSearchQuery.asStateFlow()

    private val _bibleSearchScope = MutableStateFlow(0)
    val bibleSearchScope: StateFlow<Int> = _bibleSearchScope.asStateFlow()

    private val _bibleSearchResults = MutableStateFlow<List<VerseSearchResult>>(emptyList())
    val bibleSearchResults: StateFlow<List<VerseSearchResult>> = _bibleSearchResults.asStateFlow()

    private val _hymnSearchQuery = MutableStateFlow("")
    val hymnSearchQuery: StateFlow<String> = _hymnSearchQuery.asStateFlow()

    private val _hymnSearchMode = MutableStateFlow("all")
    val hymnSearchMode: StateFlow<String> = _hymnSearchMode.asStateFlow()

    private val _hymnSearchResults = MutableStateFlow<List<Hymn>>(emptyList())
    val hymnSearchResults: StateFlow<List<Hymn>> = _hymnSearchResults.asStateFlow()

    private val _dictQuery = MutableStateFlow("")
    val dictQuery: StateFlow<String> = _dictQuery.asStateFlow()

    private val _dictResults = MutableStateFlow<List<DictionaryEntry>>(emptyList())
    val dictResults: StateFlow<List<DictionaryEntry>> = _dictResults.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefs.settingsFlow.first()
            _currentBookId.value = saved.lastBookId
            _currentChapter.value = saved.lastChapter
            _currentHymnNumber.value = saved.lastHymnNumber.coerceIn(1, HymnType.NEW.maxNumber)

            // 최초 실행 시 홈 화면으로 진입, 이후에는 마지막 사용 탭/상태 복원
            _currentTab.value = if (!saved.hasLaunchedBefore) {
                MainTab.HOME
            } else {
                MainTab.fromCode(saved.lastTabCode)
            }

            withContext(Dispatchers.IO) {
                val allBooks = contentDb.getAllBooks()
                val flat = mutableListOf<Pair<Int, Int>>()
                for (b in allBooks) {
                    for (ch in 1..b.chapterCount) {
                        flat.add(b.id to ch)
                    }
                }
                _books.value = allBooks
                _allChapters.value = flat

                _newHymns.value = contentDb.getAllHymns(HymnType.NEW)
                _newThemes.value = contentDb.getHymnThemes(HymnType.NEW)
                _newVersicles.value = contentDb.getVersicles("new")
                _oldVersicles.value = contentDb.getVersicles("old")
                _worshipDocs.value = contentDb.getWorshipDocs()
                _dictResults.value = contentDb.searchDictionary("", 80)

                refreshUserDataInternal()
            }
            _isDbReady.value = true
            // 앱 시작 시 백그라운드 자동 업데이트 확인
            checkForUpdates(silent = true)
        }
    }

    private fun refreshUserDataInternal() {
        _bibleBookmarks.value = userDb.getAllBibleBookmarks()
        _bibleHighlights.value = userDb.getAllHighlights()
        _bibleNotes.value = userDb.getAllNotes()
        _readChapters.value = userDb.getAllReadChapters()
        _hymnBookmarks.value = userDb.getAllHymnBookmarks().filter { it.hymnType == HymnType.NEW }
    }

    fun selectTab(tab: MainTab) {
        if (tab != MainTab.HYMN) {
            _isFullScreen.value = false
        }
        _currentTab.value = tab
        viewModelScope.launch {
            prefs.updateLastTab(tab.name)
        }
    }

    fun setFullScreen(full: Boolean) {
        _isFullScreen.value = full
    }

    fun openMoreSection(sectionKey: String) {
        _pendingMoreSection.value = sectionKey
        selectTab(MainTab.MORE)
    }

    fun consumePendingMoreSection() {
        _pendingMoreSection.value = null
    }

    fun getChapterIndex(bookId: Int, chapter: Int): Int {
        val idx = _allChapters.value.indexOfFirst { it.first == bookId && it.second == chapter }
        return if (idx >= 0) idx else 0
    }

    fun navigateToBible(bookId: Int, chapter: Int, verse: Int? = null, switchTab: Boolean = true) {
        _currentBookId.value = bookId
        _currentChapter.value = chapter
        _targetVerse.value = verse
        if (switchTab) {
            _currentTab.value = MainTab.BIBLE
        }
        viewModelScope.launch {
            prefs.updateLastBibleLocation(bookId, chapter)
            if (switchTab) prefs.updateLastTab(MainTab.BIBLE.name)
        }
    }

    fun clearTargetVerse() {
        _targetVerse.value = null
    }

    suspend fun loadChapterVerses(
        version: BibleVersion,
        bookId: Int,
        chapter: Int,
        parallelVersion: BibleVersion?
    ): List<Verse> = withContext(Dispatchers.IO) {
        contentDb.getChapterVerses(version, bookId, chapter, parallelVersion)
    }

    fun navigateToHymn(number: Int, switchTab: Boolean = true) {
        val clamped = number.coerceIn(1, HymnType.NEW.maxNumber)
        _currentHymnNumber.value = clamped
        if (switchTab) {
            _currentTab.value = MainTab.HYMN
        }
        viewModelScope.launch {
            prefs.updateLastHymn(HymnType.NEW, clamped)
            if (switchTab) prefs.updateLastTab(MainTab.HYMN.name)
        }
    }

    // --- User Actions ---
    fun toggleBibleBookmark(bookId: Int, bookName: String, chapter: Int, verse: Int, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.toggleBibleBookmark(bookId, bookName, chapter, verse, text)
            refreshUserDataInternal()
        }
    }

    fun deleteBibleBookmark(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.deleteBibleBookmark(id)
            refreshUserDataInternal()
        }
    }

    fun setHighlight(bookId: Int, chapter: Int, verse: Int, colorIndex: Int?) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.setHighlight(bookId, chapter, verse, colorIndex)
            refreshUserDataInternal()
        }
    }

    fun saveNote(bookId: Int, bookName: String, chapter: Int, verse: Int, verseText: String, note: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.saveNote(bookId, bookName, chapter, verse, verseText, note)
            refreshUserDataInternal()
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.deleteNote(id)
            refreshUserDataInternal()
        }
    }

    fun toggleChapterRead(bookId: Int, chapter: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.toggleChapterRead(bookId, chapter)
            refreshUserDataInternal()
        }
    }

    fun toggleHymnBookmark(number: Int, title: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userDb.toggleHymnBookmark(HymnType.NEW, number, title)
            refreshUserDataInternal()
        }
    }

    // --- Search ---
    fun searchBible(query: String, scope: Int) {
        _bibleSearchQuery.value = query
        _bibleSearchScope.value = scope
        viewModelScope.launch(Dispatchers.IO) {
            val ver = settings.value.primaryVersion
            _bibleSearchResults.value = if (query.isBlank()) {
                emptyList()
            } else {
                contentDb.searchBible(ver, query, scope)
            }
        }
    }

    fun searchHymns(query: String, mode: String) {
        _hymnSearchQuery.value = query
        _hymnSearchMode.value = mode
        viewModelScope.launch(Dispatchers.IO) {
            _hymnSearchResults.value = if (query.isBlank()) {
                emptyList()
            } else {
                contentDb.searchHymns(HymnType.NEW, query, mode)
            }
        }
    }

    fun searchDictionary(query: String) {
        _dictQuery.value = query
        viewModelScope.launch(Dispatchers.IO) {
            _dictResults.value = contentDb.searchDictionary(query, 100)
        }
    }

    // --- Settings ---
    fun setTheme(mode: AppThemeMode) = viewModelScope.launch { prefs.updateTheme(mode) }
    fun setFontSize(sizeSp: Float) = viewModelScope.launch { prefs.updateFontSize(sizeSp) }
    fun setLineHeight(mult: Float) = viewModelScope.launch { prefs.updateLineHeight(mult) }
    fun setPrimaryVersion(v: BibleVersion) = viewModelScope.launch { prefs.updatePrimaryVersion(v) }
    fun setParallelVersion(v: BibleVersion?) = viewModelScope.launch { prefs.updateParallelVersion(v) }
    fun setInvertScoreInDark(inv: Boolean) = viewModelScope.launch { prefs.updateInvertScoreInDark(inv) }
    fun setKeepScreenOn(keep: Boolean) = viewModelScope.launch { prefs.updateKeepScreenOn(keep) }
    fun setHymnShowScore(show: Boolean) = viewModelScope.launch { prefs.updateHymnShowScore(show) }

    // --- GitHub App Update ---
    fun checkForUpdates(silent: Boolean = false) {
        if (_isCheckingUpdate.value || _isDownloadingUpdate.value) return
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            if (!silent) _updateStatusMessage.value = "최신 버전을 확인하는 중..."
            when (val res = AppUpdater.checkForUpdate()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _updateInfo.value = res.info
                    _updateStatusMessage.value = "새 버전 v${res.info.latestVersion}이(가) 있습니다."
                    _showUpdateDialog.value = true
                }
                is UpdateCheckResult.UpToDate -> {
                    _updateInfo.value = null
                    if (!silent) _updateStatusMessage.value = "현재 최신 버전(v${res.currentVersion})입니다."
                }
                is UpdateCheckResult.Error -> {
                    if (!silent) _updateStatusMessage.value = res.message
                }
            }
            _isCheckingUpdate.value = false
        }
    }

    fun dismissUpdateDialog() {
        if (!_isDownloadingUpdate.value) {
            _showUpdateDialog.value = false
        }
    }

    fun startApkUpdate() {
        val info = _updateInfo.value ?: return
        if (_isDownloadingUpdate.value) return
        viewModelScope.launch {
            _isDownloadingUpdate.value = true
            _downloadProgress.value = 0f
            _updateStatusMessage.value = "v${info.latestVersion} 다운로드 중..."
            val result = AppUpdater.downloadApk(app, info.apkDownloadUrl) { p ->
                _downloadProgress.value = p
            }
            _isDownloadingUpdate.value = false
            result.onSuccess { apkFile ->
                val launched = AppUpdater.installApk(app, apkFile)
                if (launched) {
                    _updateStatusMessage.value = "다운로드 완료 — 설치 화면을 실행했습니다."
                    _showUpdateDialog.value = false
                } else {
                    _updateStatusMessage.value = "알 수 없는 앱 설치 권한을 허용한 뒤 다시 시도해 주세요."
                }
            }.onFailure { err ->
                _updateStatusMessage.value = "다운로드 실패: ${err.localizedMessage ?: "오류 발생"}"
            }
        }
    }
}
