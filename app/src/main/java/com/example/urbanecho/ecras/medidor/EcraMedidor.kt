// Referência: Activity Compose — pedido de permissões com rememberLauncherForActivityResult (https://developer.android.com/jetpack/androidx/releases/activity)
// Referência: AndroidX Core — verificação de permissões com ContextCompat (https://developer.android.com/jetpack/androidx/releases/core)
// Referência: Compose Material 3 — componentes Column, Card, Text, Button e Spacer (https://developer.android.com/develop/ui/compose/designsystems/material3)

package com.example.urbanecho.ecras.medidor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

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

@Composable
fun EcraMedidor() {
    val context = LocalContext.current
    var permissoesConcedidas by remember { mutableStateOf(obterPermissoesEmFalta(context).isEmpty()) }
    var pedidoRecusado by remember { mutableStateOf(false) }
    var emMedicao by remember { mutableStateOf(false) }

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
            CartaoMedidor(emMedicao = emMedicao, onAlternarMedicao = { emMedicao = !emMedicao })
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
private fun CartaoMedidor(emMedicao: Boolean, onAlternarMedicao: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "0.0 dB", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (emMedicao) "Medição em curso" else "Aguardando medição",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "GPS: --, --", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onAlternarMedicao) {
                Text(text = if (emMedicao) "Parar Medição" else "Iniciar Medição")
            }
        }
    }
}
