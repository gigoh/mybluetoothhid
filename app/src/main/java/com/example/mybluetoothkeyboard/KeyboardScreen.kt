package com.example.mybluetoothkeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun KeyboardScreen(
    isConnected: Boolean,
    deviceName: String?,
    onKeyPress: (Byte, Byte) -> Unit,
    onTouchReport: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    onConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    autoConnect: Boolean = false,
    onAutoConnectChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Mode selection: true for keyboard, false for touchscreen
    var keyboardMode by remember { mutableStateOf(true) }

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
        // Mode selector tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TextButton(
                onClick = { keyboardMode = true },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (keyboardMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(
                    text = "Keyboard",
                    fontWeight = if (keyboardMode) FontWeight.Bold else FontWeight.Normal
                )
            }
            TextButton(
                onClick = { keyboardMode = false },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (!keyboardMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(
                    text = "Touchscreen",
                    fontWeight = if (!keyboardMode) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Keyboard or Touchscreen layout (takes remaining space)
        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (keyboardMode) {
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
            } else {
                TouchscreenLayout(
                    onTouchReport = onTouchReport,
                    enabled = isConnected
                )
            }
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (isConnected) "Connected" else "Disconnected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isConnected)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isConnected && deviceName != null) {
                    Spacer(modifier = Modifier.height(4.dp))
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
