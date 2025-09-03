import React, { useState } from 'react';
import {
  View,
  Text,
  TouchableOpacity,
  StyleSheet,
  Alert,
  SafeAreaView,
  ScrollView,
} from 'react-native';
import { PrinterModule, getConnectedPrinters, type PrinterInfo } from 'react-native-universal-modules';

const PrinterExample: React.FC = () => {
  const [printers, setPrinters] = useState<PrinterInfo[]>([]);
  const [selectedPrinter, setSelectedPrinter] = useState<string>('');

  const handleGetPrinters = () => {
    getConnectedPrinters((printerList) => {
      setPrinters(printerList);
      if (printerList.length > 0) {
        setSelectedPrinter(printerList[0].id);
        Alert.alert('Printers Found', `Found ${printerList.length} connected printer(s)`);
      } else {
        Alert.alert('No Printers', 'No connected printers found');
      }
    });
  };

  const handlePrintTest = () => {
    if (!selectedPrinter) {
      Alert.alert('Error', 'Please select a printer first');
      return;
    }

    // Example ESC/POS commands for a test print
    const testData = [
      0x1B, 0x40, // Initialize printer
      0x1B, 0x61, 0x01, // Center align
      0x1B, 0x45, 0x01, // Bold on
      0x54, 0x65, 0x73, 0x74, 0x20, 0x50, 0x72, 0x69, 0x6E, 0x74, // "Test Print"
      0x0A, 0x0A, // Two line feeds
      0x1B, 0x45, 0x00, // Bold off
      0x1B, 0x61, 0x00, // Left align
      0x48, 0x65, 0x6C, 0x6C, 0x6F, 0x20, 0x57, 0x6F, 0x72, 0x6C, 0x64, 0x21, // "Hello World!"
      0x0A, 0x0A, 0x0A, // Three line feeds
      0x1D, 0x56, 0x00, // Cut paper
    ];

    // Convert to base64
    const base64Data = btoa(String.fromCharCode(...testData));

    try {
      PrinterModule.printEscposprinter(selectedPrinter, base64Data);
      Alert.alert('Success', 'Print job sent to printer');
    } catch (error) {
      Alert.alert('Error', `Failed to print: ${error}`);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <Text style={styles.title}>Printer Module Example</Text>
      
      <View style={styles.buttonContainer}>
        <TouchableOpacity style={styles.button} onPress={handleGetPrinters}>
          <Text style={styles.buttonText}>Get Connected Printers</Text>
        </TouchableOpacity>
        
        {printers.length > 0 && (
          <TouchableOpacity style={styles.button} onPress={handlePrintTest}>
            <Text style={styles.buttonText}>Print Test Page</Text>
          </TouchableOpacity>
        )}
      </View>

      {printers.length > 0 && (
        <View style={styles.printerContainer}>
          <Text style={styles.printerTitle}>Connected Printers:</Text>
          <ScrollView style={styles.printerList}>
            {printers.map((printer, index) => (
              <TouchableOpacity
                key={index}
                style={[
                  styles.printerItem,
                  selectedPrinter === printer.id && styles.selectedPrinter
                ]}
                onPress={() => setSelectedPrinter(printer.id)}
              >
                <Text style={styles.printerText}>{printer.display}</Text>
                <Text style={styles.printerType}>{printer.type}</Text>
              </TouchableOpacity>
            ))}
          </ScrollView>
        </View>
      )}

      <View style={styles.infoContainer}>
        <Text style={styles.infoTitle}>Instructions:</Text>
        <Text style={styles.infoText}>1. Make sure your Bluetooth printer is paired with the device</Text>
        <Text style={styles.infoText}>2. Click "Get Connected Printers" to scan for available printers</Text>
        <Text style={styles.infoText}>3. Select a printer and click "Print Test Page"</Text>
        <Text style={styles.infoText}>4. The module will send ESC/POS commands to the selected printer</Text>
      </View>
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
    marginBottom: 20,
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
  printerContainer: {
    marginBottom: 20,
  },
  printerTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    marginBottom: 10,
    color: '#333',
  },
  printerList: {
    maxHeight: 150,
  },
  printerItem: {
    backgroundColor: 'white',
    padding: 15,
    borderRadius: 8,
    marginBottom: 8,
    borderWidth: 1,
    borderColor: '#ddd',
  },
  selectedPrinter: {
    borderColor: '#007AFF',
    backgroundColor: '#f0f8ff',
  },
  printerText: {
    fontSize: 16,
    fontWeight: '600',
    color: '#333',
  },
  printerType: {
    fontSize: 14,
    color: '#666',
    marginTop: 4,
  },
  infoContainer: {
    backgroundColor: 'white',
    padding: 15,
    borderRadius: 8,
    borderWidth: 1,
    borderColor: '#ddd',
  },
  infoTitle: {
    fontSize: 16,
    fontWeight: 'bold',
    marginBottom: 10,
    color: '#333',
  },
  infoText: {
    fontSize: 14,
    color: '#666',
    marginBottom: 5,
    lineHeight: 20,
  },
});

export default PrinterExample;
