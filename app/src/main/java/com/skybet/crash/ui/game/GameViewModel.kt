package com.skybet.crash.ui.game

import android.content.Context
import com.skybet.crash.ui.base.BaseViewModel

interface GameViewModel: BaseViewModel {

    fun subscribeGameStatus()
    suspend fun initGame()
    fun getIsPlaying(): Boolean
    fun subscribeScore()
    fun pauseGame()
    fun movePlaneToTop()
    fun movePlaneToBottom()
    fun playSound()
    fun playMusic(context: Context)
    fun pauseMusic()
    fun resumeMusic(context: Context)
}