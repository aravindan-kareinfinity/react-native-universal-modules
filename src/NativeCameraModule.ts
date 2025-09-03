import { NativeModules } from 'react-native';

export interface BarcodeResult {
  data: string;
  type: string;
}

export interface MyCameraModuleSpec {
  takePicture(): void;
  startBarcodeScanner(): Promise<BarcodeResult>;
}

const { MyCameraModule } = NativeModules;

export default MyCameraModule as MyCameraModuleSpec;
