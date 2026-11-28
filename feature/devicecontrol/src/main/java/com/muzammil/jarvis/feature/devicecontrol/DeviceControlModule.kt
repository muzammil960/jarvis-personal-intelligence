package com.muzammil.jarvis.feature.devicecontrol

import com.muzammil.jarvis.core.common.model.CommandHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.BatteryStatusHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.FlashlightOffHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.FlashlightOnHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.NetworkStatusHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.OpenAppHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.OpenBluetoothHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.OpenCameraHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.OpenSettingsHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.OpenUrlHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.OpenWifiHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.StorageStatusHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.TimeStatusHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.VolumeDownHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.VolumeSetHandler
import com.muzammil.jarvis.feature.devicecontrol.handlers.VolumeUpHandler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ElementsIntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeviceControlModule {

    @Provides
    @Singleton
    @ElementsIntoSet
    fun provideDeviceCommandHandlers(
        flashlightOn: FlashlightOnHandler,
        flashlightOff: FlashlightOffHandler,
        volumeSet: VolumeSetHandler,
        volumeUp: VolumeUpHandler,
        volumeDown: VolumeDownHandler,
        batteryStatus: BatteryStatusHandler,
        openUrl: OpenUrlHandler,
        openApp: OpenAppHandler,
        openSettings: OpenSettingsHandler,
        openWifi: OpenWifiHandler,
        openBluetooth: OpenBluetoothHandler,
        openCamera: OpenCameraHandler,
        networkStatus: NetworkStatusHandler,
        storageStatus: StorageStatusHandler,
        timeStatus: TimeStatusHandler,
    ): Set<CommandHandler> = setOf(
        flashlightOn,
        flashlightOff,
        volumeSet,
        volumeUp,
        volumeDown,
        batteryStatus,
        openUrl,
        openApp,
        openSettings,
        openWifi,
        openBluetooth,
        openCamera,
        networkStatus,
        storageStatus,
        timeStatus,
    )
}
