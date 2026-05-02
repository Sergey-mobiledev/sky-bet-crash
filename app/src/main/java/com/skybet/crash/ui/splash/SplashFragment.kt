package com.skybet.crash.ui.splash

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.data.service.Animations.showViewFromBottom
import com.skybet.crash.databinding.FragmentSplashBinding

class SplashFragment : Fragment(R.layout.fragment_splash) {

    private lateinit var binding: FragmentSplashBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSplashBinding.bind(view)
        binding.apply {
            showViewFromBottom(buttonStart)
            buttonStart.setOnClickListener {
                findNavController().navigate(R.id.action_splashFragment_to_loadingFragment)
                it.setOnClickListener(null)
            }
        }
    }
}