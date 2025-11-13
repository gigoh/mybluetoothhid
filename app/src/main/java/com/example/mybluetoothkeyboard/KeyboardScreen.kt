package com.example.mybluetoothkeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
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
    autoConnect: Boolean = false,
    onAutoConnectChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Toggle state (sticky modifiers)
    var ctrlToggled by remember { mutableStateOf(false) }
    var altToggled by remember { mutableStateOf(false) }
    var shiftToggled by remember { mutableStateOf(false) }
    var guiToggled by remember { mutableStateOf(false) }

    // Hold state (multi-touch modifiers)
    var ctrlHeld by remember { mutableStateOf(false) }
    var altHeld by remember { mutableStateOf(false) }
    var shiftHeld by remember { mutableStateOf(false) }
    var guiHeld by remember { mutableStateOf(false) }

    // Calculate combined modifier byte from both toggle and hold states
    fun getActiveModifiers(): Byte {
        var modifiers: Byte = 0
        if (ctrlToggled || ctrlHeld) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_CTRL.toInt()).toByte()
        if (altToggled || altHeld) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_ALT.toInt()).toByte()
        if (shiftToggled || shiftHeld) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_SHIFT.toInt()).toByte()
        if (guiToggled || guiHeld) modifiers = (modifiers.toInt() or HidKeyCodes.MODIFIER_LEFT_GUI.toInt()).toByte()
        return modifiers
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Keyboard layout (takes remaining space)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            StandardKeyboardLayout(
                onKeyPress = onKeyPress,
                enabled = isConnected,
                activeModifiers = getActiveModifiers(),
                ctrlToggled = ctrlToggled,
                altToggled = altToggled,
                shiftToggled = shiftToggled,
                guiToggled = guiToggled,
                ctrlHeld = ctrlHeld,
                altHeld = altHeld,
                shiftHeld = shiftHeld,
                guiHeld = guiHeld,
                onCtrlToggle = { ctrlToggled = !ctrlToggled },
                onAltToggle = { altToggled = !altToggled },
                onShiftToggle = { shiftToggled = !shiftToggled },
                onGuiToggle = { guiToggled = !guiToggled },
                onCtrlHoldChange = { held -> ctrlHeld = held },
                onAltHoldChange = { held -> altHeld = held },
                onShiftHoldChange = { held -> shiftHeld = held },
                onGuiHoldChange = { held -> guiHeld = held }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Connection status card at bottom
        ConnectionStatusCard(
            isConnected = isConnected,
            deviceName = deviceName,
            onConnectClick = onConnectClick,
            onDisconnectClick = onDisconnectClick,
            autoConnect = autoConnect,
            onAutoConnectChange = onAutoConnectChange
        )
    }
}

@Composable
fun ConnectionStatusCard(
    isConnected: Boolean,
    deviceName: String?,
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    autoConnect: Boolean = false,
    onAutoConnectChange: (Boolean) -> Unit = {}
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onAutoConnectChange(!autoConnect) }
                    ) {
                        Checkbox(
                            checked = autoConnect,
                            onCheckedChange = onAutoConnectChange
                        )
                        Text(
                            text = "Auto",
                            style = MaterialTheme.typography.bodySmall
                        )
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
}

