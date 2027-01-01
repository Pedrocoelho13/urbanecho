package com.example.urbanecho.dados.remoto

import retrofit2.Response
import retrofit2.http.*

/**
 * Interface Retrofit que define os pedidos HTTP REST para a API do UrbanEcho.
 * Biblioteca utilizada: Retrofit 2.9.0 (Square, Inc. - https://square.github.io/retrofit/)
 */
interface ServicoApiRest {

    @POST("auth/login")
    suspend fun autenticar(@Body pedido: PedidoLogin): Response<RespostaLogin>

    @POST("auth/registo")
    suspend fun registar(@Body pedido: PedidoRegisto): Response<RespostaLogin>

    @GET("medicoes")
    suspend fun obterMedicoes(@Header("Authorization") token: String): Response<List<MedicaoApiDto>>

    @POST("medicoes")
    suspend fun enviarMedicao(
        @Header("Authorization") token: String,
        @Body medicao: MedicaoApiDto
    ): Response<MedicaoApiDto>

    @PUT("medicoes/{id}")
    suspend fun editarMedicao(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body medicao: MedicaoApiDto
    ): Response<MedicaoApiDto>

    @DELETE("medicoes/{id}")
    suspend fun eliminarMedicao(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>
}