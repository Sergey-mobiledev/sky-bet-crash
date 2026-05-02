package com.skybet.crash.ui.settings

import android.content.Context
import com.skybet.crash.ui.base.BaseViewModel

interface SettingsViewModel: BaseViewModel {

    fun subscribeMusicAndVolumeState()
    fun updateIsMusicOn(isMusicOn: Boolean)
    fun updateIsVolumeOn(isVolumeOn: Boolean)
    fun playMusic(context: Context)
    fun stopMusic()
}