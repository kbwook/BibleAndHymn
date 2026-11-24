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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.biblehymn.app.data.model.HymnType
import com.biblehymn.app.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    vm: MainViewModel,
    isWideScreen: Boolean
) {
    var tabIdx by rememberSaveable { mutableIntStateOf(0) } // 0: 성경 찾기, 1: 찬송가 찾기

    val settings by vm.settings.collectAsState()
    val books by vm.books.collectAsState()
    val currentBookId by vm.currentBookId.collectAsState()
    val currentBook = books.firstOrNull { it.id == currentBookId }

    val bibleQuery by vm.bibleSearchQuery.collectAsState()
    val bibleScope by vm.bibleSearchScope.collectAsState()
    val bibleResults by vm.bibleSearchResults.collectAsState()

    val hymnQuery by vm.hymnSearchQuery.collectAsState()
    val hymnMode by vm.hymnSearchMode.collectAsState()
    val hymnResults by vm.hymnSearchResults.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("성경 · 찬송가 찾기", fontWeight = FontWeight.Bold) }
        )
        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("성경 찾기") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("찬송가 찾기") })
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = if (isWideScreen) 900.dp else 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (tabIdx == 0) {
                    // --- 성경 찾기 ---
                    var localQuery by rememberSaveable { mutableStateOf(bibleQuery) }
                    OutlinedTextField(
                        value = localQuery,
                        onValueChange = {
                            localQuery = it
                            vm.searchBible(it, bibleScope)
                        },
                        placeholder = { Text("성경 구절 검색 (${settings.primaryVersion.displayName}, 띄어쓰기로 다중 검색)") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        trailingIcon = {
                            if (localQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    localQuery = ""
                                    vm.searchBible("", bibleScope)
                                }) { Icon(Icons.Default.Close, "지우기") }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { vm.searchBible(localQuery, bibleScope) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = bibleScope == 0,
                                onClick = { vm.searchBible(localQuery, 0) },
                                label = { Text("전체") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = bibleScope == 1,
                                onClick = { vm.searchBible(localQuery, 1) },
                                label = { Text("구약") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = bibleScope == 2,
                                onClick = { vm.searchBible(localQuery, 2) },
                                label = { Text("신약") }
                            )
                        }
                        if (currentBook != null) {
                            item {
                                val bookScope = 100 + currentBook.id
                                FilterChip(
                                    selected = bibleScope == bookScope,
                                    onClick = { vm.searchBible(localQuery, bookScope) },
                                    label = { Text("현재 권 (${currentBook.nameKr})") }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    if (localQuery.isNotBlank()) {
                        Text(
                            text = "검색 결과 ${bibleResults.size}건" + if (bibleResults.size >= 300) " (상위 300건 표시)" else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                    }

                    val highlightColor = MaterialTheme.colorScheme.primary
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        if (localQuery.isBlank()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "찾으실 단어나 구절을 입력하세요.\n예) 태초 하나님, 사랑, 여호와는 나의 목자",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (bibleResults.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("검색 결과가 없습니다.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            items(bibleResults, key = { "${it.bookId}_${it.chapter}_${it.verse}" }) { item ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            vm.navigateToBible(item.bookId, item.chapter, item.verse, switchTab = true)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${item.bookName} ${item.chapter}:${item.verse}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = highlightKeywords(item.text, localQuery, highlightColor),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // --- 찬송가 찾기 (번호 / 제목+초성 / 가사) ---
                    var localHymnQuery by rememberSaveable { mutableStateOf(hymnQuery) }
                    OutlinedTextField(
                        value = localHymnQuery,
                        onValueChange = {
                            localHymnQuery = it
                            vm.searchHymns(it, hymnMode)
                        },
                        placeholder = {
                            Text(
                                when (hymnMode) {
                                    "title" -> "번호, 제목 또는 초성 (예: 1, 만복, ㅁㅂ)"
                                    "lyrics" -> "가사 구절 검색 (예: 죄인 살리신, 주 하나님)"
                                    else -> "번호, 제목(초성), 가사 통합 검색"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        trailingIcon = {
                            if (localHymnQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    localHymnQuery = ""
                                    vm.searchHymns("", hymnMode)
                                }) { Icon(Icons.Default.Close, "지우기") }
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            vm.searchHymns(localHymnQuery, hymnMode)
                        }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = hymnMode == "all",
                                onClick = { vm.searchHymns(localHymnQuery, "all") },
                                label = { Text("통합") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = hymnMode == "title",
                                onClick = { vm.searchHymns(localHymnQuery, "title") },
                                label = { Text("제목/번호") }
                            )
                        }
                        item {
                            FilterChip(
                                selected = hymnMode == "lyrics",
                                onClick = { vm.searchHymns(localHymnQuery, "lyrics") },
                                label = { Text("가사") }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    if (localHymnQuery.isNotBlank()) {
                        Text(
                            text = "새찬송가 검색 결과 ${hymnResults.size}곡",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                    }

                    val highlightColor = MaterialTheme.colorScheme.primary
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 20.dp)
                    ) {
                        if (localHymnQuery.isBlank()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "찬송가 번호, 제목(초성 포함) 또는 가사를 입력하세요.\n예) 305, 나 같은 죄인, ㄴㄱㅇ, 만복",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else if (hymnResults.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("검색 결과가 없습니다.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            items(hymnResults, key = { it.id }) { h ->
                                val snippet = remember(h.lyrics, localHymnQuery) {
                                    extractLyricsSnippet(h.lyrics, localHymnQuery)
                                }
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            vm.navigateToHymn(h.number, switchTab = true)
                                        }
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${h.number}장. ${h.title}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (snippet.isNotEmpty()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = highlightKeywords(snippet, localHymnQuery, highlightColor),
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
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

private fun highlightKeywords(text: String, query: String, color: Color): AnnotatedString {
    val tokens = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (tokens.isEmpty()) return AnnotatedString(text)
    val lower = text.lowercase()
    val ranges = mutableListOf<IntRange>()
    for (tok in tokens) {
        val lt = tok.lowercase()
        var idx = lower.indexOf(lt)
        while (idx >= 0) {
            ranges.add(idx until (idx + lt.length))
            idx = lower.indexOf(lt, idx + lt.length)
        }
    }
    if (ranges.isEmpty()) return AnnotatedString(text)
    val sorted = ranges.sortedBy { it.first }
    return buildAnnotatedString {
        var cursor = 0
        for (r in sorted) {
            if (r.first < cursor) continue
            if (r.first > cursor) append(text.substring(cursor, r.first))
            withStyle(SpanStyle(color = color, fontWeight = FontWeight.ExtraBold)) {
                append(text.substring(r.first, r.last + 1))
            }
            cursor = r.last + 1
        }
        if (cursor < text.length) append(text.substring(cursor))
    }
}

private fun extractLyricsSnippet(lyrics: String, query: String): String {
    val firstTok = query.trim().split(Regex("\\s+")).firstOrNull { it.isNotEmpty() } ?: return ""
    val lines = lyrics.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val matchLine = lines.firstOrNull { it.contains(firstTok, ignoreCase = true) }
    return matchLine ?: lines.drop(1).firstOrNull().orEmpty()
}
