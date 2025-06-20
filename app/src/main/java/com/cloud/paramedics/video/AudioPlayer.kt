package com.cloud.paramedics.video

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.util.Log
import com.cloud.paramedics.R

/**
 * Handles playing and stopping audio tones such as ringtone and in-call progress tone.
 *
 * @constructor Creates an AudioPlayer instance for the provided context.
 * @param context Android context used to access audio services and sound resources.
 */
class AudioPlayer(private val context: Context) {

    companion object {
        private const val LOG_TAG = "AudioPlayer"
        private const val SAMPLE_RATE = 16000
    }

    private var mPlayer: MediaPlayer? = null
    private var mProgressTone: AudioTrack? = null

    fun playRingtone() {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        // Honour silent mode
        when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> {
                mPlayer = MediaPlayer()
                mPlayer?.setAudioStreamType(AudioManager.STREAM_RING)

                try {
                    mPlayer?.setDataSource(
                        context,
                        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    )
                    mPlayer?.prepare()
                } catch (e: Exception) {
                    Log.e(LOG_TAG, "Could not setup media player for ringtone")
                    mPlayer = null
                    return
                }
                mPlayer?.isLooping = true
                mPlayer?.start()
            }
        }
    }

    fun stopRingtone() {
        mPlayer?.stop()
        mPlayer?.release()
        mPlayer = null
    }

    fun playProgressTone() {
        stopProgressTone()
        try {
            mProgressTone = createProgressTone(context)
            mProgressTone?.play()
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Could not play progress tone", e)
        }
    }

    fun stopProgressTone() {
        mProgressTone?.stop()
        mProgressTone?.release()
        mProgressTone = null
    }

    private fun createProgressTone(context: Context): AudioTrack? {
        val fd = context.resources.openRawResourceFd(R.raw.progress_tone)
        val length = fd.length.toInt()

        val audioTrack = AudioTrack(
            AudioManager.STREAM_VOICE_CALL,
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            length,
            AudioTrack.MODE_STATIC
        )

        val data = ByteArray(length)
        readFileToBytes(fd, data)

        audioTrack.write(data, 0, data.size)
        audioTrack.setLoopPoints(0, data.size / 2, 30)

        return audioTrack
    }

    private fun readFileToBytes(fd: AssetFileDescriptor, data: ByteArray) {
        val inputStream = fd.createInputStream()

        var bytesRead = 0
        while (bytesRead < data.size) {
            val res = inputStream.read(data, bytesRead, data.size - bytesRead)
            if (res == -1) {
                break
            }
            bytesRead += res
        }
    }
}
