package com.biblehymn.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblehymn.app.data.model.AppThemeMode
import com.biblehymn.app.data.model.Hymn
import com.biblehymn.app.data.model.HymnTheme
import com.biblehymn.app.data.model.HymnType
import com.biblehymn.app.ui.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private object ScoreBitmapCache {
    private val cache = object : LruCache<Int, Bitmap>(16) {}
    fun get(num: Int): Bitmap? = cache.get(num)
    fun put(num: Int, bmp: Bitmap) { cache.put(num, bmp) }
}

private sealed interface ScoreLoadState {
    data object Loading : ScoreLoadState
    data class Loaded(val bitmap: Bitmap) : ScoreLoadState
    data class Error(val message: String) : ScoreLoadState
}

private val InvertColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            -1f, 0f, 0f, 0f, 255f,
            0f, -1f, 0f, 0f, 255f,
            0f, 0f, -1f, 0f, 255f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HymnScreen(
    vm: MainViewModel,
    isWideScreen: Boolean
) {
    val scope = rememberCoroutineScope()
    val settings by vm.settings.collectAsState()
    val hymnNumber by vm.currentHymnNumber.collectAsState()
    val currentList by vm.newHymns.collectAsState()
    val currentThemes by vm.newThemes.collectAsState()
    val hymnBookmarks by vm.hymnBookmarks.collectAsState()

    if (currentList.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("찬송가 데이터를 불러오는 중...")
        }
        return
    }

    val initialIdx = remember(currentList) {
        (hymnNumber - 1).coerceIn(0, currentList.lastIndex)
    }
    val pagerState = rememberPagerState(initialPage = initialIdx, pageCount = { currentList.size })

    LaunchedEffect(hymnNumber, currentList.size) {
        val targetIdx = (hymnNumber - 1).coerceIn(0, currentList.lastIndex)
        if (pagerState.currentPage != targetIdx) {
            pagerState.scrollToPage(targetIdx)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        val h = currentList.getOrNull(pagerState.currentPage)
        if (h != null && h.number != hymnNumber) {
            vm.navigateToHymn(h.number, switchTab = false)
        }
    }

    val currentHymn = currentList.getOrNull(pagerState.currentPage) ?: currentList.first()
    val isBookmarked = hymnBookmarks.any { it.number == currentHymn.number }

    var showNumberPad by remember { mutableStateOf(false) }
    var showIndexSheet by remember { mutableStateOf(false) }
    var isZoomedIn by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showNumberPad = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "새찬송가 ${currentHymn.number}장",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = currentHymn.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            actions = {
                IconButton(onClick = { showNumberPad = true }) {
                    Icon(Icons.Default.Dialpad, contentDescription = "번호로 찾기")
                }
                IconButton(onClick = { showIndexSheet = true }) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "찬송가 색인/주제")
                }
                AssistChip(
                    onClick = { vm.setHymnShowScore(!settings.hymnShowScore) },
                    label = { Text(if (settings.hymnShowScore) "가사" else "악보") },
                    leadingIcon = {
                        Icon(
                            if (settings.hymnShowScore) Icons.Default.Lyrics else Icons.Default.MusicNote,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.padding(end = 2.dp)
                )
                IconButton(onClick = {
                    vm.toggleHymnBookmark(currentHymn.number, currentHymn.title)
                }) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "즐겨찾기",
                        tint = if (isBookmarked) Color(0xFFE0A800) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        // HorizontalPager for Left/Right Swipe between Hymns
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isZoomedIn,
                beyondViewportPageCount = 1,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val hymn = currentList[page]
                if (settings.hymnShowScore) {
                    HymnScoreViewer(
                        hymnNumber = hymn.number,
                        invertColors = settings.themeMode == AppThemeMode.DARK && settings.invertScoreInDark,
                        onZoomChanged = { zoomed ->
                            if (page == pagerState.currentPage) {
                                isZoomedIn = zoomed
                            }
                        },
                        onSwitchToLyrics = { vm.setHymnShowScore(false) }
                    )
                } else {
                    HymnLyricsViewer(
                        hymn = hymn,
                        fontSizeSp = settings.fontSizeSp,
                        lineHeightMult = settings.lineHeightMultiplier,
                        isWideScreen = isWideScreen
                    )
                }
            }
        }

        // Bottom Quick Bar: Prev / Number Jump / Next
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        isZoomedIn = false
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                },
                enabled = pagerState.currentPage > 0
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("이전 장")
            }

            AssistChip(
                onClick = { showNumberPad = true },
                label = { Text("${currentHymn.number} / ${HymnType.NEW.maxNumber}장") },
                leadingIcon = { Icon(Icons.Default.Dialpad, null, modifier = Modifier.size(15.dp)) }
            )

            TextButton(
                onClick = {
                    if (pagerState.currentPage < currentList.lastIndex) {
                        isZoomedIn = false
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                enabled = pagerState.currentPage < currentList.lastIndex
            ) {
                Text("다음 장")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(16.dp))
            }
        }
    }

    if (showNumberPad) {
        HymnNumberPadDialog(
            hymns = currentList,
            onDismiss = { showNumberPad = false },
            onConfirm = { num ->
                showNumberPad = false
                isZoomedIn = false
                vm.navigateToHymn(num, switchTab = false)
            }
        )
    }

    if (showIndexSheet) {
        ModalBottomSheet(
            onDismissRequest = { showIndexSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            HymnIndexSheetContent(
                hymns = currentList,
                themes = currentThemes,
                onSelect = { num ->
                    showIndexSheet = false
                    isZoomedIn = false
                    vm.navigateToHymn(num, switchTab = false)
                }
            )
        }
    }
}

