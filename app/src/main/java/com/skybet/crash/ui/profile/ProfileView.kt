package com.skybet.crash.ui.profile

import com.skybet.crash.data.model.ItemAvatar
import com.skybet.crash.ui.base.BaseView

interface ProfileView: BaseView {

    fun setAvatars(avatars: List<ItemAvatar>)
    fun setUsername(username: String)
    fun navigateUp()
}