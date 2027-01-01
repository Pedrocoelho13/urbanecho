package com.example.urbanecho.dados.remoto

data class PedidoLogin(
    val email: String,
    val password: String
)

data class PedidoRegisto(
    val nome: String,
    val email: String,
    val password: String
)

data class RespostaLogin(
    val token: String,
    val utilizadorId: Int,
    val nome: String
)

data class MedicaoApiDto(
    val id: Int? = null,
    val utilizadorId: Int,
    val localDescricao: String,
    val decibeis: Double,
    val latitude: Double,
    val longitude: Double,
    val dataHora: String
)