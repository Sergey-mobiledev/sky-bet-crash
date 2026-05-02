package com.skybet.crash.data.repository

import android.content.Context
import android.util.Log
import com.skybet.crash.data.database.UserDao
import com.skybet.crash.data.model.ItemBlock
import com.skybet.crash.data.model.ItemBlockCoordinators
import com.skybet.crash.data.service.Animations.getScreenHeight
import com.skybet.crash.data.service.Animations.getScreenWidth
import com.skybet.crash.data.service.GameRenderState
import com.skybet.crash.data.service.GameState
import com.skybet.crash.data.service.PlaneCoordinators
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.Date
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

class GameRepository(private val androidContext: Context, private val userDao: UserDao) {

    val sharedFlowGameState = MutableSharedFlow<GameState>(
        replay = 0,
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val renderState = MutableStateFlow(GameRenderState())
    private val gameJob = SupervisorJob()
    private val gameScope = CoroutineScope(gameJob + Dispatchers.IO)

    private val deviceDensity by lazy { androidContext.resources.displayMetrics.density }
    private val topBarrier by lazy { TOP_VIEW_BARRIER_FOR_PLANE * deviceDensity }
    private val bottomBarrier by lazy { BOTTOM_VIEW_BARRIER_FOR_PLANE * deviceDensity }
    private val screenHeight by lazy { getScreenHeight(androidContext) }
    private val screenWight by lazy { getScreenWidth(androidContext) }

    private var blockCoordinators = mutableListOf<ItemBlockCoordinators>()
    private var score = 0.0
    private var speed = 1.0
    private var planeField = 0
    private var planeFieldFloat = 0f
    private var progressField = 0
    private var progressFieldFloat = 0f
    private var count = 0
    private var isPlaying = false
    private var lastPersistedScore = -1
    private var lastEmittedPlaneTop = Int.MIN_VALUE
    private var cachedBlock = ItemBlock.blocks[0]
    private var cachedBlockWidthPx = 0
    private var cachedBlockHeightPx = 0

    suspend fun initBlocks(): List<ItemBlockCoordinators> {
        blockCoordinators.clear()
        var timer = Date().time
        val timer1 = Date().time
        refreshCurrentBlockCache()
        while (blockCoordinators.size != 9) {
            if ((Date().time - timer) > 20) {
                blockCoordinators.clear()
                timer = Date().time
                Log.d("1111", "repeat")
            }
            count += 1
            val newBlockTop =
                Random.nextInt(
                    TOP_VIEW_BARRIER_FOR_BLOCKS,
                    (screenHeight / deviceDensity).toInt() - BOTTOM_VIEW_BARRIER_FOR_BLOCKS - cachedBlock.size.height
                )
            val newBlockStart =
                Random.nextInt(
                    (screenWight / 2 / deviceDensity).toInt(),
                    (screenWight * 3 / deviceDensity - cachedBlock.size.width - screenWight / 6).toInt()
                )
            if (checkTopPoint(newBlockTop, cachedBlock.size.height)) {
                blockCoordinators.add(
                    ItemBlockCoordinators(start = newBlockStart, top = newBlockTop)
                )
            } else {
                if (checkStartPoint(newBlockStart, cachedBlock.size.width)) {
                    blockCoordinators.add(
                        ItemBlockCoordinators(start = newBlockStart, top = newBlockTop)
                    )
                }
            }
        }
        Log.d("1111", "timer ${Date().time - timer1}")
        Log.d("1111", "count $count")
        Log.d("1111", "blockCoordinators.size ${blockCoordinators.size}")

        blockCoordinators = blockCoordinators.map {
            ItemBlockCoordinators(
                start = (it.start * deviceDensity).toInt(),
                top = (it.top * deviceDensity).toInt()
            )
        } as MutableList<ItemBlockCoordinators>
        return blockCoordinators
    }

    fun startGame() {
        gameScope.coroutineContext.cancelChildren()
        planeField = 0
        planeFieldFloat = 0f
        progressField = 0
        progressFieldFloat = 0f
        score = 0.0
        speed = 1.0
        lastPersistedScore = -1
        lastEmittedPlaneTop = Int.MIN_VALUE
        renderState.value = GameRenderState()
        resumeGame()
    }

    fun resumeGame() {
        gameScope.launch {
            sharedFlowGameState.emit(GameState.GAME_RESUME)
            isPlaying = true
            var speedUpElapsedMs = 0L
            var scoreSyncTickCounter = 0
            var lastTickTimeNanos = System.nanoTime()
            var lastEmittedProgress = Int.MIN_VALUE
            while (score < 5000) {
                val currentTimeNanos = System.nanoTime()
                val deltaMs =
                    ((currentTimeNanos - lastTickTimeNanos) / 1_000_000.0).coerceAtLeast(1.0)
                lastTickTimeNanos = currentTimeNanos
                val logicStepFactor = deltaMs / BASE_LOGIC_STEP_MS

                progressFieldFloat += (speed * 4 * logicStepFactor).toFloat()
                progressField = progressFieldFloat.roundToInt()
                if (screenWight * 3 - progressField <= 0) {
                    progressFieldFloat = 0f
                    progressField = 0
                }
                if (checkCrash()) {
                    sharedFlowGameState.emit(GameState.gameCrash(score.toInt()))
                    persistScoreIfNeeded()
                    gameScope.coroutineContext.cancelChildren()
                    isPlaying = false
                    progressField = 0
                    progressFieldFloat = 0f
                    return@launch
                }
                score += speed * logicStepFactor
                if (lastEmittedProgress == Int.MIN_VALUE || abs(progressField - lastEmittedProgress) >= MIN_PROGRESS_EMIT_DELTA_PX) {
                    renderState.value = renderState.value.copy(progressValue = progressField)
                    lastEmittedProgress = progressField
                }

                speedUpElapsedMs += deltaMs.toLong()
                if (speedUpElapsedMs >= SPEED_UP_INTERVAL_MS) {
                    speed += 0.015
                    speedUpElapsedMs -= SPEED_UP_INTERVAL_MS
                }
                scoreSyncTickCounter++
                if (scoreSyncTickCounter >= SCORE_SYNC_EVERY_TICKS) {
                    persistScoreIfNeeded()
                    scoreSyncTickCounter = 0
                }
                delay(GAME_TICK_DELAY_MS)
            }
            persistScoreIfNeeded()
            sharedFlowGameState.emit(GameState.GAME_END)
            isPlaying = false
        }
    }

    suspend fun restartGame() {
        sharedFlowGameState.emit(GameState.GAME_RESTART)
    }

    suspend fun initGame() {
        sharedFlowGameState.emit(GameState.GAME_INIT)
    }

    suspend fun movePlaneToTop() {
        if (checkCrashTop()) {
            sharedFlowGameState.emit(GameState.gameCrash(score.toInt()))
            gameScope.coroutineContext.cancelChildren()
            progressField = 0
            progressFieldFloat = 0f
            isPlaying = false
            return
        }
        if ((screenHeight / 2 - ICON_PLANE_HEIGHT / 2 * deviceDensity + planeFieldFloat) > topBarrier && progressField != 0) {
            planeFieldFloat -= PLANE_STEP
            planeField = planeFieldFloat.roundToInt()
            emitNewPlaneCoordinators(planeField)
        }
    }

    suspend fun movePlaneToBottom() {
        if (checkCrashBottom()) {
            sharedFlowGameState.emit(GameState.gameCrash(score.toInt()))
            gameScope.coroutineContext.cancelChildren()
            progressField = 0
            progressFieldFloat = 0f
            isPlaying = false
            return
        }
        if ((screenHeight / 2 + ICON_PLANE_HEIGHT / 2 * deviceDensity + planeFieldFloat) < screenHeight - bottomBarrier && progressField != 0) {
            planeFieldFloat += PLANE_STEP
            planeField = planeFieldFloat.roundToInt()
            emitNewPlaneCoordinators(planeField)
        }
    }

    private suspend fun emitNewPlaneCoordinators(planeField: Int) {
        val start = screenWight / 12
        val top = (screenHeight / 2 - ICON_PLANE_HEIGHT / 2 * deviceDensity + planeField).toInt()
        if (lastEmittedPlaneTop != Int.MIN_VALUE && abs(top - lastEmittedPlaneTop) < MIN_PLANE_EMIT_DELTA_PX) {
            return
        }
        lastEmittedPlaneTop = top
        renderState.value = renderState.value.copy(
            planeCoordinators = PlaneCoordinators(
                start = start,
                top = top,
                end = (start + ICON_PLANE_WIDTH * deviceDensity).toInt(),
                bottom = top + (ICON_PLANE_HEIGHT * deviceDensity).toInt()
            )
        )
    }

    fun cancelGameScope() {
        gameScope.coroutineContext.cancelChildren()
    }

    fun cancelGameScopeWithSetPlayingFalse() {
        isPlaying = false
        gameScope.coroutineContext.cancelChildren()
    }

    private fun checkStartPoint(value: Int, width: Int): Boolean {
        return try {
            for (i in value - width..value + width) {
                val index = blockCoordinators.indexOfFirst { it.start == i }
                if (index != -1) {
                    throw Exception("Point is not empty")
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun checkTopPoint(value: Int, height: Int): Boolean {
        return try {
            for (i in value - height..value + height) {
                val index = blockCoordinators.indexOfFirst { it.top == i }
                if (index != -1) {
                    throw Exception("Point is not empty")
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun checkCrash(): Boolean {
        return hasCollision(planeFieldFloat.roundToInt())
    }

    private suspend fun checkCrashTop(): Boolean {
        return hasCollision((planeFieldFloat - PLANE_STEP).roundToInt())
    }

    private suspend fun checkCrashBottom(): Boolean {
        return hasCollision((planeFieldFloat + PLANE_STEP).roundToInt())
    }

    private fun hasCollision(nextPlaneField: Int): Boolean {
        val horizontalPadding = (10 * deviceDensity).toInt()
        val verticalPadding = (10 * deviceDensity).toInt()
        val planeLeft = (screenWight / 12 + horizontalPadding).toInt()
        val planeRight = (screenWight / 12 + (ICON_PLANE_WIDTH * deviceDensity).toInt() - horizontalPadding)
        val planeTop = (screenHeight / 2 - ICON_PLANE_HEIGHT / 2 * deviceDensity + nextPlaneField).toInt()
        val planeBottom = planeTop + (ICON_PLANE_HEIGHT * deviceDensity).toInt()

        for (block in blockCoordinators) {
            val blockLeft = block.start - progressField + horizontalPadding
            val blockRight = block.start - progressField + cachedBlockWidthPx - horizontalPadding
            if (blockRight < planeLeft || blockLeft > planeRight) {
                continue
            }

            val blockTop = block.top + verticalPadding
            val blockBottom = block.top + cachedBlockHeightPx - verticalPadding
            if (planeTop < blockBottom && planeBottom > blockTop) {
                return true
            }
        }
        return false
    }

    private fun persistScoreIfNeeded() {
        val scoreInt = score.toInt()
        if (scoreInt != lastPersistedScore) {
            userDao.updateScore(scoreInt)
            lastPersistedScore = scoreInt
        }
    }

    private fun refreshCurrentBlockCache() {
        val level = userDao.getLevel()
        cachedBlock = ItemBlock.blocks.find { it.id == level } ?: ItemBlock.blocks[0]
        cachedBlockWidthPx = (cachedBlock.size.width * deviceDensity).toInt()
        cachedBlockHeightPx = (cachedBlock.size.height * deviceDensity).toInt()
    }

    fun getIsPlaying(): Boolean {
        return isPlaying
    }

    fun setIsPlayingFalse() {
        isPlaying = false
    }

    companion object {
        const val PLANE_STEP = 40
        const val ICON_PLANE_HEIGHT = 80
        const val ICON_PLANE_WIDTH = 80
        const val TOP_VIEW_BARRIER_FOR_PLANE = 80
        const val TOP_VIEW_BARRIER_FOR_BLOCKS = 80
        const val BOTTOM_VIEW_BARRIER_FOR_PLANE = 105
        const val BOTTOM_VIEW_BARRIER_FOR_BLOCKS = 155
        const val SCORE_SYNC_EVERY_TICKS = 25
        const val GAME_TICK_DELAY_MS = 16L
        const val BASE_LOGIC_STEP_MS = 8.0
        const val SPEED_UP_INTERVAL_MS = 200L
        const val MIN_PROGRESS_EMIT_DELTA_PX = 2
        const val MIN_PLANE_EMIT_DELTA_PX = 4
    }
}