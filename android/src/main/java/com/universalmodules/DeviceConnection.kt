package com.universalmodules

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.ParcelUuid
import java.io.IOException
import java.io.OutputStream
import java.util.*

class DeviceConnection(private val device: BluetoothDevice) {
    private var outputStream: OutputStream? = null
    private var data: ByteArray = ByteArray(0)
    private var socket: BluetoothSocket? = null
    private var context: Context? = null

    companion object {
        private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb")
    }

    fun getDevice(): BluetoothDevice {
        return device
    }

    /**
     * Check if OutputStream is open.
     *
     * @return true if is connected
     */
    fun isConnected(): Boolean {
        return outputStream != null
    }

    /**
     * Add data to send.
     */
    fun write(bytes: ByteArray) {
        val newData = ByteArray(bytes.size + data.size)
        System.arraycopy(data, 0, newData, 0, data.size)
        System.arraycopy(bytes, 0, newData, data.size, bytes.size)
        data = newData
    }

    /**
     * Send data to the device.
     */
    fun send() {
        send(0)
    }

    /**
     * Send data to the device.
     */
    fun send(addWaitingTime: Int) {
        if (!isConnected()) {
            throw PrinterServiceException(PrinterServiceException.ErrorCodes.COULDNT_CONNECT_TO_PRINTER)
        }
        try {
            outputStream?.write(data)
            outputStream?.flush()
            val waitingTime = addWaitingTime + data.size / 16
            data = ByteArray(0)
            if (waitingTime > 0) {
                Thread.sleep(waitingTime.toLong())
            }
        } catch (e: IOException) {
            e.printStackTrace()
            throw PrinterServiceException(PrinterServiceException.ErrorCodes.COULDNT_CONNECT_TO_PRINTER)
        } catch (e: InterruptedException) {
            e.printStackTrace()
            throw PrinterServiceException(PrinterServiceException.ErrorCodes.COULDNT_CONNECT_TO_PRINTER)
        }
    }

    @SuppressLint("MissingPermission")
    fun connect(): DeviceConnection {
        if (isConnected()) {
            return this
        }

        if (device == null) {
            throw PrinterServiceException(PrinterServiceException.ErrorCodes.COULDNT_CONNECT_TO_PRINTER)
        }

        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        val uuid = getDeviceUUID()

        try {
            socket = device.createRfcommSocketToServiceRecord(uuid)
            bluetoothAdapter.cancelDiscovery()
            socket?.connect()
            outputStream = socket?.outputStream
            data = ByteArray(0)
        } catch (e: IOException) {
            e.printStackTrace()
            disconnect()
            throw PrinterServiceException(PrinterServiceException.ErrorCodes.COULDNT_CONNECT_TO_PRINTER)
        }
        return this
    }

    /**
     * Get bluetooth device UUID
     */
    protected fun getDeviceUUID(): UUID {
        val uuids = device.uuids
        if (uuids != null && uuids.isNotEmpty()) {
            if (uuids.contains(ParcelUuid(SPP_UUID))) {
                return SPP_UUID
            }
            return uuids[0].uuid
        } else {
            return SPP_UUID
        }
    }

    /**
     * Close the socket connection with the bluetooth device.
     */
    fun disconnect(): DeviceConnection {
        data = ByteArray(0)
        outputStream?.let {
            try {
                it.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            outputStream = null
        }
        socket?.let {
            try {
                it.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            socket = null
        }
        return this
    }
}
