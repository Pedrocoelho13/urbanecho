package com.example.urbanecho.dados.remoto

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Instância Singleton para configurar a ligação à API REST.
 */
object ClienteRetrofit {
    // NOTA: Substituir pelo endereço real da vossa API REST (ex: http://10.0.2.2:3000/api/ para servidor local no emulador)
    private const val URL_BASE = "http://10.0.2.2:3000/api/"

    val instancia: ServicoApiRest by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicoApiRest::class.java)
    }
}