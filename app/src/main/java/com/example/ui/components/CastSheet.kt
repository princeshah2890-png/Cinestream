package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.media.CastUiState
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ElevatedHigh
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.TheaterSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CastDeviceSheet(
    castState: CastUiState,
    currentMediaTitle: String?,
    onRefresh: () -> Unit,
    onSelectDevice: (String) -> Unit,
    onToggleRemotePlayPause: () -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TheaterSurface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(HairlineOutline)
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (castState.connectedDeviceName != null) CastCyan.copy(alpha = 0.2f)
                                else ElevatedHigh
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (castState.connectedDeviceName != null) {
                                Icons.Rounded.CastConnected
                            } else {
                                Icons.Rounded.Cast
                            },
                            contentDescription = null,
                            tint = if (castState.connectedDeviceName != null) CastCyan else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Column {
                        Text(
                            text = if (castState.connectedDeviceName != null) {
                                "Connected to ${castState.connectedDeviceName}"
                            } else {
                                "Cast to Device"
                            },
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = if (castState.isCastFrameworkAvailable) {
                                "Google Cast & Wireless Display ready"
                            } else {
                                "Local MediaRouter discovery active"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("cast_refresh_button"),
                ) {
                    if (castState.isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = CastCyan,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Scan for Cast devices",
                        )
                    }
                }
            }

            // Active Cast session control card
            if (castState.connectedDeviceName != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedCard,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tv,
                                contentDescription = null,
                                tint = CastCyan,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = castState.activeCastTitle ?: currentMediaTitle ?: "Ready to cast",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (castState.isRemotePlaying) "Playing on TV" else "Paused on TV",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CastCyan,
                                )
                            }
                            IconButton(
                                onClick = onToggleRemotePlayPause,
                                modifier = Modifier.testTag("cast_remote_play_pause"),
                            ) {
                                Icon(
                                    imageVector = if (castState.isRemotePlaying) {
                                        Icons.Rounded.Pause
                                    } else {
                                        Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = "Toggle remote playback",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Button(
                            onClick = onDisconnect,
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cast_disconnect_button"),
                        ) {
                            Text("Stop Casting")
                        }
                    }
                }
            }

            HorizontalDivider(color = HairlineOutline)

            if (castState.availableDevices.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ElevatedCard,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Text(
                            text = "No Cast devices found nearby",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "Ensure your Chromecast, Google TV, or smart display is powered on and connected to the same Wi-Fi network. Playback continues right here in HD.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("cast_rescan_empty_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan Again")
                        }
                    }
                }
            } else {
                Text(
                    text = "Available Displays",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    castState.availableDevices.forEach { device ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (device.isConnected) CastCyan.copy(alpha = 0.14f) else ElevatedCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectDevice(device.id) }
                                .testTag("cast_device_${device.id}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tv,
                                    contentDescription = null,
                                    tint = if (device.isConnected) CastCyan else MaterialTheme.colorScheme.onSurface,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = device.name,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = if (device.isConnected) "Connected" else device.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (device.isConnected) CastCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            castState.statusNote?.let { note ->
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
