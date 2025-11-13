package com.example.mybluetoothkeyboard

import android.Manifest
import android.app.Service
import android.bluetooth.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat

class BluetoothHidService : Service() {

    companion object {
        private const val TAG = "BluetoothHidService"

        // Report IDs
        const val REPORT_ID_KEYBOARD: Byte = 1
        const val REPORT_ID_TOUCH: Byte = 2

        // Composite HID descriptor: Keyboard + Digitizer (Touchscreen)
        private val HID_REPORT_DESC = byteArrayOf(
            // ===== KEYBOARD REPORT (Report ID 1) =====
            0x05.toByte(), 0x01.toByte(),  // Usage Page (Generic Desktop)
            0x09.toByte(), 0x06.toByte(),  // Usage (Keyboard)
            0xA1.toByte(), 0x01.toByte(),  // Collection (Application)
            0x85.toByte(), 0x01.toByte(),  //   Report ID (1) - Keyboard
            0x05.toByte(), 0x07.toByte(),  //   Usage Page (Key Codes)
            0x19.toByte(), 0xE0.toByte(),  //   Usage Minimum (224)
            0x29.toByte(), 0xE7.toByte(),  //   Usage Maximum (231)
            0x15.toByte(), 0x00.toByte(),  //   Logical Minimum (0)
            0x25.toByte(), 0x01.toByte(),  //   Logical Maximum (1)
            0x75.toByte(), 0x01.toByte(),  //   Report Size (1)
            0x95.toByte(), 0x08.toByte(),  //   Report Count (8)
            0x81.toByte(), 0x02.toByte(),  //   Input (Data, Variable, Absolute)
            0x95.toByte(), 0x01.toByte(),  //   Report Count (1)
            0x75.toByte(), 0x08.toByte(),  //   Report Size (8)
            0x81.toByte(), 0x01.toByte(),  //   Input (Constant)
            0x95.toByte(), 0x05.toByte(),  //   Report Count (5)
            0x75.toByte(), 0x01.toByte(),  //   Report Size (1)
            0x05.toByte(), 0x08.toByte(),  //   Usage Page (LEDs)
            0x19.toByte(), 0x01.toByte(),  //   Usage Minimum (1)
            0x29.toByte(), 0x05.toByte(),  //   Usage Maximum (5)
            0x91.toByte(), 0x02.toByte(),  //   Output (Data, Variable, Absolute)
            0x95.toByte(), 0x01.toByte(),  //   Report Count (1)
            0x75.toByte(), 0x03.toByte(),  //   Report Size (3)
            0x91.toByte(), 0x01.toByte(),  //   Output (Constant)
            0x95.toByte(), 0x06.toByte(),  //   Report Count (6)
            0x75.toByte(), 0x08.toByte(),  //   Report Size (8)
            0x15.toByte(), 0x00.toByte(),  //   Logical Minimum (0)
            0x25.toByte(), 0x65.toByte(),  //   Logical Maximum (101)
            0x05.toByte(), 0x07.toByte(),  //   Usage Page (Key Codes)
            0x19.toByte(), 0x00.toByte(),  //   Usage Minimum (0)
            0x29.toByte(), 0x65.toByte(),  //   Usage Maximum (101)
            0x81.toByte(), 0x00.toByte(),  //   Input (Data, Array)
            0xC0.toByte(),                  // End Collection

            // ===== DIGITIZER/TOUCHSCREEN REPORT (Report ID 2) =====
            0x05.toByte(), 0x0D.toByte(),  // Usage Page (Digitizer)
            0x09.toByte(), 0x04.toByte(),  // Usage (Touch Screen)
            0xA1.toByte(), 0x01.toByte(),  // Collection (Application)
            0x85.toByte(), 0x02.toByte(),  //   Report ID (2) - Touch
            0x09.toByte(), 0x22.toByte(),  //   Usage (Finger)
            0xA1.toByte(), 0x02.toByte(),  //   Collection (Logical)
            0x09.toByte(), 0x42.toByte(),  //     Usage (Tip Switch)
            0x15.toByte(), 0x00.toByte(),  //     Logical Minimum (0)
            0x25.toByte(), 0x01.toByte(),  //     Logical Maximum (1)
            0x75.toByte(), 0x01.toByte(),  //     Report Size (1)
            0x95.toByte(), 0x01.toByte(),  //     Report Count (1)
            0x81.toByte(), 0x02.toByte(),  //     Input (Data, Variable, Absolute)
            0x09.toByte(), 0x32.toByte(),  //     Usage (In Range)
            0x81.toByte(), 0x02.toByte(),  //     Input (Data, Variable, Absolute)
            0x95.toByte(), 0x06.toByte(),  //     Report Count (6) - Padding
            0x81.toByte(), 0x03.toByte(),  //     Input (Constant, Variable, Absolute)
            0x05.toByte(), 0x01.toByte(),  //     Usage Page (Generic Desktop)
            0x09.toByte(), 0x30.toByte(),  //     Usage (X)
            0x26.toByte(), 0xFF.toByte(), 0x7F.toByte(),  //  Logical Maximum (32767)
            0x75.toByte(), 0x10.toByte(),  //     Report Size (16)
            0x95.toByte(), 0x01.toByte(),  //     Report Count (1)
            0x81.toByte(), 0x02.toByte(),  //     Input (Data, Variable, Absolute)
            0x09.toByte(), 0x31.toByte(),  //     Usage (Y)
            0x26.toByte(), 0xFF.toByte(), 0x7F.toByte(),  //  Logical Maximum (32767)
            0x81.toByte(), 0x02.toByte(),  //     Input (Data, Variable, Absolute)
            0xC0.toByte(),                  //   End Collection (Logical)
            0xC0.toByte()                   // End Collection (Application)
        )
    }

