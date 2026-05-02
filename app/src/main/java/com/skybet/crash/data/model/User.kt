package com.skybet.crash.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class User(
    @PrimaryKey
    var id: Int = 1,
    var name: String = "",
    var avatar: Int = 1,
    var isMusicOn: Boolean = true,
    var isVolumeOn: Boolean = true,
    var level: Int = 1,
    var score: Int = 0
)
