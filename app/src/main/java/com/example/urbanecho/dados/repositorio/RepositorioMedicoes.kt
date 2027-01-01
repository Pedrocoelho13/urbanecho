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
        // Associa o identificador da sessão ativa antes da inserção local
        val medicaoComUtilizador = medicao.copy(utilizadorId = sessao.obterIdUtilizador())
        val idInserido = dbLocal.inserirMedicao(medicaoComUtilizador)
        val medicaoGuardada = medicaoComUtilizador.copy(idLocal = idInserido)

        // Tenta sincronizar com a API REST quando existe token de sessão
        val token = sessao.obterToken() ?: return Result.success("Guardado localmente (modo offline).")

        return try {
            val dto = MedicaoApiDto(
                utilizadorId = medicaoGuardada.utilizadorId,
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