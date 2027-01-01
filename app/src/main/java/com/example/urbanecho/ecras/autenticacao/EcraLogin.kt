// Referência: Retrofit — cliente HTTP REST para autenticação (https://square.github.io/retrofit/)
// Referência: Kotlin Coroutines — pedidos assíncronos de rede em Dispatchers.IO (https://kotlinlang.org/docs/coroutines-overview.html)
// Referência: Compose Material 3 — formulário, botão e indicador de carregamento (https://developer.android.com/develop/ui/compose/designsystems/material3)
// Referência: Material Icons Extended — ícones de visibilidade da palavra-passe (https://developer.android.com/jetpack/androidx/releases/compose-material)

package com.example.urbanecho.ecras.autenticacao

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.urbanecho.dados.remoto.ClienteRetrofit
import com.example.urbanecho.dados.remoto.PedidoLogin
import com.example.urbanecho.ferramentas.GestorSessao
import com.example.urbanecho.ferramentas.Validacoes
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EcraLogin(gestorSessao: GestorSessao, onLoginConcluido: () -> Unit, onAbrirSobre: () -> Unit) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var palavraPasse by remember { mutableStateOf("") }
    var mostrarPalavraPasse by remember { mutableStateOf(false) }
    var erroEmail by remember { mutableStateOf<String?>(null) }
    var erroPalavraPasse by remember { mutableStateOf<String?>(null) }
    var erroGeral by remember { mutableStateOf<String?>(null) }
    var aCarregar by remember { mutableStateOf(false) }

    fun submeterLogin() {
        val emailLimpo = email.trim()
        // Aplica Validacoes por campo para apresentar erros específicos em cada entrada
        erroEmail = Validacoes.validarCredenciaisLogin(emailLimpo, "0000")
        erroPalavraPasse = if (palavraPasse.isEmpty()) "A palavra-passe é obrigatória."
        else Validacoes.validarCredenciaisLogin("valido@urbanecho.pt", palavraPasse)
        erroGeral = null
        if (erroEmail != null || erroPalavraPasse != null || Validacoes.validarCredenciaisLogin(emailLimpo, palavraPasse) != null) return

        aCarregar = true
        scope.launch {
            try {
                val resposta = withContext(Dispatchers.IO) { ClienteRetrofit.instancia.autenticar(PedidoLogin(emailLimpo, palavraPasse)) }
                val corpo = resposta.body()
                if (resposta.isSuccessful && corpo != null && corpo.token.isNotBlank()) {
                    gestorSessao.guardarSessao(corpo.token, corpo.utilizadorId, corpo.nome)
                    onLoginConcluido()
                } else {
                    erroGeral = if (resposta.isSuccessful) "Resposta de autenticação inválida." else mensagemErroHttp(resposta.code())
                }
            } catch (_: SocketTimeoutException) {
                erroGeral = "Tempo de ligação esgotado. Tente novamente."
            } catch (_: IOException) {
                erroGeral = "Falha de rede. Verifique a ligação ao servidor."
            } catch (_: Exception) {
                erroGeral = "Erro inesperado ao iniciar sessão."
            } finally { aCarregar = false }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "UrbanEcho", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = email, onValueChange = { email = it; erroEmail = null; erroGeral = null },
                    label = { Text("Correio eletrónico") }, singleLine = true, enabled = !aCarregar,
                    isError = erroEmail != null, supportingText = erroEmail?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = palavraPasse, onValueChange = { palavraPasse = it; erroPalavraPasse = null; erroGeral = null },
                    label = { Text("Palavra-passe") }, singleLine = true, enabled = !aCarregar,
                    isError = erroPalavraPasse != null, supportingText = erroPalavraPasse?.let { { Text(it) } },
                    visualTransformation = if (mostrarPalavraPasse) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { mostrarPalavraPasse = !mostrarPalavraPasse }, enabled = !aCarregar) {
                            Icon(
                                imageVector = if (mostrarPalavraPasse) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (mostrarPalavraPasse) "Ocultar palavra-passe" else "Mostrar palavra-passe"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                erroGeral?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = ::submeterLogin, enabled = !aCarregar, modifier = Modifier.fillMaxWidth()) {
                    if (aCarregar) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Iniciar Sessão")
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onAbrirSobre, enabled = !aCarregar) { Text("Sobre a Aplicação") }
            }
        }
    }
}

private fun mensagemErroHttp(codigo: Int): String = when (codigo) {
    400 -> "Pedido inválido (400). Verifique os dados introduzidos."
    401 -> "Credenciais incorretas (401). Verifique o correio eletrónico e a palavra-passe."
    403 -> "Acesso recusado (403). A conta não tem permissão de acesso."
    500 -> "Erro interno do servidor (500). Tente novamente mais tarde."
    else -> "Erro ao autenticar (HTTP $codigo)."
}
