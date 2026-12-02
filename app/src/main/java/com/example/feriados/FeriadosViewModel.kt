package com.example.feriados

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

// Guarda os dados do ecrã dos feriados. Mantém-se quando se roda o telemóvel ou se muda de separador,
// por isso o pedido à API não é repetido nesses casos.
// É um AndroidViewModel porque precisa do contexto da app para aceder à cache no telemóvel.
internal class FeriadosViewModel(application: Application) : AndroidViewModel(application) {
    private val cache = CacheFeriados(application)

    var feriados by mutableStateOf<List<Feriado>>(emptyList())
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    // Corre quando o ViewModel é criado: pede os feriados à API.
    init {
        viewModelScope.launch {
            try {
                feriados = obterProximosFeriados()
                cache.guardar(feriados) // fica guardado para quando não houver internet
            } catch (e: CancellationException) {
                throw e // a corrotina foi cancelada, não é um erro do pedido
            } catch (e: IOException) {
                // IOException = falha de rede, por exemplo o telemóvel não ter internet.
                usarGuardados(
                    semGuardados = "Sem ligação à internet. Verifica o Wi-Fi ou os dados móveis.",
                    comGuardados = "Sem ligação à internet. A mostrar os últimos feriados guardados."
                )
            } catch (e: Exception) {
                // Outros problemas, por exemplo a API devolver um erro.
                usarGuardados(
                    semGuardados = "Não foi possível obter os feriados. Tenta novamente mais tarde.",
                    comGuardados = "Não foi possível obter os feriados. A mostrar os últimos guardados."
                )
            }
        }
    }

    // Mostra os feriados guardados da última vez que a API respondeu (sem os que já passaram)
    // e avisa o utilizador de que não são dados novos.
    private fun usarGuardados(semGuardados: String, comGuardados: String) {
        val guardados = semPassados(cache.ler(), hojeEmTexto())
        feriados = guardados
        erro = if (guardados.isEmpty()) semGuardados else comGuardados
    }
}
