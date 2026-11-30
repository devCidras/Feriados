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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.GregorianCalendar
import java.util.Locale

// Ecrã dos planos: a pessoa diz quantos dias de férias tem e a app sugere quando os marcar.
@Composable
fun EcraPlanos(feriados: List<Feriado>, erro: String?) {
    // Texto do campo. rememberSaveable mantém-no ao rodar o telemóvel ou mudar de separador.
    var texto by rememberSaveable { mutableStateOf("") }
    val dias = texto.toIntOrNull() ?: 0
    // Só volta a calcular quando mudam os feriados ou o número de dias.
    val pontes = remember(feriados, dias) {
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        // GregorianCalendar garante o ano "normal", mesmo em telemóveis com outro calendário.
        val hoje = formato.format(GregorianCalendar().time)
        sugerirPontes(feriados, hoje, dias)
    }

    // Column coloca os elementos na vertical; ocupa o ecrã todo, com margem de 16dp.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Título do ecrã, com letra de tamanho 24.
        Text(text = "Os meus planos", fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = texto,
            // Aceita só algarismos, no máximo dois.
            onValueChange = { novo -> texto = novo.filter { it in '0'..'9' }.take(2) },
            label = { Text("Quantos dias de férias tens?") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        if (erro != null) {
            Text(text = erro, color = MaterialTheme.colorScheme.error)
        } else if (feriados.isEmpty()) {
            Text(text = "A carregar os feriados…")
        } else if (dias > MAXIMO_DIAS_FERIAS) {
            Text(text = "Escreve no máximo $MAXIMO_DIAS_FERIAS dias.")
        } else if (dias > 0 && pontes.isEmpty()) {
            Text(text = "Não há sugestões para esse número de dias.")
        } else if (dias > 0) {
            val frase = if (dias == 1) "usa o teu dia" else "usa os teus $dias dias"
            Text(text = "Escolhe uma opção. Cada uma $frase de férias.")
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(pontes) { ponte ->
                    CartaoPonte(ponte)
                }
            }
        }
    }
}

// Um cartão por sugestão: o que se ganha, o período e os dias a marcar.
@Composable
private fun CartaoPonte(ponte: Ponte) {
    val marcados = ponte.diasFerias.size
    val unidade = if (marcados == 1) "dia" else "dias"
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "${ponte.totalDias} dias de folga com $marcados $unidade de férias", fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            Text(text = "De: ${formatarData(ponte.inicio)}", fontSize = 14.sp)
            Text(text = "Até: ${formatarData(ponte.fim)}", fontSize = 14.sp)
            Spacer(Modifier.height(8.dp))
            Text(text = "Marcar:", fontSize = 14.sp)
            ponte.diasFerias.forEach { data ->
                Text(text = formatarData(data), fontSize = 14.sp)
            }
        }
    }
}
