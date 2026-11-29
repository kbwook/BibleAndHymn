package com.biblehymn.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblehymn.app.BuildConfig
import com.biblehymn.app.data.model.AppThemeMode
import com.biblehymn.app.data.model.BibleVersion
import com.biblehymn.app.data.model.Versicle
import com.biblehymn.app.ui.MainViewModel

private enum class MoreSection(val title: String) {
    MENU("더보기 · 부가기능"),
    LIBRARY("내 서재"),
    VERSICLE("교독문"),
    WORSHIP_DOCS("예배문서 (주기도문·사도신경·십계명)"),
    DICTIONARY("성경사전 (9,021단어)"),
    SETTINGS("앱 설정"),
    APP_INFO("앱 정보 · 제작자")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
    vm: MainViewModel,
    isWideScreen: Boolean
) {
    var section by rememberSaveable { mutableStateOf(MoreSection.MENU) }
    val pendingSection by vm.pendingMoreSection.collectAsState()

    LaunchedEffect(pendingSection) {
        val key = pendingSection
        if (key != null) {
            section = MoreSection.entries.firstOrNull { it.name == key } ?: MoreSection.MENU
            vm.consumePendingMoreSection()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(section.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = {
                if (section != MoreSection.MENU) {
                    IconButton(onClick = { section = MoreSection.MENU }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "뒤로")
                    }
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = if (isWideScreen) 960.dp else 720.dp)
                    .fillMaxWidth()
            ) {
                when (section) {
                    MoreSection.MENU -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                MoreMenuCard(
                                    icon = Icons.Default.Bookmarks,
                                    title = "내 서재",
                                    subtitle = "성경 북마크 · 묵상 메모 · 통독 읽기표 · 찬송가 즐겨찾기",
                                    onClick = { section = MoreSection.LIBRARY }
                                )
                            }
                            item {
                                MoreMenuCard(
                                    icon = Icons.Default.RecordVoiceOver,
                                    title = "교독문",
                                    subtitle = "새교독문 137편 · 구교독문 76편 (인도자/회중 구분)",
                                    onClick = { section = MoreSection.VERSICLE }
                                )
                            }
                            item {
                                MoreMenuCard(
                                    icon = Icons.Default.Description,
                                    title = "예배문서",
                                    subtitle = "주기도문 · 사도신경 · 십계명 · 신앙고백",
                                    onClick = { section = MoreSection.WORSHIP_DOCS }
                                )
                            }
                            item {
                                MoreMenuCard(
                                    icon = Icons.Default.Book,
                                    title = "성경사전",
                                    subtitle = "성경 용어·인물·지명 9,021건 검색",
                                    onClick = { section = MoreSection.DICTIONARY }
                                )
                            }
                            item {
                                MoreMenuCard(
                                    icon = Icons.Default.Settings,
                                    title = "화면 · 역본 · 앱 설정",
                                    subtitle = "테마(라이트/세피아/다크), 글자 크기, 5개 역본, 다크모드 악보 반전",
                                    onClick = { section = MoreSection.SETTINGS }
                                )
                            }
                            item {
                                MoreMenuCard(
                                    icon = Icons.Default.Info,
                                    title = "앱 정보 · 제작자",
                                    subtitle = "버전 v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · 제작자 김병욱",
                                    onClick = { section = MoreSection.APP_INFO }
                                )
                            }
                        }
                    }

                    MoreSection.LIBRARY -> LibraryScreen(vm = vm, isWideScreen = isWideScreen, showTopBar = false)
                    MoreSection.VERSICLE -> VersicleView(vm = vm, isWideScreen = isWideScreen)
                    MoreSection.WORSHIP_DOCS -> WorshipDocsView(vm = vm)
                    MoreSection.DICTIONARY -> DictionaryView(vm = vm)
                    MoreSection.SETTINGS -> SettingsView(vm = vm)
                    MoreSection.APP_INFO -> AppInfoView(vm = vm)
                }
            }
        }
    }
}

