package com.biblehymn.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biblehymn.app.data.model.Book
import com.biblehymn.app.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    vm: MainViewModel,
    isWideScreen: Boolean,
    showTopBar: Boolean = true
) {
    var tabIdx by rememberSaveable { mutableIntStateOf(0) }
    val bibleBookmarks by vm.bibleBookmarks.collectAsState()
    val bibleNotes by vm.bibleNotes.collectAsState()
    val readChapters by vm.readChapters.collectAsState()
    val hymnBookmarks by vm.hymnBookmarks.collectAsState()
    val books by vm.books.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        if (showTopBar) {
            TopAppBar(
                title = { Text("내 서재", fontWeight = FontWeight.Bold) }
            )
        }
        ScrollableTabRow(selectedTabIndex = tabIdx, edgePadding = 12.dp) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("성경 북마크 (${bibleBookmarks.size})") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("묵상 메모 (${bibleNotes.size})") })
            Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("통독 읽기표") })
            Tab(selected = tabIdx == 3, onClick = { tabIdx = 3 }, text = { Text("찬송가 즐겨찾기 (${hymnBookmarks.size})") })
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = if (isWideScreen) 920.dp else 720.dp)
                    .fillMaxWidth()
            ) {
                when (tabIdx) {
                    0 -> {
                        if (bibleBookmarks.isEmpty()) {
                            EmptyState("저장된 성경 북마크가 없습니다.\n성경 본문에서 절을 탭하여 북마크를 추가해보세요.")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(bibleBookmarks, key = { it.id }) { bm ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { vm.navigateToBible(bm.bookId, bm.chapter, bm.verse, true) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${bm.bookName} ${bm.chapter}:${bm.verse}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = bm.verseText,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(onClick = { vm.deleteBibleBookmark(bm.id) }) {
                                                Icon(Icons.Default.Delete, "삭제")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (bibleNotes.isEmpty()) {
                            EmptyState("작성된 묵상 메모가 없습니다.\n성경 본문에서 절을 탭하여 메모를 남겨보세요.")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(bibleNotes, key = { it.id }) { note ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { vm.navigateToBible(note.bookId, note.chapter, note.verse, true) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${note.bookName} ${note.chapter}:${note.verse}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = note.noteContent,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = note.verseText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            IconButton(onClick = { vm.deleteNote(note.id) }) {
                                                Icon(Icons.Default.Delete, "삭제")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        ReadingProgressView(
                            books = books,
                            readChapters = readChapters,
                            onToggleChapter = { bId, ch -> vm.toggleChapterRead(bId, ch) },
                            onOpenChapter = { bId, ch -> vm.navigateToBible(bId, ch, null, true) }
                        )
                    }

                    3 -> {
                        if (hymnBookmarks.isEmpty()) {
                            EmptyState("즐겨찾기한 찬송가가 없습니다.\n찬송가 화면 상단의 별표(☆)를 눌러 추가해보세요.")
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(hymnBookmarks, key = { it.id }) { hb ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { vm.navigateToHymn(hb.number, true) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Star, null, tint = Color(0xFFE0A800), modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "새찬송가 ${hb.number}장",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = hb.title,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                            IconButton(onClick = { vm.toggleHymnBookmark(hb.number, hb.title) }) {
                                                Icon(Icons.Default.Delete, "삭제")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingProgressView(
    books: List<Book>,
    readChapters: Set<Pair<Int, Int>>,
    onToggleChapter: (Int, Int) -> Unit,
    onOpenChapter: (Int, Int) -> Unit
) {
    var selectedBook by remember { mutableStateOf<Book?>(null) }

    val totalChapters = remember(books) { books.sumOf { it.chapterCount }.coerceAtLeast(1) }
    val totalRead = readChapters.size
    val totalPct = (totalRead * 100f / totalChapters)

    val oldRead = remember(readChapters) { readChapters.count { it.first <= 39 } }
    val newRead = remember(readChapters) { readChapters.count { it.first > 39 } }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (selectedBook == null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("전체 통독 진행률", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${"%.1f".format(totalPct)}% ($totalRead / $totalChapters 장)", fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { totalRead.toFloat() / totalChapters },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("구약: $oldRead / 929장", style = MaterialTheme.typography.labelMedium)
                        Text("신약: $newRead / 260장", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 135.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(books, key = { it.id }) { book ->
                    val bookReadCount = readChapters.count { it.first == book.id }
                    val done = bookReadCount >= book.chapterCount
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (done) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.clickable { selectedBook = book }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(book.nameKr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { bookReadCount.toFloat() / book.chapterCount.coerceAtLeast(1) },
                                modifier = Modifier.fillMaxWidth().height(5.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "$bookReadCount / ${book.chapterCount}장",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val book = selectedBook!!
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedBook = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "뒤로")
                }
                Column {
                    Text("${book.nameKr} 통독 체크", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("탭: 읽음 토글 · 숫자 길게 보기 대신 상단 이동 가능", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 64.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items((1..book.chapterCount).toList()) { ch ->
                    val isRead = readChapters.contains(book.id to ch)
                    Surface(
                        color = if (isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .clickable { onToggleChapter(book.id, ch) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${ch}장",
                                color = if (isRead) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "열기",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isRead) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable { onOpenChapter(book.id, ch) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(msg: String) {
    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
