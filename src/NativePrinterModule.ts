import { NativeModules } from 'react-native';

export interface PrinterInfo {
  id: string;
  display: string;
  type: string;
}

export interface PrinterModuleSpec {
  printEscposprinter(printerId: string, data: string): void;
  getConnectedPrinters(callback: (printers: PrinterInfo[]) => void): void;
}

const { PrinterModule } = NativeModules;

export default PrinterModule as PrinterModuleSpec;
