package com.example.feriados

import android.content.Context
import android.content.Intent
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã com os planos do utilizador.
@Composable
fun EcraPlanos(
    planos: List<Plano>,
    aCarregar: Boolean,
    erro: String?,
    aoEditar: (String, String) -> Unit,
    aoApagar: (String) -> Unit
) {
    val contexto = LocalContext.current
    // Id do plano que se quer apagar; enquanto não for null, aparece a confirmação.
    var idAApagar by rememberSaveable { mutableStateOf<String?>(null) }
    // Id do plano que se está a editar e o texto que se está a escrever.
    var idAEditar by rememberSaveable { mutableStateOf<String?>(null) }
    var textoEditado by rememberSaveable { mutableStateOf("") }

    // Janela para editar o texto de um plano.
    idAEditar?.let { id ->
        AlertDialog(
            onDismissRequest = { idAEditar = null },
            title = { Text("Editar plano") },
            text = {
                OutlinedTextField(
                    value = textoEditado,
                    onValueChange = { textoEditado = it.take(MAXIMO_TEXTO_PLANO) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        aoEditar(id, textoEditado)
                        idAEditar = null
                    },
                    // Não deixa guardar um plano vazio.
                    enabled = textoEditado.isNotBlank()
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { idAEditar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Janela a confirmar antes de apagar.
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
        // Título do ecrã, com letra de tamanho 24.
        Text(text = "Os meus planos", fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        // Mostra o erro, o aviso de que está a carregar ou o de que não há planos.
        if (erro != null) {
            Text(text = erro, color = MaterialTheme.colorScheme.error)
        }
        if (aCarregar) {
            Text(text = "A carregar os planos…")
        } else if (planos.isEmpty() && erro == null) {
            Text(text = "Ainda não tens planos. Escolhe um feriado e carrega em \"Fazer plano\".")
        }
        // Lista com um cartão por cada plano.
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(planos, key = { it.id }) { plano ->
                CartaoPlano(
                    plano,
                    aoEditar = {
                        textoEditado = plano.texto
                        idAEditar = plano.id
                    },
                    aoPartilhar = { partilharPlano(contexto, plano) },
                    aoApagar = { idAApagar = plano.id }
                )
            }
        }
    }
}

// Abre a folha de partilha do Android (WhatsApp, mensagens, etc.) com o texto do plano.
private fun partilharPlano(contexto: Context, plano: Plano) {
    val texto = "Plano para o feriado ${plano.feriado.nome} " +
        "(${formatarData(plano.feriado.data)}): ${plano.texto}"
    val pedido = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    contexto.startActivity(Intent.createChooser(pedido, "Partilhar plano"))
}

// Um cartão por plano: o que se vai fazer, o feriado e a data.
@Composable
private fun CartaoPlano(
    plano: Plano,
    aoEditar: () -> Unit,
    aoPartilhar: () -> Unit,
    aoApagar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = plano.texto, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text(text = plano.feriado.nome, fontSize = 14.sp)
            Text(text = formatarData(plano.feriado.data), fontSize = 14.sp)
            Text(
                text = textoDias(diasAte(plano.feriado.data)),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
            // Fim de semana prolongado, ponte ou fim de semana (não aparece às quartas).
            avisoDiaDaSemana(plano.feriado.data)?.let { Text(text = it, fontSize = 14.sp) }
            Row {
                TextButton(onClick = aoEditar) {
                    Text("Editar")
                }
                TextButton(onClick = aoPartilhar) {
                    Text("Partilhar")
                }
                TextButton(onClick = aoApagar) {
                    Text("Apagar")
                }
            }
        }
    }
}
