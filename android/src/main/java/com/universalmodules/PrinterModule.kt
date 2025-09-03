package com.universalmodules

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Base64
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.facebook.react.bridge.Callback
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.WritableArray
import com.facebook.react.bridge.WritableMap
import com.facebook.react.bridge.WritableNativeArray
import com.facebook.react.bridge.WritableNativeMap
import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.modules.core.PermissionListener
import java.util.*

@ReactModule(name = PrinterModule.NAME)
class PrinterModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext), PermissionListener {

    companion object {
        const val NAME = "PrinterModule"
        const val REQUEST_ENABLE_BT = 1
        const val PERMISSION_BLUETOOTH_ADMIN = 2
        const val PERMISSION_BLUETOOTH_CONNECT = 3
        const val PERMISSION_BLUETOOTH_SCAN = 4
    }

    private var bluetoothAdapter: BluetoothAdapter? = null
    private var barcodePromise: Promise? = null
    private var onBluetoothPermissionsGranted: OnBluetoothPermissionsGranted? = null
    private val context: Context = reactContext

    interface OnBluetoothPermissionsGranted {
        fun onPermissionsGranted()
    }

    init {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
    }

    override fun getName(): String {
        return NAME
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ): Boolean {
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            when (requestCode) {
                REQUEST_ENABLE_BT,
                PERMISSION_BLUETOOTH_ADMIN,
                PERMISSION_BLUETOOTH_CONNECT,
                PERMISSION_BLUETOOTH_SCAN -> {
                    onBluetoothPermissionsGranted?.let { callback ->
                        checkBluetoothPermissions(callback)
                    }
                }
            }
        }
        return true
    }

    fun checkBluetoothPermissions(callback: OnBluetoothPermissionsGranted) {
        onBluetoothPermissionsGranted = callback
        val currentActivity = currentActivity ?: return

        when {
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S && 
            ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED -> {
                ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH), REQUEST_ENABLE_BT)
            }
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S && 
            ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED -> {
                ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH_ADMIN), PERMISSION_BLUETOOTH_ADMIN)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && 
            ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED -> {
                ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), PERMISSION_BLUETOOTH_CONNECT)
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && 
            ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED -> {
                ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH_SCAN), PERMISSION_BLUETOOTH_SCAN)
            }
            else -> {
                callback.onPermissionsGranted()
            }
        }
    }

    @ReactMethod
    fun printEscposprinter(printerId: String, data: String) {
        Thread {
            try {
                val deviceConnection = getBluetoothDeviceAgainstID(printerId)
                val decodedString = Base64.decode(data, Base64.DEFAULT)
                deviceConnection.connect()
                deviceConnection.write(decodedString)
                deviceConnection.send()
                deviceConnection.disconnect()
            } catch (e: PrinterServiceException) {
                throw RuntimeException(e)
            }
        }.start()
    }

    @Throws(PrinterServiceException::class)
    fun getBluetoothDeviceAgainstID(id: String): DeviceConnection {
        var result: DeviceConnection? = null
        try {
            if (bluetoothAdapter == null) {
                bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            }
            
            val currentActivity = currentActivity
            currentActivity?.let {
                ActivityCompat.requestPermissions(it, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), REQUEST_ENABLE_BT)
            }
            
            val enableBluetooth = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                // Handle permission request
            }
            
            val connectedBluetoothDeviceList = getList()
            for (item in connectedBluetoothDeviceList) {
                if (item.getDevice().name == id) {
                    result = item
                    break
                }
            }
            
            if (result == null && connectedBluetoothDeviceList.isNotEmpty()) {
                result = connectedBluetoothDeviceList[0]
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
        return result ?: throw PrinterServiceException(PrinterServiceException.ErrorCodes.DEVICE_NOT_FOUND)
    }

    @ReactMethod
    fun getConnectedPrinters(callback: Callback) {
        val result = WritableNativeArray()
        val currentActivity = currentActivity
        
        if (currentActivity == null) {
            callback.invoke(null)
            return
        }
        
        try {
            if (bluetoothAdapter == null) {
                bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            }
            
            when {
                Build.VERSION.SDK_INT < Build.VERSION_CODES.S && 
                ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH) != PackageManager.PERMISSION_GRANTED -> {
                    ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH), REQUEST_ENABLE_BT)
                }
                Build.VERSION.SDK_INT < Build.VERSION_CODES.S && 
                ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH_ADMIN) != PackageManager.PERMISSION_GRANTED -> {
                    ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH_ADMIN), REQUEST_ENABLE_BT)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && 
                ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED -> {
                    ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH_CONNECT), REQUEST_ENABLE_BT)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && 
                ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED -> {
                    ActivityCompat.requestPermissions(currentActivity, arrayOf(Manifest.permission.BLUETOOTH_SCAN), REQUEST_ENABLE_BT)
                }
                else -> {
                    val connectedBluetoothDeviceList = getList()
                    if (connectedBluetoothDeviceList.isEmpty()) {
                        throw PrinterServiceException(PrinterServiceException.ErrorCodes.PRINTER_NOT_CONNECTED)
                    }
                    for (device in connectedBluetoothDeviceList) {
                        val info = WritableNativeMap()
                        info.putString("id", device.getDevice().name)
                        info.putString("display", device.getDevice().name)
                        info.putString("type", "bluetooth")
                        result.pushMap(info)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        callback.invoke(result)
    }

    @SuppressLint("MissingPermission")
    fun getList(): Array<DeviceConnection> {
        if (bluetoothAdapter == null) {
            return emptyArray()
        }

        if (!bluetoothAdapter!!.isEnabled) {
            return emptyArray()
        }

        val bluetoothDevicesList01 = bluetoothAdapter!!.bondedDevices
        val bluetoothDevices = Array(bluetoothDevicesList01.size) { i ->
            DeviceConnection(bluetoothDevicesList01.elementAt(i))
        }

        if (bluetoothDevicesList01.isEmpty()) {
            return emptyArray()
        }

        val printersTmp = mutableListOf<DeviceConnection>()
        for (bluetoothConnection in bluetoothDevices) {
            val device = bluetoothConnection.getDevice()
            val majDeviceCl = device.bluetoothClass.majorDeviceClass
            val deviceCl = device.bluetoothClass.deviceClass

            if (majDeviceCl == BluetoothClass.Device.Major.IMAGING && 
                (deviceCl == 1664 || deviceCl == BluetoothClass.Device.Major.IMAGING)) {
                printersTmp.add(DeviceConnection(device))
            }
        }
        
        return printersTmp.toTypedArray()
    }
}
