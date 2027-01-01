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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.urbanecho.ecras.autenticacao.EcraLogin
import com.example.urbanecho.ecras.autenticacao.EcraRegisto
import com.example.urbanecho.ecras.historico.EcraHistorico
import com.example.urbanecho.ecras.medidor.EcraMedidor
import com.example.urbanecho.ferramentas.GestorSessao

private const val ROTA_LOGIN = "login"
private const val ROTA_REGISTO = "registo"

private enum class SeparadorNavegacao(
    val rota: String,
    val titulo: String,
    val descricao: String,
    val icone: ImageVector
) {
    MEDIDOR(
        rota = "medidor",
        titulo = "Medidor",
        descricao = "Medição em tempo real do nível de ruído ambiental em decibéis (dB).",
        icone = Icons.Filled.GraphicEq
    ),
    MAPA(
        rota = "mapa",
        titulo = "Mapa",
        descricao = "Visualização georreferenciada dos registos de ruído recolhidos na área urbana.",
        icone = Icons.Filled.Map
    ),
    HISTORICO(
        rota = "historico",
        titulo = "Histórico",
        descricao = "Consulta das medições sonoras guardadas localmente com data e localização.",
        icone = Icons.Filled.History
    ),
    SOBRE(
        rota = "sobre",
        titulo = "Sobre",
        descricao = "Informação sobre o projeto UrbanEcho, escala de decibéis e referências técnicas.",
        icone = Icons.Filled.Info
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavegacaoUrbanEcho() {
    val context = LocalContext.current
    val gestorSessao = remember(context) { GestorSessao(context) }

    var autenticado by remember { mutableStateOf(gestorSessao.estaAutenticado()) }
    var confirmarSaida by remember { mutableStateOf(false) }

    val destinoInicial = remember {
        if (autenticado) {
            SeparadorNavegacao.MEDIDOR.rota
        } else {
            ROTA_LOGIN
        }
    }
    val navController = rememberNavController()
    val entradaAtual by navController.currentBackStackEntryAsState()
    val destinoAtual = entradaAtual?.destination
    val rotaAtual = destinoAtual?.route
    val separadorAtual = SeparadorNavegacao.entries.firstOrNull { it.rota == rotaAtual }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    val tituloBarra = when (rotaAtual) {
                        ROTA_LOGIN -> "Iniciar Sessão"
                        ROTA_REGISTO -> "Criar Conta"
                        else -> separadorAtual?.titulo ?: "UrbanEcho"
                    }
                    Text(text = tituloBarra)
                },
                navigationIcon = {
                    val mostrarBotaoVoltar = !autenticado &&
                        (rotaAtual == SeparadorNavegacao.SOBRE.rota || rotaAtual == ROTA_REGISTO)
                    if (mostrarBotaoVoltar) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar"
                            )
                        }
                    }
                },
                actions = {
                    if (autenticado) {
                        IconButton(onClick = { confirmarSaida = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Terminar Sessão"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (autenticado) {
                NavigationBar {
                    SeparadorNavegacao.entries.forEach { separador ->
                        val selecionado = destinoAtual?.hierarchy?.any { it.route == separador.rota } == true
                        NavigationBarItem(
                            selected = selecionado,
                            onClick = {
                                // Preserva o estado de cada separador sem duplicar entradas na pilha
                                navController.navigate(separador.rota) {
                                    popUpTo(SeparadorNavegacao.MEDIDOR.rota) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = separador.icone,
                                    contentDescription = separador.titulo
                                )
                            },
                            label = { Text(text = separador.titulo) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = destinoInicial,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ROTA_LOGIN) {
                EcraLogin(
                    gestorSessao = gestorSessao,
                    onLoginConcluido = {
                        autenticado = true
                        navController.navigate(SeparadorNavegacao.MEDIDOR.rota) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    },
                    onAbrirRegisto = {
                        navController.navigate(ROTA_REGISTO)
                    },
                    onAbrirSobre = {
                        navController.navigate(SeparadorNavegacao.SOBRE.rota)
                    }
                )
            }
            composable(ROTA_REGISTO) {
                EcraRegisto(
                    gestorSessao = gestorSessao,
                    onRegistoConcluido = {
                        autenticado = true
                        // Limpa rotas de autenticação da pilha após registo concluído
                        navController.navigate(SeparadorNavegacao.MEDIDOR.rota) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    },
                    onVoltarLogin = {
                        navController.popBackStack()
                    }
                )
            }
            composable(SeparadorNavegacao.MEDIDOR.rota) {
                EcraMedidor()
            }
            composable(SeparadorNavegacao.MAPA.rota) {
                EcraPlaceholder(SeparadorNavegacao.MAPA)
            }
            composable(SeparadorNavegacao.HISTORICO.rota) {
                EcraHistorico()
            }
            composable(SeparadorNavegacao.SOBRE.rota) {
                EcraPlaceholder(SeparadorNavegacao.SOBRE)
            }
        }
    }

    if (confirmarSaida) {
        AlertDialog(
            onDismissRequest = { confirmarSaida = false },
            title = { Text(text = "Terminar Sessão") },
            text = { Text(text = "Pretende terminar a sessão atual?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarSaida = false
                        gestorSessao.terminarSessao()
                        autenticado = false
                        navController.navigate(ROTA_LOGIN) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    }
                ) {
                    Text(text = "Terminar Sessão")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSaida = false }) {
                    Text(text = "Cancelar")
                }
            }
        )
    }
}

@Composable
private fun EcraPlaceholder(separador: SeparadorNavegacao) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = separador.icone,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = separador.titulo,
                    style = MaterialTheme.typography.headlineSmall
                )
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
