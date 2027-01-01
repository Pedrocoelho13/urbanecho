// Referência: Retrofit — cliente HTTP REST para comunicação com a API (https://square.github.io/retrofit/)
// Referência: Gson — serialização e desserialização JSON de modelos REST (https://github.com/google/gson)

package com.example.urbanecho.dados.remoto

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Instância singleton para configuração do cliente HTTP REST
object ClienteRetrofit {
    private const val URL_BASE = "http://10.0.2.2:3000/api/"

    val instancia: ServicoApiRest by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicoApiRest::class.java)
    }
}