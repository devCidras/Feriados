package com.example.feriados

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã que vai mostrar o detalhe de um feriado (por agora só tem o título).
@Composable
fun EcraDetalhe() {
    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Título do ecrã, com letra de tamanho 24.
        Text(text = "Detalhe", fontSize = 24.sp)
    }
}
