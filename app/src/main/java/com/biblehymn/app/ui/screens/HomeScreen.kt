package com.biblehymn.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.biblehymn.app.BuildConfig
import com.biblehymn.app.ui.MainTab
import com.biblehymn.app.ui.MainViewModel

@Composable
fun HomeScreen(
    vm: MainViewModel,
    isWideScreen: Boolean
) {
    val books by vm.books.collectAsState()
    val currentBookId by vm.currentBookId.collectAsState()
    val currentChapter by vm.currentChapter.collectAsState()
    val currentHymnNumber by vm.currentHymnNumber.collectAsState()
    val newHymns by vm.newHymns.collectAsState()
    val readChapters by vm.readChapters.collectAsState()
    val settings by vm.settings.collectAsState()

    val currentBook = books.firstOrNull { it.id == currentBookId }
    val currentHymn = newHymns.firstOrNull { it.number == currentHymnNumber }
    val totalChapters = books.sumOf { it.chapterCount }.coerceAtLeast(1)
    val readPct = readChapters.size * 100f / totalChapters

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = if (isWideScreen) 32.dp else 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = if (isWideScreen) 840.dp else 560.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Header
            Spacer(Modifier.height(if (isWideScreen) 16.dp else 8.dp))
            Text(
                text = "성경찬송",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "말씀과 찬양을 한 곳에서 · ${settings.primaryVersion.displayName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(28.dp))

            // Primary Hero Cards: 성경 & 찬송가
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeroActionCard(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = "성경",
                    subtitle = if (currentBook != null) "${currentBook.nameKr} ${currentChapter}장" else "창세기 1장",
                    badge = "통독 ${"%.1f".format(readPct)}%",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { vm.selectTab(MainTab.BIBLE) },
                    modifier = Modifier.weight(1f)
                )

                HeroActionCard(
                    icon = Icons.Default.MusicNote,
                    title = "찬송가",
                    subtitle = if (currentHymn != null) "${currentHymn.number}장 ${currentHymn.title}" else "새찬송가 645곡",
                    badge = "악보 · 가사",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = { vm.selectTab(MainTab.HYMN) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // Quick Search Banner
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { vm.selectTab(MainTab.SEARCH) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "성경 구절 · 찬송가 번호/제목/가사 바로 찾기",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Secondary Quick Shortcuts
            Text(
                text = "빠른 메뉴",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 10.dp)
            )

            if (isWideScreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickShortcutCard(Icons.Default.Bookmarks, "내 서재", "북마크·메모·통독표", Modifier.weight(1f)) {
                        vm.openMoreSection("LIBRARY")
                    }
                    QuickShortcutCard(Icons.Default.RecordVoiceOver, "교독문", "새/구 교독문", Modifier.weight(1f)) {
                        vm.openMoreSection("VERSICLE")
                    }
                    QuickShortcutCard(Icons.Default.Description, "예배문서", "주기도문·사도신경", Modifier.weight(1f)) {
                        vm.openMoreSection("WORSHIP_DOCS")
                    }
                    QuickShortcutCard(Icons.Default.Book, "성경사전", "9,021단어", Modifier.weight(1f)) {
                        vm.openMoreSection("DICTIONARY")
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickShortcutCard(Icons.Default.Bookmarks, "내 서재", "북마크·메모·통독표", Modifier.weight(1f)) {
                            vm.openMoreSection("LIBRARY")
                        }
                        QuickShortcutCard(Icons.Default.RecordVoiceOver, "교독문", "새/구 교독문", Modifier.weight(1f)) {
                            vm.openMoreSection("VERSICLE")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickShortcutCard(Icons.Default.Description, "예배문서", "주기도문·사도신경", Modifier.weight(1f)) {
                            vm.openMoreSection("WORSHIP_DOCS")
                        }
                        QuickShortcutCard(Icons.Default.Book, "성경사전", "9,021단어", Modifier.weight(1f)) {
                            vm.openMoreSection("DICTIONARY")
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
            Text(
                text = "성경찬송 v${BuildConfig.VERSION_NAME} · 제작 김병욱",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeroActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .height(200.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = contentColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = contentColor,
                    modifier = Modifier.size(36.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QuickShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
