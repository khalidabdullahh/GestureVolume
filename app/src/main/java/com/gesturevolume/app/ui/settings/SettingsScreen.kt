package com.gesturevolume.app.ui.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.gesturevolume.app.data.model.HudPlacement
import com.gesturevolume.app.ui.theme.CabinSketch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import com.gesturevolume.app.data.model.HandleColorMode
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gesturevolume.app.data.model.GestureConfig
import com.gesturevolume.app.data.model.HudPosition
import com.gesturevolume.app.ui.theme.AccentCyan
import com.gesturevolume.app.ui.theme.DarkBackground
import com.gesturevolume.app.ui.theme.DarkSurface
import com.gesturevolume.app.ui.theme.DarkSurfaceVariant
import com.gesturevolume.app.ui.theme.DividerColor
import com.gesturevolume.app.ui.theme.PrimaryPurple
import com.gesturevolume.app.ui.theme.TextPrimary
import com.gesturevolume.app.ui.theme.TextSecondary

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    config: GestureConfig,
    onUpdateConfig: (GestureConfig) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Preferences & Settings",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Edge Handle Section
        SettingsSectionHeader(title = "Edge Trigger Handle", icon = Icons.Default.Tune)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Edge Side Selection (Right / Left)
                Text(
                    text = "Screen Edge Placement",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Choose which side of your screen displays the subtle volume handle.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    com.gesturevolume.app.data.model.EdgeSide.entries.forEach { side ->
                        val isSelected = config.edgeSide == side
                        FilterChip(
                            selected = isSelected,
                            onClick = { onUpdateConfig(config.copy(edgeSide = side)) },
                            label = { Text(if (side == com.gesturevolume.app.data.model.EdgeSide.RIGHT) "Right Edge" else "Left Edge", maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = TextPrimary,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Handle colour: Custom colour or Adaptive (visible on white AND black backgrounds)
                Text(
                    text = "Handle Colour",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Custom uses one colour you pick. Adaptive turns the handle black on light backgrounds and white on dark ones automatically (Android 11+; older phones get a light handle with a dark outline).",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HandleColorMode.entries.forEach { mode ->
                        FilterChip(
                            selected = config.handleColorMode == mode,
                            onClick = { onUpdateConfig(config.copy(handleColorMode = mode)) },
                            label = { Text(if (mode == HandleColorMode.CUSTOM) "Custom Colour" else "Adaptive", maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = TextPrimary,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                if (config.handleColorMode == HandleColorMode.CUSTOM) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val swatches = listOf(
                        0xFFFFFFFF, 0xFFEF4444, 0xFFF97316, 0xFFF59E0B, 0xFF10B981,
                        0xFF00CEC9, 0xFF3B82F6, 0xFF6C5CE7, 0xFFEC4899, 0xFF000000
                    ).map { it.toInt() }
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        swatches.forEach { argb ->
                            val selected = config.handleColor == argb
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) AccentCyan else DividerColor,
                                        shape = CircleShape
                                    )
                                    .clickable { onUpdateConfig(config.copy(handleColor = argb)) }
                            )
                        }
                    }
                }

                // Live preview on a white and a black background
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(Color.White to true, Color.Black to false).forEach { (bg, bgIsLight) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(1.dp, DividerColor, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            HandlePreview(config, bgIsLight)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Vertical Position Placement (Presets)
                Text(
                    text = "Vertical Position (Avoid Keyboards / Send Buttons)",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Position the handle higher up to avoid Messenger, WhatsApp, and keyboard action buttons.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = listOf(
                        "Top" to -240,
                        "Upper" to -120,
                        "Center" to 0,
                        "Lower" to 120,
                        "Bottom" to 240
                    )
                    presets.forEach { (label, offset) ->
                        val isSelected = config.edgeYOffsetDp == offset
                        FilterChip(
                            selected = isSelected,
                            onClick = { onUpdateConfig(config.copy(edgeYOffsetDp = offset)) },
                            label = { Text(label, fontSize = 12.sp, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = TextPrimary,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Fine-tune Vertical Position Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fine-Tune Height (Y-Offset)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = when {
                            config.edgeYOffsetDp < -50 -> "Upper (${config.edgeYOffsetDp}dp)"
                            config.edgeYOffsetDp > 50 -> "Lower (+${config.edgeYOffsetDp}dp)"
                            else -> "Center (0dp)"
                        },
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = config.edgeYOffsetDp.toFloat(),
                    onValueChange = { onUpdateConfig(config.copy(edgeYOffsetDp = it.toInt())) },
                    valueRange = -350f..350f,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Handle Opacity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Handle Transparency",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${(config.edgeOpacity * 100).toInt()}%",
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Lower opacity makes the handle blend subtly with wallpapers and videos.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = config.edgeOpacity,
                    onValueChange = { onUpdateConfig(config.copy(edgeOpacity = it)) },
                    valueRange = 0.15f..1.0f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Auto Timeout Selection
                Text(
                    text = "Handle Inactive Timeout",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "How long the handle stays active after a tap or swipe before it shrinks back.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2, 3, 5, 10).forEach { seconds ->
                        val isSelected = config.timeoutSeconds == seconds
                        FilterChip(
                            selected = isSelected,
                            onClick = { onUpdateConfig(config.copy(timeoutSeconds = seconds)) },
                            label = { Text("${seconds}s", maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = TextPrimary,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Volume & HUD Section
        SettingsSectionHeader(title = "Volume & Display", icon = Icons.AutoMirrored.Filled.VolumeUp)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Swipe Sensitivity
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Swipe Sensitivity (dragging the handle)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${(config.swipeSensitivity * 10).toInt() / 10f}x",
                        color = PrimaryPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = config.swipeSensitivity,
                    onValueChange = { onUpdateConfig(config.copy(swipeSensitivity = it)) },
                    valueRange = 0.5f..2.0f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Swipe percentage HUD: size and position
                Text(
                    text = "Swipe Percentage",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "The transparent percentage shown while you drag the handle.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceVariant)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "42%",
                        color = Color.White,
                        fontFamily = CabinSketch,
                        fontWeight = FontWeight.Bold,
                        fontSize = config.hudSizeSp.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HudPlacement.entries.forEach { placement ->
                        FilterChip(
                            selected = config.hudPlacement == placement,
                            onClick = { onUpdateConfig(config.copy(hudPlacement = placement)) },
                            label = {
                                Text(
                                    maxLines = 1,
                                    softWrap = false,
                                    text = when (placement) {
                                        HudPlacement.BESIDE_HANDLE -> "Beside handle"
                                        HudPlacement.CENTER -> "Center"
                                        HudPlacement.TOP -> "Top"
                                    }
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryPurple,
                                selectedLabelColor = TextPrimary,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Size", style = MaterialTheme.typography.titleMedium)
                    Text(text = "${config.hudSizeSp} sp", color = PrimaryPurple)
                }
                Slider(
                    value = config.hudSizeSp.toFloat(),
                    onValueChange = { onUpdateConfig(config.copy(hudSizeSp = it.toInt())) },
                    valueRange = 24f..72f,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Move left / right", style = MaterialTheme.typography.titleMedium)
                    Text(text = "${config.hudOffsetXDp} dp", color = PrimaryPurple)
                }
                Slider(
                    value = config.hudOffsetXDp.toFloat(),
                    onValueChange = { onUpdateConfig(config.copy(hudOffsetXDp = it.toInt())) },
                    valueRange = -100f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Move up / down", style = MaterialTheme.typography.titleMedium)
                    Text(text = "${config.hudOffsetYDp} dp", color = PrimaryPurple)
                }
                Slider(
                    value = config.hudOffsetYDp.toFloat(),
                    onValueChange = { onUpdateConfig(config.copy(hudOffsetYDp = it.toInt())) },
                    valueRange = -200f..200f,
                    colors = SliderDefaults.colors(
                        thumbColor = PrimaryPurple,
                        activeTrackColor = PrimaryPurple,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                TextButton(
                    onClick = {
                        onUpdateConfig(
                            config.copy(
                                hudPlacement = HudPlacement.BESIDE_HANDLE,
                                hudSizeSp = 40,
                                hudOffsetXDp = 0,
                                hudOffsetYDp = 0
                            )
                        )
                    }
                ) {
                    Text("Reset percentage position", color = PrimaryPurple)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Haptic Feedback Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Haptic Tactile Feedback",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Subtle vibration tick on tap and step adjustments.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = config.hapticFeedback,
                        onCheckedChange = { onUpdateConfig(config.copy(hapticFeedback = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = PrimaryPurple
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Double-tap screenshot Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Double-tap for Screenshot",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Double-tap the handle to take a screenshot (Android 9+). When on, a single tap waits a split second to tell the two apart.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = config.doubleTapScreenshot,
                        onCheckedChange = { onUpdateConfig(config.copy(doubleTapScreenshot = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = PrimaryPurple
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Long-press screen off Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Press & Hold to Turn Screen Off",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Press and hold the handle to lock the screen (Android 9+). Fingerprint/PIN is needed afterwards, like pressing the power button.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = config.longPressScreenOff,
                        onCheckedChange = { onUpdateConfig(config.copy(longPressScreenOff = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = PrimaryPurple
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // System Settings Section
        SettingsSectionHeader(title = "System & Permissions", icon = Icons.Default.AccessibilityNew)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Android Accessibility Service",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Required to draw the edge handle above other apps and open the system volume bar.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onOpenAccessibilitySettings,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Open Accessibility Settings",
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SettingsSectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = AccentCyan,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

// Small static preview of the edge handle using the same colour rules as the real overlay
@Composable
private fun HandlePreview(config: GestureConfig, backgroundIsLight: Boolean) {
    val adaptive = config.handleColorMode == HandleColorMode.ADAPTIVE
    val fill = when {
        adaptive -> if (backgroundIsLight) Color(0xFF121212) else Color.White
        else -> Color(config.handleColor)
    }
    val lum = 0.299f * fill.red + 0.587f * fill.green + 0.114f * fill.blue
    val outline = if (lum > 0.5f) Color(0xFF0F172A) else Color.White
    Box(
        modifier = Modifier
            .padding(end = 4.dp)
            .width(14.dp)
            .height(40.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(fill.copy(alpha = 0.95f))
            .border(
                width = 1.dp,
                color = if (adaptive) Color.Transparent else outline.copy(alpha = 0.45f),
                shape = RoundedCornerShape(7.dp)
            )
    )
}
