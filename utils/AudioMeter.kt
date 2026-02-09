package com.example.ecoscoremobile.utils

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import kotlin.math.log10


class AudioMeter(private val context: Context) {

    private var recorder: MediaRecorder? = null
    var isRecording = false
        private set

    @SuppressLint("MissingPermission")
    fun start() {
        if (isRecording) return

        try {

            val tempFile = File(context.cacheDir, "temp_audio_meter.3gp")


            recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(tempFile.absolutePath)
                prepare()
                start()
            }

            isRecording = true
            Log.d("AudioMeter", "Mic STARTED successfully! File: ${tempFile.absolutePath}")

        } catch (e: Exception) {
            Log.e("AudioMeter", "CRITICAL ERROR starting mic: ${e.message}")
            e.printStackTrace()
            isRecording = false
            recorder = null
        }
    }

    fun stop() {
        try {
            recorder?.stop()
            recorder?.release()
        } catch (e: Exception) {
            Log.e("AudioMeter", "Error stopping: ${e.message}")
        }
        recorder = null
        isRecording = false
        Log.d("AudioMeter", "Mic stopped")
    }

    fun getDecibels(): Double {
        if (!isRecording || recorder == null) {
            Log.w("AudioMeter", "getDecibels called but mic is OFF")
            return 0.0
        }

        return try {
            val amplitude = recorder?.maxAmplitude?.toDouble() ?: 0.0

            if (amplitude > 0) {

                20 * log10(amplitude)
            } else {
                0.0
            }
        } catch (e: Exception) {
            Log.e("AudioMeter", "Error reading amplitude: ${e.message}")
            0.0
        }
    }
}