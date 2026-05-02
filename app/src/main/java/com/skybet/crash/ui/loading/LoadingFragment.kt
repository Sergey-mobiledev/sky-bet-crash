package com.skybet.crash.ui.loading

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.databinding.FragmentLoadingBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoadingFragment : Fragment(R.layout.fragment_loading), LoadingView {

    private lateinit var binding: FragmentLoadingBinding
    private val loadingFragmentViewModel by viewModel<LoadingFragmentViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentLoadingBinding.bind(view)
        loadingFragmentViewModel.attack(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        loadingFragmentViewModel.detach()
    }

    override fun updateProgressIndicator(progressValue: Int) {
        binding.progressHorizontal.progress = progressValue
    }

    override fun navigateToHomeFragment() {
        findNavController().navigate(R.id.action_loadingFragment_to_gameFragment)
    }
}