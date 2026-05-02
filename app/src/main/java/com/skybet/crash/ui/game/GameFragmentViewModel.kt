package com.skybet.crash.ui.game

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skybet.crash.data.model.ItemAvatar
import com.skybet.crash.data.model.ItemBlock
import com.skybet.crash.data.model.ItemGameBack
import com.skybet.crash.data.repository.AudioRepository
import com.skybet.crash.data.repository.GameRepository
import com.skybet.crash.data.repository.UserRepository
import com.skybet.crash.data.service.GameState
import com.skybet.crash.ui.base.BaseView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class GameFragmentViewModel(
    private val gameRepository: GameRepository,
    private val userRepository: UserRepository,
    private val audioRepository: AudioRepository
) : ViewModel(),
    GameViewModel {

    private var view: GameView? = null

    override fun subscribeGameStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.sharedFlowGameState.collect { status ->
                when (status.gameStatus) {
                    GameState.GameStatus.GAME_INIT -> {
                        withContext(Dispatchers.Main) {
                            view?.showProgress()
                        }
                        initGame()
                        withContext(Dispatchers.Main) {
                            view?.hideProgress()
                        }
                    }

                    GameState.GameStatus.GAME_RESUME -> {
                        withContext(Dispatchers.Main) {
                            view?.apply {
                                showScore()
                            }
                        }
                    }

                    GameState.GameStatus.GAME_END -> {
                        withContext(Dispatchers.Main) {
                            view?.hideScore()
                            view?.openNextLevelOrTryAgain()
                        }
                    }

                    GameState.GameStatus.GAME_CRASH -> {
                        withContext(Dispatchers.Main) {
                            view?.hideScore()
                            view?.openGameOver(status.progressValue!!.toInt())
                        }
                    }

                    GameState.GameStatus.GAME_RESTART -> {
                        withContext(Dispatchers.Main) {
                            view?.showProgress()
                        }
                        initGame()
                        gameRepository.startGame()
                        withContext(Dispatchers.Main) {
                            view?.hideProgress()
                        }
                    }
                }
            }
        }
    }

    private fun subscribeRenderState() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.renderState
                .map { it.progressValue }
                .distinctUntilChanged()
                .collect { progress ->
                    withContext(Dispatchers.Main) {
                        view?.updateGame(progress)
                    }
                }
        }

        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.renderState
                .map { it.planeCoordinators }
                .filterNotNull()
                .distinctUntilChanged()
                .collect { coords ->
                    withContext(Dispatchers.Main) {
                        view?.changePlaneCoordinators(
                            coords.start,
                            coords.top,
                            coords.end,
                            coords.bottom
                        )
                    }
                }
        }
    }

    override suspend fun initGame() {
        val userAvatarId = userRepository.getAvatar()
        val planeImageResourceId =
            ItemAvatar.avatars.find { it.id == userAvatarId }?.planeImage
                ?: ItemAvatar.avatars[0].planeImage
        val level = userRepository.getLevel()
        val backGameResourceId =
            ItemGameBack.gameBacks.find { it.id == level }?.imageResource
                ?: ItemGameBack.gameBacks[0].imageResource
        val block = ItemBlock.blocks.find { it.id == level } ?: ItemBlock.blocks[0]
        val coordinators =
            gameRepository.initBlocks()
        withContext(Dispatchers.Main) {
            view?.apply {
                initGame(planeImageResourceId, backGameResourceId, block, coordinators)
            }
        }
    }

    override fun getIsPlaying(): Boolean {
        return gameRepository.getIsPlaying()
    }

    @OptIn(FlowPreview::class)
    override fun subscribeScore() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getFlowScore()
                .distinctUntilChanged()
                .sample(120)
                .collect { score ->
                withContext(Dispatchers.Main) {
                    view?.updateScore(score)
                }
                }
        }
    }

    override fun pauseGame() {
        gameRepository.cancelGameScopeWithSetPlayingFalse()
        viewModelScope.launch(Dispatchers.Main) {
            view?.pauseGame()
        }
    }

    fun cancelGameScope() {
        gameRepository.cancelGameScope()
    }

    override fun movePlaneToTop() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.movePlaneToTop()
        }
    }

    override fun movePlaneToBottom() {
        viewModelScope.launch(Dispatchers.IO) {
            gameRepository.movePlaneToBottom()
        }
    }

    override fun playSound() {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.playSound()
        }
    }

    override fun playMusic(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.playMusic(context)

        }
    }

    override fun pauseMusic() {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.pausePlayerMusic()
        }
    }

    override fun resumeMusic(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            audioRepository.resumePlayerMusic(context)
        }
    }

    override fun attack(view: BaseView) {
        this.view = view as GameView
        viewModelScope.launch(Dispatchers.IO) {
            initGame()
        }
        subscribeGameStatus()
        subscribeRenderState()
        subscribeScore()
    }

    override fun detach() {
        view = null
        gameRepository.setIsPlayingFalse()
        audioRepository.stopPlayerMusic()
        audioRepository.stopPlayerSound()
        viewModelScope.coroutineContext.cancelChildren()
    }

}