package com.skybet.crash.ui.main_activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.GameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class MainActivityViewModel(private val gameRepository: GameRepository) : ViewModel(),
    MainViewModel {

    private var view: MainView? = null

    override fun attack(view: MainView) {
        this.view = view
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }

    override fun emitInitGame() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.initGame()
        }
    }

    override fun getIsPlaying(): Boolean {
        val isPlaying = gameRepository.getIsPlaying()
        if (isPlaying)
            gameRepository.cancelGameScopeWithSetPlayingFalse()
        return isPlaying
    }
}