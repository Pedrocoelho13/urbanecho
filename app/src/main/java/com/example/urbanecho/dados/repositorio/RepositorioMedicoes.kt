package com.example.urbanecho.dados.repositorio

import android.content.Context
import com.example.urbanecho.dados.local.BaseDadosLocal
import com.example.urbanecho.dados.local.Medicao
import com.example.urbanecho.dados.remoto.ClienteRetrofit
import com.example.urbanecho.dados.remoto.MedicaoApiDto
import com.example.urbanecho.ferramentas.GestorSessao

/**
 * Coordena o armazenamento local (SQLite) e a sincronização com a API REST.
 * Garante que o utilizador nunca perde dados mesmo sem ligação à internet.
 */
class RepositorioMedicoes(contexto: Context) {
    private val dbLocal = BaseDadosLocal(contexto)
    private val sessao = GestorSessao(contexto)
    private val api = ClienteRetrofit.instancia

    fun listarLocais(): List<Medicao> = dbLocal.listarTodasMedicoes()

    suspend fun registarMedicao(medicao: Medicao): Result<String> {
        // 1. Guarda sempre primeiro na base de dados local
        val idInserido = dbLocal.inserirMedicao(medicao)
        val medicaoGuardada = medicao.copy(idLocal = idInserido)

        // 2. Tenta sincronizar com a API REST se o utilizador estiver autenticado
        val token = sessao.obterToken() ?: return Result.success("Guardado localmente (modo offline).")

        return try {
            val dto = MedicaoApiDto(
                utilizadorId = sessao.obterIdUtilizador(),
                localDescricao = medicaoGuardada.localDescricao,
                decibeis = medicaoGuardada.decibeis,
                latitude = medicaoGuardada.latitude,
                longitude = medicaoGuardada.longitude,
                dataHora = medicaoGuardada.dataHora
            )
            val resposta = api.enviarMedicao(token, dto)
            if (resposta.isSuccessful && resposta.body() != null) {
                dbLocal.atualizarMedicao(
                    medicaoGuardada.copy(idRemoto = resposta.body()!!.id, sincronizado = true)
                )
                Result.success("Medição registada e sincronizada com o servidor!")
            } else {
                Result.success("Guardado localmente. Falha ao sincronizar com a API (Código ${resposta.code()}).")
            }
        } catch (e: Exception) {
            Result.success("Guardado localmente (sem ligação ao servidor).")
        }
    }

    suspend fun editarMedicao(medicao: Medicao, novaDescricao: String): Result<String> {
        val atualizada = medicao.copy(localDescricao = novaDescricao)
        dbLocal.atualizarMedicao(atualizada)

        val token = sessao.obterToken()
        if (token != null && medicao.idRemoto != null) {
            try {
                val dto = MedicaoApiDto(
                    id = medicao.idRemoto,
                    utilizadorId = sessao.obterIdUtilizador(),
                    localDescricao = novaDescricao,
                    decibeis = medicao.decibeis,
                    latitude = medicao.latitude,
                    longitude = medicao.longitude,
                    dataHora = medicao.dataHora
                )
                api.editarMedicao(token, medicao.idRemoto, dto)
            } catch (_: Exception) { /* Mantém alteração local */ }
        }
        return Result.success("Registo atualizado com sucesso.")
    }

    suspend fun eliminarMedicao(medicao: Medicao): Result<String> {
        dbLocal.eliminarMedicao(medicao.idLocal)

        val token = sessao.obterToken()
        if (token != null && medicao.idRemoto != null) {
            try {
                api.eliminarMedicao(token, medicao.idRemoto)
            } catch (_: Exception) { /* Mantém remoção local */ }
        }
        return Result.success("Registo eliminado.")
    }
}