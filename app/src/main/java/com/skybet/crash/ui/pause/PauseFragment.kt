package com.skybet.crash.ui.pause

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.data.service.Extensions.findParentNavController
import com.skybet.crash.data.service.Extensions.removeFragmentFromChildContainer
import com.skybet.crash.databinding.FragmentPauseBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class PauseFragment : Fragment(R.layout.fragment_pause), PauseView {

    private lateinit var binding: FragmentPauseBinding
    private val pauseFragmentViewModel by viewModel<PauseFragmentViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentPauseBinding.bind(view)
        pauseFragmentViewModel.attack(this)
        binding.apply {
            buttonResume.setOnClickListener {
                pauseFragmentViewModel.resumeGame()
                removeFragmentFromChildContainer()
                it.setOnClickListener(null)
            }
            buttonTryAgain.setOnClickListener {
                pauseFragmentViewModel.restartGame()
                removeFragmentFromChildContainer()
                it.setOnClickListener(null)
            }
            buttonSettings.setOnClickListener {
                findNavController().navigate(R.id.action_pauseFragment_to_settingsFragment)
                it.setOnClickListener(null)
            }
            buttonSelectPilot.setOnClickListener {
                findParentNavController().navigate(R.id.action_gameFragment_to_profileFragment)
                it.setOnClickListener(null)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pauseFragmentViewModel.detach()
    }
}