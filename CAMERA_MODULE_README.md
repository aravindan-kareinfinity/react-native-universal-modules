# Camera Module Integration

This document explains how to use the camera module that has been integrated into the React Native Universal Modules project.

## Features

- **Barcode Scanning**: Scan various barcode formats using the device camera
- **Camera Access**: Basic camera functionality for taking pictures
- **Permission Handling**: Automatic camera permission requests

## Installation

The camera module is already integrated into this project. Make sure you have the following dependencies in your `android/build.gradle`:

```gradle
dependencies {
  implementation 'com.google.zxing:core:3.5.2'
  implementation 'com.journeyapps:zxing-android-embedded:4.3.0'
  implementation 'androidx.core:core-ktx:1.12.0'
}
```

## Usage

### Import the Module

```typescript
import { MyCameraModule } from 'react-native-universal-modules';
// or use the convenience functions
import { startBarcodeScanner, takePicture } from 'react-native-universal-modules';
```

### Barcode Scanning

**Using MyCameraModule directly (matches your existing pattern):**

```typescript
import { MyCameraModule } from 'react-native-universal-modules';

const handleScan = async () => {
  try {
    const barcodeData = await MyCameraModule.startBarcodeScanner();
    console.log('Barcode data:', barcodeData.data);
    console.log('Barcode type:', barcodeData.type);
  } catch (error) {
    console.error('Scan failed:', error);
  }
};
```

**Using convenience functions:**

```typescript
import { startBarcodeScanner } from 'react-native-universal-modules';

const handleScan = async () => {
  try {
    const result = await startBarcodeScanner();
    console.log('Barcode data:', result.data);
    console.log('Barcode type:', result.type);
  } catch (error) {
    console.error('Scan failed:', error);
  }
};
```

### Taking Pictures

```typescript
import { takePicture } from 'react-native-universal-modules';

const handleTakePicture = () => {
  try {
    takePicture();
    // Handle picture capture
  } catch (error) {
    console.error('Picture capture failed:', error);
  }
};
```

## API Reference

### `startBarcodeScanner(): Promise<BarcodeResult>`

Starts the barcode scanner and returns a promise that resolves with the scan result.

**Returns:**
- `Promise<BarcodeResult>` - Promise that resolves with:
  - `data: string` - The scanned barcode data
  - `type: string` - The barcode format type

**Throws:**
- Permission denied error if camera permission is not granted
- Activity null error if no current activity is available

### `takePicture(): void`

Initiates camera picture capture. This is a placeholder method that can be extended with actual camera functionality.

## Permissions

The module automatically handles camera permissions. When `startBarcodeScanner()` is called:

1. It checks if camera permission is granted
2. If not granted, it requests permission from the user
3. If permission is denied, the promise is rejected with an error

## Android Manifest

Make sure your `android/src/main/AndroidManifest.xml` includes the camera permission:

```xml
<uses-permission android:name="android.permission.CAMERA" />
```

## Example Components

### AppBarcodeScanner Pattern (matches your existing code)

```typescript
import { MyCameraModule } from 'react-native-universal-modules';
import { Platform } from 'react-native';

type AppBarcodeScannerProps = {
  onScan: (data: string) => void;
};

export const AppBarcodeScanner = (props: AppBarcodeScannerProps) => {
  const handleAndroid = async () => {
    const barcodeData = await MyCameraModule.startBarcodeScanner();
    props.onScan(barcodeData.data);
  };

  const handleIos = async () => {
    // Your existing iOS implementation
    addBarcodeScannedListener((data) => {
      props.onScan(data.value);
      removeBarcodeScannedListener();
    });
    startScanning();
  };

  const scanForBarcode = async () => {
    if (Platform.OS === 'android') {
      handleAndroid();
    } else {
      handleIos();
    }
  };

  return (
    <TouchableOpacity onPress={scanForBarcode}>
      {/* Your UI components */}
    </TouchableOpacity>
  );
};
```

### Basic Usage Example

See `example/src/CameraExample.tsx` for a complete example of how to use the camera module in a React Native component.

### AppBarcodeScanner Example

See `example/src/AppBarcodeScannerExample.tsx` for an example that matches your existing AppBarcodeScanner component pattern.

## Troubleshooting

### Common Issues

1. **"Activity is null" error**: Make sure the module is called from within an active React Native context
2. **Permission denied**: Ensure camera permission is granted in device settings
3. **Build errors**: Make sure all dependencies are properly installed and synced

### Build Issues

If you encounter build issues:

1. Clean your project: `cd android && ./gradlew clean`
2. Rebuild: `cd .. && npx react-native run-android`
3. Check that all dependencies are properly added to `build.gradle`

## Customization

### Custom Capture Activity

To use a custom capture activity, uncomment and modify this line in `CameraModule.kt`:

```kotlin
// integrator.setCaptureActivity(YourCaptureActivity::class.java)
```

### Barcode Formats

The scanner is configured to scan all barcode formats. To limit to specific formats, modify the `setDesiredBarcodeFormats()` call in `startBarcodeScannerInternal()`.

## Notes

- The module uses ZXing library for barcode scanning
- Camera orientation is locked to portrait mode
- Beep sound is disabled by default
- Barcode image saving is disabled by default
