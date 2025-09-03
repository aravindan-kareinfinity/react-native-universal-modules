import React, { useState } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Alert,
  SafeAreaView,
  Platform,
} from 'react-native';
import { startBarcodeScanner, takePicture, MyCameraModule } from 'react-native-universal-modules';

interface BarcodeResult {
  data: string;
  type: string;
}

const CameraExample: React.FC = () => {
  const [scanResult, setScanResult] = useState<BarcodeResult | null>(null);

  const handleBarcodeScan = async () => {
    try {
      // Using the same pattern as your AppBarcodeScanner component
      const barcodeData = await MyCameraModule.startBarcodeScanner();
      setScanResult(barcodeData);
      Alert.alert('Barcode Scanned', `Data: ${barcodeData.data}\nType: ${barcodeData.type}`);
    } catch (error) {
      Alert.alert('Error', `Failed to scan barcode: ${error}`);
    }
  };

  const handleTakePicture = () => {
    try {
      takePicture();
      Alert.alert('Camera', 'Picture capture initiated');
    } catch (error) {
      Alert.alert('Error', `Failed to take picture: ${error}`);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <Text style={styles.title}>Camera Module Example</Text>
      
      <View style={styles.buttonContainer}>
        <TouchableOpacity style={styles.button} onPress={handleBarcodeScan}>
          <Text style={styles.buttonText}>Scan Barcode</Text>
        </TouchableOpacity>
        
        <TouchableOpacity style={styles.button} onPress={handleTakePicture}>
          <Text style={styles.buttonText}>Take Picture</Text>
        </TouchableOpacity>
      </View>

      {scanResult && (
        <View style={styles.resultContainer}>
          <Text style={styles.resultTitle}>Last Scan Result:</Text>
          <Text style={styles.resultText}>Data: {scanResult.data}</Text>
          <Text style={styles.resultText}>Type: {scanResult.type}</Text>
        </View>
      )}
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 20,
    backgroundColor: '#f5f5f5',
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    textAlign: 'center',
    marginBottom: 30,
    color: '#333',
  },
  buttonContainer: {
    gap: 15,
  },
  button: {
    backgroundColor: '#007AFF',
    padding: 15,
    borderRadius: 8,
    alignItems: 'center',
  },
  buttonText: {
    color: 'white',
    fontSize: 16,
    fontWeight: '600',
  },
  resultContainer: {
    marginTop: 30,
    padding: 15,
    backgroundColor: 'white',
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#ddd',
  },
  resultTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 10,
    color: '#333',
  },
  resultText: {
    fontSize: 14,
    color: '#666',
    marginBottom: 5,
  },
});

export default CameraExample;
