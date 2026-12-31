// Referência: Android Media AudioRecord — captura de áudio PCM do microfone (https://developer.android.com/reference/android/media/AudioRecord)

package com.example.urbanecho.sensores

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.util.Locale
import kotlin.math.log10
import kotlin.math.sqrt

// Gere a captura de áudio do microfone e a conversão da amplitude RMS para decibéis (dB)
class SensorMicrofone {
    private val lockGravador = Any()
    private var gravadorAudio: AudioRecord? = null
    private var threadLeitura: Thread? = null
    @Volatile
    private var aGravar = false
    private val frequenciaAmostragem = 44100
    private val tamanhoBuffer = AudioRecord.getMinBufferSize(
        frequenciaAmostragem,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    @SuppressLint("MissingPermission")
    fun iniciarLeitura(aoLerDecibeis: (Double) -> Unit) {
        if (aGravar || tamanhoBuffer <= 0) return

        // Valida a inicialização do AudioRecord antes de iniciar a gravação
        try {
            val gravador = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                frequenciaAmostragem,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                tamanhoBuffer
            )
            if (gravador.state != AudioRecord.STATE_INITIALIZED) {
                gravador.release()
                return
            }
            synchronized(lockGravador) {
                gravadorAudio = gravador
                gravador.startRecording()
                aGravar = true
            }
        } catch (_: Exception) {
            pararLeitura()
            return
        }

        threadLeitura = Thread {
            val buffer = ShortArray(tamanhoBuffer)
            try {
                while (aGravar) {
                    val amostrasLidas = synchronized(lockGravador) {
                        val ativo = gravadorAudio
                        if (aGravar && ativo?.recordingState == AudioRecord.RECORDSTATE_RECORDING) ativo.read(buffer, 0, tamanhoBuffer) else -1
                    }
                    if (amostrasLidas > 0) {
                        var somaQuadrados = 0.0
                        for (i in 0 until amostrasLidas) somaQuadrados += buffer[i] * buffer[i]
                        val rms = sqrt(somaQuadrados / amostrasLidas)
                        val decibeisBrutos = if (rms > 0) 20 * log10(rms) else 0.0
                        val decibeisFormatados = String.format(Locale.US, "%.1f", decibeisBrutos).toDouble()
                        if (aGravar) aoLerDecibeis(decibeisFormatados)
                    }
                    Thread.sleep(300)
                }
            } catch (_: Exception) {
            }
        }.also { it.start() }
    }

    fun pararLeitura() {
        aGravar = false
        threadLeitura?.interrupt()
        threadLeitura = null
        // Sincroniza a paragem e libertação para evitar leituras concorrentes após release()
        synchronized(lockGravador) {
            val gravador = gravadorAudio
            gravadorAudio = null
            try {
                if (gravador?.recordingState == AudioRecord.RECORDSTATE_RECORDING) gravador.stop()
            } catch (_: Exception) {
            } finally {
                try { gravador?.release() } catch (_: Exception) {}
            }
        }
    }
}