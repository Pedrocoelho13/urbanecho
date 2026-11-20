package com.example.urbanecho.dados.local

/**
 * Representa uma medição de ruído urbano (utilizada tanto localmente como na API).
 */
data class Medicao(
    val idLocal: Long = 0,
    val idRemoto: Int? = null,
    val localDescricao: String,
    val decibeis: Double,
    val latitude: Double,
    val longitude: Double,
    val dataHora: String,
    val sincronizado: Boolean = false
)