@Composable
fun StandardKeyboardLayout(
    onKeyPress: (Byte, Byte) -> Unit,
    enabled: Boolean,
    activeModifiers: Byte,
    ctrlToggled: Boolean,
    altToggled: Boolean,
    shiftToggled: Boolean,
    guiToggled: Boolean,
    ctrlHeld: Boolean,
    altHeld: Boolean,
    shiftHeld: Boolean,
    guiHeld: Boolean,
    onCtrlToggle: () -> Unit,
    onAltToggle: () -> Unit,
    onShiftToggle: () -> Unit,
    onGuiToggle: () -> Unit,
    onCtrlHoldChange: (Boolean) -> Unit,
    onAltHoldChange: (Boolean) -> Unit,
    onShiftHoldChange: (Boolean) -> Unit,
    onGuiHoldChange: (Boolean) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Function keys row (F1-F12)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyButton(
                label = "Esc",
                keyCode = HidKeyCodes.KEY_ESCAPE,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            listOf("F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12").forEachIndexed { index, label ->
                KeyButton(
                    label = label,
                    keyCode = (HidKeyCodes.KEY_F1.toInt() + index).toByte(),
                    modifier = 0,
                    onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                    enabled = enabled,
                    modifier2 = Modifier.weight(1f)
                )
            }
        }

        // Number row with symbols (` 1-0 - = Backspace)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            KeyButton(
                label = "`",
                keyCode = HidKeyCodes.KEY_GRAVE,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "1",
                keyCode = HidKeyCodes.KEY_1,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "2",
                keyCode = HidKeyCodes.KEY_2,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "3",
                keyCode = HidKeyCodes.KEY_3,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "4",
                keyCode = HidKeyCodes.KEY_4,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "5",
                keyCode = HidKeyCodes.KEY_5,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "6",
                keyCode = HidKeyCodes.KEY_6,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "7",
                keyCode = HidKeyCodes.KEY_7,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "8",
                keyCode = HidKeyCodes.KEY_8,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "9",
                keyCode = HidKeyCodes.KEY_9,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "0",
                keyCode = HidKeyCodes.KEY_0,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "-",
                keyCode = HidKeyCodes.KEY_MINUS,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "=",
                keyCode = HidKeyCodes.KEY_EQUAL,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1f)
            )
            KeyButton(
                label = "⌫",
                keyCode = HidKeyCodes.KEY_BACKSPACE,
                modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
                enabled = enabled,
                modifier2 = Modifier.weight(1.5f)
            )
        }

        // Row 3: Tab + QWERTY + brackets
        KeyRow(
            keys = listOf(
                KeyboardKey("Tab", HidKeyCodes.KEY_TAB),
                KeyboardKey("Q", HidKeyCodes.KEY_Q),
                KeyboardKey("W", HidKeyCodes.KEY_W),
                KeyboardKey("E", HidKeyCodes.KEY_E),
                KeyboardKey("R", HidKeyCodes.KEY_R),
                KeyboardKey("T", HidKeyCodes.KEY_T),
                KeyboardKey("Y", HidKeyCodes.KEY_Y),
                KeyboardKey("U", HidKeyCodes.KEY_U),
                KeyboardKey("I", HidKeyCodes.KEY_I),
                KeyboardKey("O", HidKeyCodes.KEY_O),
                KeyboardKey("P", HidKeyCodes.KEY_P),
                KeyboardKey("[", HidKeyCodes.KEY_LEFT_BRACKET),
                KeyboardKey("]", HidKeyCodes.KEY_RIGHT_BRACKET),
                KeyboardKey("\\", HidKeyCodes.KEY_BACKSLASH)
            ),
            onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
            enabled = enabled
        )

        // Row 4: CapsLock + ASDF + symbols
        KeyRow(
            keys = listOf(
                KeyboardKey("Caps", HidKeyCodes.KEY_CAPS_LOCK),
                KeyboardKey("A", HidKeyCodes.KEY_A),
                KeyboardKey("S", HidKeyCodes.KEY_S),
                KeyboardKey("D", HidKeyCodes.KEY_D),
                KeyboardKey("F", HidKeyCodes.KEY_F),
                KeyboardKey("G", HidKeyCodes.KEY_G),
                KeyboardKey("H", HidKeyCodes.KEY_H),
                KeyboardKey("J", HidKeyCodes.KEY_J),
                KeyboardKey("K", HidKeyCodes.KEY_K),
                KeyboardKey("L", HidKeyCodes.KEY_L),
                KeyboardKey(";", HidKeyCodes.KEY_SEMICOLON),
                KeyboardKey("'", HidKeyCodes.KEY_APOSTROPHE),
                KeyboardKey("↵", HidKeyCodes.KEY_ENTER)
            ),
            onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) },
            enabled = enabled
        )

        // Row 5: Shift + ZXCV + symbols
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModifierKeyButton(
                label = "Shift",
                isToggled = shiftToggled,
                isHeld = shiftHeld,
                onToggle = onShiftToggle,
                onHoldChange = onShiftHoldChange,
                onKeyPress = onKeyPress,
                modifierBit = HidKeyCodes.MODIFIER_LEFT_SHIFT,
                enabled = enabled,
                modifier = Modifier.weight(1.5f)
            )
            KeyButton(label = "Z", keyCode = HidKeyCodes.KEY_Z, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "X", keyCode = HidKeyCodes.KEY_X, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "C", keyCode = HidKeyCodes.KEY_C, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "V", keyCode = HidKeyCodes.KEY_V, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "B", keyCode = HidKeyCodes.KEY_B, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "N", keyCode = HidKeyCodes.KEY_N, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "M", keyCode = HidKeyCodes.KEY_M, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = ",", keyCode = HidKeyCodes.KEY_COMMA, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = ".", keyCode = HidKeyCodes.KEY_PERIOD, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            KeyButton(label = "/", keyCode = HidKeyCodes.KEY_SLASH, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(1f))
            ModifierKeyButton(
                label = "Shift",
                isToggled = shiftToggled,
                isHeld = shiftHeld,
                onToggle = onShiftToggle,
                onHoldChange = onShiftHoldChange,
                onKeyPress = onKeyPress,
                modifierBit = HidKeyCodes.MODIFIER_LEFT_SHIFT,
                enabled = enabled,
                modifier = Modifier.weight(1.5f)
            )
        }

        // Bottom row with arrows
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModifierKeyButton(label = "Ctrl", isToggled = ctrlToggled, isHeld = ctrlHeld,
                onToggle = onCtrlToggle, onHoldChange = onCtrlHoldChange, onKeyPress = onKeyPress,
                modifierBit = HidKeyCodes.MODIFIER_LEFT_CTRL, enabled = enabled, modifier = Modifier.weight(1f))
            ModifierKeyButton(label = "Win", isToggled = guiToggled, isHeld = guiHeld,
                onToggle = onGuiToggle, onHoldChange = onGuiHoldChange, onKeyPress = onKeyPress,
                modifierBit = HidKeyCodes.MODIFIER_LEFT_GUI, enabled = enabled, modifier = Modifier.weight(0.8f))
            ModifierKeyButton(label = "Alt", isToggled = altToggled, isHeld = altHeld,
                onToggle = onAltToggle, onHoldChange = onAltHoldChange, onKeyPress = onKeyPress,
                modifierBit = HidKeyCodes.MODIFIER_LEFT_ALT, enabled = enabled, modifier = Modifier.weight(1f))
            KeyButton(label = "Space", keyCode = HidKeyCodes.KEY_SPACE, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(3f))
            KeyButton(label = "←", keyCode = HidKeyCodes.KEY_LEFT_ARROW, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(0.8f))
            KeyButton(label = "↓", keyCode = HidKeyCodes.KEY_DOWN_ARROW, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(0.8f))
            KeyButton(label = "↑", keyCode = HidKeyCodes.KEY_UP_ARROW, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(0.8f))
            KeyButton(label = "→", keyCode = HidKeyCodes.KEY_RIGHT_ARROW, modifier = 0,
                onKeyPress = { keyCode, _ -> onKeyPress(keyCode, activeModifiers) }, enabled = enabled, modifier2 = Modifier.weight(0.8f))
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
    isToggled: Boolean,
    isHeld: Boolean,
    onToggle: () -> Unit,
    onHoldChange: (Boolean) -> Unit,
    onKeyPress: (Byte, Byte) -> Unit,
    modifierBit: Byte,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    val isActive = isToggled || isHeld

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
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            // User pressed down - start holding
                            onHoldChange(true)

                            // Wait to see if this is a tap or a hold
                            val released = tryAwaitRelease()

                            // User released
                            onHoldChange(false)

                            if (released) {
                                // This was a quick tap - send standalone modifier keypress
                                onKeyPress(0x00, modifierBit)
                            }
                        },
                        onLongPress = {
                            // Long press toggles sticky mode
                            onToggle()
                        }
                    )
                }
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
