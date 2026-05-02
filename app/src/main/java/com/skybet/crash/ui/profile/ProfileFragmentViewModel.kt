package com.skybet.crash.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.model.ItemAvatar
import com.skybet.crash.data.repository.AudioRepository
import com.skybet.crash.data.repository.UserRepository
import com.skybet.crash.ui.base.BaseView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch

class ProfileFragmentViewModel(
    private val userRepository: UserRepository, private val audioRepository: AudioRepository
) : ViewModel(), ProfileViewModel {

    private var view: ProfileView? = null
    private var avatars = ItemAvatar.avatars
    private var selectedAvatar: Int? = null

    override fun saveUser(username: String) {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.updateUserName(username)
            if (selectedAvatar != null) {
                userRepository.updateAvatar(selectedAvatar!!)
            }
            viewModelScope.launch(Dispatchers.Main) {
                view?.navigateUp()
            }
        }
    }

    override fun getUser() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = userRepository.getUser() ?: return@launch
            val index = avatars.indexOfFirst { it.id == user.avatar }
            val newUser = avatars[index].copy(isSelected = true)
            avatars = ArrayList(avatars)
            avatars[index] = newUser
            viewModelScope.launch(Dispatchers.Main) {
                view?.apply {
                    setAvatars(avatars)
                    setUsername(user.name)
                }
            }
        }
    }

    override fun selectAvatar(avatarId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.playSound()
        }
        avatars = ArrayList(avatars)
        val indexOldTeam = avatars.indexOfFirst { it.isSelected }
        if (indexOldTeam != -1) {
            val oldTeam = avatars[indexOldTeam].copy(isSelected = false)
            avatars[indexOldTeam] = oldTeam
            selectedAvatar = null
        }
        val indexNewTeam = avatars.indexOfFirst { it.avatar == avatarId }
        if (indexNewTeam == -1) return
        if (indexOldTeam != indexNewTeam) {
            val newTeam = avatars[indexNewTeam].copy(isSelected = !avatars[indexNewTeam].isSelected)
            avatars[indexNewTeam] = newTeam
            selectedAvatar = newTeam.id
        }
        view?.setAvatars(avatars)
    }

    override fun attack(view: BaseView) {
        this.view = view as ProfileView
        getUser()
    }

    override fun detach() {
        view = null
        viewModelScope.coroutineContext.cancelChildren()
    }
}