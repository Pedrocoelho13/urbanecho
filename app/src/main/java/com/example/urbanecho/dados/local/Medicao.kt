package com.example.urbanecho.dados.local

// Modelo local de uma medição sonora georreferenciada
data class Medicao(
    val idLocal: Long = 0,
    val idRemoto: Int? = null,
    val utilizadorId: Int = -1,
    val localDescricao: String,
    val decibeis: Double,
    val latitude: Double,
    val longitude: Double,
    val dataHora: String,
    val sincronizado: Boolean = false
)
