// Referência: Navigation Compose — gestão de rotas e grafo de navegação (https://developer.android.com/develop/ui/compose/navigation)
// Referência: Compose Material 3 — componentes Scaffold, TopAppBar, NavigationBar e Card (https://developer.android.com/develop/ui/compose/designsystems/material3)
// Referência: Material Icons Extended — ícones vetoriais da barra de navegação (https://developer.android.com/jetpack/androidx/releases/compose-material)

package com.example.urbanecho.ecras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.urbanecho.ecras.medidor.EcraMedidor

private enum class SeparadorNavegacao(
    val rota: String,
    val titulo: String,
    val descricao: String,
    val icone: ImageVector
) {
    MEDIDOR("medidor", "Medidor", "Medição em tempo real do nível de ruído ambiental em decibéis (dB).", Icons.Filled.GraphicEq),
    MAPA("mapa", "Mapa", "Visualização georreferenciada dos registos de ruído recolhidos na área urbana.", Icons.Filled.Map),
    HISTORICO("historico", "Histórico", "Consulta das medições sonoras guardadas localmente com data e localização.", Icons.Filled.History),
    SOBRE("sobre", "Sobre", "Informação sobre o projeto UrbanEcho, escala de decibéis e referências técnicas.", Icons.Filled.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavegacaoUrbanEcho() {
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val destinoAtual = entradaAtual?.destination
    val separadorAtual = SeparadorNavegacao.entries.firstOrNull { it.rota == destinoAtual?.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(text = separadorAtual?.titulo ?: "UrbanEcho") }) },
        bottomBar = {
            NavigationBar {
                SeparadorNavegacao.entries.forEach { separador ->
                    val selecionado = destinoAtual?.hierarchy?.any { it.route == separador.rota } == true
                    NavigationBarItem(
                        selected = selecionado,
                        onClick = {
                            // Preserva o estado de cada separador sem duplicar entradas na pilha
                            navController.navigate(separador.rota) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = separador.icone, contentDescription = separador.titulo) },
                        label = { Text(text = separador.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SeparadorNavegacao.MEDIDOR.rota,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(SeparadorNavegacao.MEDIDOR.rota) { EcraMedidor() }
            composable(SeparadorNavegacao.MAPA.rota) { EcraPlaceholder(SeparadorNavegacao.MAPA) }
            composable(SeparadorNavegacao.HISTORICO.rota) { EcraPlaceholder(SeparadorNavegacao.HISTORICO) }
            composable(SeparadorNavegacao.SOBRE.rota) { EcraPlaceholder(SeparadorNavegacao.SOBRE) }
        }
    }
}

@Composable
private fun EcraPlaceholder(separador: SeparadorNavegacao) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = separador.icone,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = separador.titulo, style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = separador.descricao,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
