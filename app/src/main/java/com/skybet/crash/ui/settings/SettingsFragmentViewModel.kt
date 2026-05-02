package com.skybet.crash.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.repository.AudioRepository
import com.skybet.crash.data.repository.UserRepository
import com.skybet.crash.ui.base.BaseView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class SettingsFragmentViewModel(
    private val userRepository: UserRepository,
    private val audioRepository: AudioRepository
) : ViewModel(),
    SettingsViewModel {

    private var view: SettingsView? = null
    override fun subscribeMusicAndVolumeState() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getFlowIsMusicOn().collect {
                viewModelScope.launch(Dispatchers.Main) {
                    view?.setMusic(it)
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getFlowIsVolumeOn().collect {
                viewModelScope.launch(Dispatchers.Main) {
                    view?.setVolume(it)
                }
            }
        }
    }

    override fun updateIsMusicOn(isMusicOn: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.updateIsMusicOn(newIsMusicOn = isMusicOn)
        }
    }

    override fun updateIsVolumeOn(isVolumeOn: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.updateIsVolumeOn(newIsVolumeOn = isVolumeOn)
        }
    }

    override fun playMusic(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.playMusic(context)
        }
    }

    override fun stopMusic() {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.stopPlayerMusic()
        }
    }

    override fun attack(view: BaseView) {
        this.view = view as SettingsView
        subscribeMusicAndVolumeState()
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }

}