    private val binder = LocalBinder()
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var hidDevice: BluetoothHidDevice? = null
    private var connectedDevice: BluetoothDevice? = null
    private var isRegistered = false

    private val serviceStateCallback = object : BluetoothHidDevice.Callback() {
        override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
            Log.d(TAG, "Connection state changed: $state for device: ${device.address}")
            when (state) {
                BluetoothProfile.STATE_CONNECTING -> {
                    Log.d(TAG, "Connecting to device...")
                }
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.d(TAG, "Successfully connected!")
                    connectedDevice = device

                    // Send initial "all keys up" report to clear any stuck keys
                    sendClearReport()

                    connectionCallback?.onConnected(device)
                }
                BluetoothProfile.STATE_DISCONNECTING -> {
                    Log.d(TAG, "Disconnecting...")
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    Log.d(TAG, "Disconnected")
                    connectedDevice = null
                    connectionCallback?.onDisconnected()
                }
            }
        }

        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
            Log.d(TAG, "App status changed: registered=$registered")
            isRegistered = registered

            // If unregistered, try to re-register
            if (!registered && hidDevice != null) {
                Log.d(TAG, "HID app was unregistered, attempting to re-register...")
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    registerApp()
                }, 1000)
            }
        }
    }

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            Log.d(TAG, "HID Device profile connected")
            hidDevice = proxy as BluetoothHidDevice
            registerApp()
        }

        override fun onServiceDisconnected(profile: Int) {
            Log.d(TAG, "HID Device profile disconnected")
            hidDevice = null
            connectionCallback?.onError("Bluetooth HID Device profile not available on this device")
        }
    }

    var profileConnectionFailed = false

    var connectionCallback: ConnectionCallback? = null

    interface ConnectionCallback {
        fun onConnected(device: BluetoothDevice)
        fun onDisconnected()
        fun onError(message: String)
    }

    inner class LocalBinder : Binder() {
        fun getService(): BluetoothHidService = this@BluetoothHidService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        setupHidProfile()
    }

    private fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) ==
                    PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }

    private fun setupHidProfile() {
        if (!hasBluetoothPermission()) {
            Log.e(TAG, "Missing Bluetooth permission")
            return
        }

        val success = bluetoothAdapter?.getProfileProxy(this, profileListener, BluetoothProfile.HID_DEVICE)
        if (success == false) {
            Log.e(TAG, "Failed to get HID Device profile - not supported on this device")
            profileConnectionFailed = true
            // Notify after a short delay to allow service binding
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                connectionCallback?.onError(
                    "This device does not support Bluetooth HID Device profile.\n" +
                    "Cannot act as a Bluetooth keyboard."
                )
            }, 1000)
        }
    }

    private fun registerApp() {
        if (!hasBluetoothPermission()) {
            return
        }

        Log.d(TAG, "HID_REPORT_DESC size: ${HID_REPORT_DESC.size} bytes")
        Log.d(TAG, "HID_REPORT_DESC hex: ${HID_REPORT_DESC.joinToString(" ") { "%02x".format(it) }}")

        val sdpRecord = BluetoothHidDeviceAppSdpSettings(
            "Android BT Keyboard",
            "Virtual Keyboard",
            "Android",
            BluetoothHidDevice.SUBCLASS1_COMBO,
            HID_REPORT_DESC
        )

        val qosOut = BluetoothHidDeviceAppQosSettings(
            BluetoothHidDeviceAppQosSettings.SERVICE_BEST_EFFORT,
            800, 9, 0, 11250, -1
        )

        hidDevice?.registerApp(sdpRecord, null, qosOut, { it.run() }, serviceStateCallback)
    }

    fun connect(device: BluetoothDevice): Boolean {
        if (!hasBluetoothPermission()) {
            Log.e(TAG, "Missing Bluetooth permission")
            connectionCallback?.onError("Missing Bluetooth permission")
            return false
        }

        if (hidDevice == null) {
            Log.e(TAG, "HID Device is null - service not ready")
            connectionCallback?.onError("Bluetooth HID service not ready. Please try again.")
            return false
        }

        Log.d(TAG, "Attempting to connect to device: ${device.address}")

        return try {
            val result = hidDevice?.connect(device) ?: false
            Log.d(TAG, "Connection attempt result: $result")

            if (!result) {
                connectionCallback?.onError("Connection failed. Make sure PC is ready to accept keyboard connection.")
            }

            result
        } catch (e: Exception) {
            Log.e(TAG, "Failed to connect", e)
            connectionCallback?.onError("Connection failed: ${e.message}")
            false
        }
    }

    fun disconnect() {
        if (!hasBluetoothPermission()) {
            return
        }

        connectedDevice?.let { device ->
            hidDevice?.disconnect(device)
        }
    }

    private fun sendClearReport() {
        if (!hasBluetoothPermission()) {
            return
        }

        // Send "all keys up" report immediately on connection
        Thread {
            try {
                // Note: Report ID is passed as parameter, not in byte array
                val reportUp = byteArrayOf(
                    0x00.toByte(),  // No modifiers
                    0x00.toByte(),  // Reserved
                    0x00.toByte(),  // No keys
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte()
                )

                hidDevice?.sendReport(connectedDevice, REPORT_ID_KEYBOARD.toInt(), reportUp)
                Log.d(TAG, "Sent clear report to reset keyboard state")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending clear report", e)
            }
        }.start()
    }

    fun sendKeyPress(keyCode: Byte, modifier: Byte = 0) {
        if (connectedDevice == null) {
            Log.w(TAG, "No device connected")
            return
        }

        if (!hasBluetoothPermission()) {
            return
        }

        // Run on background thread to avoid blocking UI
        Thread {
            try {
                // Send key down
                // Note: Report ID is passed as parameter to sendReport(), not in the byte array
                val reportDown = byteArrayOf(
                    modifier,        // Modifier keys
                    0x00.toByte(),  // Reserved
                    keyCode,        // Key code
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte()
                )

                hidDevice?.sendReport(connectedDevice, REPORT_ID_KEYBOARD.toInt(), reportDown)
                Log.d(TAG, "Sent key DOWN: modifier=0x${modifier.toString(16).padStart(2, '0')}, key=0x${keyCode.toString(16).padStart(2, '0')}")

                // Shorter delay for faster response (20ms instead of 50ms)
                Thread.sleep(20)

                // Send key up (all zeros - report ID added by sendReport)
                val reportUp = byteArrayOf(
                    0x00.toByte(),  // No modifiers
                    0x00.toByte(),  // Reserved
                    0x00.toByte(),  // No keys
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte(),
                    0x00.toByte()
                )

                hidDevice?.sendReport(connectedDevice, REPORT_ID_KEYBOARD.toInt(), reportUp)
                Log.d(TAG, "Sent key UP")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending key press", e)
            }
        }.start()
    }

    /**
     * Send touch/digitizer report with absolute coordinates
     * @param x X coordinate (0-32767, where 32767 is right edge)
     * @param y Y coordinate (0-32767, where 32767 is bottom edge)
     * @param touching true if finger is touching, false if released
     */
    fun sendTouchReport(x: Int, y: Int, touching: Boolean) {
        if (connectedDevice == null) {
            Log.w(TAG, "No device connected")
            return
        }

        if (!hasBluetoothPermission()) {
            return
        }

        Thread {
            try {
                // Clamp values to valid range
                val clampedX = x.coerceIn(0, 32767)
                val clampedY = y.coerceIn(0, 32767)

                // Touch report format (5 bytes total):
                // Byte 0: Flags (bit 0: Tip Switch, bit 1: In Range, bits 2-7: padding)
                // Bytes 1-2: X coordinate (16-bit little-endian)
                // Bytes 3-4: Y coordinate (16-bit little-endian)
                val flags: Byte = if (touching) {
                    0x03.toByte()  // Tip Switch=1, In Range=1
                } else {
                    0x00.toByte()  // Both off
                }

                val touchReport = byteArrayOf(
                    flags,
                    (clampedX and 0xFF).toByte(),        // X low byte
                    ((clampedX shr 8) and 0xFF).toByte(), // X high byte
                    (clampedY and 0xFF).toByte(),        // Y low byte
                    ((clampedY shr 8) and 0xFF).toByte()  // Y high byte
                )

                hidDevice?.sendReport(connectedDevice, REPORT_ID_TOUCH.toInt(), touchReport)
                Log.d(TAG, "Sent touch report: x=$clampedX, y=$clampedY, touching=$touching")
            } catch (e: Exception) {
                Log.e(TAG, "Error sending touch report", e)
            }
        }.start()
    }

    fun isConnected(): Boolean = connectedDevice != null

    fun getConnectedDeviceName(): String? {
        if (!hasBluetoothPermission()) {
            return null
        }
        return connectedDevice?.name
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onDestroy() {
        super.onDestroy()
        disconnect()

        if (hasBluetoothPermission()) {
            hidDevice?.unregisterApp()
            bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice)
        }
    }
}
