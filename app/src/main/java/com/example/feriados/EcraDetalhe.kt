package com.example.feriados

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ecrã com o detalhe do feriado escolhido na lista.
// feriado é null quando ainda não se escolheu nenhum (ex.: ao abrir pelo botão da barra).
@Composable
fun EcraDetalhe(feriado: Feriado?, aoGuardarPlano: (Feriado, String) -> Unit) {
    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    // verticalScroll permite chegar aos botões quando o ecrã é pequeno.
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        // Título do ecrã, com letra de tamanho 24.
        Text(text = "Detalhe", fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        if (feriado == null) {
            Text(text = "Escolhe um feriado na lista.")
        } else {
            Text(text = feriado.nome, fontSize = 18.sp)
            Text(text = formatarData(feriado.data), fontSize = 14.sp)
            Text(
                text = textoDias(diasAte(feriado.data)),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
            // Fim de semana prolongado, ponte ou fim de semana (não aparece às quartas).
            avisoDiaDaSemana(feriado.data)?.let { Text(text = it, fontSize = 14.sp) }
            Spacer(Modifier.height(16.dp))
            Text(text = descricoes[feriado.nome] ?: "Sem descrição para este feriado.")
            Spacer(Modifier.height(24.dp))
            FormularioPlano(feriado, aoGuardarPlano)
        }
    }
}

// Botão "Fazer plano" que, ao ser tocado, abre um campo para escrever o que se vai fazer.
@Composable
private fun FormularioPlano(feriado: Feriado, aoGuardar: (Feriado, String) -> Unit) {
    // Passar o feriado ao rememberSaveable limpa o formulário quando se escolhe outro.
    // Se o campo do plano está aberto e o que lá está escrito.
    var aEscrever by rememberSaveable(feriado.data) { mutableStateOf(false) }
    var texto by rememberSaveable(feriado.data) { mutableStateOf("") }

    if (!aEscrever) {
        Button(onClick = { aEscrever = true }) {
            Text("Fazer plano")
        }
        return
    }

    // Campo para escrever o plano, até ao limite de letras.
    OutlinedTextField(
        value = texto,
        onValueChange = { texto = it.take(MAXIMO_TEXTO_PLANO) },
        label = { Text("O que vais fazer?") },
        placeholder = { Text("Ex.: jantar fora") },
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(8.dp))
    // Botões para guardar ou cancelar.
    Row {
        Button(
            onClick = {
                val plano = texto
                aEscrever = false
                texto = ""
                aoGuardar(feriado, plano)
            },
            // Não deixa guardar um plano vazio.
            enabled = texto.isNotBlank()
        ) {
            Text("Guardar")
        }
        TextButton(onClick = {
            aEscrever = false
            texto = ""
        }) {
            Text("Cancelar")
        }
    }
}
