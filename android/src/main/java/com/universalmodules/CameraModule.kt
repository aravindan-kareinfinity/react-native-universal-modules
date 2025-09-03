package com.universalmodules

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.facebook.react.bridge.ActivityEventListener
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.WritableMap
import com.facebook.react.module.annotations.ReactModule
import com.google.zxing.integration.android.IntentIntegrator
import com.google.zxing.integration.android.IntentResult

@ReactModule(name = MyCameraModule.NAME)
class MyCameraModule(reactContext: ReactApplicationContext) : 
    ReactContextBaseJavaModule(reactContext), ActivityEventListener {

    companion object {
        const val NAME = "MyCameraModule"
        private const val REQUEST_CAMERA_PERMISSION = 1
    }

    private var barcodePromise: Promise? = null

    init {
        reactContext.addActivityEventListener(this)
    }

    override fun getName(): String {
        return NAME
    }

    @ReactMethod
    fun takePicture() {
        // Add your camera logic here
        // This method can be called from React Native to initiate the camera capture
    }

    @ReactMethod
    fun startBarcodeScanner(promise: Promise) {
        val currentActivity = currentActivity
        if (currentActivity == null) {
            promise.reject("ERROR", "Activity is null")
            return
        }

        if (ContextCompat.checkSelfPermission(currentActivity, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                currentActivity, 
                arrayOf(Manifest.permission.CAMERA), 
                REQUEST_CAMERA_PERMISSION
            )
            barcodePromise = promise
        } else {
            startBarcodeScannerInternal(promise)
        }
    }

    private fun startBarcodeScannerInternal(promise: Promise) {
        val currentActivity = currentActivity
        if (currentActivity == null) {
            promise.reject("ERROR", "Activity is null")
            return
        }

        barcodePromise = promise

        currentActivity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        val integrator = IntentIntegrator(currentActivity)
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES)
        integrator.setOrientationLocked(true) // Set orientation to portrait
        integrator.setBeepEnabled(false)
        integrator.setBarcodeImageEnabled(false)
        
        // Note: You'll need to create YourCaptureActivity or use the default
        // integrator.setCaptureActivity(YourCaptureActivity::class.java)
        integrator.initiateScan()
    }

    override fun onActivityResult(activity: Activity, requestCode: Int, resultCode: Int, data: Intent?) {
        val scanResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (scanResult != null) {
            val resultMap = Arguments.createMap()
            resultMap.putString("data", scanResult.contents)
            resultMap.putString("type", scanResult.formatName)

            barcodePromise?.let { promise ->
                promise.resolve(resultMap)
                barcodePromise = null
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        // Handle new intent if needed
    }

    fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                barcodePromise?.let { promise ->
                    startBarcodeScannerInternal(promise)
                }
            } else {
                barcodePromise?.let { promise ->
                    promise.reject("ERROR", "Camera permission denied")
                    barcodePromise = null
                }
            }
        }
    }
}
