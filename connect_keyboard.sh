#!/bin/bash
# Script to connect Samsung as Bluetooth HID Keyboard on Ubuntu

PHONE_MAC="A8:2B:B9:D3:4C:BD"

echo "=== Connecting Samsung as Bluetooth Keyboard ==="
echo "Phone MAC: $PHONE_MAC"
echo ""

echo "Step 1: Checking if device is paired..."
bluetoothctl info $PHONE_MAC > /dev/null 2>&1

if [ $? -eq 0 ]; then
    echo "✓ Device is already paired"
else
    echo "✗ Device not paired yet"
    echo "Please pair first using: bluetoothctl pair $PHONE_MAC"
    exit 1
fi

echo ""
echo "Step 2: Checking available UUIDs/Profiles..."
bluetoothctl info $PHONE_MAC | grep -i "UUID"

echo ""
echo "Step 3: Trusting device..."
bluetoothctl trust $PHONE_MAC

echo ""
echo "Step 4: Attempting to connect..."
bluetoothctl connect $PHONE_MAC

echo ""
echo "Step 5: Checking connection status..."
sleep 2
bluetoothctl info $PHONE_MAC | grep -i "connected"

echo ""
echo "=== Done ==="
echo ""
echo "If you see 'Connected: yes', the phone is connected!"
echo "Now check if HID profile is active by looking for:"
echo "  UUID: Human Interface Device (00001124-...)"
echo ""
echo "To test the keyboard, open a text editor and press keys in the app."
