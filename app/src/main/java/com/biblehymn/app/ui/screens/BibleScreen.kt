package com.biblehymn.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblehymn.app.data.model.AppThemeMode
import com.biblehymn.app.data.model.BibleVersion
import com.biblehymn.app.data.model.Book
import com.biblehymn.app.data.model.Verse
import com.biblehymn.app.ui.MainViewModel
import com.biblehymn.app.ui.theme.HighlightColorsDark
import com.biblehymn.app.ui.theme.HighlightColorsLight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleScreen(
    vm: MainViewModel,
    isWideScreen: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val settings by vm.settings.collectAsState()
    val books by vm.books.collectAsState()
    val allChapters by vm.allChapters.collectAsState()
    val currentBookId by vm.currentBookId.collectAsState()
    val currentChapter by vm.currentChapter.collectAsState()
    val targetVerse by vm.targetVerse.collectAsState()
    val highlights by vm.bibleHighlights.collectAsState()
    val bookmarks by vm.bibleBookmarks.collectAsState()
    val notes by vm.bibleNotes.collectAsState()
    val readChapters by vm.readChapters.collectAsState()

    if (allChapters.isEmpty() || books.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("성경 데이터를 불러오는 중...")
        }
        return
    }

    val initialPage = remember(allChapters) { vm.getChapterIndex(currentBookId, currentChapter) }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { allChapters.size })

    // Sync external navigation -> pager
    LaunchedEffect(currentBookId, currentChapter, allChapters) {
        val targetIdx = vm.getChapterIndex(currentBookId, currentChapter)
        if (pagerState.currentPage != targetIdx) {
            pagerState.scrollToPage(targetIdx)
        }
    }

    // Sync pager swipe -> ViewModel
    LaunchedEffect(pagerState.currentPage) {
        val (bId, ch) = allChapters[pagerState.currentPage]
        if (bId != currentBookId || ch != currentChapter) {
            vm.navigateToBible(bId, ch, verse = null, switchTab = false)
        }
    }

    val currentBook = books.firstOrNull { it.id == currentBookId } ?: books.first()
    val isCurrentRead = readChapters.contains(currentBookId to currentChapter)

    // Selected verses for multi-verse actions
    val selectedVerses = remember { mutableStateListOf<Verse>() }
    LaunchedEffect(currentBookId, currentChapter) {
        selectedVerses.clear()
    }

    // Dialog / Sheet states
    var showIndexSheet by remember { mutableStateOf(false) }
    var showVersionDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }
    var noteTargetVerse by remember { mutableStateOf<Verse?>(null) }

    val highlightPalette = if (settings.themeMode == AppThemeMode.DARK) HighlightColorsDark else HighlightColorsLight

    Column(modifier = Modifier.fillMaxSize()) {
        // Top App Bar
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showIndexSheet = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${currentBook.nameKr} ${currentChapter}장",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = "성경 색인",
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            actions = {
                IconButton(onClick = { showVersionDialog = true }) {
                    Icon(Icons.Default.Translate, contentDescription = "역본 선택")
                }
                IconButton(onClick = { showFontDialog = true }) {
                    Icon(Icons.Default.FormatSize, contentDescription = "글자 설정")
                }
                IconButton(onClick = { vm.toggleChapterRead(currentBookId, currentChapter) }) {
                    Icon(
                        imageVector = if (isCurrentRead) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "통독 체크",
                        tint = if (isCurrentRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        // Main Chapter Pager
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { page ->
                val (pageBookId, pageChapter) = allChapters[page]
                val pageBook = books.firstOrNull { it.id == pageBookId } ?: books.first()

                val verses by produceState<List<Verse>>(
                    initialValue = emptyList(),
                    key1 = pageBookId,
                    key2 = pageChapter,
                    key3 = settings.primaryVersion to settings.parallelVersion
                ) {
                    value = vm.loadChapterVerses(
                        settings.primaryVersion,
                        pageBookId,
                        pageChapter,
                        settings.parallelVersion
                    )
                }

                val chapterHighlights = remember(highlights, pageBookId, pageChapter) {
                    highlights.filter { it.bookId == pageBookId && it.chapter == pageChapter }
                        .associate { it.verse to it.colorIndex }
                }
                val chapterBookmarks = remember(bookmarks, pageBookId, pageChapter) {
                    bookmarks.filter { it.bookId == pageBookId && it.chapter == pageChapter }
                        .map { it.verse }.toSet()
                }
                val chapterNotes = remember(notes, pageBookId, pageChapter) {
                    notes.filter { it.bookId == pageBookId && it.chapter == pageChapter }
                        .associateBy { it.verse }
                }

                val listState = rememberLazyListState()

                // Auto scroll to targetVerse if navigated from Search / Bookmark
                LaunchedEffect(targetVerse, verses) {
                    val tv = targetVerse
                    if (tv != null && pageBookId == currentBookId && pageChapter == currentChapter && verses.isNotEmpty()) {
                        val idx = verses.indexOfFirst { it.verse == tv }
                        if (idx >= 0) {
                            listState.animateScrollToItem(idx)
                        }
                        vm.clearTargetVerse()
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = if (isWideScreen) 920.dp else 720.dp)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = if (isWideScreen) 28.dp else 16.dp,
                            end = if (isWideScreen) 28.dp else 16.dp,
                            top = 12.dp,
                            bottom = if (selectedVerses.isNotEmpty()) 110.dp else 28.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item(key = "header_${pageBookId}_${pageChapter}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "${pageBook.displayName(settings.primaryVersion)} ${pageChapter}장",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        items(verses, key = { "${it.bookId}_${it.chapter}_${it.verse}" }) { verse ->
                            val isSelected = selectedVerses.any {
                                it.bookId == verse.bookId && it.chapter == verse.chapter && it.verse == verse.verse
                            }
                            val hlIndex = chapterHighlights[verse.verse]
                            val isBookmarked = chapterBookmarks.contains(verse.verse)
                            val note = chapterNotes[verse.verse]

                            val bgColor = when {
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                hlIndex != null && hlIndex in highlightPalette.indices -> highlightPalette[hlIndex]
                                else -> Color.Transparent
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgColor)
                                    .clickable {
                                        val existing = selectedVerses.indexOfFirst {
                                            it.bookId == verse.bookId && it.chapter == verse.chapter && it.verse == verse.verse
                                        }
                                        if (existing >= 0) {
                                            selectedVerses.removeAt(existing)
                                        } else {
                                            selectedVerses.add(verse)
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                // 항상 한 절씩 합쳐서 교차 표시 (예: 개역개정 1절 -> NIV 1절 -> 개역개정 2절 -> NIV 2절)
                                VerseTextRow(
                                    verseNum = verse.verse,
                                    text = verse.text,
                                    fontSizeSp = settings.fontSizeSp,
                                    lineHeightMult = settings.lineHeightMultiplier,
                                    isBookmarked = isBookmarked,
                                    hasNote = note != null,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (verse.parallelText != null && settings.parallelVersion != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = verse.parallelText,
                                        fontSize = (settings.fontSizeSp - 1f).sp,
                                        lineHeight = ((settings.fontSizeSp - 1f) * settings.lineHeightMultiplier).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 26.dp)
                                    )
                                }

                                if (note != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier
                                            .padding(start = 28.dp)
                                            .clickable { noteTargetVerse = verse }
                                    ) {
                                        Text(
                                            text = "메모: ${note.noteContent}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Chapter footer navigation
                        item(key = "footer_${pageBookId}_${pageChapter}") {
                            Spacer(Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (pagerState.currentPage > 0) {
                                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                                        }
                                    },
                                    enabled = page > 0
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("이전 장")
                                }

                                val pageIsRead = readChapters.contains(pageBookId to pageChapter)
                                FilterChip(
                                    selected = pageIsRead,
                                    onClick = { vm.toggleChapterRead(pageBookId, pageChapter) },
                                    label = { Text(if (pageIsRead) "읽음 완료" else "읽음 체크") },
                                    leadingIcon = {
                                        Icon(
                                            if (pageIsRead) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )

                                OutlinedButton(
                                    onClick = {
                                        if (pagerState.currentPage < allChapters.lastIndex) {
                                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                                        }
                                    },
                                    enabled = page < allChapters.lastIndex
                                ) {
                                    Text("다음 장")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Multi-Verse Selection Action Bar
            if (selectedVerses.isNotEmpty()) {
                val sorted = selectedVerses.sortedBy { it.verse }
                Surface(
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${currentBook.nameKr} ${currentChapter}장 (${sorted.size}절 선택)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            // Highlight color swatches
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                highlightPalette.forEachIndexed { idx, color ->
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                            .clickable {
                                                sorted.forEach { v -> vm.setHighlight(v.bookId, v.chapter, v.verse, idx) }
                                                selectedVerses.clear()
                                            }
                                    )
                                }
                                TextButton(
                                    onClick = {
                                        sorted.forEach { v -> vm.setHighlight(v.bookId, v.chapter, v.verse, null) }
                                        selectedVerses.clear()
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp)
                                ) {
                                    Text("지움", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TextButton(onClick = {
                                val text = buildShareText(currentBook.nameKr, currentChapter, sorted)
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("성경 구절", text))
                                Toast.makeText(context, "클립보드에 복사되었습니다.", Toast.LENGTH_SHORT).show()
                                selectedVerses.clear()
                            }) {
                                Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("복사")
                            }
                            TextButton(onClick = {
                                val text = buildShareText(currentBook.nameKr, currentChapter, sorted)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(intent, "말씀 공유"))
                                selectedVerses.clear()
                            }) {
                                Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("공유")
                            }
                            TextButton(onClick = {
                                sorted.forEach { v ->
                                    vm.toggleBibleBookmark(v.bookId, currentBook.nameKr, v.chapter, v.verse, v.text)
                                }
                                Toast.makeText(context, "북마크가 업데이트되었습니다.", Toast.LENGTH_SHORT).show()
                                selectedVerses.clear()
                            }) {
                                Icon(Icons.Default.BookmarkBorder, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("북마크")
                            }
                            TextButton(onClick = {
                                noteTargetVerse = sorted.first()
                                selectedVerses.clear()
                            }) {
                                Icon(Icons.Default.EditNote, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("메모")
                            }
                            IconButton(onClick = { selectedVerses.clear() }) {
                                Icon(Icons.Default.Close, "선택 해제")
                            }
                        }
                    }
                }
            }
        }
    }

    // 1. 성경 색인 ModalBottomSheet (구약/신약, 성경순/가나다순, 초성필터, 권→장 선택)
    if (showIndexSheet) {
        ModalBottomSheet(
            onDismissRequest = { showIndexSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            BibleIndexSheetContent(
                books = books,
                currentBookId = currentBookId,
                currentChapter = currentChapter,
                isWideScreen = isWideScreen,
                onSelect = { bId, ch ->
                    showIndexSheet = false
                    vm.navigateToBible(bId, ch, switchTab = false)
                }
            )
        }
    }

    // 2. 역본 & 대조 보기 다이얼로그
    if (showVersionDialog) {
        AlertDialog(
            onDismissRequest = { showVersionDialog = false },
            title = { Text("성경 역본 / 대조 보기") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("주 역본", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            BibleVersion.entries.chunked(3).forEach { rowItems ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    rowItems.forEach { ver ->
                                        FilterChip(
                                            selected = settings.primaryVersion == ver,
                                            onClick = { vm.setPrimaryVersion(ver) },
                                            label = { Text(ver.displayName) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    Text("함께 보기 역본 (한 절씩 교차 표시)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterChip(
                            selected = settings.parallelVersion == null,
                            onClick = { vm.setParallelVersion(null) },
                            label = { Text("단일 역본만 보기") }
                        )
                        BibleVersion.entries.chunked(3).forEach { rowItems ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                rowItems.forEach { ver ->
                                    FilterChip(
                                        selected = settings.parallelVersion == ver,
                                        onClick = { vm.setParallelVersion(ver) },
                                        label = { Text(ver.displayName) }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVersionDialog = false }) { Text("닫기") }
            }
        )
    }

    // 3. 글자 크기 / 줄간격 / 테마 빠른 설정 다이얼로그
    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("화면 및 글자 설정") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("테마", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { vm.setTheme(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                    Text("글자 크기: ${settings.fontSizeSp.toInt()}sp")
                    Slider(
                        value = settings.fontSizeSp,
                        onValueChange = { vm.setFontSize(it) },
                        valueRange = 13f..32f
                    )
                    Text("줄 간격: ${"%.1f".format(settings.lineHeightMultiplier)}배")
                    Slider(
                        value = settings.lineHeightMultiplier,
                        onValueChange = { vm.setLineHeight(it) },
                        valueRange = 1.2f..2.2f
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) { Text("확인") }
            }
        )
    }

    // 4. 묵상 메모 작성/편집 다이얼로그
    noteTargetVerse?.let { tv ->
        val existingNote = notes.firstOrNull {
            it.bookId == tv.bookId && it.chapter == tv.chapter && it.verse == tv.verse
        }
        var noteText by remember(tv) { mutableStateOf(existingNote?.noteContent ?: "") }
        AlertDialog(
            onDismissRequest = { noteTargetVerse = null },
            title = { Text("${currentBook.nameKr} ${tv.chapter}:${tv.verse} 메모") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = tv.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("묵상 메모 입력") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.saveNote(tv.bookId, currentBook.nameKr, tv.chapter, tv.verse, tv.text, noteText)
                    noteTargetVerse = null
                }) { Text("저장") }
            },
            dismissButton = {
                TextButton(onClick = { noteTargetVerse = null }) { Text("취소") }
            }
        )
    }
}

@Composable
private fun VerseTextRow(
    verseNum: Int,
    text: String,
    fontSizeSp: Float,
    lineHeightMult: Float,
    isBookmarked: Boolean,
    hasNote: Boolean,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.width(26.dp).padding(end = 6.dp, top = 2.dp)
        ) {
            Text(
                text = verseNum.toString(),
                fontSize = (fontSizeSp * 0.72f).coerceIn(11f, 16f).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (isBookmarked) {
                Icon(
                    Icons.Default.Bookmark,
                    contentDescription = "북마크",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
            }
            if (hasNote) {
                Icon(
                    Icons.Default.EditNote,
                    contentDescription = "메모",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
        Text(
            text = text,
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp * lineHeightMult).sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun BibleIndexSheetContent(
    books: List<Book>,
    currentBookId: Int,
    currentChapter: Int,
    isWideScreen: Boolean,
    onSelect: (bookId: Int, chapter: Int) -> Unit
) {
    var selectedTestament by remember { mutableIntStateOf(if (currentBookId <= 39) 0 else 1) }
    var sortAlpha by remember { mutableStateOf(false) }
    var filterText by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<Book?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 16.dp)
    ) {
        if (selectedBook == null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("성경 색인 (66권)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                FilterChip(
                    selected = sortAlpha,
                    onClick = { sortAlpha = !sortAlpha },
                    label = { Text(if (sortAlpha) "가나다순" else "성경순") }
                )
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = filterText,
                onValueChange = { filterText = it },
                placeholder = { Text("권 이름 또는 초성 검색 (예: 창세기, ㅊㅅㄱ, 시편)") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (filterText.isNotEmpty()) {
                        IconButton(onClick = { filterText = "" }) { Icon(Icons.Default.Close, null) }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            if (filterText.isBlank()) {
                TabRow(selectedTabIndex = selectedTestament) {
                    Tab(selected = selectedTestament == 0, onClick = { selectedTestament = 0 }, text = { Text("구약 (39권)") })
                    Tab(selected = selectedTestament == 1, onClick = { selectedTestament = 1 }, text = { Text("신약 (27권)") })
                }
            }
            Spacer(Modifier.height(8.dp))

            val displayedBooks = remember(books, selectedTestament, sortAlpha, filterText) {
                val base = if (filterText.isNotBlank()) {
                    val q = filterText.trim().lowercase()
                    books.filter {
                        it.nameKr.contains(q) || it.nameKrShort.contains(q) ||
                            it.chosung.contains(q) || it.nameEn.lowercase().contains(q)
                    }
                } else {
                    books.filter { it.testament == selectedTestament }
                }
                if (sortAlpha) base.sortedBy { it.nameKr } else base.sortedBy { it.id }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = if (isWideScreen) 140.dp else 108.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(displayedBooks, key = { it.id }) { book ->
                    val isCurrent = book.id == currentBookId
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedBook = book }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = book.nameKr,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${book.chapterCount}장",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val book = selectedBook!!
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedBook = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "권 목록으로")
                }
                Text(
                    text = "${book.nameKr} — 장 선택 (${book.chapterCount}장)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 60.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f)
            ) {
                items((1..book.chapterCount).toList()) { ch ->
                    val isCurrent = book.id == currentBookId && ch == currentChapter
                    Surface(
                        color = if (isCurrent) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(46.dp)
                            .clickable { onSelect(book.id, ch) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ch.toString(),
                                color = if (isCurrent) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildShareText(bookName: String, chapter: Int, verses: List<Verse>): String {
    val sb = StringBuilder()
    sb.append("[$bookName ${chapter}장]\n")
    verses.forEach { v ->
        sb.append("${v.verse}. ${v.text}\n")
    }
    return sb.toString().trim()
}
