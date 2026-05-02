package com.skybet.crash.data.service

import android.content.Context
import android.view.View
import android.view.animation.AnimationUtils
import androidx.core.view.isVisible
import com.skybet.crash.R

object Animations {

    fun getScreenWidth(context: Context): Int {
        val displayMetrics = context.resources.displayMetrics
        return displayMetrics.widthPixels
    }

    fun getScreenHeight(context: Context): Int {
        val displayMetrics = context.resources.displayMetrics
        return displayMetrics.heightPixels
    }

    fun showViewFromBottom(view: View) {
        view.apply {
            if (!isVisible) {
                startAnimation(
                    AnimationUtils.loadAnimation(
                        context,
                        R.anim.in_bottom
                    )
                )
                isVisible = true
                isClickable = true
            }
        }
    }

    fun showViewFromTop(view: View) {
        view.apply {
            if (!isVisible) {
                startAnimation(
                    AnimationUtils.loadAnimation(
                        context,
                        R.anim.in_top
                    )
                )
                isVisible = true
                isClickable = true
            }
        }
    }

    fun hideViewToTop(view: View) {
        view.apply {
            if (isVisible) {
                startAnimation(
                    AnimationUtils.loadAnimation(
                        context,
                        R.anim.out_top
                    )
                )
                isVisible = false
                isClickable = false
            }
        }
    }
}