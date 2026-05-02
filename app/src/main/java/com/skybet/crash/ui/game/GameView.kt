package com.skybet.crash.ui.game

import com.skybet.crash.data.model.ItemBlock
import com.skybet.crash.data.model.ItemBlockCoordinators
import com.skybet.crash.ui.base.BaseView

interface GameView : BaseView {

    fun initGame(planeImageResourceId: Int, backGameResourceId: Int, block: ItemBlock, coordinators: List<ItemBlockCoordinators>)
    fun pauseGame()
    fun showScore()
    fun updateScore(score: Int)
    fun hideScore()
    fun updateGame(value: Int)
    fun openGameOver(score: Int)
    fun openNextLevelOrTryAgain()
    fun changePlaneCoordinators(start: Int, top: Int, end: Int, bottom: Int)
    fun showProgress()
    fun hideProgress()
}