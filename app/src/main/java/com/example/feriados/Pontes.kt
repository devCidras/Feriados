package com.example.feriados

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

// Um período de folga seguido que inclui pelo menos um feriado. Datas no formato AAAA-MM-DD.
data class Ponte(
    val inicio: String,
    val fim: String,
    val diasFerias: List<String>, // os dias que é preciso marcar
    val totalDias: Int // dias de folga seguidos, contando fins de semana e feriados
)

// Máximo de dias de férias numa ponte (também mantém o cálculo rápido).
const val MAXIMO_DIAS_FERIAS = 30

// Para cada feriado depois de "hoje", sugere a melhor ponte que usa todos os "diasDisponiveis".
// Cada ponte é uma alternativa: a pessoa escolhe uma. Assume trabalho de segunda a sexta.
fun sugerirPontes(feriados: List<Feriado>, hoje: String, diasDisponiveis: Int): List<Ponte> {
    // UTC evita problemas com a mudança da hora. (java.time só existe a partir do Android 8.)
    val utc = TimeZone.getTimeZone("UTC")
    val formato = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = utc }
    val datasFeriados = feriados.map { it.data }.toSet()

    // Devolve o dia anterior (passo = -1) ou o seguinte (passo = 1).
    fun vizinho(data: String, passo: Int): String {
        val dia = GregorianCalendar(utc)
        dia.time = formato.parse(data)!!
        dia.add(Calendar.DAY_OF_MONTH, passo)
        return formato.format(dia.time)
    }

    fun fimDeSemana(data: String): Boolean {
        val dia = GregorianCalendar(utc)
        dia.time = formato.parse(data)!!
        val diaDaSemana = dia.get(Calendar.DAY_OF_WEEK)
        return diaDaSemana == Calendar.SATURDAY || diaDaSemana == Calendar.SUNDAY
    }

    fun livre(data: String) = data in datasFeriados || fimDeSemana(data)

    // Cria o período à volta de um feriado, marcando "antes" dias de férias antes e "depois" a seguir.
    fun criarPonte(feriado: String, antes: Int, depois: Int): Ponte {
        val ferias = mutableListOf<String>()

        // Avança numa direção: passa pelos dias livres e marca os dias úteis que forem pedidos.
        fun esticar(passo: Int, aMarcar: Int): String {
            var ponta = feriado
            var faltam = aMarcar
            while (true) {
                val proximo = vizinho(ponta, passo)
                if (!livre(proximo)) {
                    if (faltam == 0) return ponta
                    ferias.add(proximo)
                    faltam--
                }
                ponta = proximo
            }
        }

        val inicio = esticar(-1, antes)
        val fim = esticar(1, depois)
        var total = 1
        var data = inicio
        while (data < fim) {
            data = vizinho(data, 1)
            total++
        }
        return Ponte(inicio, fim, ferias.sorted(), total)
    }

    if (diasDisponiveis !in 1..MAXIMO_DIAS_FERIAS) return emptyList()

    return datasFeriados
        // Um feriado ao fim de semana não dá folga extra.
        .filter { it > hoje && !fimDeSemana(it) }
        .mapNotNull { feriado ->
            // Experimenta todas as formas de repartir os dias entre antes e depois do feriado.
            (0..diasDisponiveis)
                .map { antes -> criarPonte(feriado, antes, diasDisponiveis - antes) }
                // Só se podem marcar férias a partir de amanhã.
                .filter { ponte -> ponte.diasFerias.all { it > hoje } }
                // Fica com a que dá mais dias seguidos; em caso de empate, a que começa mais cedo.
                .minWithOrNull(compareByDescending<Ponte> { it.totalDias }.thenBy { it.inicio })
        }
        // Dois feriados próximos podem dar a mesma ponte.
        .distinct()
        .sortedBy { it.inicio }
}
