import React from 'react';
import {
  StyleSheet,
  TouchableOpacity,
  View,
  Text,
  Alert,
  Platform,
} from 'react-native';
import { MyCameraModule } from 'react-native-universal-modules';

// This component matches your AppBarcodeScanner pattern exactly
type AppBarcodeScannerProps = {
  onScan: (data: string) => void;
};

export const AppBarcodeScannerExample = (props: AppBarcodeScannerProps) => {
  const handleAndroid = async () => {
    try {
      const barcodeData = await MyCameraModule.startBarcodeScanner();
      props.onScan(barcodeData.data);
    } catch (error) {
      Alert.alert('Error', `Failed to scan barcode: ${error}`);
    }
  };

  const handleIos = async () => {
    // For iOS, you would implement your existing iOS barcode scanner logic here
    // This is just a placeholder since we're focusing on Android
    Alert.alert('iOS', 'iOS barcode scanning would be implemented here');
  };

  const scanForBarcode = async () => {
    if (Platform.OS === 'android') {
      handleAndroid();
    } else {
      handleIos();
    }
  };

  return (
    <View style={styles.container}>
      <Text style={styles.title}>AppBarcodeScanner Example</Text>
      <Text style={styles.subtitle}>
        This matches your existing AppBarcodeScanner component pattern
      </Text>
      
      <TouchableOpacity
        onPress={scanForBarcode}
        style={[styles.scanButton, styles.border_rounded, styles.bg_light]}
      >
        <Text style={styles.scanButtonText}>📷 Scan Barcode</Text>
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    padding: 20,
    alignItems: 'center',
  },
  title: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 10,
    color: '#333',
  },
  subtitle: {
    fontSize: 14,
    textAlign: 'center',
    marginBottom: 20,
    color: '#666',
  },
  scanButton: {
    padding: 15,
    backgroundColor: '#f0f0f0',
    borderRadius: 8,
    alignItems: 'center',
    minWidth: 150,
  },
  scanButtonText: {
    fontSize: 16,
    color: '#007AFF',
    fontWeight: '600',
  },
  border_rounded: {
    borderRadius: 8,
  },
  bg_light: {
    backgroundColor: '#f8f9fa',
  },
});
