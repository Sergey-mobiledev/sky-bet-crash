package com.skybet.crash.data.service

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R

object Extensions {

    const val SCORE = "Score"

    fun Fragment.addFragmentToChildContainer(fragmentId: Int) {
        val childNavHostFragment =
            childFragmentManager.findFragmentById(R.id.fragment_container_view_small) as NavHostFragment?
        childNavHostFragment?.findNavController()?.navigate(fragmentId)
    }

    fun Fragment.addFragmentToChildContainer(fragmentId: Int, score: Int) {
        val childNavHostFragment =
            childFragmentManager.findFragmentById(R.id.fragment_container_view_small) as NavHostFragment?
        childNavHostFragment?.findNavController()?.navigate(fragmentId, bundleOf(SCORE to score))
    }

    fun Fragment.findParentNavController(): NavController {
        val childNavHostFragment =
            requireActivity().supportFragmentManager.findFragmentById(R.id.fragment_container_view) as NavHostFragment?
        return childNavHostFragment?.navController ?: findNavController()
    }

    fun Fragment.removeFragmentFromChildContainer() {
        val fragmentManager = parentFragmentManager
        val fragment = fragmentManager.findFragmentById(R.id.fragment_container_view_small)
        if (fragment != null) {
            val transaction = fragmentManager.beginTransaction()
            transaction.remove(fragment)
            transaction.commit()
        }
    }
}