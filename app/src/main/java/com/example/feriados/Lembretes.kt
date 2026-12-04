package com.example.feriados

import java.util.Calendar
import java.util.GregorianCalendar

// A hora a que o lembrete aparece (9h da manhã).
const val HORA_DO_LEMBRETE = 9

// O feriado que é amanhã, se houver. É sobre ele que o lembrete avisa.
fun feriadoDeAmanha(feriados: List<Feriado>, hoje: String = hojeEmTexto()): Feriado? =
    feriados.firstOrNull { diasAte(it.data, hoje) == 1 }

// O texto da notificação: o nome do feriado e, se houver, o aviso de ponte ou fim de semana.
fun textoLembrete(feriado: Feriado): String =
    listOfNotNull(feriado.nome, avisoDiaDaSemana(feriado.data)).joinToString(" · ")

// Quantos milissegundos faltam até às 9h seguintes (hoje, se ainda não passaram; senão amanhã).
// Serve para o primeiro lembrete aparecer a essa hora; depois repete-se de 24 em 24 horas.
fun milissegundosAteAoLembrete(agora: GregorianCalendar = GregorianCalendar()): Long {
    val proximo = (agora.clone() as GregorianCalendar).apply {
        set(Calendar.HOUR_OF_DAY, HORA_DO_LEMBRETE)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    if (!proximo.after(agora)) proximo.add(Calendar.DAY_OF_MONTH, 1)
    return proximo.timeInMillis - agora.timeInMillis
}
