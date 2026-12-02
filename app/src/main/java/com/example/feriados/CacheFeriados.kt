package com.example.feriados

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken

// Guarda no telemóvel a última lista de feriados obtida da API,
// para a app a conseguir mostrar quando não há internet.
class CacheFeriados(contexto: Context) {
    // SharedPreferences guarda pares chave/valor num ficheiro privado da app.
    private val preferencias = contexto.getSharedPreferences("cache_feriados", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Guarda a lista em JSON. O apply() grava em segundo plano, sem bloquear a app.
    fun guardar(feriados: List<Feriado>) {
        preferencias.edit().putString(CHAVE, gson.toJson(feriados)).apply()
    }

    // Devolve a lista guardada, ou uma lista vazia se ainda não há nada (ou se o texto estiver estragado).
    fun ler(): List<Feriado> {
        val json = preferencias.getString(CHAVE, null) ?: return emptyList()
        return try {
            gson.fromJson<List<Feriado>>(json, object : TypeToken<List<Feriado>>() {}.type)
                ?: emptyList()
        } catch (e: JsonParseException) {
            emptyList()
        }
    }

    private companion object {
        const val CHAVE = "feriados"
    }
}
