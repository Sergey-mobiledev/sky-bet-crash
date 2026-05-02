package com.skybet.crash.data.model

import com.skybet.crash.R

data class ItemAvatar(
    val id: Int,
    val avatar: Int,
    val planeImage: Int,
    val isSelected: Boolean = false
) {
    companion object {
        val avatars = mutableListOf(
            ItemAvatar(id = 1, avatar = R.drawable.avatar_1, planeImage = R.drawable.biplane_1),
            ItemAvatar(id = 2, avatar = R.drawable.avatar_2, planeImage = R.drawable.biplane_2),
            ItemAvatar(id = 3, avatar = R.drawable.avatar_3, planeImage = R.drawable.biplane_3),
            ItemAvatar(id = 4, avatar = R.drawable.avatar_4, planeImage = R.drawable.biplane_4),
        )
    }
}

data class ItemGameBack(
    val id: Int,
    val imageResource: Int
) {
    companion object {
        val gameBacks = listOf(
            ItemGameBack(id = 1, imageResource = R.drawable.back_game_stage_1),
            ItemGameBack(id = 2, imageResource = R.drawable.back_game_stage_2),
            ItemGameBack(id = 3, imageResource = R.drawable.back_game_stage_3),
            ItemGameBack(id = 4, imageResource = R.drawable.back_game_stage_4)
        )
    }
}

data class ItemBlock(
    val id: Int,
    val imageResource: Int,
    val size: ItemBlockSize

) {
    companion object {
        val blocks = listOf(
            ItemBlock(
                id = 1,
                imageResource = R.drawable.block_1,
                ItemBlockSize(width = 70, height = 70)
            ),
            ItemBlock(id = 2, imageResource = R.drawable.block_2,
                ItemBlockSize(width = 70, height = 70)
            ),
            ItemBlock(id = 3, imageResource = R.drawable.block_3,
                ItemBlockSize(width = 86, height = 70)
            ),
            ItemBlock(id = 4, imageResource = R.drawable.block_4,
                ItemBlockSize(width = 129, height = 50)
            ),
        )
    }
}

data class ItemBlockSize(
    val width: Int,
    val height: Int
)

data class ItemBlockCoordinators(
    val start: Int,
    val top: Int
)