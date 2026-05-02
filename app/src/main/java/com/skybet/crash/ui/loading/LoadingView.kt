package com.skybet.crash.ui.loading

import com.skybet.crash.ui.base.BaseView

interface LoadingView: BaseView {

    fun updateProgressIndicator(progressValue: Int)
    fun navigateToHomeFragment()
}