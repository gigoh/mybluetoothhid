# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MyBluetoothKeyboard is an Android application built with Kotlin and Jetpack Compose. The app uses modern Android development practices including:
- Jetpack Compose for UI
- Material 3 design system
- AndroidX libraries
- Gradle Kotlin DSL for build configuration

**Package**: `com.example.mybluetoothkeyboard`
**Min SDK**: 24 (Android 7.0)
**Target SDK**: 36
**Java Version**: 11

## Build Commands

### Basic Build and Run
```bash
# Build the debug APK
./gradlew assembleDebug

# Build the release APK
./gradlew assembleRelease

# Install and run on connected device/emulator
./gradlew installDebug

# Clean build artifacts
./gradlew clean
```

### Testing
```bash
# Run all unit tests
./gradlew test

# Run unit tests for debug build
./gradlew testDebugUnitTest

# Run instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest

# Run instrumented tests for debug build
./gradlew connectedDebugAndroidTest

# Run a specific test class
./gradlew test --tests com.example.mybluetoothkeyboard.ExampleUnitTest

# Run a specific instrumented test
./gradlew connectedAndroidTest --tests com.example.mybluetoothkeyboard.ExampleInstrumentedTest
```

### Code Quality
```bash
# Lint checks
./gradlew lint

# Generate lint report (outputs to app/build/reports/lint-results.html)
./gradlew lintDebug
```

## Architecture

### Project Structure
The app implements a Bluetooth HID keyboard that can control other devices:
- **MainActivity.kt**: Main activity managing Bluetooth service lifecycle and UI
- **BluetoothHidService.kt**: Background service implementing Bluetooth HID Device profile
- **HidKeyCodes.kt**: Constants and mappings for USB HID keyboard scan codes
- **KeyboardScreen.kt**: Compose UI for virtual keyboard layout and connection management
- **ui/theme/**: Compose theme configuration including Color, Theme, and Type definitions

### Bluetooth HID Implementation
The app uses Android's Bluetooth HID Device profile to act as a Bluetooth keyboard:
- **HID Descriptor**: Standard USB keyboard descriptor supporting modifier keys, letter/number keys, and special keys
- **Service Architecture**: Bound service pattern for long-running Bluetooth connection
- **HID Reports**: 9-byte input reports following USB HID specification for keyboards
- **Connection Management**: Handles pairing, connection state changes, and disconnection

### UI Framework
- Uses Jetpack Compose exclusively for UI (no XML layouts)
- Material 3 components via `androidx.compose.material3`
- Edge-to-edge display enabled by default
- Two keyboard layouts: standard QWERTY and special function keys (F1-F12, arrows, etc.)
- Real-time connection status display with device name
- Theme system in `ui.theme` package handles colors, typography, and overall theming

### Dependency Management
Dependencies are managed via Gradle version catalogs (`gradle/libs.versions.toml`):
- All version numbers centralized in `[versions]` section
- Library coordinates in `[libraries]` section
- Gradle plugins in `[plugins]` section
- Reference dependencies in build files using `libs.*` notation

### Build Configuration
- Uses Kotlin DSL (`.gradle.kts`) for all build files
- Compose compiler plugin applied via `kotlin.compose` plugin
- ProGuard configuration exists but minification disabled in debug builds

## Development Notes

### Adding Dependencies
When adding new dependencies, update `gradle/libs.versions.toml`:
1. Add version in `[versions]` section
2. Add library in `[libraries]` section
3. Reference in `app/build.gradle.kts` using `implementation(libs.library.name)`

### Compose Previews
All composables should include `@Preview` annotations for Android Studio preview functionality. Previews are defined alongside their composables.

### Testing
- Unit tests go in `app/src/test/java/`
- Instrumented tests go in `app/src/androidTest/java/`
- Test runner: `androidx.test.runner.AndroidJUnitRunner`

### Bluetooth Permissions
The app requires runtime Bluetooth permissions:
- Android 12+ (API 31+): `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`
- Android 11 and below: `BLUETOOTH`, `BLUETOOTH_ADMIN`
- Permissions are requested on first connection attempt via `ActivityResultContracts`

### Key Implementation Details
- **Key Press Simulation**: Each key press sends two HID reports (key down + key up) with 50ms delay
- **Modifier Keys**: Ctrl, Alt, Shift, and Windows/Command keys supported via modifier byte
- **Character Mapping**: `HidKeyCodes.charToKeyCode()` converts characters to HID scan codes with automatic shift detection
- **Thread Safety**: Service callbacks use `runOnUiThread` for UI updates
