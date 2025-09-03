package com.universalmodules

import com.facebook.react.BaseReactPackage
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.module.model.ReactModuleInfo
import com.facebook.react.module.model.ReactModuleInfoProvider
import java.util.HashMap

class UniversalModulesPackage : BaseReactPackage() {
  override fun getModule(name: String, reactContext: ReactApplicationContext): NativeModule? {
    return when (name) {
      UniversalModulesModule.NAME -> UniversalModulesModule(reactContext)
      MyCameraModule.NAME -> MyCameraModule(reactContext)
      PrinterModule.NAME -> PrinterModule(reactContext)
      else -> null
    }
  }

  override fun getReactModuleInfoProvider(): ReactModuleInfoProvider {
    return ReactModuleInfoProvider {
      val moduleInfos: MutableMap<String, ReactModuleInfo> = HashMap()
      moduleInfos[UniversalModulesModule.NAME] = ReactModuleInfo(
        UniversalModulesModule.NAME,
        UniversalModulesModule.NAME,
        false,  // canOverrideExistingModule
        false,  // needsEagerInit
        false,  // isCxxModule
        true // isTurboModule
      )
      moduleInfos[MyCameraModule.NAME] = ReactModuleInfo(
        MyCameraModule.NAME,
        MyCameraModule.NAME,
        false,  // canOverrideExistingModule
        false,  // needsEagerInit
        false,  // isCxxModule
        false   // isTurboModule (legacy module for camera functionality)
      )
      moduleInfos[PrinterModule.NAME] = ReactModuleInfo(
        PrinterModule.NAME,
        PrinterModule.NAME,
        false,  // canOverrideExistingModule
        false,  // needsEagerInit
        false,  // isCxxModule
        false   // isTurboModule (legacy module for printer functionality)
      )
      moduleInfos
    }
  }
}
