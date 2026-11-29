package com.biblehymn.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.biblehymn.app.ui.screens.BibleScreen
import com.biblehymn.app.ui.screens.HomeScreen
import com.biblehymn.app.ui.screens.HymnScreen
import com.biblehymn.app.ui.screens.MoreScreen
import com.biblehymn.app.ui.screens.SearchScreen

private fun MainTab.icon(): ImageVector = when (this) {
    MainTab.HOME -> Icons.Default.Home
    MainTab.BIBLE -> Icons.AutoMirrored.Filled.MenuBook
    MainTab.HYMN -> Icons.Default.MusicNote
    MainTab.SEARCH -> Icons.Default.Search
    MainTab.MORE -> Icons.Default.MoreHoriz
}

@Composable
fun MainScreen(
    vm: MainViewModel,
    windowSizeClass: WindowSizeClass
) {
    val isDbReady by vm.isDbReady.collectAsState()
    val currentTab by vm.currentTab.collectAsState()
    val isFullScreen by vm.isFullScreen.collectAsState()
    val showUpdateDialog by vm.showUpdateDialog.collectAsState()
    val updateInfo by vm.updateInfo.collectAsState()
    val isDownloadingUpdate by vm.isDownloadingUpdate.collectAsState()
    val downloadProgress by vm.downloadProgress.collectAsState()
    val updateStatusMessage by vm.updateStatusMessage.collectAsState()

    val useNavRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact
    val isWideScreen = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (!isDbReady) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text("성경 · 찬송가 데이터를 준비하는 중...", style = MaterialTheme.typography.bodyMedium)
                }
            }
            return@Surface
        }

        if (isFullScreen && currentTab == MainTab.HYMN) {
            Box(modifier = Modifier.fillMaxSize()) {
                HymnScreen(vm = vm, isWideScreen = isWideScreen)
            }
            return@Surface
        }

        if (useNavRail) {
            // Landscape phone, foldable wide, Galaxy Tab S10 Ultra
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Spacer(Modifier.height(12.dp))
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = currentTab == tab,
                            onClick = { vm.selectTab(tab) },
                            icon = { Icon(tab.icon(), contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    TabContent(tab = currentTab, vm = vm, isWideScreen = isWideScreen)
                }
            }
        } else {
            // Compact portrait (Galaxy Z Flip 4, Galaxy S24 Ultra portrait)
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { vm.selectTab(tab) },
                                icon = { Icon(tab.icon(), contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    TabContent(tab = currentTab, vm = vm, isWideScreen = false)
                }
            }
        }

        if (showUpdateDialog && updateInfo != null) {
            val info = updateInfo!!
            AlertDialog(
                onDismissRequest = { vm.dismissUpdateDialog() },
                title = { Text("새 버전 업데이트 (v${info.latestVersion})") },
                text = {
                    Column {
                        if (info.releaseNotes.isNotBlank()) {
                            Text(
                                text = info.releaseNotes,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                        if (isDownloadingUpdate) {
                            Text(
                                text = "다운로드 중... ${(downloadProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (!updateStatusMessage.isNullOrBlank()) {
                            Text(
                                text = updateStatusMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { vm.startApkUpdate() },
                        enabled = !isDownloadingUpdate
                    ) {
                        Text(if (isDownloadingUpdate) "다운로드 중..." else "지금 업데이트")
                    }
                },
                dismissButton = {
                    if (!isDownloadingUpdate) {
                        TextButton(onClick = { vm.dismissUpdateDialog() }) {
                            Text("나중에")
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun TabContent(
    tab: MainTab,
    vm: MainViewModel,
    isWideScreen: Boolean
) {
    when (tab) {
        MainTab.HOME -> HomeScreen(vm = vm, isWideScreen = isWideScreen)
        MainTab.BIBLE -> BibleScreen(vm = vm, isWideScreen = isWideScreen)
        MainTab.HYMN -> HymnScreen(vm = vm, isWideScreen = isWideScreen)
        MainTab.SEARCH -> SearchScreen(vm = vm, isWideScreen = isWideScreen)
        MainTab.MORE -> MoreScreen(vm = vm, isWideScreen = isWideScreen)
    }
}
