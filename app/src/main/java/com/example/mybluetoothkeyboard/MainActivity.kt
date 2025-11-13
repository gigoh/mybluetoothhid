package com.example.mybluetoothkeyboard

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import com.example.mybluetoothkeyboard.ui.theme.MyBluetoothKeyboardTheme

class MainActivity : ComponentActivity() {

    private var bluetoothService: BluetoothHidService? = null
    private var isBound = false

    private var isConnected by mutableStateOf(false)
    private var connectedDeviceName by mutableStateOf<String?>(null)
    private var showDeviceDialog by mutableStateOf(false)
    private var availableDevices by mutableStateOf<List<BluetoothDevice>>(emptyList())
    private var availableDeviceNames by mutableStateOf<List<String>>(emptyList())
    private var autoConnect by mutableStateOf(false)

    private val prefs by lazy {
        getSharedPreferences("MyBluetoothKeyboard", Context.MODE_PRIVATE)
    }

    companion object {
        private const val PREF_AUTO_CONNECT = "auto_connect"
        private const val PREF_LAST_DEVICE_ADDRESS = "last_device_address"
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as BluetoothHidService.LocalBinder
            bluetoothService = binder.getService()
            isBound = true

            bluetoothService?.connectionCallback = object : BluetoothHidService.ConnectionCallback {
                override fun onConnected(device: BluetoothDevice) {
                    runOnUiThread {
                        isConnected = true
                        if (ActivityCompat.checkSelfPermission(
                                this@MainActivity,
                                Manifest.permission.BLUETOOTH_CONNECT
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            connectedDeviceName = device.name
                        }

                        // Save last connected device address for auto-connect
                        prefs.edit().putString(PREF_LAST_DEVICE_ADDRESS, device.address).apply()

                        Toast.makeText(
                            this@MainActivity,
                            "Connected to ${device.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onDisconnected() {
                    runOnUiThread {
                        isConnected = false
                        connectedDeviceName = null
                        Toast.makeText(
                            this@MainActivity,
                            "Disconnected",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onError(message: String) {
                    runOnUiThread {
                        Toast.makeText(
                            this@MainActivity,
                            message,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            // Update connection status
            isConnected = bluetoothService?.isConnected() ?: false
            connectedDeviceName = bluetoothService?.getConnectedDeviceName()

            // Attempt auto-connect if enabled
            if (autoConnect && !isConnected) {
                attemptAutoConnect()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            bluetoothService = null
            isBound = false
        }
    }

    private val bluetoothPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startBluetoothService()
            showDevicePickerDialog()
        } else {
            Toast.makeText(
                this,
                "Bluetooth permissions are required",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Load saved preferences
        autoConnect = prefs.getBoolean(PREF_AUTO_CONNECT, false)

        setContent {
            MyBluetoothKeyboardTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    KeyboardScreen(
                        isConnected = isConnected,
                        deviceName = connectedDeviceName,
                        onKeyPress = { keyCode, modifier ->
                            bluetoothService?.sendKeyPress(keyCode, modifier)
                        },
                        onTouchReport = { x, y, touching ->
                            bluetoothService?.sendTouchReport(x, y, touching)
                        },
                        onConnectClick = {
                            requestBluetoothPermissions()
                        },
                        onDisconnectClick = {
                            bluetoothService?.disconnect()
                        },
                        autoConnect = autoConnect,
                        onAutoConnectChange = { enabled ->
                            autoConnect = enabled
                            prefs.edit().putBoolean(PREF_AUTO_CONNECT, enabled).apply()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )

                    // Device selection dialog
                    if (showDeviceDialog) {
                        DeviceSelectionDialog(
                            deviceNames = availableDeviceNames,
                            onDeviceSelected = { index ->
                                showDeviceDialog = false
                                if (index < availableDevices.size) {
                                    bluetoothService?.connect(availableDevices[index])
                                }
                            },
                            onDismiss = {
                                showDeviceDialog = false
                            }
                        )
                    }
                }
            }
        }

        // Check initial permissions
        if (hasBluetoothPermissions()) {
            startBluetoothService()
        }
    }

    private fun hasBluetoothPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_ADVERTISE
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_ADMIN
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestBluetoothPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }

        bluetoothPermissionLauncher.launch(permissions)
    }

    private fun startBluetoothService() {
        val intent = Intent(this, BluetoothHidService::class.java)
        startService(intent)
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun attemptAutoConnect() {
        val lastDeviceAddress = prefs.getString(PREF_LAST_DEVICE_ADDRESS, null)
        if (lastDeviceAddress == null) {
            return
        }

        if (!hasBluetoothPermissions()) {
            return
        }

        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val bluetoothAdapter = bluetoothManager.adapter

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            return
        }

        try {
            val device = bluetoothAdapter.getRemoteDevice(lastDeviceAddress)
            val pairedDevices = bluetoothAdapter.bondedDevices

            // Only connect if device is still paired
            if (pairedDevices.contains(device)) {
                bluetoothService?.connect(device)
                Toast.makeText(
                    this,
                    "Auto-connecting to last device...",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            // Invalid device address or other error, ignore
        }
    }

    private fun showDevicePickerDialog() {
        if (!hasBluetoothPermissions()) {
            Toast.makeText(this, "Missing Bluetooth permissions", Toast.LENGTH_SHORT).show()
            return
        }

        val bluetoothManager = getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        val bluetoothAdapter = bluetoothManager.adapter

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Toast.makeText(
                this,
                "Please enable Bluetooth first",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val pairedDevices = bluetoothAdapter.bondedDevices
        if (pairedDevices.isEmpty()) {
            Toast.makeText(
                this,
                "No paired devices found. Please pair a device first in system settings.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        availableDevices = pairedDevices.toList()
        availableDeviceNames = availableDevices.map { device ->
            try {
                device.name ?: device.address
            } catch (e: SecurityException) {
                device.address
            }
        }
        showDeviceDialog = true
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }
}

@Composable
fun DeviceSelectionDialog(
    deviceNames: List<String>,
    onDeviceSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Device") },
        text = {
            Column {
                deviceNames.forEachIndexed { index, name ->
                    TextButton(
                        onClick = { onDeviceSelected(index) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = name,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}