import UniversalModules from './NativeUniversalModules';
import MyCameraModule, { type BarcodeResult } from './NativeCameraModule';
import PrinterModule, { type PrinterInfo } from './NativePrinterModule';

export function multiply(a: number, b: number): number {
  return UniversalModules.multiply(a, b);
}

export function takePicture(): void {
  MyCameraModule.takePicture();
}

export function startBarcodeScanner(): Promise<BarcodeResult> {
  return MyCameraModule.startBarcodeScanner();
}

export function printEscposprinter(printerId: string, data: string): void {
  PrinterModule.printEscposprinter(printerId, data);
}

export function getConnectedPrinters(callback: (printers: PrinterInfo[]) => void): void {
  PrinterModule.getConnectedPrinters(callback);
}

// Export the modules directly for users who want to use them like in your example
export { MyCameraModule, PrinterModule };
