package com.skybet.crash.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.skybet.crash.data.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun addUser(user: User)

    @Query("UPDATE user SET name=:name")
    fun updateUserName(name: String): Int

    @Query("UPDATE user SET avatar=:avatar")
    fun updateAvatar(avatar: Int): Int

    @Query("UPDATE user SET isMusicOn=:isMusicOn")
    fun updateIsMusicOn(isMusicOn: Boolean): Int

    @Query("UPDATE user SET isVolumeOn=:isVolumeOn")
    fun updateIsVolumeOn(isVolumeOn: Boolean): Int

    @Query("UPDATE user SET score=:score")
    fun updateScore(score: Int): Int

    @Query("UPDATE user SET level=:newLevelValue")
    fun updateLevel(newLevelValue: Int): Int

    @Query("SELECT name FROM user")
    fun getUsername(): String

    @Query("SELECT avatar FROM user")
    fun getAvatar(): Int

    @Query("SELECT isVolumeOn FROM user")
    fun getFlowIsVolumeOn(): Flow<Boolean>

    @Query("SELECT isVolumeOn FROM user")
    fun getIsVolumeOn(): Boolean

    @Query("SELECT isMusicOn FROM user")
    fun getFlowIsMusicOn(): Flow<Boolean>

    @Query("SELECT isMusicOn FROM user")
    fun getIsMusicOn(): Boolean

    @Query("SELECT score FROM user")
    fun getFlowScore(): Flow<Int>

    @Query("SELECT level FROM user")
    fun getLevel(): Int

    @Query("SELECT * FROM user")
    fun getFlowUser(): Flow<User>

    @Query("SELECT * FROM user")
    fun getUser(): User?

}