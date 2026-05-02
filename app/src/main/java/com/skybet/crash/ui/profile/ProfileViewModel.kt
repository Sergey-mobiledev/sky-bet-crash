package com.skybet.crash.ui.profile

import com.skybet.crash.ui.base.BaseViewModel

interface ProfileViewModel: BaseViewModel {

    fun getUser()
    fun selectAvatar(avatarId: Int)
    fun saveUser(username: String)

}