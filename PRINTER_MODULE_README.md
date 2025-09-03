# Printer Module Integration

This document explains how to use the printer module that has been integrated into the React Native Universal Modules project.

## Features

- **Bluetooth Printer Support**: Connect to and print to Bluetooth ESC/POS printers
- **Device Discovery**: Find and list connected Bluetooth printers
- **ESC/POS Commands**: Send raw ESC/POS commands for printing
- **Permission Handling**: Automatic Bluetooth permission requests
- **Base64 Data Support**: Send print data as Base64 encoded strings

## Installation

The printer module is already integrated into this project. Make sure you have the necessary Bluetooth permissions in your `android/src/main/AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
<uses-feature android:name="android.hardware.bluetooth" android:required="false" />
```

## Usage

### Import the Module

```typescript
import { PrinterModule, getConnectedPrinters, printEscposprinter } from 'react-native-universal-modules';
```

### Getting Connected Printers

```typescript
import { getConnectedPrinters } from 'react-native-universal-modules';

const handleGetPrinters = () => {
  getConnectedPrinters((printers) => {
    console.log('Connected printers:', printers);
    // printers is an array of PrinterInfo objects
  });
};
```

### Printing to a Printer

```typescript
import { PrinterModule } from 'react-native-universal-modules';

const handlePrint = () => {
  // Example ESC/POS commands
  const printData = [
    0x1B, 0x40, // Initialize printer
    0x1B, 0x61, 0x01, // Center align
    0x54, 0x65, 0x73, 0x74, // "Test"
    0x0A, 0x0A, // Line feeds
    0x1D, 0x56, 0x00, // Cut paper
  ];

  // Convert to base64
  const base64Data = btoa(String.fromCharCode(...printData));
  
  // Print to the first available printer
  PrinterModule.printEscposprinter('PrinterName', base64Data);
};
```

## API Reference

### `getConnectedPrinters(callback: (printers: PrinterInfo[]) => void): void`

Scans for and returns a list of connected Bluetooth printers.

**Parameters:**
- `callback`: Function that receives an array of `PrinterInfo` objects

**PrinterInfo Interface:**
```typescript
interface PrinterInfo {
  id: string;        // Printer name/identifier
  display: string;   // Display name
  type: string;      // Always "bluetooth"
}
```

### `printEscposprinter(printerId: string, data: string): void`

Sends print data to a specific printer.

**Parameters:**
- `printerId`: The name/ID of the target printer
- `data`: Base64 encoded ESC/POS commands

**Throws:**
- `PrinterServiceException` if printer is not found or connection fails

## ESC/POS Commands

The module supports standard ESC/POS commands. Here are some common ones:

### Basic Commands
```typescript
const commands = {
  initialize: [0x1B, 0x40],           // Initialize printer
  lineFeed: [0x0A],                   // Line feed
  cutPaper: [0x1D, 0x56, 0x00],      // Cut paper
  
  // Text formatting
  boldOn: [0x1B, 0x45, 0x01],        // Bold on
  boldOff: [0x1B, 0x45, 0x00],       // Bold off
  
  // Alignment
  leftAlign: [0x1B, 0x61, 0x00],     // Left align
  centerAlign: [0x1B, 0x61, 0x01],   // Center align
  rightAlign: [0x1B, 0x61, 0x02],    // Right align
};
```

### Example Print Function

```typescript
const printReceipt = (printerId: string, items: string[], total: string) => {
  let commands = [
    0x1B, 0x40, // Initialize
    0x1B, 0x61, 0x01, // Center align
    0x1B, 0x45, 0x01, // Bold on
  ];

  // Add title
  commands.push(...Array.from('RECEIPT').map(c => c.charCodeAt(0)));
  commands.push(0x0A, 0x0A); // Line feeds

  // Reset formatting
  commands.push(0x1B, 0x45, 0x00, 0x1B, 0x61, 0x00);

  // Add items
  items.forEach(item => {
    commands.push(...Array.from(item).map(c => c.charCodeAt(0)));
    commands.push(0x0A);
  });

  // Add total
  commands.push(0x0A, 0x1B, 0x45, 0x01); // Bold on
  commands.push(...Array.from(`Total: ${total}`).map(c => c.charCodeAt(0)));
  commands.push(0x0A, 0x0A, 0x0A); // Line feeds
  commands.push(0x1D, 0x56, 0x00); // Cut paper

  const base64Data = btoa(String.fromCharCode(...commands));
  PrinterModule.printEscposprinter(printerId, base64Data);
};
```

## Permissions

The module automatically handles Bluetooth permissions for different Android versions:

- **Android < 12**: Requests `BLUETOOTH` and `BLUETOOTH_ADMIN` permissions
- **Android >= 12**: Requests `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN` permissions

## Error Handling

The module throws `PrinterServiceException` with specific error codes:

```typescript
enum ErrorCodes {
  BLUETOOTH_ADAPTER_NOT_AVAILABLE,
  BLUETOOTH_NOT_ENABLED,
  PRINTER_NOT_CONNECTED,
  DEVICE_NOT_FOUND,
  COULDNT_CONNECT_TO_PRINTER,
}
```

## Example Component

See `example/src/PrinterExample.tsx` for a complete example of how to use the printer module in a React Native component.

## Troubleshooting

### Common Issues

1. **"No printers found"**: Ensure your Bluetooth printer is paired with the device
2. **"Permission denied"**: Check that Bluetooth permissions are granted
3. **"Connection failed"**: Verify the printer is powered on and in range
4. **"Print data not appearing"**: Check that ESC/POS commands are correct and properly encoded

### Setup Requirements

1. **Pair your printer**: Go to Android Settings > Bluetooth and pair your ESC/POS printer
2. **Grant permissions**: The app will request Bluetooth permissions on first use
3. **Test connection**: Use the example app to test printer discovery and printing

## Notes

- The module only supports Bluetooth ESC/POS printers
- Print data must be Base64 encoded
- The module automatically handles device connection and disconnection
- Supports both legacy and modern Bluetooth permission models
- Works with most common ESC/POS printer brands (Epson, Star, Citizen, etc.)
