package com.skybet.crash.ui.main_activity

interface MainViewModel {

    fun attack(view: MainView)
    fun detach()
    fun emitInitGame()
    fun getIsPlaying(): Boolean
}