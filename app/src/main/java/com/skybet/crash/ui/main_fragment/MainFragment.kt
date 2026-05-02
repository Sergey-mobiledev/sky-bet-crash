package com.skybet.crash.ui.main_fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.skybet.crash.R
import com.skybet.crash.data.service.Extensions.findParentNavController
import com.skybet.crash.data.service.Extensions.removeFragmentFromChildContainer
import com.skybet.crash.databinding.FragmentMainBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainFragment : Fragment(R.layout.fragment_main) {

    private lateinit var binding: FragmentMainBinding
    private val mainFragmentViewModel by viewModel<MainFragmentViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentMainBinding.bind(view)
        binding.apply {
            buttonStartGame.setOnClickListener {
                mainFragmentViewModel.startGame()
                removeFragmentFromChildContainer()
            }
            buttonPrivacy.setOnClickListener {
                findParentNavController().navigate(R.id.action_gameFragment_to_privacyFragment)
                it.setOnClickListener(null)
            }
            buttonProfile.setOnClickListener {
                findParentNavController().navigate(R.id.action_gameFragment_to_profileFragment)
                it.setOnClickListener(null)
            }
        }
    }
}