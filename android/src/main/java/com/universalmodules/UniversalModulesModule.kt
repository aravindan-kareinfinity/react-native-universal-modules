package com.universalmodules

import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.module.annotations.ReactModule

@ReactModule(name = UniversalModulesModule.NAME)
class UniversalModulesModule(reactContext: ReactApplicationContext) :
  NativeUniversalModulesSpec(reactContext) {

  override fun getName(): String {
    return NAME
  }

  // Example method
  // See https://reactnative.dev/docs/native-modules-android
  override fun multiply(a: Double, b: Double): Double {
    return a * b
  }

  companion object {
    const val NAME = "UniversalModules"
  }
}
