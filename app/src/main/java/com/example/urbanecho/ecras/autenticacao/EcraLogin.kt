// Referência: Retrofit — cliente HTTP REST para autenticação (https://square.github.io/retrofit/)
// Referência: Kotlin Coroutines — pedidos assíncronos de rede em Dispatchers.IO (https://kotlinlang.org/docs/coroutines-overview.html)
// Referência: Compose Material 3 — formulário, botão e indicador de carregamento (https://developer.android.com/develop/ui/compose/designsystems/material3)
// Referência: Material Icons Extended — ícones de visibilidade da palavra-passe (https://developer.android.com/jetpack/androidx/releases/compose-material)

package com.example.urbanecho.ecras.autenticacao

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
fun EcraLogin(
    gestorSessao: GestorSessao,
    onLoginConcluido: () -> Unit,
    onAbrirRegisto: () -> Unit,
    onAbrirSobre: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var palavraPasse by remember { mutableStateOf("") }
    var mostrarPalavraPasse by remember { mutableStateOf(false) }

    var erroEmail by remember { mutableStateOf<String?>(null) }
    var erroPalavraPasse by remember { mutableStateOf<String?>(null) }
    var erroGeral by remember { mutableStateOf<String?>(null) }
    var aCarregar by remember { mutableStateOf(false) }

    fun validarCampos(): Boolean {
        val emailLimpo = email.trim()

        erroEmail = when {
            emailLimpo.isEmpty() -> "O endereço de correio eletrónico é obrigatório."
            !Patterns.EMAIL_ADDRESS.matcher(emailLimpo).matches() -> "Formato de correio eletrónico inválido."
            else -> null
        }
        erroPalavraPasse = when {
            palavraPasse.isEmpty() -> "A palavra-passe é obrigatória."
            palavraPasse.length < 4 -> "A palavra-passe deve ter pelo menos 4 caracteres."
            else -> null
        }
        erroGeral = null

        val erroCredenciais = Validacoes.validarCredenciaisLogin(emailLimpo, palavraPasse)
        if (erroEmail == null && erroPalavraPasse == null && erroCredenciais != null) {
            erroGeral = erroCredenciais
        }

        return erroEmail == null && erroPalavraPasse == null && erroGeral == null
    }

    fun submeterLogin() {
        if (!validarCampos()) {
            return
        }

        val emailLimpo = email.trim()
        aCarregar = true

        scope.launch {
            try {
                val resposta = withContext(Dispatchers.IO) {
                    ClienteRetrofit.instancia.autenticar(
                        PedidoLogin(
                            email = emailLimpo,
                            password = palavraPasse
                        )
                    )
                }
                val corpo = resposta.body()

                if (resposta.isSuccessful && corpo != null && corpo.token.isNotBlank()) {
                    gestorSessao.guardarSessao(corpo.token, corpo.utilizadorId, corpo.nome)
                    onLoginConcluido()
                } else if (resposta.isSuccessful) {
                    erroGeral = "Resposta de autenticação inválida."
                } else {
                    erroGeral = mensagemErroHttp(resposta.code())
                }
            } catch (_: SocketTimeoutException) {
                erroGeral = "Tempo de ligação esgotado. Tente novamente."
            } catch (_: IOException) {
                erroGeral = "Falha de rede. Verifique a ligação ao servidor."
            } catch (_: Exception) {
                erroGeral = "Erro inesperado ao iniciar sessão."
            } finally {
                aCarregar = false
            }
        }
    }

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
                Text(
                    text = "UrbanEcho",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        erroEmail = null
                        erroGeral = null
                    },
                    label = { Text("Correio eletrónico") },
                    singleLine = true,
                    enabled = !aCarregar,
                    isError = erroEmail != null,
                    supportingText = {
                        val erro = erroEmail
                        if (erro != null) {
                            Text(text = erro)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = palavraPasse,
                    onValueChange = {
                        palavraPasse = it
                        erroPalavraPasse = null
                        erroGeral = null
                    },
                    label = { Text("Palavra-passe") },
                    singleLine = true,
                    enabled = !aCarregar,
                    isError = erroPalavraPasse != null,
                    supportingText = {
                        val erro = erroPalavraPasse
                        if (erro != null) {
                            Text(text = erro)
                        }
                    },
                    visualTransformation = if (mostrarPalavraPasse) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(
                            onClick = { mostrarPalavraPasse = !mostrarPalavraPasse },
                            enabled = !aCarregar
                        ) {
                            Icon(
                                imageVector = if (mostrarPalavraPasse) {
                                    Icons.Filled.VisibilityOff
                                } else {
                                    Icons.Filled.Visibility
                                },
                                contentDescription = if (mostrarPalavraPasse) {
                                    "Ocultar palavra-passe"
                                } else {
                                    "Mostrar palavra-passe"
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                val mensagemErro = erroGeral
                if (mensagemErro != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = mensagemErro,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { submeterLogin() },
                    enabled = !aCarregar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (aCarregar) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Iniciar Sessão")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onAbrirRegisto,
                    enabled = !aCarregar
                ) {
                    Text("Criar Conta")
                }

                TextButton(
                    onClick = onAbrirSobre,
                    enabled = !aCarregar
                ) {
                    Text("Sobre a Aplicação")
                }
            }
        }
    }
}

private fun mensagemErroHttp(codigo: Int): String {
    return when (codigo) {
        400 -> "Pedido inválido (400). Verifique os dados introduzidos."
        401 -> "Credenciais incorretas (401). Verifique o correio eletrónico e a palavra-passe."
        403 -> "Acesso recusado (403). A conta não tem permissão de acesso."
        500 -> "Erro interno do servidor (500). Tente novamente mais tarde."
        else -> "Erro ao autenticar (HTTP $codigo)."
    }
}
