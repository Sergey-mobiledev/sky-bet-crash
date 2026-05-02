package com.skybet.crash.ui.pause

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.GameRepository
import com.skybet.crash.ui.base.BaseView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class PauseFragmentViewModel(private val gameRepository: GameRepository) : ViewModel(),
    PauseViewModel {

    private var view: PauseView? = null
    override fun restartGame() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.restartGame()
        }
    }

    override fun resumeGame() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.resumeGame()
        }
    }

    override fun attack(view: BaseView) {
        this.view = view as PauseView
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }


}