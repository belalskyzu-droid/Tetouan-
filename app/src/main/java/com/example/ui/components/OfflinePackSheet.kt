package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.OfflinePrefsSnapshot
import com.example.core.UiStrings
import com.example.data.offline.OfflineDownloadState
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflinePackCard(
    prefs: OfflinePrefsSnapshot,
    downloadState: OfflineDownloadState,
    isOnline: Boolean,
    strings: UiStrings,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onToggleForceOffline: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = if (prefs.hasPack) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (prefs.hasPack) Icons.Rounded.OfflinePin else Icons.Rounded.CloudDownload,
                        contentDescription = strings.offlineModeTitle,
                        tint = if (prefs.hasPack) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.offlineModeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (prefs.hasPack) strings.offlineReadyBanner else strings.offlineModeSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (prefs.hasPack || downloadState.isDownloading) {
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OfflineStatTile(
                        label = strings.cachedPlacesLabel,
                        value = "${prefs.offlinePlacesCount}",
                        modifier = Modifier.weight(1f)
                    )
                    OfflineStatTile(
                        label = strings.cachedTilesLabel,
                        value = "${if (downloadState.isDownloading) downloadState.downloadedTiles else prefs.offlineTileCount}",
                        modifier = Modifier.weight(1f)
                    )
                    val mb = (if (downloadState.isDownloading) downloadState.bytesDownloaded else prefs.offlineBytes) / (1024.0 * 1024.0)
                    OfflineStatTile(
                        label = strings.storageUsedLabel,
                        value = String.format(Locale.US, "%.1f MB", mb),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (prefs.offlinePackUpdatedAtMs > 0L) {
                Spacer(Modifier.height(8.dp))
                val dateStr = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    .format(Date(prefs.offlinePackUpdatedAtMs))
                Text(
                    text = "${strings.lastUpdatedLabel}: $dateStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (downloadState.isDownloading) {
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { downloadState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${strings.downloading} ${downloadState.downloadedTiles}/${downloadState.totalTiles}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (!downloadState.errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = downloadState.errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (downloadState.isDownloading) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_cancel_button")
                    ) {
                        Text(strings.cancel)
                    }
                } else {
                    Button(
                        onClick = onDownload,
                        enabled = isOnline,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("offline_download_button")
                    ) {
                        Icon(
                            imageVector = if (prefs.hasPack) Icons.Rounded.CloudDone else Icons.Rounded.Map,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (prefs.hasPack) strings.updatePack else strings.downloadPack)
                    }
                    if (prefs.hasPack) {
                        OutlinedButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("offline_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.deletePack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (prefs.hasPack) {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.offlineToggleLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = prefs.forceOfflineMode,
                        onCheckedChange = onToggleForceOffline,
                        modifier = Modifier.testTag("offline_mode_switch")
                    )
                }
            }
        }
    }
}

@Composable
private fun OfflineStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflinePackSheet(
    prefs: OfflinePrefsSnapshot,
    downloadState: OfflineDownloadState,
    isOnline: Boolean,
    strings: UiStrings,
    onDownload: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onToggleForceOffline: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            OfflinePackCard(
                prefs = prefs,
                downloadState = downloadState,
                isOnline = isOnline,
                strings = strings,
                onDownload = onDownload,
                onCancel = onCancel,
                onDelete = onDelete,
                onToggleForceOffline = onToggleForceOffline
            )
        }
    }
}
