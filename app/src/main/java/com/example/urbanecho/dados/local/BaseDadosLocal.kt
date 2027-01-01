// Referência: Android SQLiteOpenHelper — gestão da base de dados SQLite local (https://developer.android.com/reference/android/database/sqlite/SQLiteOpenHelper)

package com.example.urbanecho.dados.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Gere a base de dados SQLite local para persistência offline das medições
class BaseDadosLocal(contexto: Context) : SQLiteOpenHelper(contexto, "urbanecho.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        val criarTabela = """
            CREATE TABLE medicoes (
                id_local INTEGER PRIMARY KEY AUTOINCREMENT,
                id_remoto INTEGER,
                utilizador_id INTEGER NOT NULL DEFAULT -1,
                local_descricao TEXT NOT NULL,
                decibeis REAL NOT NULL,
                latitude REAL NOT NULL,
                longitude REAL NOT NULL,
                data_hora TEXT NOT NULL,
                sincronizado INTEGER DEFAULT 0
            )
        """.trimIndent()
        db.execSQL(criarTabela)
    }

    override fun onUpgrade(db: SQLiteDatabase, versaoAntiga: Int, versaoNova: Int) {
        db.execSQL("DROP TABLE IF EXISTS medicoes")
        onCreate(db)
    }

    fun inserirMedicao(medicao: Medicao): Long {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put("id_remoto", medicao.idRemoto)
            put("utilizador_id", medicao.utilizadorId)
            put("local_descricao", medicao.localDescricao)
            put("decibeis", medicao.decibeis)
            put("latitude", medicao.latitude)
            put("longitude", medicao.longitude)
            put("data_hora", medicao.dataHora)
            put("sincronizado", if (medicao.sincronizado) 1 else 0)
        }
        return db.insert("medicoes", null, valores)
    }

    fun listarTodasMedicoes(): List<Medicao> {
        val lista = mutableListOf<Medicao>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM medicoes ORDER BY id_local DESC", null)

        cursor.use {
            if (it.moveToFirst()) {
                val idxIdLocal = it.getColumnIndexOrThrow("id_local")
                val idxIdRemoto = it.getColumnIndexOrThrow("id_remoto")
                val idxUtilizadorId = it.getColumnIndexOrThrow("utilizador_id")
                val idxDescricao = it.getColumnIndexOrThrow("local_descricao")
                val idxDecibeis = it.getColumnIndexOrThrow("decibeis")
                val idxLatitude = it.getColumnIndexOrThrow("latitude")
                val idxLongitude = it.getColumnIndexOrThrow("longitude")
                val idxDataHora = it.getColumnIndexOrThrow("data_hora")
                val idxSincronizado = it.getColumnIndexOrThrow("sincronizado")

                do {
                    val idRemoto = if (it.isNull(idxIdRemoto)) {
                        null
                    } else {
                        it.getInt(idxIdRemoto)
                    }
                    lista.add(
                        Medicao(
                            idLocal = it.getLong(idxIdLocal),
                            idRemoto = idRemoto,
                            utilizadorId = it.getInt(idxUtilizadorId),
                            localDescricao = it.getString(idxDescricao),
                            decibeis = it.getDouble(idxDecibeis),
                            latitude = it.getDouble(idxLatitude),
                            longitude = it.getDouble(idxLongitude),
                            dataHora = it.getString(idxDataHora),
                            sincronizado = it.getInt(idxSincronizado) == 1
                        )
                    )
                } while (it.moveToNext())
            }
        }
        return lista
    }

    fun atualizarMedicao(medicao: Medicao): Int {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put("id_remoto", medicao.idRemoto)
            put("local_descricao", medicao.localDescricao)
            put("decibeis", medicao.decibeis)
            put("sincronizado", if (medicao.sincronizado) 1 else 0)
        }
        return db.update("medicoes", valores, "id_local = ?", arrayOf(medicao.idLocal.toString()))
    }

    fun eliminarMedicao(idLocal: Long): Int {
        val db = writableDatabase
        return db.delete("medicoes", "id_local = ?", arrayOf(idLocal.toString()))
    }
}
