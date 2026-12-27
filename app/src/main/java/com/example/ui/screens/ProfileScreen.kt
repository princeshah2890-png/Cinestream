package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.data.model.VideoQualityOption
import com.example.ui.CineStreamUiState
import com.example.ui.theme.CastCyan
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.ElevatedHigh
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.KidsTeal
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TheaterSurface

@Composable
fun ProfileScreen(
    state: CineStreamUiState,
    onSwitchProfile: (UserProfileEntity) -> Unit,
    onCreateProfile: (name: String, accentHex: Long, isKids: Boolean) -> Unit,
    onDeleteProfile: (UserProfileEntity) -> Unit,
    onSelectQuality: (VideoQualityOption) -> Unit,
    onToggleAutoplay: (Boolean) -> Unit,
    onToggleWifiOnly: (Boolean) -> Unit,
    onToggleSubtitles: (Boolean) -> Unit,
    onOpenCast: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }

    val selectedQuality = remember(state.settings.preferredQuality) {
        VideoQualityOption.fromId(state.settings.preferredQuality)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "profile_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Profiles & Settings",
                    style = MaterialTheme.typography.displayMedium,
                    color = CrispWhite,
                )

                Text(
                    text = "Who's watching?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(state.profiles, key = { it.id }) { profile ->
                        val isActive = profile.id == state.activeProfile?.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSwitchProfile(profile) }
                                .padding(4.dp)
                                .testTag("profile_tile_${profile.id}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(profile.accentHex))
                                    .then(
                                        if (isActive) Modifier.border(3.dp, CrispWhite, RoundedCornerShape(14.dp))
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (profile.isKids) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChildCare,
                                        contentDescription = "Kids profile",
                                        tint = CrispWhite,
                                        modifier = Modifier.size(34.dp),
                                    )
                                } else {
                                    Text(
                                        text = profile.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = CrispWhite,
                                    )
                                }
                            }
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) CrispWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    item(key = "add_profile_tile") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showCreateDialog = true }
                                .padding(4.dp)
                                .testTag("profile_add_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ElevatedCard)
                                    .border(1.5.dp, HairlineOutline, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add profile",
                                    tint = CrispWhite,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Chromecast Card
        item(key = "profile_cast_card") {
            val isConnected = state.castState.connectedDeviceName != null
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenCast)
                    .testTag("profile_cast_card"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isConnected) CastCyan.copy(alpha = 0.2f) else ElevatedHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isConnected) Icons.Rounded.CastConnected else Icons.Rounded.Cast,
                            contentDescription = null,
                            tint = if (isConnected) CastCyan else CrispWhite,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chromecast & TVs",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite,
                        )
                        Text(
                            text = state.castState.connectedDeviceName?.let { "Connected to $it" }
                                ?: "Tap to scan for nearby Cast displays",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isConnected) CastCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Playback Preferences Card
        item(key = "playback_settings") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Playback & Streaming",
                        style = MaterialTheme.typography.labelLarge,
                        color = CinemaCrimson,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    SettingsClickRow(
                        icon = Icons.Rounded.HighQuality,
                        title = "Video Quality",
                        subtitle = selectedQuality.label,
                        onClick = { showQualityDialog = true },
                        testTag = "setting_quality_row",
                    )
                    HorizontalDivider(color = HairlineOutline.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleRow(
                        icon = Icons.Rounded.PlayCircleOutline,
                        title = "Autoplay Next Episode",
                        subtitle = "Seamlessly queue next episode in series",
                        checked = state.settings.autoplayNext,
                        onCheckedChange = onToggleAutoplay,
                        testTag = "setting_autoplay_switch",
                    )
                    HorizontalDivider(color = HairlineOutline.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleRow(
                        icon = Icons.Rounded.ClosedCaption,
                        title = "Captions Default",
                        subtitle = "Enable subtitles when available in HLS streams",
                        checked = state.settings.showSubtitles,
                        onCheckedChange = onToggleSubtitles,
                        testTag = "setting_subtitles_switch",
                    )
                    HorizontalDivider(color = HairlineOutline.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsToggleRow(
                        icon = Icons.Rounded.Wifi,
                        title = "Wi-Fi Only HD Notice",
                        subtitle = "Prefer lower bandwidth on cellular connections",
                        checked = state.settings.wifiOnly,
                        onCheckedChange = onToggleWifiOnly,
                        testTag = "setting_wifi_switch",
                    )
                }
            }
        }

        // Data & Profile Management
        item(key = "history_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElevatedCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    SettingsClickRow(
                        icon = Icons.Rounded.History,
                        title = "Clear Watch History",
                        subtitle = "Remove Continue Watching items for ${state.activeProfile?.name ?: "profile"}",
                        onClick = onClearHistory,
                        testTag = "setting_clear_history",
                    )
                    if (state.activeProfile != null && state.profiles.size > 1) {
                        HorizontalDivider(color = HairlineOutline.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsClickRow(
                            icon = Icons.Rounded.DeleteOutline,
                            title = "Delete '${state.activeProfile.name}' Profile",
                            subtitle = "Permanently remove this local profile",
                            onClick = { onDeleteProfile(state.activeProfile) },
                            testTag = "setting_delete_profile",
                        )
                    }
                }
            }
        }
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = TheaterSurface,
            title = { Text("Streaming Quality", color = CrispWhite) },
            text = {
                Column {
                    VideoQualityOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectQuality(option)
                                    showQualityDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = option == selectedQuality,
                                onClick = {
                                    onSelectQuality(option)
                                    showQualityDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(option.label, color = CrispWhite)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showCreateDialog) {
        CreateProfileDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, color, kids ->
                onCreateProfile(name, color, kids)
                showCreateDialog = false
            },
        )
    }
}

@Composable
private fun SettingsClickRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = CrispWhite)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = CrispWhite)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = CrispWhite)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CrispWhite,
                checkedTrackColor = CinemaCrimson,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun CreateProfileDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, accentHex: Long, isKids: Boolean) -> Unit,
) {
    val swatches = listOf(0xFFE50914L, 0xFF38BDF8L, 0xFF14B8A6L, 0xFFF59E0BL, 0xFF8B5CF6L, 0xFFEC4899L)
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(swatches.first()) }
    var isKids by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TheaterSurface,
        title = { Text("Create Profile", color = CrispWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(18) },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_profile_name_input"),
                )
                Text("Avatar Color", style = MaterialTheme.typography.labelLarge, color = CrispWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    swatches.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .then(
                                    if (hex == selectedColor) Modifier.border(2.5.dp, CrispWhite, CircleShape)
                                    else Modifier
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (hex == selectedColor) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = CrispWhite, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Kids Profile", color = CrispWhite, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Filter catalog to family-friendly titles",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    Switch(
                        checked = isKids,
                        onCheckedChange = {
                            isKids = it
                            if (it) selectedColor = 0xFF14B8A6L
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = KidsTeal),
                    )
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name.ifBlank { "Viewer" }, selectedColor, isKids) },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.testTag("create_profile_confirm_button"),
            ) {
                Text("Save")
            }
        },
    )
}
