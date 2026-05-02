package com.skybet.crash.ui.loading

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.UserRepository
import com.skybet.crash.ui.base.BaseView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class LoadingFragmentViewModel(private val userRepository: UserRepository) : ViewModel(), LoadingViewModel {

    private var view: LoadingView? = null

    override fun startLoading() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.addUser()
            for (i in 1..15) {
                val delay = Random.nextLong(0, 300)
                delay(delay)
                viewModelScope.launch(Dispatchers.Main) {
                    view?.updateProgressIndicator(i)
                    if (i == 15) view?.navigateToHomeFragment()
                }
            }
        }
    }

    override fun attack(view: BaseView) {
        this.view = view as LoadingView
        startLoading()
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }
}