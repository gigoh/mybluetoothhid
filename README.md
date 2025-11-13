# My Bluetooth Hid

An Android app that turns your phone into a Bluetooth keyboard and touchscreen, allowing you to control PCs, tablets, smart TVs, and other devices.

## Features

- **Full QWERTY Keyboard**: Standard letter and number keys with modifier support
- **Special Keys**: Function keys (F1-F12), arrow keys, Page Up/Down, Home, End, Delete, etc.
- **Modifier Keys**: Ctrl, Alt, Shift, and Windows/Command keys
- **Material 3 Design**: Modern, clean UI with connection status indicators
- **Real-time Connection**: Live status display showing connected device name
- **Two Layouts**: Toggle between standard keyboard and special function keys

## Requirements

- **Android Device**: Android 9.0 (API 28) or higher
- **Bluetooth HID Device Profile**: **CRITICAL** - Your device MUST support Bluetooth HID Device profile (not all devices do!)
- **Bluetooth**: Device must support Bluetooth
- **Target Device**: Any device that accepts Bluetooth keyboard input (PC, Mac, tablet, smart TV, etc.)

### ⚠️ Important Device Compatibility Note

This app requires the **Bluetooth HID Device profile**, which allows your phone to act as a Bluetooth keyboard. This feature:
- Was introduced in Android 9 (API 28)
- Is **NOT available on all Android devices**
- Depends on manufacturer implementation
- Cannot be added via software if not supported by your device's firmware

**To check if your device supports this:**
```bash
adb shell dumpsys bluetooth_manager | grep -i "HidDeviceService"
```

If you don't see "HidDeviceService" in the output, your device **cannot** run this app.

## Setup Instructions

### 1. Pair Your Devices

First, pair your Android phone with the target device:

1. On your target device (PC/tablet/TV):
   - Open Bluetooth settings
   - Make the device discoverable

2. On your Android phone:
   - Go to **Settings** → **Bluetooth**
   - Turn on Bluetooth
   - Find and pair with your target device

### 2. Install and Run the App

1. Build and install the app:
   ```bash
   ./gradlew installDebug
   ```

2. Launch "My Bluetooth Hid" from your app drawer

### 3. Connect to Device

1. Tap the **"Connect"** button in the app
2. Grant Bluetooth permissions when prompted
3. Select your paired device from the list
4. Wait for connection (status will show "Connected" with device name)

### 4. Use the Keyboard

- **Standard Layout**: Tap keys to type letters, numbers, and common symbols
- **Special Keys**: Toggle the switch to access function keys, arrows, and other special keys
- **Modifier Keys**: Ctrl, Alt work as modifier keys (press them alone or in combination)
- **Disconnect**: Tap the "Disconnect" button to end the session

## How It Works

The app uses Android's **Bluetooth HID Device Profile** to emulate a physical Bluetooth keyboard:

1. **HID Protocol**: Implements USB HID keyboard specification
2. **Key Reports**: Sends standard HID input reports to the connected device
3. **Background Service**: Maintains connection even when app is in background
4. **Scan Codes**: Uses proper USB HID scan codes for universal compatibility

## Supported Devices

This app can control:
- **PCs**: Windows, Linux, macOS
- **Tablets**: iPad, Android tablets
- **Smart TVs**: Most modern smart TVs with Bluetooth
- **Game Consoles**: PlayStation, Xbox (if they support Bluetooth keyboards)
- **Smartphones**: Other Android phones, iPhones (limited support)

## Troubleshooting

### Can't Find Device
- Make sure Bluetooth is enabled on both devices
- Pair the devices in system Bluetooth settings first
- Check that target device accepts Bluetooth keyboard connections

### Connection Fails
- Unpair and re-pair the devices
- Restart Bluetooth on both devices
- Make sure no other Bluetooth keyboard is connected to the target device

### Keys Not Working
- Verify the connection status shows "Connected"
- Some apps may not accept keyboard input - try a text editor
- Special keys may not work on all target devices

### Permission Denied
- Grant all Bluetooth permissions when prompted
- On Android 12+, both BLUETOOTH_CONNECT and BLUETOOTH_ADVERTISE are required

## Technical Details

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 36
- **Bluetooth Profile**: HID Device (Input Device)
- **HID Report**: 9-byte keyboard input report

## Building from Source

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Run tests
./gradlew test
./gradlew connectedAndroidTest
```

## License

This project is open source. Feel free to modify and distribute.

## Contributing

Contributions are welcome! Areas for improvement:
- Text input field for typing longer text
- Keyboard shortcuts/macros
- Multiple device profiles
- Gesture support
- Mouse emulation
- Customizable keyboard layouts
