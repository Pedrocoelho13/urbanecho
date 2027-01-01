// Referência: Retrofit — pedido HTTP REST de registo de utilizador (https://square.github.io/retrofit/)
// Referência: Kotlin Coroutines — execução assíncrona em Dispatchers.IO (https://kotlinlang.org/docs/coroutines-overview.html)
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.urbanecho.dados.remoto.PedidoRegisto
import com.example.urbanecho.ferramentas.GestorSessao
import java.io.IOException
import java.net.SocketTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun EcraRegisto(
    gestorSessao: GestorSessao,
    onRegistoConcluido: () -> Unit,
    onVoltarLogin: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var palavraPasse by remember { mutableStateOf("") }
    var confirmarPasse by remember { mutableStateOf("") }

    var mostrarPasse by remember { mutableStateOf(false) }
    var mostrarConfirmacao by remember { mutableStateOf(false) }

    var erroNome by remember { mutableStateOf<String?>(null) }
    var erroEmail by remember { mutableStateOf<String?>(null) }
    var erroPasse by remember { mutableStateOf<String?>(null) }
    var erroConfirmacao by remember { mutableStateOf<String?>(null) }
    var erroGeral by remember { mutableStateOf<String?>(null) }
    var aCarregar by remember { mutableStateOf(false) }

    fun validarCampos(): Boolean {
        val nomeLimpo = nome.trim()
        val emailLimpo = email.trim()

        erroNome = if (nomeLimpo.isEmpty()) "O nome é obrigatório." else null
        erroEmail = when {
            emailLimpo.isEmpty() -> "O email é obrigatório."
            !Patterns.EMAIL_ADDRESS.matcher(emailLimpo).matches() -> "Introduza um email válido."
            else -> null
        }
        erroPasse = if (palavraPasse.length < 6) {
            "A palavra-passe deve ter pelo menos 6 caracteres."
        } else {
            null
        }
        erroConfirmacao = if (confirmarPasse != palavraPasse) {
            "As palavras-passe não coincidem."
        } else {
            null
        }
        erroGeral = null

        return erroNome == null && erroEmail == null && erroPasse == null && erroConfirmacao == null
    }

    fun submeterRegisto() {
        if (!validarCampos()) return

        aCarregar = true
        scope.launch {
            try {
                val pedido = PedidoRegisto(
                    nome = nome.trim(),
                    email = email.trim(),
                    password = palavraPasse
                )
                val resposta = withContext(Dispatchers.IO) {
                    ClienteRetrofit.instancia.registar(pedido)
                }
                val corpo = resposta.body()

                if (resposta.isSuccessful && corpo != null && corpo.token.isNotBlank()) {
                    gestorSessao.guardarSessao(corpo.token, corpo.utilizadorId, corpo.nome)
                    onRegistoConcluido()
                } else if (resposta.isSuccessful) {
                    erroGeral = "Resposta de registo inválida."
                } else {
                    erroGeral = mensagemErroRegisto(resposta.code())
                }
            } catch (e: SocketTimeoutException) {
                erroGeral = "Tempo de ligação esgotado. Tente novamente."
            } catch (e: IOException) {
                erroGeral = "Falha de rede. Verifique a ligação ao servidor."
            } catch (e: Exception) {
                erroGeral = "Erro inesperado ao criar conta."
            } finally {
                aCarregar = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
                    text = "Criar Conta",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        nome = it
                        erroNome = null
                        erroGeral = null
                    },
                    label = { Text("Nome") },
                    singleLine = true,
                    enabled = !aCarregar,
                    isError = erroNome != null,
                    supportingText = {
                        if (erroNome != null) {
                            Text(text = erroNome!!)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        erroEmail = null
                        erroGeral = null
                    },
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !aCarregar,
                    isError = erroEmail != null,
                    supportingText = {
                        if (erroEmail != null) {
                            Text(text = erroEmail!!)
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
                        erroPasse = null
                        erroGeral = null
                    },
                    label = { Text("Palavra-passe") },
                    singleLine = true,
                    enabled = !aCarregar,
                    isError = erroPasse != null,
                    supportingText = {
                        if (erroPasse != null) {
                            Text(text = erroPasse!!)
                        }
                    },
                    visualTransformation = if (mostrarPasse) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(
                            onClick = { mostrarPasse = !mostrarPasse },
                            enabled = !aCarregar
                        ) {
                            Icon(
                                imageVector = if (mostrarPasse) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (mostrarPasse) "Ocultar palavra-passe" else "Mostrar palavra-passe"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = confirmarPasse,
                    onValueChange = {
                        confirmarPasse = it
                        erroConfirmacao = null
                        erroGeral = null
                    },
                    label = { Text("Confirmar palavra-passe") },
                    singleLine = true,
                    enabled = !aCarregar,
                    isError = erroConfirmacao != null,
                    supportingText = {
                        if (erroConfirmacao != null) {
                            Text(text = erroConfirmacao!!)
                        }
                    },
                    visualTransformation = if (mostrarConfirmacao) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(
                            onClick = { mostrarConfirmacao = !mostrarConfirmacao },
                            enabled = !aCarregar
                        ) {
                            Icon(
                                imageVector = if (mostrarConfirmacao) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (mostrarConfirmacao) "Ocultar palavra-passe" else "Mostrar palavra-passe"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (erroGeral != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = erroGeral!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { submeterRegisto() },
                    enabled = !aCarregar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (aCarregar) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Criar Conta")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onVoltarLogin,
                    enabled = !aCarregar
                ) {
                    Text("Já tem conta? Iniciar Sessão")
                }
            }
        }
    }
}

private fun mensagemErroRegisto(codigo: Int): String {
    return when (codigo) {
        400 -> "Dados inválidos (400). Verifique os campos preenchidos."
        409 -> "Este email já está registado (409)."
        500 -> "Erro interno do servidor (500). Tente novamente mais tarde."
        else -> "Erro ao criar conta (HTTP $codigo)."
    }
}