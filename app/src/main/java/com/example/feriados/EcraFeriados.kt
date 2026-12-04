package com.example.feriados

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// Ecrã com a lista de feriados.
@Composable
fun EcraFeriados(aoEscolher: (Feriado) -> Unit) {
    // viewModel() cria o ViewModel na primeira vez e depois devolve sempre o mesmo.
    val dados = viewModel<FeriadosViewModel>()

    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Se o pedido falhar, mostra a mensagem de erro.
        dados.erro?.let { mensagem ->
            Text(text = mensagem, color = MaterialTheme.colorScheme.error)
        }
        // LazyColumn é uma lista com scroll que só desenha os elementos visíveis.
        // spacedBy deixa um espaço de 8dp entre os cartões.
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(dados.feriados) { feriado ->
                CartaoFeriado(feriado, aoClicar = { aoEscolher(feriado) })
            }
        }
    }
}

// Um cartão da lista: o nome do feriado e a data por baixo.
@Composable
private fun CartaoFeriado(feriado: Feriado, aoClicar: () -> Unit) {
    Card(onClick = aoClicar, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = feriado.nome, fontSize = 18.sp)
            Text(text = formatarData(feriado.data), fontSize = 14.sp)
            Text(
                text = textoDias(diasAte(feriado.data)),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
            // Fim de semana prolongado, ponte ou fim de semana (não aparece às quartas).
            avisoDiaDaSemana(feriado.data)?.let { Text(text = it, fontSize = 14.sp) }
        }
    }
}
