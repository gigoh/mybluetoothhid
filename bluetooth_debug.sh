#!/bin/bash
# Bluetooth HID Debugging Script for Ubuntu

echo "=== Bluetooth HID Device Debug ==="
echo ""

# Get Samsung phone MAC address
PHONE_MAC="R39M300H1TR"  # Samsung Galaxy S10+

echo "1. Checking Bluetooth status..."
systemctl status bluetooth --no-pager | grep -i active

echo ""
echo "2. Listing paired devices..."
bluetoothctl devices

echo ""
echo "3. Scanning for available devices (10 seconds)..."
timeout 10s bluetoothctl scan on &
sleep 10

echo ""
echo "4. Checking device info for paired devices..."
bluetoothctl info

echo ""
echo "=== Instructions ==="
echo "To connect to your Samsung as a keyboard:"
echo ""
echo "1. Make sure the app is open on your Samsung"
echo "2. Run these commands:"
echo "   bluetoothctl"
echo "   scan on"
echo "   # Wait to see your phone (SM-G975N or Android BT Keyboard)"
echo "   pair <MAC_ADDRESS>"
echo "   trust <MAC_ADDRESS>"
echo "   connect <MAC_ADDRESS>"
echo ""
echo "3. Check available profiles:"
echo "   bluetoothctl info <MAC_ADDRESS>"
echo ""
echo "Look for: UUID: Human Interface Device (0000****-0000-1000-8000-00805f9b34fb)"
