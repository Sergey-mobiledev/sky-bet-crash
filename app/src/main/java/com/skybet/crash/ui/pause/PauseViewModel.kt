package com.skybet.crash.ui.pause

import com.skybet.crash.ui.base.BaseViewModel

interface PauseViewModel: BaseViewModel {

    fun restartGame()
    fun resumeGame()
}