package com.example.feriados

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã com os planos do utilizador.
@Composable
fun EcraPlanos(
    planos: List<Plano>,
    aCarregar: Boolean,
    erro: String?,
    aoApagar: (String) -> Unit,
    aoTerminarSessao: () -> Unit
) {
    // Id do plano que se quer apagar; enquanto não for null, aparece a confirmação.
    var idAApagar by rememberSaveable { mutableStateOf<String?>(null) }

    idAApagar?.let { id ->
        AlertDialog(
            onDismissRequest = { idAApagar = null },
            title = { Text("Apagar plano?") },
            text = { Text("Não é possível recuperar o plano depois.") },
            confirmButton = {
                TextButton(onClick = {
                    aoApagar(id)
                    idAApagar = null
                }) {
                    Text("Apagar")
                }
            },
            dismissButton = {
                TextButton(onClick = { idAApagar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // Título do ecrã, com letra de tamanho 24. weight(1f) empurra o botão para a direita.
            Text(text = "Os meus planos", fontSize = 24.sp, modifier = Modifier.weight(1f))
            TextButton(onClick = aoTerminarSessao) {
                Text("Terminar sessão")
            }
        }
        Spacer(Modifier.height(8.dp))
        if (erro != null) {
            Text(text = erro, color = MaterialTheme.colorScheme.error)
        }
        if (aCarregar) {
            Text(text = "A carregar os planos…")
        } else if (planos.isEmpty() && erro == null) {
            Text(text = "Ainda não tens planos. Escolhe um feriado e carrega em \"Fazer plano\".")
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(planos, key = { it.id }) { plano ->
                CartaoPlano(plano, aoApagar = { idAApagar = plano.id })
            }
        }
    }
}

// Um cartão por plano: o que se vai fazer, o feriado e a data.
@Composable
private fun CartaoPlano(plano: Plano, aoApagar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = plano.texto, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text(text = plano.feriado.nome, fontSize = 14.sp)
            Text(text = formatarData(plano.feriado.data), fontSize = 14.sp)
            TextButton(onClick = aoApagar) {
                Text("Apagar")
            }
        }
    }
}