@Composable
private fun HymnScoreViewer(
    hymnNumber: Int,
    invertColors: Boolean,
    onZoomChanged: (Boolean) -> Unit,
    onSwitchToLyrics: () -> Unit
) {
    val context = LocalContext.current
    val loadState by produceState<ScoreLoadState>(
        initialValue = ScoreBitmapCache.get(hymnNumber)?.let { ScoreLoadState.Loaded(it) } ?: ScoreLoadState.Loading,
        key1 = hymnNumber
    ) {
        val cached = ScoreBitmapCache.get(hymnNumber)
        if (cached != null) {
            value = ScoreLoadState.Loaded(cached)
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            val filename = "hymn_scores/%03d.gif".format(hymnNumber)
            try {
                val bytes = context.assets.open(filename).use { it.readBytes() }
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                if (bmp != null) {
                    ScoreBitmapCache.put(hymnNumber, bmp)
                    ScoreLoadState.Loaded(bmp)
                } else {
                    ScoreLoadState.Error("악보 이미지를 디코딩할 수 없습니다.")
                }
            } catch (e: Exception) {
                ScoreLoadState.Error("악보 파일을 열 수 없습니다: ${e.localizedMessage ?: ""}")
            }
        }
    }

    var scale by remember(hymnNumber) { mutableFloatStateOf(1f) }
    var offset by remember(hymnNumber) { mutableStateOf(Offset.Zero) }

    LaunchedEffect(scale) {
        onZoomChanged(scale > 1.05f)
    }

    val bg = if (invertColors) Color(0xFF121212) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .pointerInput(hymnNumber) {
                detectTapGestures(
                    onDoubleTap = {
                        if (kotlin.math.abs(scale - 1f) > 0.08f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.0f
                        }
                    }
                )
            }
            .pointerInput(hymnNumber) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pointerCount = event.changes.count { it.pressed }
                        if (pointerCount >= 2) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val newScale = (scale * zoomChange).coerceIn(0.5f, 4.0f)
                            scale = newScale
                            if (newScale > 1.05f) {
                                offset += panChange
                            } else {
                                offset = Offset.Zero
                            }
                            event.changes.forEach { it.consume() }
                        } else if (scale > 1.05f && pointerCount == 1) {
                            val panChange = event.calculatePan()
                            offset += panChange
                            event.changes.forEach { it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when (val st = loadState) {
            is ScoreLoadState.Loaded -> {
                Image(
                    bitmap = st.bitmap.asImageBitmap(),
                    contentDescription = "새찬송가 ${hymnNumber}장 악보",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (invertColors) InvertColorFilter else null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }
            is ScoreLoadState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(10.dp))
                        Text("악보를 불러오는 중...", color = if (invertColors) Color.White else Color.DarkGray)
                    }
                }
            }
            is ScoreLoadState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(st.message, color = if (invertColors) Color.White else Color.DarkGray)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onSwitchToLyrics) {
                            Text("가사로 보기")
                        }
                    }
                }
            }
        }

        if (kotlin.math.abs(scale - 1f) > 0.05f) {
            AssistChip(
                onClick = {
                    scale = 1f
                    offset = Offset.Zero
                },
                label = { Text("${(scale * 100).toInt()}% · 화면 맞춤") },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun HymnLyricsViewer(
    hymn: Hymn,
    fontSizeSp: Float,
    lineHeightMult: Float,
    isWideScreen: Boolean
) {
    val scroll = rememberScrollState()
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isWideScreen) 780.dp else 640.dp)
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Text(
                text = "${hymn.number}장. ${hymn.title}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = hymn.lyrics,
                fontSize = (fontSizeSp + 1f).sp,
                lineHeight = ((fontSizeSp + 1f) * (lineHeightMult + 0.1f)).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HymnNumberPadDialog(
    hymns: List<Hymn>,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val num = input.toIntOrNull()
    val matched = remember(num, hymns) {
        if (num != null && num in 1..HymnType.NEW.maxNumber) hymns.firstOrNull { it.number == num } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("새찬송가 번호로 찾기 (1~${HymnType.NEW.maxNumber})") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = if (input.isEmpty()) "장 번호 입력" else "${input}장",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (input.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = matched?.title ?: if (input.isEmpty()) "숫자를 눌러주세요" else "해당 장이 없습니다",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "DEL")
                )
                rows.forEach { r ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        r.forEach { key ->
                            OutlinedButton(
                                onClick = {
                                    when (key) {
                                        "C" -> input = ""
                                        "DEL" -> if (input.isNotEmpty()) input = input.dropLast(1)
                                        else -> {
                                            if (input.length < 3) {
                                                val next = (input + key).trimStart('0')
                                                input = next
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(50.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                if (key == "DEL") {
                                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "지우기")
                                } else {
                                    Text(key, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { matched?.let { onConfirm(it.number) } },
                enabled = matched != null
            ) { Text("이동") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("취소") }
        }
    )
}

@Composable
private fun HymnIndexSheetContent(
    hymns: List<Hymn>,
    themes: List<HymnTheme>,
    onSelect: (Int) -> Unit
) {
    var tabIdx by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf<HymnTheme?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "새찬송가 색인 (${hymns.size}곡)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0; selectedTheme = null }, text = { Text("장번호순") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1; selectedTheme = null }, text = { Text("가나다순") })
            Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("주제별 (${themes.size})") })
        }
        Spacer(Modifier.height(8.dp))

        if (tabIdx != 2) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("번호, 제목 또는 초성 (예: 1, 만복, ㅁㅂ)") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, null) }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            val filtered = remember(hymns, query, tabIdx) {
                val base = if (query.isBlank()) hymns else {
                    val q = query.trim()
                    hymns.filter {
                        it.number.toString() == q || it.title.contains(q, ignoreCase = true) ||
                            it.titleChosung.contains(q, ignoreCase = true)
                    }
                }
                if (tabIdx == 1) base.sortedBy { it.title } else base.sortedBy { it.number }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { h ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelect(h.number) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${h.number}장",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(56.dp)
                        )
                        Text(
                            text = h.title,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                }
            }
        } else {
            if (selectedTheme == null) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(themes, key = { it.id }) { t ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.clickable { selectedTheme = t }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(t.theme, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${t.area}장 (${t.count}곡)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                val t = selectedTheme!!
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { selectedTheme = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "주제 목록")
                    }
                    Text("${t.theme} (${t.area}장)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                val themeHymns = remember(t, hymns) {
                    hymns.filter { it.number in t.startNum..t.endNum }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(themeHymns, key = { it.id }) { h ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(h.number) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${h.number}장",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(56.dp)
                            )
                            Text(h.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }
        }
    }
}
