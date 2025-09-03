import React, { useState } from 'react';
import { Text, View, StyleSheet, Alert, ScrollView } from 'react-native';
import { multiply } from 'react-native-universal-modules';
import CameraExample from './CameraExample';
import { AppBarcodeScannerExample } from './AppBarcodeScannerExample';
import PrinterExample from './PrinterExample';

const result = multiply(3, 7);

export default function App() {
  const [scannedData, setScannedData] = useState<string>('');

  const handleScan = (data: string) => {
    setScannedData(data);
    Alert.alert('Barcode Scanned!', `Data: ${data}`);
  };

  return (
    <ScrollView style={styles.container}>
      <Text style={styles.title}>Universal Modules Example</Text>
      <Text style={styles.subtitle}>Multiply Result: {result}</Text>
      
      <AppBarcodeScannerExample onScan={handleScan} />
      
      {scannedData ? (
        <View style={styles.resultContainer}>
          <Text style={styles.resultTitle}>Last Scanned:</Text>
          <Text style={styles.resultText}>{scannedData}</Text>
        </View>
      ) : null}
      
      <CameraExample />
      <PrinterExample />
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    padding: 20,
  },
  title: {
    fontSize: 20,
    fontWeight: 'bold',
    marginBottom: 10,
  },
  subtitle: {
    fontSize: 16,
    marginBottom: 20,
  },
  resultContainer: {
    marginTop: 20,
    padding: 15,
    backgroundColor: '#e8f5e8',
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#4caf50',
  },
  resultTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    marginBottom: 5,
    color: '#2e7d32',
  },
  resultText: {
    fontSize: 14,
    color: '#388e3c',
  },
});
