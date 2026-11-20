package com.example.urbanecho.sensores

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.util.Locale
import kotlin.math.log10
import kotlin.math.sqrt

/**
 * Gere a captura de áudio através do microfone nativo do dispositivo (AudioRecord)
 * e converte a amplitude sonora medida para decibéis (dB).
 */
class SensorMicrofone {
    private var gravadorAudio: AudioRecord? = null
    private var aGravar = false
    private val frequenciaAmostragem = 44100
    private val tamanhoBuffer = AudioRecord.getMinBufferSize(
        frequenciaAmostragem,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    @SuppressLint("MissingPermission")
    fun iniciarLeitura(aoLerDecibeis: (Double) -> Unit) {
        if (aGravar) return

        gravadorAudio = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            frequenciaAmostragem,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            tamanhoBuffer
        )

        gravadorAudio?.startRecording()
        aGravar = true

        Thread {
            val buffer = ShortArray(tamanhoBuffer)
            while (aGravar) {
                val amostrasLidas = gravadorAudio?.read(buffer, 0, tamanhoBuffer) ?: 0
                if (amostrasLidas > 0) {
                    var somaQuadrados = 0.0
                    for (i in 0 until amostrasLidas) {
                        somaQuadrados += buffer[i] * buffer[i]
                    }
                    val rms = sqrt(somaQuadrados / amostrasLidas)
                    val decibeisBrutos = if (rms > 0) 20 * log10(rms) else 0.0
                    val decibeisFormatados = String.format(Locale.US, "%.1f", decibeisBrutos).toDouble()
                    aoLerDecibeis(decibeisFormatados)
                }
                Thread.sleep(300)
            }
        }.start()
    }

    fun pararLeitura() {
        aGravar = false
        try {
            gravadorAudio?.stop()
            gravadorAudio?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        gravadorAudio = null
    }
}