@Composable
private fun MoreMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun VersicleView(vm: MainViewModel, isWideScreen: Boolean) {
    val settings by vm.settings.collectAsState()
    val newList by vm.newVersicles.collectAsState()
    val oldList by vm.oldVersicles.collectAsState()

    var tabIdx by rememberSaveable { mutableIntStateOf(0) } // 0: 새교독문, 1: 구교독문
    var selectedVersicle by remember { mutableStateOf<Versicle?>(null) }

    val list = if (tabIdx == 0) newList else oldList

    if (isWideScreen) {
        // Tablet / Landscape 2-Pane Layout
        Row(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(0.4f).fillMaxHeight()) {
                TabRow(selectedTabIndex = tabIdx) {
                    Tab(selected = tabIdx == 0, onClick = { tabIdx = 0; selectedVersicle = null }, text = { Text("새교독문") })
                    Tab(selected = tabIdx == 1, onClick = { tabIdx = 1; selectedVersicle = null }, text = { Text("구교독문") })
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(list, key = { it.id }) { v ->
                        val active = selectedVersicle?.id == v.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedVersicle = v }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = v.title,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }
            Box(modifier = Modifier.weight(0.6f).fillMaxHeight().padding(20.dp)) {
                val active = selectedVersicle ?: list.firstOrNull()
                if (active != null) {
                    VersicleDetail(active, settings.fontSizeSp, settings.lineHeightMultiplier)
                }
            }
        }
    } else {
        if (selectedVersicle == null) {
            Column(modifier = Modifier.fillMaxSize()) {
                TabRow(selectedTabIndex = tabIdx) {
                    Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("새교독문 (${newList.size})") })
                    Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("구교독문 (${oldList.size})") })
                }
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(list, key = { it.id }) { v ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedVersicle = v }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Text(v.title, style = MaterialTheme.typography.bodyLarge)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                FilterChip(
                    selected = false,
                    onClick = { selectedVersicle = null },
                    label = { Text("← 교독문 목록으로") }
                )
                Spacer(Modifier.height(8.dp))
                VersicleDetail(selectedVersicle!!, settings.fontSizeSp, settings.lineHeightMultiplier)
            }
        }
    }
}

