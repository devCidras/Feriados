package com.example.feriados

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.util.UUID

// O que a pessoa quer fazer num feriado. O id distingue planos iguais.
data class Plano(val id: String, val feriado: Feriado, val texto: String)

// Guarda os planos (por agora só em memória: perdem-se quando a app fecha).
internal class PlanosViewModel : ViewModel() {
    var planos by mutableStateOf<List<Plano>>(emptyList())
        private set

    fun adicionar(feriado: Feriado, texto: String) {
        val novo = Plano(UUID.randomUUID().toString(), feriado, texto.trim())
        // Os planos ficam ordenados pela data do feriado.
        planos = (planos + novo).sortedBy { it.feriado.data }
    }
}
