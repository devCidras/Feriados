package com.example.feriados

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã com o detalhe do feriado escolhido na lista.
// feriado é null quando ainda não se escolheu nenhum (ex.: ao abrir pelo botão da barra).
@Composable
fun EcraDetalhe(feriado: Feriado?) {
    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Título do ecrã, com letra de tamanho 24.
        Text(text = "Detalhe", fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        if (feriado == null) {
            Text(text = "Escolhe um feriado na lista.")
        } else {
            Text(text = feriado.nome, fontSize = 18.sp)
            Text(text = formatarData(feriado.data), fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            Text(text = descricoes[feriado.nome] ?: "Sem descrição para este feriado.")
        }
    }
}
