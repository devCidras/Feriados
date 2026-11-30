package com.example.feriados

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã com a lista de feriados.
@Composable
fun EcraFeriados() {
    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Título do ecrã, com letra de tamanho 24.
        Text(text = "Feriados", fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        // LazyColumn é uma lista com scroll que só desenha os elementos visíveis.
        // spacedBy deixa um espaço de 8dp entre os cartões.
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(feriadosExemplo) { feriado ->
                CartaoFeriado(feriado)
            }
        }
    }
}

// Um cartão da lista: o nome do feriado e a data por baixo.
@Composable
private fun CartaoFeriado(feriado: Feriado) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = feriado.nome, fontSize = 18.sp)
            Text(text = formatarData(feriado.data), fontSize = 14.sp)
        }
    }
}
