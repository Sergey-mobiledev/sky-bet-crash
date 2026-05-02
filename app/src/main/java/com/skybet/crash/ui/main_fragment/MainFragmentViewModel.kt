package com.skybet.crash.ui.main_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.GameRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainFragmentViewModel(private val gameRepository: GameRepository) : ViewModel(),
    MainViewModel {

    override fun startGame() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.startGame()
        }
    }
}