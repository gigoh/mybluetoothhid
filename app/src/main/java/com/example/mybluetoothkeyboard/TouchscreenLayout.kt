package com.example.mybluetoothkeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun TouchscreenLayout(
    onTouchReport: (Int, Int, Boolean) -> Unit,
    enabled: Boolean
) {
    val scope = rememberCoroutineScope()
    var touchpadSize by remember { mutableStateOf(IntSize(1, 1)) }
    var isTouching by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Info text
        Text(
            text = if (enabled) "Touch area below to control cursor" else "Connect to enable touchscreen",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Touchscreen surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .border(
                    width = 2.dp,
                    color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                )
                .background(
                    color = if (isTouching && enabled)
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    else if (enabled)
                        MaterialTheme.colorScheme.surface
                    else
                        MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                )
                .onSizeChanged { size ->
                    touchpadSize = size
                }
                .pointerInput(enabled) {
                    if (enabled) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                isTouching = true
                                // Convert touch coordinates to HID range (0-32767)
                                val x = ((offset.x / touchpadSize.width) * 32767).roundToInt()
                                val y = ((offset.y / touchpadSize.height) * 32767).roundToInt()
                                onTouchReport(x, y, true)
                            },
                            onDrag = { change, _ ->
                                // Convert touch coordinates to HID range (0-32767)
                                val x = ((change.position.x / touchpadSize.width) * 32767).roundToInt()
                                val y = ((change.position.y / touchpadSize.height) * 32767).roundToInt()
                                onTouchReport(x, y, true)
                            },
                            onDragEnd = {
                                isTouching = false
                                // Send touch release
                                onTouchReport(0, 0, false)
                            },
                            onDragCancel = {
                                isTouching = false
                                // Send touch release
                                onTouchReport(0, 0, false)
                            }
                        )
                    }
                }
                .pointerInput(enabled) {
                    if (enabled) {
                        detectTapGestures(
                            onTap = { offset ->
                                // Single tap - send quick touch at position
                                scope.launch {
                                    val x = ((offset.x / touchpadSize.width) * 32767).roundToInt()
                                    val y = ((offset.y / touchpadSize.height) * 32767).roundToInt()
                                    onTouchReport(x, y, true)
                                    // Small delay then release
                                    delay(50)
                                    onTouchReport(x, y, false)
                                }
                            }
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (!enabled) {
                Text(
                    text = "Disabled",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            } else if (isTouching) {
                Text(
                    text = "Touching",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
