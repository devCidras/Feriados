package com.example.feriados

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EcraDetalhe() {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Detalhe", fontSize = 24.sp)
    }
}
