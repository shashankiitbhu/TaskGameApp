package com.copsiitbhu.quidgametasks_android.utils

import android.content.Context
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.copsiitbhu.quidgametasks_android.R

object SoundPlayer {
    private var mediaPlayer: MediaPlayer? = null

    private fun playRaw(context: Context, @RawRes resId: Int) {
        stop()
        mediaPlayer = MediaPlayer.create(context, resId)
        mediaPlayer?.setOnCompletionListener {
            it.release()
            mediaPlayer = null
        }
        mediaPlayer?.start()
    }

    fun playDeny(context: Context) = playRaw(context, R.raw.error)
    fun playDo(context: Context) = playRaw(context, R.raw.dot)
    fun playComplete(context: Context) = playRaw(context, R.raw.done)
    fun playEliminated(context: Context) = playRaw(context, R.raw.error)

    fun stop() {
        mediaPlayer?.let {
            try {
                if (it.isPlaying) it.stop()
            } catch (_: Exception) {}
            it.release()
            mediaPlayer = null
        }
    }
}
