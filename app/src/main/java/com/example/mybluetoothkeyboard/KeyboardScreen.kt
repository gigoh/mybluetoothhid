package com.example.mybluetoothkeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class KeyboardKey(
    val label: String,
    val keyCode: Byte,
    val modifier: Byte = 0,
    val width: Int = 1
)

@Composable
fun KeyboardScreen(
    isConnected: Boolean,
    deviceName: String?,
    onKeyPress: (Byte, Byte) -> Unit,
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSpecialKeys by remember { mutableStateOf(false) }

    // Active modifier keys state
    var ctrlActive by remember { mutableStateOf(false) }
    var altActive by remember { mutableStateOf(false) }
    var shiftActive by remember { mutableStateOf(false) }
    var guiActive by remember { mutableStateOf(false) }

    // Calculate combined modifier byte
    fun getActiveModifiers(): Byte {
        var modifiers: Byte = 0
        if (ctrlActive) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_CTRL.toInt()).toByte()
        if (altActive) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_ALT.toInt()).toByte()
        if (shiftActive) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_SHIFT.toInt()).toByte()
        if (guiActive) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_GUI.toInt()).toByte()
        return modifiers
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Toggle for special keys at top
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Standard", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = showSpecialKeys,
                onCheckedChange = { showSpecialKeys = it },
                enabled = isConnected
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Special", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Keyboard layout (takes remaining space)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (showSpecialKeys) {
                SpecialKeysLayout(
                    onKeyPress = onKeyPress,
                    enabled = isConnected,
                    activeModifiers = getActiveModifiers(),
                    ctrlActive = ctrlActive,
                    altActive = altActive,
                    shiftActive = shiftActive,
                    guiActive = guiActive,
                    onCtrlToggle = { ctrlActive = !ctrlActive },
                    onAltToggle = { altActive = !altActive },
                    onShiftToggle = { shiftActive = !shiftActive },
                    onGuiToggle = { guiActive = !guiActive }
                )
            } else {
                StandardKeyboardLayout(
                    onKeyPress = onKeyPress,
                    enabled = isConnected,
                    activeModifiers = getActiveModifiers(),
                    ctrlActive = ctrlActive,
                    altActive = altActive,
                    shiftActive = shiftActive,
                    guiActive = guiActive,
                    onCtrlToggle = { ctrlActive = !ctrlActive },
                    onAltToggle = { altActive = !altActive },
                    onShiftToggle = { shiftActive = !shiftActive },
                    onGuiToggle = { guiActive = !guiActive }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Connection status card at bottom
        ConnectionStatusCard(
            isConnected = isConnected,
            deviceName = deviceName,
            onConnectClick = onConnectClick,
            onDisconnectClick = onDisconnectClick
        )
    }
}

@Composable
fun ConnectionStatusCard(
    isConnected: Boolean,
    deviceName: String?,
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isConnected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isConnected) "Connected" else "Disconnected",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (isConnected && deviceName != null) {
                        Text(
                            text = deviceName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = if (isConnected) onDisconnectClick else onConnectClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isConnected)
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (isConnected) "Disconnect" else "Connect")
                }
            }
        }
    }
}

