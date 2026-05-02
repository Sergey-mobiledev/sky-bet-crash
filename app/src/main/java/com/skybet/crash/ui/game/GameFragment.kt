package com.skybet.crash.ui.game

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skybet.crash.R
import com.skybet.crash.data.model.ItemBlock
import com.skybet.crash.data.model.ItemBlockCoordinators
import com.skybet.crash.data.service.Animations.hideViewToTop
import com.skybet.crash.data.service.Animations.showViewFromTop
import com.skybet.crash.data.service.Extensions.addFragmentToChildContainer
import com.skybet.crash.databinding.FragmentGameBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class GameFragment : Fragment(R.layout.fragment_game),
    GameView {

    private lateinit var binding: FragmentGameBinding
    private val gameFragmentViewModel by viewModel<GameFragmentViewModel>()

    override fun onPause() {
        super.onPause()
        gameFragmentViewModel.cancelGameScope()
        gameFragmentViewModel.pauseMusic()
    }

    override fun onResume() {
        super.onResume()
        val isPlaying = gameFragmentViewModel.getIsPlaying()
        if (isPlaying) {
            addFragmentToChildContainer(R.id.pauseFragment)
            hideScore()
        }
        gameFragmentViewModel.resumeMusic(requireContext())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentGameBinding.bind(view)
        gameFragmentViewModel.attack(this)
        if (savedInstanceState == null) {
            addFragmentToChildContainer(R.id.mainFragment)
        } else {
            addFragmentToChildContainer(R.id.pauseFragment)
        }
        binding.apply {
            buttonPause.setOnClickListener {
                gameFragmentViewModel.pauseGame()
            }
            buttonTop.setOnClickListener {
                gameFragmentViewModel.movePlaneToTop()
                gameFragmentViewModel.playSound()
            }
            buttonBottom.setOnClickListener {
                gameFragmentViewModel.movePlaneToBottom()
                gameFragmentViewModel.playSound()
            }
            buttonPrivacy.setOnClickListener {
                findNavController().navigate(R.id.action_gameFragment_to_privacyFragment)
                it.setOnClickListener(null)
            }
            buttonProfile.setOnClickListener {
                findNavController().navigate(R.id.action_gameFragment_to_profileFragment)
                it.setOnClickListener(null)
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        gameFragmentViewModel.detach()
    }

    override fun showScore() {
        binding.apply {
            if (!scoreLayout.isVisible)
                showViewFromTop(scoreLayout)
        }
    }

    override fun hideScore() {
        binding.apply {
            if (scoreLayout.isVisible)
                hideViewToTop(scoreLayout)
        }
    }

    override fun updateScore(score: Int) {
        binding.scoreValue.text = score.toString()
    }

    override fun initGame(
        planeImageResourceId: Int,
        backGameResourceId: Int,
        block: ItemBlock,
        coordinators: List<ItemBlockCoordinators>
    ) {
        binding.skyBetCrashView.initGame(
            planeImageResourceId,
            backGameResourceId,
            block,
            coordinators
        )
    }

    override fun updateGame(value: Int) {
        binding.skyBetCrashView.updateProgressField(value)
    }

    override fun openGameOver(score: Int) {
        binding.skyBetCrashView.gameOver()
        addFragmentToChildContainer(R.id.gameOverFragment, score)
    }

    override fun openNextLevelOrTryAgain() {
        addFragmentToChildContainer(R.id.nextLevelOrTryAgainFragment)
    }

    override fun changePlaneCoordinators(start: Int, top: Int, end: Int, bottom: Int) {
        binding.skyBetCrashView.updateIconCoordinators(start, top, end, bottom)
    }

    override fun showProgress() {
        binding.circularProgressIndicator.isVisible = true
    }

    override fun hideProgress() {
        binding.circularProgressIndicator.isVisible = false
    }

    override fun pauseGame() {
        addFragmentToChildContainer(R.id.pauseFragment)
        hideScore()
    }
}