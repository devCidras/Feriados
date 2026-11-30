package com.example.feriados

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

// Guarda os dados do ecrã dos feriados. Mantém-se quando se roda o telemóvel ou se muda de separador,
// por isso o pedido à API não é repetido nesses casos.
internal class FeriadosViewModel : ViewModel() {
    var feriados by mutableStateOf<List<Feriado>>(emptyList())
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    // Corre quando o ViewModel é criado: pede os feriados à API.
    init {
        viewModelScope.launch {
            try {
                feriados = obterProximosFeriados()
            } catch (e: CancellationException) {
                throw e // a corrotina foi cancelada, não é um erro do pedido
            } catch (e: IOException) {
                // IOException = falha de rede, por exemplo o telemóvel não ter internet.
                erro = "Sem ligação à internet. Verifica o Wi-Fi ou os dados móveis."
            } catch (e: Exception) {
                // Outros problemas, por exemplo a API devolver um erro.
                erro = "Não foi possível obter os feriados. Tenta novamente mais tarde."
            }
        }
    }
}
