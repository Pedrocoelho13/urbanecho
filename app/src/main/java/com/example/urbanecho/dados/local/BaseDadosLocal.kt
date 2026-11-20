package com.example.urbanecho.dados.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Base de dados SQLite local nativa para guardar as medições de ruído no dispositivo,
 * garantindo o funcionamento offline conforme exigido no enunciado.
 */
class BaseDadosLocal(contexto: Context) : SQLiteOpenHelper(contexto, "urbanecho.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        val criarTabela = """
            CREATE TABLE medicoes (
                id_local INTEGER PRIMARY KEY AUTOINCREMENT,
                id_remoto INTEGER,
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

        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    Medicao(
                        idLocal = cursor.getLong(cursor.getColumnIndexOrThrow("id_local")),
                        idRemoto = if (cursor.isNull(cursor.getColumnIndexOrThrow("id_remoto"))) null else cursor.getInt(cursor.getColumnIndexOrThrow("id_remoto")),
                        localDescricao = cursor.getString(cursor.getColumnIndexOrThrow("local_descricao")),
                        decibeis = cursor.getDouble(cursor.getColumnIndexOrThrow("decibeis")),
                        latitude = cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                        longitude = cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")),
                        dataHora = cursor.getString(cursor.getColumnIndexOrThrow("data_hora")),
                        sincronizado = cursor.getInt(cursor.getColumnIndexOrThrow("sincronizado")) == 1
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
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