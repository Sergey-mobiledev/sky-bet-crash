package com.skybet.crash.ui.game_over

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.data.service.Extensions.SCORE
import com.skybet.crash.data.service.Extensions.removeFragmentFromChildContainer
import com.skybet.crash.databinding.FragmentGameOverBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class GameOverFragment : Fragment(R.layout.fragment_game_over), GameOverView {

    private lateinit var binding: FragmentGameOverBinding
    private val gameOverFragmentViewModel by viewModel<GameOverFragmentViewModel>()
    private val yourScore by lazy { arguments?.getInt(SCORE) ?: 0 }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentGameOverBinding.bind(view)
        gameOverFragmentViewModel.attack(this)
        binding.apply {
            yourScoreValue.text = yourScore.toString()
            buttonTryAgain.setOnClickListener {
                gameOverFragmentViewModel.restartGame()
                it.setOnClickListener(null)
            }
            buttonBackHome.setOnClickListener {
                gameOverFragmentViewModel.initGame()
                it.setOnClickListener(null)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        gameOverFragmentViewModel.detach()
    }

    override fun closeGameOverFragment() {
        removeFragmentFromChildContainer()
    }

    override fun navigateToMainFragment() {
        findNavController().navigate(R.id.action_gameOverFragment_to_mainFragment)
    }

}