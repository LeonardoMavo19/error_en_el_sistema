package com.serverfail.game.logic

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.serverfail.game.R

class SoundManager(private val context: Context) {

    private val soundPool: SoundPool
    private val sounds = mutableMapOf<Int, Int>()
    private var clockStreamId: Int = 0
    private var isOpenPlayed = false

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(10)
            .setAudioAttributes(audioAttributes)
            .build()

        sounds[R.raw.click] = soundPool.load(context, R.raw.click, 1)
        sounds[R.raw.eliminate] = soundPool.load(context, R.raw.eliminate, 1)
        sounds[R.raw.victory] = soundPool.load(context, R.raw.victory, 1)
        sounds[R.raw.defeat] = soundPool.load(context, R.raw.defeat, 1)
        
        try {
            sounds[R.raw.evento] = soundPool.load(context, R.raw.evento, 1)
        } catch (e: Exception) {}
        
        sounds[R.raw.clock] = soundPool.load(context, R.raw.clock, 1)
    }

    fun playOpen() {
        if (!isOpenPlayed) {
            try {
                val mediaPlayer = MediaPlayer.create(context, R.raw.open)
                mediaPlayer.setOnCompletionListener { mp -> mp.release() }
                mediaPlayer.start()
                isOpenPlayed = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun playClick() = play(R.raw.click)
    fun playEliminate() = play(R.raw.eliminate)
    fun playVictory() = play(R.raw.victory)
    fun playDefeat() = play(R.raw.defeat)
    fun playEvent() = play(R.raw.evento)
    
    fun playClock() {
        stopClock() // Evitar duplicados
        val soundId = sounds[R.raw.clock]
        if (soundId != null && soundId != 0) {
            clockStreamId = soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun stopClock() {
        if (clockStreamId != 0) {
            soundPool.stop(clockStreamId)
            clockStreamId = 0
        }
    }

    private fun play(resId: Int) {
        val soundId = sounds[resId]
        if (soundId != null && soundId != 0) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun release() {
        soundPool.release()
    }
}
