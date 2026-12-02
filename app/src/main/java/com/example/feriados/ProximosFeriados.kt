package com.example.feriados

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

// Fica só com os feriados nacionais que ainda não passaram (o de hoje conta), ordenados por data.
// No formato AAAA-MM-DD, comparar o texto é o mesmo que comparar as datas.
fun filtrarProximos(feriados: List<FeriadoApi>, hoje: String): List<Feriado> =
    feriados
        .filter { it.global && "Public" in it.types && it.date >= hoje }
        .sortedBy { it.date }
        .map { Feriado(nome = it.localName, data = it.date) }

// Tira os feriados que já passaram (o de hoje conta). Serve para a lista guardada na cache,
// que pode ter sido gravada há dias.
fun semPassados(feriados: List<Feriado>, hoje: String): List<Feriado> =
    feriados.filter { it.data >= hoje }

// A data de hoje no formato AAAA-MM-DD.
fun hojeEmTexto(agora: GregorianCalendar = GregorianCalendar()): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(agora.time)

// Pede à API o ano atual e o seguinte, para a lista não ficar quase vazia no fim do ano.
// Se um dos pedidos falhar (ex.: sem internet), lança uma exceção.
suspend fun obterProximosFeriados(): List<Feriado> {
    // GregorianCalendar garante o ano "normal", mesmo em telemóveis com outro calendário.
    val agora = GregorianCalendar()
    val ano = agora.get(Calendar.YEAR)
    val hoje = hojeEmTexto(agora)

    val feriados = ApiFeriados.servico.obterFeriados(ano) +
        ApiFeriados.servico.obterFeriados(ano + 1)
    return filtrarProximos(feriados, hoje)
}
