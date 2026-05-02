package com.skybet.crash.ui.next_level_or_try_again

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.GameRepository
import com.skybet.crash.data.repository.UserRepository
import com.skybet.crash.ui.base.BaseView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class NextLevelOrTryAgainFragmentViewModel(
    private val gameRepository: GameRepository,
    private val userRepository: UserRepository
) :
    ViewModel(), NextLevelOrTryAgainViewModel {

    private var view: NextLevelOrTryAgainView? = null
    override fun navigateToNextLevel() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.updateLevelValue()
            gameRepository.restartGame()
            viewModelScope.launch(Dispatchers.Main) {
                view?.closeNextLevelOrTryAgainFragment()
            }
        }
    }

    override fun navigateToTryAgain() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.restartGame()
            viewModelScope.launch(Dispatchers.Main) {
                view?.closeNextLevelOrTryAgainFragment()
            }
        }
    }

    override fun attack(view: BaseView) {
        this.view = view as NextLevelOrTryAgainView
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }

}