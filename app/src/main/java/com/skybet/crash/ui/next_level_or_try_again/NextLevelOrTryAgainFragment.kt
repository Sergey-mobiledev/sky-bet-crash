package com.skybet.crash.ui.next_level_or_try_again

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.skybet.crash.R
import com.skybet.crash.data.service.Extensions.removeFragmentFromChildContainer
import com.skybet.crash.databinding.FragmentNextLevelOrTryAgainBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class NextLevelOrTryAgainFragment : Fragment(R.layout.fragment_next_level_or_try_again), NextLevelOrTryAgainView {

    private lateinit var binding: FragmentNextLevelOrTryAgainBinding
    private val nextLevelOrTryAgainFragmentViewModel by viewModel<NextLevelOrTryAgainFragmentViewModel>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentNextLevelOrTryAgainBinding.bind(view)
        nextLevelOrTryAgainFragmentViewModel.attack(this)
        binding.apply {
            buttonNextLevel.setOnClickListener {
                nextLevelOrTryAgainFragmentViewModel.navigateToNextLevel()
                it.setOnClickListener(null)
            }
            buttonTryAgain.setOnClickListener {
                nextLevelOrTryAgainFragmentViewModel.navigateToTryAgain()
                it.setOnClickListener(null)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        nextLevelOrTryAgainFragmentViewModel.detach()
    }

    override fun closeNextLevelOrTryAgainFragment() {
        removeFragmentFromChildContainer()
    }
}