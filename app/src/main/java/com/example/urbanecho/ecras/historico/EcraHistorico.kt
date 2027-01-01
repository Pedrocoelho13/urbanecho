// Referência: Compose Material 3 — componentes Card, CircularProgressIndicator e Text (https://developer.android.com/develop/ui/compose/designsystems/material3)
// Referência: Compose Foundation — listagem de registos com LazyColumn (https://developer.android.com/develop/ui/compose/lists)
// Referência: Kotlin Coroutines — leitura assíncrona da base de dados em Dispatchers.IO (https://kotlinlang.org/docs/coroutines-overview.html)

package com.example.urbanecho.ecras.historico

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.urbanecho.dados.local.Medicao
import com.example.urbanecho.dados.repositorio.RepositorioMedicoes
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Classifica o patamar de ruído em texto e cor para apresentação no histórico
private fun obterPatamarRuido(decibeis: Double): Pair<String, Color> {
    return when {
        decibeis < 45.0 -> "Silencioso" to Color(0xFF2E7D32)
        decibeis < 65.0 -> "Moderado" to Color(0xFFF57F17)
        decibeis < 80.0 -> "Elevado" to Color(0xFFE65100)
        else -> "Crítico" to Color(0xFFC62828)
    }
}

@Composable
fun EcraHistorico() {
    val context = LocalContext.current
    val repositorio = remember(context) { RepositorioMedicoes(context) }

    var medicoes by remember { mutableStateOf<List<Medicao>>(emptyList()) }
    var aCarregar by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val registos = withContext(Dispatchers.IO) {
            repositorio.listarLocais()
        }
        medicoes = registos
        aCarregar = false
    }

    if (aCarregar) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (medicoes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Ainda não existem medições registadas.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = medicoes,
                key = { medicao -> medicao.idLocal }
            ) { medicao ->
                CartaoHistoricoMedicao(medicao = medicao)
            }
        }
    }
}

@Composable
private fun CartaoHistoricoMedicao(medicao: Medicao) {
    val (patamar, corPatamar) = obterPatamarRuido(medicao.decibeis)
    val estadoSincronizacao = if (medicao.sincronizado) {
        "Sincronizado"
    } else {
        "Pendente de sincronização"
    }
    val corEstado = if (medicao.sincronizado) {
        Color(0xFF2E7D32)
    } else {
        Color(0xFFE65100)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = medicao.localDescricao,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f dB", medicao.decibeis),
                    style = MaterialTheme.typography.headlineSmall,
                    color = corPatamar
                )
                Text(
                    text = patamar,
                    style = MaterialTheme.typography.titleSmall,
                    color = corPatamar
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = String.format(Locale.US, "GPS: %.5f, %.5f", medicao.latitude, medicao.longitude),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Data: ${medicao.dataHora.replace('T', ' ')}",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = estadoSincronizacao,
                style = MaterialTheme.typography.labelMedium,
                color = corEstado
            )
        }
    }
}
