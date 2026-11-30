package com.example.feriados

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

// O que a pessoa quer fazer num feriado. O id distingue planos iguais.
data class Plano(val id: String, val feriado: Feriado, val texto: String)

private const val CHAVE_PLANOS = "planos"

// Mostra os planos e guarda-os no telemóvel. "guardados" é o ficheiro de preferências de uma conta.
internal class PlanosViewModel(private val guardados: SharedPreferences) : ViewModel() {
    var planos by mutableStateOf(ler())
        private set

    fun adicionar(feriado: Feriado, texto: String) {
        val novo = Plano(UUID.randomUUID().toString(), feriado, texto.trim())
        // Os planos ficam ordenados pela data do feriado.
        planos = (planos + novo).sortedBy { it.feriado.data }
        gravar()
    }

    fun apagar(id: String) {
        planos = planos.filterNot { it.id == id }
        gravar()
    }

    // Lê a lista guardada como texto JSON. Na primeira vez está vazia.
    private fun ler(): List<Plano> {
        val lista = JSONArray(guardados.getString(CHAVE_PLANOS, "[]"))
        return (0 until lista.length()).map { posicao ->
            val item = lista.getJSONObject(posicao)
            Plano(
                id = item.getString("id"),
                feriado = Feriado(item.getString("nome"), item.getString("data")),
                texto = item.getString("texto")
            )
        }
    }

    private fun gravar() {
        val lista = JSONArray()
        planos.forEach { plano ->
            lista.put(
                JSONObject()
                    .put("id", plano.id)
                    .put("nome", plano.feriado.nome)
                    .put("data", plano.feriado.data)
                    .put("texto", plano.texto)
            )
        }
        // apply() grava em segundo plano, sem bloquear o ecrã.
        guardados.edit().putString(CHAVE_PLANOS, lista.toString()).apply()
    }
}
