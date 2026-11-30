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

// Em cada ponte marcam-se, no máximo, estes dias de férias.
private const val MAXIMO_POR_PONTE = 4

// Sugere as melhores pontes depois de "hoje", sem gastar mais do que "diasDisponiveis".
// Assume trabalho de segunda a sexta.
// ponytail: escolhe sempre a ponte que rende mais primeiro; nem sempre dá o máximo total.
// Se isso fizer falta, trocar por programação dinâmica.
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

    val candidatas = datasFeriados
        // Um feriado ao fim de semana não dá folga extra.
        .filter { it > hoje && !fimDeSemana(it) }
        .flatMap { feriado ->
            (1..MAXIMO_POR_PONTE).flatMap { marcados ->
                (0..marcados).map { antes -> criarPonte(feriado, antes, marcados - antes) }
            }
        }
        // Só se podem marcar férias a partir de amanhã.
        .filter { ponte -> ponte.diasFerias.all { it > hoje } }
        // Primeiro as que rendem mais; em caso de empate, as que gastam menos e vêm mais cedo.
        .sortedWith(
            compareByDescending<Ponte> { it.totalDias.toDouble() / it.diasFerias.size }
                .thenBy { it.diasFerias.size }
                .thenBy { it.inicio }
        )

    val escolhidas = mutableListOf<Ponte>()
    var restantes = diasDisponiveis
    for (ponte in candidatas) {
        val sobrepoe = escolhidas.any { ponte.inicio <= it.fim && it.inicio <= ponte.fim }
        if (ponte.diasFerias.size <= restantes && !sobrepoe) {
            escolhidas.add(ponte)
            restantes -= ponte.diasFerias.size
        }
    }
    return escolhidas.sortedBy { it.inicio }
}