@Composable
private fun VersicleDetail(v: Versicle, fontSizeSp: Float, lineHeightMult: Float) {
    val lines = remember(v.content) {
        v.content.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(v.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        HorizontalDivider()
        lines.forEachIndexed { idx, line ->
            val isLastTogether = idx == lines.lastIndex && lines.size > 2
            val roleLabel = when {
                isLastTogether -> "다같이"
                idx % 2 == 0 -> "인도자"
                else -> "회중"
            }
            val textColor = when {
                isLastTogether -> MaterialTheme.colorScheme.primary
                idx % 2 == 0 -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.secondary
            }
            Column {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = line,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * lineHeightMult).sp,
                    fontWeight = if (idx % 2 == 1 || isLastTogether) FontWeight.SemiBold else FontWeight.Normal,
                    color = textColor
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WorshipDocsView(vm: MainViewModel) {
    val settings by vm.settings.collectAsState()
    val docs by vm.worshipDocs.collectAsState()
    var tabIdx by rememberSaveable { mutableIntStateOf(0) }

    if (docs.isEmpty()) return

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = tabIdx.coerceIn(0, docs.lastIndex), edgePadding = 12.dp) {
            docs.forEachIndexed { idx, doc ->
                Tab(selected = tabIdx == idx, onClick = { tabIdx = idx }, text = { Text(doc.title) })
            }
        }
        val doc = docs[tabIdx.coerceIn(0, docs.lastIndex)]
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(doc.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(14.dp))
            Text(
                text = doc.content,
                fontSize = settings.fontSizeSp.sp,
                lineHeight = (settings.fontSizeSp * settings.lineHeightMultiplier).sp
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DictionaryView(vm: MainViewModel) {
    val query by vm.dictQuery.collectAsState()
    val results by vm.dictResults.collectAsState()
    var localQ by rememberSaveable { mutableStateOf(query) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = localQ,
            onValueChange = {
                localQ = it
                vm.searchDictionary(it)
            },
            placeholder = { Text("성경사전 단어 또는 초성 검색 (예: 아브라함, ㅇㅂㄹㅎ)") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                if (localQ.isNotEmpty()) {
                    IconButton(onClick = {
                        localQ = ""
                        vm.searchDictionary("")
                    }) { Icon(Icons.Default.Close, null) }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(results, key = { it.id }) { entry ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(entry.word, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(4.dp))
                        Text(entry.content, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsView(vm: MainViewModel) {
    val settings by vm.settings.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("화면 테마", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.themeMode == mode,
                    onClick = { vm.setTheme(mode) },
                    label = { Text(mode.label) }
                )
            }
        }

        HorizontalDivider()
        Text("본문 글자 크기: ${settings.fontSizeSp.toInt()}sp", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Slider(value = settings.fontSizeSp, onValueChange = { vm.setFontSize(it) }, valueRange = 13f..32f)

        Text("줄 간격: ${"%.1f".format(settings.lineHeightMultiplier)}배", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Slider(value = settings.lineHeightMultiplier, onValueChange = { vm.setLineHeight(it) }, valueRange = 1.2f..2.2f)

        HorizontalDivider()
        Text("기본 성경 역본", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BibleVersion.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { ver ->
                        FilterChip(
                            selected = settings.primaryVersion == ver,
                            onClick = { vm.setPrimaryVersion(ver) },
                            label = { Text(ver.displayName) }
                        )
                    }
                }
            }
        }

        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("다크모드에서 악보 색상 반전", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text("어두운 환경에서 찬송가 악보 눈부심 방지", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = settings.invertScoreInDark, onCheckedChange = { vm.setInvertScoreInDark(it) })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("읽는 중 화면 꺼짐 방지", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text("예배/묵상 중 화면이 자동으로 꺼지지 않도록 유지", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = settings.keepScreenOn, onCheckedChange = { vm.setKeepScreenOn(it) })
        }

        HorizontalDivider()
        Text(
            text = "버전 v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE}) · 제작자: 김병욱 (kbwook@gmail.com)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AppInfoView(vm: MainViewModel) {
    val context = LocalContext.current
    val updateInfo by vm.updateInfo.collectAsState()
    val isChecking by vm.isCheckingUpdate.collectAsState()
    val isDownloading by vm.isDownloadingUpdate.collectAsState()
    val downloadProgress by vm.downloadProgress.collectAsState()
    val statusMsg by vm.updateStatusMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "성경찬송 (Bible&Hymn)",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "현재 버전: v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "성경 5개 역본(개역개정·개역한글·NIV·일어·중국어), 새찬송가 645곡(고화질 악보·MIDI 반주), 교독문, 예배문서, 성경사전을 오프라인으로 제공합니다.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { vm.checkForUpdates(silent = false) },
                        enabled = !isChecking && !isDownloading
                    ) {
                        Icon(Icons.Default.SystemUpdate, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isChecking) "확인 중..." else "업데이트 확인")
                    }
                    if (updateInfo != null) {
                        Button(
                            onClick = { vm.startApkUpdate() },
                            enabled = !isDownloading
                        ) {
                            Text(if (isDownloading) "다운로드 중..." else "v${updateInfo!!.latestVersion} 업데이트")
                        }
                    }
                }

                if (isDownloading) {
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "다운로드 진행률: ${(downloadProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall
                    )
                } else if (!statusMsg.isNullOrBlank()) {
                    Text(
                        text = statusMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "제작자 · 저장소 정보",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("제작자", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("김병욱", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:kbwook@gmail.com")
                                putExtra(Intent.EXTRA_SUBJECT, "[성경찬송 v${BuildConfig.VERSION_NAME}] 문의")
                            }
                            runCatching { context.startActivity(intent) }
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(6.dp))
                        Text("이메일", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = "kbwook@gmail.com",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/${BuildConfig.GITHUB_REPO}")
                            )
                            runCatching { context.startActivity(intent) }
                        },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("GitHub", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = BuildConfig.GITHUB_REPO,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
