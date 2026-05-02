package com.skybet.crash.ui.settings

import com.skybet.crash.ui.base.BaseView

interface SettingsView: BaseView {

    fun setMusic(isMusicOn: Boolean)
    fun setVolume(isVolumeOn: Boolean)
}