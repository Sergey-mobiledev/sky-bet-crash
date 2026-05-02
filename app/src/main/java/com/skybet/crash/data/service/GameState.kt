package com.skybet.crash.data.service

class GameState constructor(
    val gameStatus: GameStatus,
    val progressValue: Int? = null
) {
    companion object {
        val GAME_INIT =
            GameState(GameStatus.GAME_INIT)
        val GAME_RESUME =
            GameState(GameStatus.GAME_RESUME)
        val GAME_RESTART =
            GameState(GameStatus.GAME_RESTART)
        val GAME_END =
            GameState(GameStatus.GAME_END)

        fun gameCrash(progressValue: Int) =
            GameState(GameStatus.GAME_CRASH, progressValue = progressValue)
    }

    enum class GameStatus {
        GAME_INIT,
        GAME_RESUME,
        GAME_RESTART,
        GAME_END,
        GAME_CRASH
    }
}

data class PlaneCoordinators(
    val start: Int,
    val top: Int,
    val end: Int,
    val bottom: Int
)

data class GameRenderState(
    val progressValue: Int = 0,
    val planeCoordinators: PlaneCoordinators? = null
)