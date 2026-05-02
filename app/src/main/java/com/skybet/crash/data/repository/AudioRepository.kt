package com.skybet.crash.data.repository

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.util.Log
import com.skybet.crash.R
import com.skybet.crash.data.database.UserDao

class AudioRepository(private val context: Context, val userDao: UserDao) {

    private var mediaPlayerMusic: MediaPlayer? = null
    private val soundPool: SoundPool by lazy {
        SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    private var soundEffectId: Int = 0
    private var isSoundLoaded = false

    private suspend fun isMusicOn(): Boolean {
        return userDao.getIsMusicOn()
    }

    private suspend fun isSoundOn(): Boolean {
        return userDao.getIsVolumeOn()
    }

    suspend fun playSound() {
        if (isSoundOn()) {
            if (!isSoundLoaded) {
                soundEffectId = soundPool.load(context, R.raw.sound, 1)
                soundPool.setOnLoadCompleteListener { _, sampleId, status ->
                    if (status == 0 && sampleId == soundEffectId) {
                        isSoundLoaded = true
                        soundPool.play(soundEffectId, 1f, 1f, 1, 0, 1f)
                    }
                }
                return
            }
            soundPool.play(soundEffectId, 1f, 1f, 1, 0, 1f)
        }
    }

    suspend fun playMusic(context: Context) {
        if (isMusicOn()) {
            if (mediaPlayerMusic == null) {
                mediaPlayerMusic = MediaPlayer.create(context, R.raw.music)
                mediaPlayerMusic?.isLooping = true
                mediaPlayerMusic?.start()
            }
        }
    }

    fun pausePlayerMusic(){
        mediaPlayerMusic?.pause()
    }

    suspend fun resumePlayerMusic(context: Context){
        if (mediaPlayerMusic == null){
            Log.d("11111", "resumePlayerMusic mediaPlayerMusic == null")
            playMusic(context)
        } else {
            if (!mediaPlayerMusic?.isPlaying!!) {
                Log.d("11111", "!mediaPlayerMusic?.isPlaying!! ${!mediaPlayerMusic?.isPlaying!!}")
                mediaPlayerMusic!!.start()
            }
        }
    }


    fun stopPlayerSound() {
        soundPool.autoPause()
    }

    fun stopPlayerMusic() {
        mediaPlayerMusic?.stop()
        mediaPlayerMusic?.reset()
        mediaPlayerMusic?.release()
        mediaPlayerMusic = null
        soundPool.autoPause()
    }

}