@Composable
fun StandardKeyboardLayout(
    onKeyPress: (Byte, Byte) -> Unit,
    enabled: Boolean,
    activeModifiers: Byte,
    ctrlActive: Boolean,
    altActive: Boolean,
    shiftActive: Boolean,
    guiActive: Boolean,
    onCtrlToggle: () -> Unit,
    onAltToggle: () -> Unit,
    onShiftToggle: () -> Unit,
    onGuiToggle: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Number row
        KeyRow(
            keys = listOf(
                KeyboardKey("1", HidKeyCodes.KEY_1),
                KeyboardKey("2", HidKeyCodes.KEY_2),
                KeyboardKey("3", HidKeyCodes.KEY_3),
                KeyboardKey("4", HidKeyCodes.KEY_4),
                KeyboardKey("5", HidKeyCodes.KEY_5),
                KeyboardKey("6", HidKeyCodes.KEY_6),
                KeyboardKey("7", HidKeyCodes.KEY_7),
                KeyboardKey("8", HidKeyCodes.KEY_8),
                KeyboardKey("9", HidKeyCodes.KEY_9),
                KeyboardKey("0", HidKeyCodes.KEY_0)
            ),
            onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
            enabled = enabled
        )

        // First letter row (Tab + Q-P)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeyButton(
                label = "Tab",
                keyCode = HidKeyCodes.KEY_TAB,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1.5f)
            )
            KeyButton(
                label = "Q",
                keyCode = HidKeyCodes.KEY_Q,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "W",
                keyCode = HidKeyCodes.KEY_W,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "E",
                keyCode = HidKeyCodes.KEY_E,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "R",
                keyCode = HidKeyCodes.KEY_R,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "T",
                keyCode = HidKeyCodes.KEY_T,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "Y",
                keyCode = HidKeyCodes.KEY_Y,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "U",
                keyCode = HidKeyCodes.KEY_U,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "I",
                keyCode = HidKeyCodes.KEY_I,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "O",
                keyCode = HidKeyCodes.KEY_O,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "P",
                keyCode = HidKeyCodes.KEY_P,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
        }

        // Second letter row (CapsLock + A-L)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KeyButton(
                label = "Caps",
                keyCode = HidKeyCodes.KEY_CAPS_LOCK,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1.8f)
            )
            KeyButton(
                label = "A",
                keyCode = HidKeyCodes.KEY_A,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "S",
                keyCode = HidKeyCodes.KEY_S,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "D",
                keyCode = HidKeyCodes.KEY_D,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "F",
                keyCode = HidKeyCodes.KEY_F,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "G",
                keyCode = HidKeyCodes.KEY_G,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "H",
                keyCode = HidKeyCodes.KEY_H,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "J",
                keyCode = HidKeyCodes.KEY_J,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "K",
                keyCode = HidKeyCodes.KEY_K,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "L",
                keyCode = HidKeyCodes.KEY_L,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
        }

        // Third letter row (Shift + Z-M)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModifierKeyButton(
                label = "Shift",
                isActive = shiftActive,
                onToggle = onShiftToggle,
                enabled = enabled,
                modifier = Modifier.weight(2f)
            )
            KeyButton(
                label = "Z",
                keyCode = HidKeyCodes.KEY_Z,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "X",
                keyCode = HidKeyCodes.KEY_X,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "C",
                keyCode = HidKeyCodes.KEY_C,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "V",
                keyCode = HidKeyCodes.KEY_V,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "B",
                keyCode = HidKeyCodes.KEY_B,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "N",
                keyCode = HidKeyCodes.KEY_N,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "M",
                keyCode = HidKeyCodes.KEY_M,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
        }

        // Bottom row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModifierKeyButton(
                label = "Ctrl",
                isActive = ctrlActive,
                onToggle = onCtrlToggle,
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ModifierKeyButton(
                label = "Alt",
                isActive = altActive,
                onToggle = onAltToggle,
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            KeyButton(
                label = "Space",
                keyCode = HidKeyCodes.KEY_SPACE,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(3f)
            )
            KeyButton(
                label = "⌫",
                keyCode = HidKeyCodes.KEY_BACKSPACE,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "↵",
                keyCode = HidKeyCodes.KEY_ENTER,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SpecialKeysLayout(
    onKeyPress: (Byte, Byte) -> Unit,
    enabled: Boolean,
    activeModifiers: Byte,
    ctrlActive: Boolean,
    altActive: Boolean,
    shiftActive: Boolean,
    guiActive: Boolean,
    onCtrlToggle: () -> Unit,
    onAltToggle: () -> Unit,
    onShiftToggle: () -> Unit,
    onGuiToggle: () -> Unit
) {
    Column {
        // Modifier keys row
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModifierKeyButton(
                label = "Ctrl",
                isActive = ctrlActive,
                onToggle = onCtrlToggle,
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ModifierKeyButton(
                label = "Alt",
                isActive = altActive,
                onToggle = onAltToggle,
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ModifierKeyButton(
                label = "Shift",
                isActive = shiftActive,
                onToggle = onShiftToggle,
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
            ModifierKeyButton(
                label = "Win",
                isActive = guiActive,
                onToggle = onGuiToggle,
                enabled = enabled,
                modifier = Modifier.weight(1f)
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    KeyboardKey("F1", HidKeyCodes.KEY_F1),
                    KeyboardKey("F2", HidKeyCodes.KEY_F2),
                    KeyboardKey("F3", HidKeyCodes.KEY_F3),
                    KeyboardKey("F4", HidKeyCodes.KEY_F4),
                    KeyboardKey("F5", HidKeyCodes.KEY_F5),
                    KeyboardKey("F6", HidKeyCodes.KEY_F6),
                    KeyboardKey("F7", HidKeyCodes.KEY_F7),
                    KeyboardKey("F8", HidKeyCodes.KEY_F8),
                    KeyboardKey("F9", HidKeyCodes.KEY_F9),
                    KeyboardKey("F10", HidKeyCodes.KEY_F10),
                    KeyboardKey("F11", HidKeyCodes.KEY_F11),
                    KeyboardKey("F12", HidKeyCodes.KEY_F12),
                    KeyboardKey("Esc", HidKeyCodes.KEY_ESCAPE),
                    KeyboardKey("Tab", HidKeyCodes.KEY_TAB),
                    KeyboardKey("Del", HidKeyCodes.KEY_DELETE),
                    KeyboardKey("Home", HidKeyCodes.KEY_HOME),
                    KeyboardKey("End", HidKeyCodes.KEY_END),
                    KeyboardKey("PgUp", HidKeyCodes.KEY_PAGE_UP),
                    KeyboardKey("PgDn", HidKeyCodes.KEY_PAGE_DOWN),
                    KeyboardKey("↑", HidKeyCodes.KEY_UP_ARROW),
                    KeyboardKey("↓", HidKeyCodes.KEY_DOWN_ARROW),
                    KeyboardKey("←", HidKeyCodes.KEY_LEFT_ARROW),
                    KeyboardKey("→", HidKeyCodes.KEY_RIGHT_ARROW)
                )
            ) { key ->
                KeyButton(
                    label = key.label,
                    keyCode = key.keyCode,
                    modifier = key.modifier,
                    onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                    enabled = enabled,
                    modifier2 = Modifier.aspectRatio(1f)
                )
            }
        }
    }
}

@Composable
fun KeyRow(
    keys: List<KeyboardKey>,
    onKeyPress: (Byte, Byte) -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        keys.forEach { key ->
            KeyButton(
                label = key.label,
                keyCode = key.keyCode,
                modifier = key.modifier,
                onKeyPress = onKeyPress,
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun KeyButton(
    label: String,
    keyCode: Byte,
    modifier: Byte,
    onKeyPress: (Byte, Byte) -> Unit,
    enabled: Boolean,
    modifier2: Modifier = Modifier
) {
    Box(
        modifier = modifier2
            .background(
                color = if (enabled)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled) {
                onKeyPress(keyCode, modifier)
            }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = if (enabled)
                MaterialTheme.colorScheme.onPrimaryContainer
            else
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ModifierKeyButton(
    label: String,
    isActive: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = when {
                    !enabled -> MaterialTheme.colorScheme.surfaceVariant
                    isActive -> MaterialTheme.colorScheme.tertiary
                    else -> MaterialTheme.colorScheme.primaryContainer
                },
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = enabled) {
                onToggle()
            }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = when {
                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant
                isActive -> MaterialTheme.colorScheme.onTertiary
                else -> MaterialTheme.colorScheme.onPrimaryContainer
            }
        )
    }
}
