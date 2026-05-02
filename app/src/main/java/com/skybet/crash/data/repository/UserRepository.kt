package com.skybet.crash.data.repository

import com.skybet.crash.data.database.UserDao
import com.skybet.crash.data.model.User

class UserRepository(private val userDao: UserDao) {

    suspend fun addUser() {
        val user = userDao.getUser()
        if (user == null) {
            userDao.addUser(User())
        }
    }

    suspend fun getUser() = userDao.getUser()
    suspend fun getAvatar() = userDao.getAvatar()
    fun getFlowIsMusicOn() = userDao.getFlowIsMusicOn()
    fun getFlowIsVolumeOn() = userDao.getFlowIsVolumeOn()
    fun getFlowScore() = userDao.getFlowScore()
    suspend fun getLevel() = userDao.getLevel()
    suspend fun updateUserName(newUsername: String) {
        if (newUsername.isNotEmpty() && newUsername.isNotBlank()) {
            val currentUsername = userDao.getUsername()
            if (currentUsername != newUsername)
                userDao.updateUserName(newUsername)
        }
    }

    suspend fun updateAvatar(newUserAvatar: Int) {
        val currentUserAvatar = userDao.getAvatar()
        if (currentUserAvatar != newUserAvatar)
            userDao.updateAvatar(newUserAvatar)
    }

    suspend fun updateIsVolumeOn(newIsVolumeOn: Boolean) {
        val currentIsVolume = userDao.getIsVolumeOn()
        if (currentIsVolume != newIsVolumeOn)
            userDao.updateIsVolumeOn(newIsVolumeOn)
    }

    suspend fun updateIsMusicOn(newIsMusicOn: Boolean) {
        val currentIsMusic = userDao.getIsMusicOn()
        if (currentIsMusic != newIsMusicOn)
            userDao.updateIsMusicOn(newIsMusicOn)
    }

    suspend fun updateLevelValue() {
        val currentLevelValue = userDao.getLevel()
        if (currentLevelValue == 4) {
            userDao.updateLevel(1)
            return
        } else {
            userDao.updateLevel(currentLevelValue + 1)
        }
    }

}