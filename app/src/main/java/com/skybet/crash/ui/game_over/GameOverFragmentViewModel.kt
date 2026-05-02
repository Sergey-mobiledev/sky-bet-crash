package com.skybet.crash.ui.game_over

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.GameRepository
import com.skybet.crash.ui.base.BaseView
import com.skybet.crash.ui.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class GameOverFragmentViewModel(private val gameRepository: GameRepository) : ViewModel(),
    BaseViewModel {

    private var view: GameOverView? = null

    override fun attack(view: BaseView) {
        this.view = view as GameOverView
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }

    fun initGame() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.initGame()
            viewModelScope.launch(Dispatchers.Main) {
                view?.navigateToMainFragment()
            }
        }
    }

    fun restartGame() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.restartGame()
            viewModelScope.launch(Dispatchers.Main) {
                view?.closeGameOverFragment()
            }
        }
    }

}