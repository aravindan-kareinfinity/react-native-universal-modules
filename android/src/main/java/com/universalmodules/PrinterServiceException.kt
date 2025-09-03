package com.universalmodules

class PrinterServiceException(val code: ErrorCodes) : Exception(code.toString()) {
    enum class ErrorCodes {
        BLUETOOTH_ADAPTER_NOT_AVAILABLE,
        BLUETOOTH_NOT_ENABLED,
        PRINTER_NOT_CONNECTED,
        DEVICE_NOT_FOUND,
        COULDNT_CONNECT_TO_PRINTER
    }
}
