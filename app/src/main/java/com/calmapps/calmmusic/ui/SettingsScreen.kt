package com.calmapps.calmmusic.ui

import android.net.Uri
import android.provider.DocumentsContract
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calmapps.calmmusic.data.StreamingProvider
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD
import com.mudita.mmd.components.chips.SuggestionChipMMD
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.lazy.LazyColumnMMD
import com.mudita.mmd.components.radio_button.RadioButtonMMD
import com.mudita.mmd.components.slider.SliderMMD
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.tabs.PrimaryTabRowMMD
import com.mudita.mmd.components.tabs.TabMMD
import com.mudita.mmd.components.text.TextMMD

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    selectedTab: Int,
    onSelectedTabChange: (Int) -> Unit,
    streamingProvider: StreamingProvider,
    onStreamingProviderChange: (StreamingProvider) -> Unit,
    completeAlbumsWithYouTube: Boolean,
    onCompleteAlbumsWithYouTubeChange: (Boolean) -> Unit,
    includeLocalMusic: Boolean,
    localFolders: List<String>,
    isAppleMusicAuthenticated: Boolean,
    hasBatteryOptimizationExemption: Boolean,
    onConnectAppleMusicClick: () -> Unit,
    onRequestBatteryOptimizationExemption: () -> Unit,
    onIncludeLocalMusicChange: (Boolean) -> Unit,
    onAddFolderClick: () -> Unit,
    onRemoveFolderClick: (String) -> Unit,
    onRescanLocalMusicClick: () -> Unit,
    isRescanningLocal: Boolean,
    localScanProgress: Float,
    isIngestingLocal: Boolean,
    localIngestProgress: Float,
    localScanTotalDiscovered: Int?,
    localScanSkippedUnchanged: Int?,
    localScanIndexedNewOrUpdated: Int?,
    localScanDeletedMissing: Int?,
    lastFmApiKey: String,
    lastFmApiSecret: String,
    lastFmUsername: String,
    lastFmConnected: Boolean,
    lastFmAuthorizationPending: Boolean,
    lastFmScrobblingEnabled: Boolean,
    lastFmStatus: String,
    onSaveLastFmCredentials: (String, String) -> Unit,
    onBeginLastFmAuthorizationClick: () -> Unit,
    onCompleteLastFmAuthorizationClick: () -> Unit,
    onLastFmScrobblingEnabledChange: (Boolean) -> Unit,
    onDisconnectLastFmClick: () -> Unit,
    onOpenLastFmApiAccountClick: () -> Unit,
) {

    // 0 = General, 1 = Streaming, 2 = Local, 3 = Last.fm
    val tabOptions = listOf("General", "Streaming", "Local", "Last.fm")
    var apiKeyDraft by androidx.compose.runtime.remember(lastFmApiKey) {
        androidx.compose.runtime.mutableStateOf(lastFmApiKey)
    }
    var apiSecretDraft by androidx.compose.runtime.remember(lastFmApiSecret) {
        androidx.compose.runtime.mutableStateOf(lastFmApiSecret)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        PrimaryTabRowMMD(selectedTabIndex = selectedTab) {
            tabOptions.forEachIndexed { index, title ->
                TabMMD(
                    selected = selectedTab == index,
                    onClick = { onSelectedTabChange(index) },
                    text = {
                        TextMMD(
                            text = title,
                            // Keep all four settings tabs on a single line on the Kompakt.
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                        )
                    },
                )
            }
        }

        if (selectedTab == 0) {
            // General tab - app-wide settings
            LazyColumnMMD(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        TextMMD(
                            text = "Background playback",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        TextMMD(
                            text = if (hasBatteryOptimizationExemption) {
                                "Battery optimizations are currently ignoring CalmMusic. Background playback is less likely to be stopped, but the system may still close the app in extreme cases."
                            } else {
                                "On some devices, battery optimizations can stop CalmMusic while playing in the background. You can request an exemption so the system is less likely to pause playback."
                            },
                            fontSize = 14.sp,
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButtonMMD(
                            onClick = onRequestBatteryOptimizationExemption,
                            enabled = !hasBatteryOptimizationExemption,
                        ) {
                            TextMMD(
                                text = if (hasBatteryOptimizationExemption) {
                                    "Background optimization already allowed"
                                } else {
                                    "Allow CalmMusic to run in background"
                                },
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
            }
        } else if (selectedTab == 1) {
            LazyColumnMMD(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.Top,
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        TextMMD(
                            text = "Streaming source",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )

                        HorizontalDividerMMD(
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextMMD(
                                    text = "Apple Music",
                                    fontSize = 16.sp,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                SuggestionChipMMD(
                                    label = { TextMMD(text = "Coming Soon", fontSize = 12.sp) },
                                    onClick = {}
                                )
                            }
                            RadioButtonMMD(
                                selected = streamingProvider == StreamingProvider.APPLE_MUSIC,
                                onClick = { },
                                enabled = false
                            )
                        }

                        DashedDivider(thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStreamingProviderChange(StreamingProvider.YOUTUBE) }
                                .padding(end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextMMD(
                                text = "YouTube Music",
                                fontSize = 16.sp,
                                modifier = Modifier.weight(1f),
                            )
                            RadioButtonMMD(
                                selected = streamingProvider == StreamingProvider.YOUTUBE,
                                onClick = { onStreamingProviderChange(StreamingProvider.YOUTUBE) },
                            )
                        }
                    }
                }

                if (streamingProvider == StreamingProvider.YOUTUBE) {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))

                        TextMMD(
                            text = "Library features",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )

                        HorizontalDividerMMD(
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCompleteAlbumsWithYouTubeChange(!completeAlbumsWithYouTube) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 16.dp)
                                ) {
                                    TextMMD(
                                        text = "Complete albums with YouTube",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    TextMMD(
                                        text = "When viewing a local album, search YouTube for missing songs and display them in the list.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                SwitchMMD(
                                    checked = completeAlbumsWithYouTube,
                                    onCheckedChange = onCompleteAlbumsWithYouTubeChange,
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }

                if (streamingProvider == StreamingProvider.APPLE_MUSIC) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDividerMMD(
                            thickness = 1.dp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 16.dp)
                        ) {
                            TextMMD(
                                text = "Apple Music",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            TextMMD(
                                text = if (isAppleMusicAuthenticated) "Apple Music is connected" else "Apple Music is not connected",
                                fontSize = 16.sp,
                            )

                            if (!isAppleMusicAuthenticated) {
                                Spacer(modifier = Modifier.height(4.dp))
                                TextMMD(
                                    text = "Connect to access your Apple Music library.",
                                    fontSize = 14.sp,
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            if (!isAppleMusicAuthenticated) {
                                ButtonMMD(
                                    onClick = onConnectAppleMusicClick
                                ) {
                                    TextMMD(text = "Connect")
                                }
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 2) {
            LazyColumnMMD(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Top,
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextMMD(
                            text = "Include local music",
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f),
                        )
                        SwitchMMD(
                            checked = includeLocalMusic,
                            onCheckedChange = onIncludeLocalMusicChange,
                        )
                    }
                }

                if (includeLocalMusic) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                        ) {
                            TextMMD(
                                text = "Local music folders",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            TextMMD(
                                text = "Choose one or more folders to scan for audio files.",
                                fontSize = 14.sp,
                            )

                            HorizontalDividerMMD(
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ButtonMMD(
                                onClick = onAddFolderClick,
                                modifier = Modifier.weight(1f),
                            ) {
                                TextMMD(
                                    text = "Add folder",
                                    fontSize = 16.sp,
                                )
                            }

                            if (localFolders.isNotEmpty()) {
                                OutlinedButtonMMD(
                                    onClick = onRescanLocalMusicClick,
                                    modifier = Modifier.weight(1f),
                                    enabled = localFolders.isNotEmpty() && !isRescanningLocal,
                                ) {
                                    TextMMD(
                                        text = "Rescan",
                                        fontSize = 16.sp,
                                    )
                                }
                            }
                        }
                    }

                    if (isRescanningLocal && !isIngestingLocal) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 4.dp, end = 4.dp, top = 4.dp),
                                ) {
                                    SliderMMD(
                                        modifier = Modifier.fillMaxWidth(),
                                        value = localScanProgress.coerceIn(0f, 1f),
                                        onValueChange = { },
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                ) {
                                    val percent =
                                        (localScanProgress * 100f).toInt().coerceIn(0, 100)
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        TextMMD(
                                            text = "Step 1 of 2 – Scanning folders for audio files… $percent%",
                                            fontSize = 14.sp,
                                        )
                                        if (localScanTotalDiscovered != null && localScanSkippedUnchanged != null && localScanIndexedNewOrUpdated != null) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            TextMMD(
                                                text = "Found $localScanTotalDiscovered files · Skipped $localScanSkippedUnchanged unchanged · Indexed $localScanIndexedNewOrUpdated new/updated",
                                                fontSize = 13.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isIngestingLocal) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 4.dp, end = 4.dp, top = 4.dp),
                                ) {
                                    SliderMMD(
                                        modifier = Modifier.fillMaxWidth(),
                                        value = localIngestProgress.coerceIn(0f, 1f),
                                        onValueChange = { },
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                ) {
                                    val ingestPercent =
                                        (localIngestProgress * 100f).toInt().coerceIn(0, 100)
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        TextMMD(
                                            text = "Step 2 of 2 – Adding music to library… $ingestPercent%",
                                            fontSize = 14.sp,
                                        )
                                        if (localScanDeletedMissing != null && localScanDeletedMissing > 0) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            TextMMD(
                                                text = "Removed ${localScanDeletedMissing} files that are no longer present",
                                                fontSize = 13.sp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Show the last scan summary after work is complete.
                    if (!isRescanningLocal && !isIngestingLocal &&
                        localScanTotalDiscovered != null &&
                        localScanSkippedUnchanged != null &&
                        localScanIndexedNewOrUpdated != null
                    ) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                            ) {
                                TextMMD(
                                    text = "Last scan",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                TextMMD(
                                    text = "Found $localScanTotalDiscovered files · Skipped $localScanSkippedUnchanged unchanged · Indexed $localScanIndexedNewOrUpdated new/updated",
                                    fontSize = 13.sp,
                                )

                                if (localScanDeletedMissing != null && localScanDeletedMissing > 0) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    TextMMD(
                                        text = "Removed ${localScanDeletedMissing} files that are no longer present",
                                        fontSize = 13.sp,
                                    )
                                }
                            }
                        }
                    }

                    if (localFolders.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
                            ) {
                                TextMMD(
                                    text = "No folders selected yet.",
                                    fontSize = 14.sp,
                                )
                            }
                        }
                    } else {
                        items(localFolders) { folder ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TextMMD(
                                    text = formatDirectoryPath(folder),
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = { onRemoveFolderClick(folder) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Remove folder",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else if (selectedTab == 3) {
            // Keep each logical section as its own item. LazyColumnMMD scrolls between
            // items, so a single oversized item would prevent the form from scrolling.
            LazyColumnMMD(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, top = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.Top,
                scrollStep = 1,
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        TextMMD(
                            text = "Last.fm scrobbling",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextMMD(
                            text = "Send the music you play in CalmMusic Albums to your Last.fm listening history. CalmMusic uses the song and artist metadata from your library and never asks for your Last.fm password.",
                            fontSize = 14.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextMMD(
                            text = "A track is scrobbled after at least half its length or four minutes of listening, whichever comes first. Tracks must be longer than 30 seconds.",
                            fontSize = 13.sp,
                        )
                        HorizontalDividerMMD(
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        TextMMD(
                            text = "Last.fm API credentials",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextMMD(
                            text = "Enter the API key and shared secret from your Last.fm developer account. They are stored privately on this device and sent directly to Last.fm.",
                            fontSize = 13.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButtonMMD(
                            onClick = onOpenLastFmApiAccountClick,
                        ) {
                            TextMMD(text = "Open Last.fm developer account", fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = apiKeyDraft,
                            onValueChange = { apiKeyDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { androidx.compose.material3.Text("API key") },
                            singleLine = true,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        androidx.compose.material3.OutlinedTextField(
                            value = apiSecretDraft,
                            onValueChange = { apiSecretDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { androidx.compose.material3.Text("Shared secret") },
                            singleLine = true,
                            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        ButtonMMD(
                            onClick = { onSaveLastFmCredentials(apiKeyDraft.trim(), apiSecretDraft.trim()) },
                            enabled = apiKeyDraft.isNotBlank() && apiSecretDraft.isNotBlank(),
                        ) {
                            TextMMD(text = "Save API credentials")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                    ) {
                        HorizontalDividerMMD(
                            thickness = 1.dp,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                        TextMMD(
                            text = lastFmStatus,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (lastFmConnected) {
                            TextMMD(
                                text = "Connected account: $lastFmUsername",
                                fontSize = 14.sp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLastFmScrobblingEnabledChange(!lastFmScrobblingEnabled) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                    TextMMD(
                                        text = "Enable scrobbling",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    TextMMD(
                                        text = "Submit eligible tracks and update Last.fm Now Playing.",
                                        fontSize = 13.sp,
                                    )
                                }
                                SwitchMMD(
                                    checked = lastFmScrobblingEnabled,
                                    onCheckedChange = onLastFmScrobblingEnabledChange,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButtonMMD(onClick = onDisconnectLastFmClick) {
                                TextMMD(text = "Disconnect Last.fm")
                            }
                        } else {
                            TextMMD(
                                text = "Connect using Last.fm's external authorization page. No password is entered in CalmMusic.",
                                fontSize = 13.sp,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            ButtonMMD(
                                onClick = onBeginLastFmAuthorizationClick,
                                enabled = lastFmApiKey.isNotBlank() && lastFmApiSecret.isNotBlank(),
                            ) {
                                TextMMD(text = "Connect Last.fm")
                            }
                            if (lastFmAuthorizationPending) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButtonMMD(
                                    onClick = onCompleteLastFmAuthorizationClick,
                                ) {
                                    TextMMD(text = "I've approved access")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                item {
                    TextMMD(
                        text = "API access note: Last.fm allows existing API keys to keep scrobbling without Pro. Creating a new API key has required Last.fm Pro since December 1, 2026; once a key is created, its scrobbling methods remain available even if that subscription ends.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp),
                    )
                }
            }
        }
    }
}

private fun formatDirectoryPath(uriString: String): String {
    return try {
        val treeDocumentId = DocumentsContract.getTreeDocumentId(Uri.parse(uriString))
        val separator = treeDocumentId.indexOf(':')
        if (separator >= 0) {
            val volumeId = treeDocumentId.substring(0, separator)
            val relativePath = treeDocumentId.substring(separator + 1)
            val storageName = if (volumeId.equals("primary", ignoreCase = true)) {
                "Internal storage"
            } else {
                "External storage"
            }
            val segments = relativePath.split('/').filter { it.isNotBlank() }
            (listOf(storageName) + segments).joinToString(" > ")
        } else {
            treeDocumentId.replace("/", " > ")
        }
    } catch (e: Exception) {
        // Keep a readable fallback rather than exposing an encoded content URI.
        Uri.decode(uriString)
            .substringAfterLast("/tree/")
            .replace("%3A", ":")
            .replace("%3a", ":")
            .replace("/", " > ")
    }
}
