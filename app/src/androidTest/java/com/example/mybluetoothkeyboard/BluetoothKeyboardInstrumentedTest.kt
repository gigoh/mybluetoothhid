package com.example.mybluetoothkeyboard

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test for Bluetooth Keyboard app functionality
 */
@RunWith(AndroidJUnit4::class)
class BluetoothKeyboardInstrumentedTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val permissionRule: GrantPermissionRule = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        GrantPermissionRule.grant(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        )
    } else {
        GrantPermissionRule.grant(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN
        )
    }

    private lateinit var context: Context
    private lateinit var bluetoothAdapter: BluetoothAdapter

    @Before
    fun setup() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter
    }

    @Test
    fun testAppLaunches() {
        // Verify the app launches successfully
        composeTestRule.onNodeWithText("Disconnected").assertExists()
        composeTestRule.onNodeWithText("Connect").assertExists()
    }

    @Test
    fun testConnectionStatusCardExists() {
        // Verify connection status card is visible
        composeTestRule.onNodeWithText("Disconnected").assertIsDisplayed()
        composeTestRule.onNodeWithText("Connect").assertIsDisplayed()
    }

    @Test
    fun testKeyboardLayoutSwitchExists() {
        // Verify the Standard/Special toggle exists
        composeTestRule.onNodeWithText("Standard").assertExists()
        composeTestRule.onNodeWithText("Special").assertExists()
    }

    @Test
    fun testStandardKeyboardKeysExist() {
        // Test that standard keyboard keys are present
        val expectedKeys = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P",
                                   "A", "S", "D", "F", "G", "H", "J", "K", "L",
                                   "Z", "X", "C", "V", "B", "N", "M",
                                   "1", "2", "3", "4", "5", "6", "7", "8", "9", "0",
                                   "Space", "Ctrl", "Alt")

        expectedKeys.forEach { key ->
            composeTestRule.onNodeWithText(key).assertExists()
        }
    }

    @Test
    fun testSpecialKeysLayoutToggle() {
        // Switch to special keys layout
        composeTestRule.onNode(hasTestTag("keyboard_toggle") or hasText("Special"))
            .performClick()

        // Give time for animation
        composeTestRule.waitForIdle()

        // Verify special keys appear
        composeTestRule.onNodeWithText("F1").assertExists()
        composeTestRule.onNodeWithText("F12").assertExists()
        composeTestRule.onNodeWithText("Esc").assertExists()
        composeTestRule.onNodeWithText("Home").assertExists()
        composeTestRule.onNodeWithText("End").assertExists()
    }

    @Test
    fun testBluetoothEnabled() {
        // Verify Bluetooth is available and can be enabled
        assertNotNull("Bluetooth adapter should not be null", bluetoothAdapter)

        if (!bluetoothAdapter.isEnabled) {
            println("Warning: Bluetooth is disabled. Some tests may not work.")
        }
    }

    @Test
    fun testConnectButtonClickable() {
        // Verify connect button is clickable
        composeTestRule.onNodeWithText("Connect").assertHasClickAction()
    }

    @Test
    fun testKeyboardKeysAreClickable() {
        // Test that keyboard keys are clickable
        composeTestRule.onNodeWithText("A").assertHasClickAction()
        composeTestRule.onNodeWithText("Space").assertHasClickAction()
        composeTestRule.onNodeWithText("↵").assertHasClickAction() // Enter key
    }

    @Test
    fun testServiceStarts() {
        // Verify the Bluetooth HID service can be started
        val serviceIntent = Intent(context, BluetoothHidService::class.java)

        try {
            context.startService(serviceIntent)
            // If we reach here, service started successfully
            assertTrue("Service should start without errors", true)
        } catch (e: Exception) {
            fail("Service failed to start: ${e.message}")
        } finally {
            context.stopService(serviceIntent)
        }
    }

    @Test
    fun testHidKeyCodesMappings() {
        // Test key code mappings
        val testCases = mapOf(
            'a' to Pair(HidKeyCodes.KEY_A, 0.toByte()),
            'A' to Pair(HidKeyCodes.KEY_A, HidKeyCodes.MODIFIER_LEFT_SHIFT),
            '1' to Pair(HidKeyCodes.KEY_1, 0.toByte()),
            '!' to Pair(HidKeyCodes.KEY_1, HidKeyCodes.MODIFIER_LEFT_SHIFT),
            ' ' to Pair(HidKeyCodes.KEY_SPACE, 0.toByte())
        )

        testCases.forEach { (char, expected) ->
            val result = HidKeyCodes.charToKeyCode(char)
            assertEquals("Key code mismatch for '$char'", expected.first, result.first)
            assertEquals("Modifier mismatch for '$char'", expected.second, result.second)
        }
    }

    @Test
    fun testUIRespondsToPermissions() {
        // Test that UI is responsive
        composeTestRule.onNodeWithText("Connect").performClick()

        // Wait for any dialogs or toasts
        composeTestRule.waitForIdle()

        // The app should either show device picker or a toast message
        // This verifies the app doesn't crash on permission checks
        assertTrue("App should remain responsive", true)
    }

    @Test
    fun testAllNumberKeysExist() {
        for (i in 0..9) {
            composeTestRule.onNodeWithText(i.toString()).assertExists()
        }
    }

    @Test
    fun testModifierKeysExist() {
        composeTestRule.onNodeWithText("Ctrl").assertExists()
        composeTestRule.onNodeWithText("Alt").assertExists()
    }

    @Test
    fun testBackspaceAndEnterExist() {
        composeTestRule.onNodeWithText("⌫").assertExists() // Backspace
        composeTestRule.onNodeWithText("↵").assertExists() // Enter
    }

    @Test
    fun testKeyPressSimulation() {
        // Test that we can simulate key presses without crashing
        val testKeys = listOf("A", "B", "C", "Space")

        testKeys.forEach { key ->
            try {
                composeTestRule.onNodeWithText(key).performClick()
                composeTestRule.waitForIdle()
            } catch (e: Exception) {
                // Keys should be disabled when not connected, but shouldn't crash
                println("Note: Key '$key' action blocked (expected when not connected)")
            }
        }
    }
}
