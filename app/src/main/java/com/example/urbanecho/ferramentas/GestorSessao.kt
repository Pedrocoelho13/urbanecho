package com.example.urbanecho.ferramentas

import android.content.Context

/**
 * Gere a sessão do utilizador autenticado e o respetivo token de acesso à API REST.
 */
class GestorSessao(contexto: Context) {
    private val preferencias = contexto.getSharedPreferences("sessao_urbanecho", Context.MODE_PRIVATE)

    fun guardarSessao(token: String, idUtilizador: Int, nomeUtilizador: String) {
        preferencias.edit()
            .putString("TOKEN_ACESSO", "Bearer $token")
            .putInt("ID_UTILIZADOR", idUtilizador)
            .putString("NOME_UTILIZADOR", nomeUtilizador)
            .apply()
    }

    fun obterToken(): String? = preferencias.getString("TOKEN_ACESSO", null)
    fun obterIdUtilizador(): Int = preferencias.getInt("ID_UTILIZADOR", -1)
    fun obterNomeUtilizador(): String = preferencias.getString("NOME_UTILIZADOR", "Utilizador") ?: "Utilizador"
    fun estaAutenticado(): Boolean = obterToken() != null

    fun terminarSessao() {
        preferencias.edit().clear().apply()
    }
}