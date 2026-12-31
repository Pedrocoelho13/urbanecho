// Referência: Activity Compose — pedido de permissões com rememberLauncherForActivityResult (https://developer.android.com/jetpack/androidx/releases/activity)
// Referência: AndroidX Core — verificação de permissões com ContextCompat (https://developer.android.com/jetpack/androidx/releases/core)
// Referência: Compose Material 3 — componentes Column, Card, Text, Button e Spacer (https://developer.android.com/develop/ui/compose/designsystems/material3)
// Referência: AndroidX Lifecycle — libertação do microfone no evento ON_STOP (https://developer.android.com/jetpack/androidx/releases/lifecycle)

package com.example.urbanecho.ecras.medidor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.urbanecho.sensores.SensorGps
import com.example.urbanecho.sensores.SensorMicrofone
import java.util.Locale

// Devolve apenas as permissões ainda não concedidas para áudio e localização
private fun obterPermissoesEmFalta(context: Context): Array<String> {
    fun concedida(permissao: String) =
        ContextCompat.checkSelfPermission(context, permissao) == PackageManager.PERMISSION_GRANTED

    val emFalta = mutableListOf<String>()
    if (!concedida(Manifest.permission.RECORD_AUDIO)) {
        emFalta.add(Manifest.permission.RECORD_AUDIO)
    }
    if (!concedida(Manifest.permission.ACCESS_FINE_LOCATION) &&
        !concedida(Manifest.permission.ACCESS_COARSE_LOCATION)
    ) {
        emFalta.add(Manifest.permission.ACCESS_FINE_LOCATION)
        emFalta.add(Manifest.permission.ACCESS_COARSE_LOCATION)
    }
    return emFalta.toTypedArray()
}

// Classifica o nível de ruído em categorias de texto e cor
private fun classificarRuido(decibeis: Double): Pair<String, Color> = when {
    decibeis < 45.0 -> "Silencioso" to Color(0xFF2E7D32)
    decibeis < 65.0 -> "Moderado" to Color(0xFFF57F17)
    decibeis < 80.0 -> "Elevado" to Color(0xFFE65100)
    else -> "Crítico" to Color(0xFFC62828)
}

@Composable
fun EcraMedidor() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sensorMicrofone = remember { SensorMicrofone() }
    val sensorGps = remember(context) { SensorGps(context) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var permissoesConcedidas by remember { mutableStateOf(obterPermissoesEmFalta(context).isEmpty()) }
    var pedidoRecusado by remember { mutableStateOf(false) }
    var emMedicao by remember { mutableStateOf(false) }
    var decibeisAtuais by remember { mutableDoubleStateOf(0.0) }
    var textoGps by remember { mutableStateOf("GPS: --, --") }

    // Interrompe a leitura do microfone quando o ecrã perde foco ou sai de composição
    DisposableEffect(lifecycleOwner, sensorMicrofone) {
        val parar = { sensorMicrofone.pararLeitura(); emMedicao = false }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) parar() }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer); parar() }
    }

    val launcherPermissoes = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val concedidas = obterPermissoesEmFalta(context).isEmpty()
        permissoesConcedidas = concedidas
        pedidoRecusado = !concedidas
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!permissoesConcedidas) {
            CartaoPermissoes(
                pedidoRecusado = pedidoRecusado,
                onPedirPermissoes = {
                    val emFalta = obterPermissoesEmFalta(context)
                    if (emFalta.isEmpty()) {
                        permissoesConcedidas = true
                        pedidoRecusado = false
                    } else {
                        launcherPermissoes.launch(emFalta)
                    }
                }
            )
        } else {
            CartaoMedidor(
                emMedicao = emMedicao,
                decibeisAtuais = decibeisAtuais,
                textoGps = textoGps,
                onAlternarMedicao = {
                    if (emMedicao) {
                        sensorMicrofone.pararLeitura()
                        emMedicao = false
                    } else {
                        emMedicao = true
                        textoGps = "GPS: a obter localização..."
                        sensorMicrofone.iniciarLeitura { db ->
                            // Publica a leitura da thread de áudio na thread principal do Compose
                            mainHandler.post { if (emMedicao) decibeisAtuais = db }
                        }
                        sensorGps.obterCoordenadasAtuais { lat, lon ->
                            mainHandler.post {
                                textoGps = if (lat != null && lon != null) {
                                    String.format(Locale.US, "GPS: %.5f, %.5f", lat, lon)
                                } else {
                                    "GPS indisponível. Verifique se a localização está ativa."
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun CartaoPermissoes(pedidoRecusado: Boolean, onPedirPermissoes: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Permissões necessárias",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "O UrbanEcho precisa de acesso ao microfone para medir o ruído ambiental em decibéis e ao GPS para registar a localização das medições.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (pedidoRecusado) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Permissões em falta. Autorize o acesso ao microfone e à localização para continuar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(onClick = onPedirPermissoes) { Text(text = "Conceder Permissões") }
        }
    }
}

@Composable
private fun CartaoMedidor(emMedicao: Boolean, decibeisAtuais: Double, textoGps: String, onAlternarMedicao: () -> Unit) {
    val (classificacao, corClassificacao) = classificarRuido(decibeisAtuais)
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = String.format(Locale.US, "%.1f dB", decibeisAtuais),
                style = MaterialTheme.typography.displayMedium,
                color = if (emMedicao) corClassificacao else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (emMedicao) classificacao else "Aguardando medição",
                style = MaterialTheme.typography.titleMedium,
                color = if (emMedicao) corClassificacao else MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = textoGps, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onAlternarMedicao) {
                Text(text = if (emMedicao) "Parar Medição" else "Iniciar Medição")
            }
        }
    }
}
