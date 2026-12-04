package com.example.feriados

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale

// Lê uma data no formato AAAA-MM-DD. Devolve null se o texto não for uma data.
// (O parse do SimpleDateFormat lança uma exceção em vez de devolver null, por isso apanha-se aqui.)
private fun lerData(texto: String): Date? =
    try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(texto)
    } catch (e: ParseException) {
        null
    }

// Converte "2026-12-25" em "Sexta-feira, 25 de dezembro de 2026".
// Usa SimpleDateFormat porque o java.time só existe a partir do Android 8 (a app suporta o 7).
fun formatarData(data: String): String {
    val portugues = Locale.forLanguageTag("pt-PT")
    val lida = lerData(data) ?: return data
    return SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", portugues)
        .format(lida)
        .replaceFirstChar { it.titlecase(portugues) }
}

// Quantos dias faltam até à data (0 = hoje). Arredonda porque a mudança de hora
// faz alguns dias terem 23 ou 25 horas.
fun diasAte(data: String, hoje: String = hojeEmTexto()): Int {
    val dia = lerData(data)?.time ?: return 0
    val agora = lerData(hoje)?.time ?: return 0
    return Math.round((dia - agora) / 86_400_000.0).toInt()
}

// Converte o número de dias numa frase: "É hoje", "Amanhã" ou "Faltam 6 dias".
// Os planos podem ser de feriados que já passaram, por isso também há "Já passou".
fun textoDias(dias: Int): String = when {
    dias < 0 -> "Já passou"
    dias == 0 -> "É hoje"
    dias == 1 -> "Amanhã"
    else -> "Faltam $dias dias"
}

// Diz o que o dia da semana do feriado significa para o descanso:
// sábado ou domingo = não dá folga extra; sexta ou segunda = fim de semana prolongado;
// terça ou quinta = dá para fazer ponte. Devolve null à quarta (não muda nada).
fun avisoDiaDaSemana(data: String): String? {
    val dia = lerData(data) ?: return null
    return when (GregorianCalendar().apply { time = dia }.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> "Calha a um sábado"
        Calendar.SUNDAY -> "Calha a um domingo"
        Calendar.FRIDAY, Calendar.MONDAY -> "Fim de semana prolongado"
        Calendar.THURSDAY -> "Dá para fazer ponte na sexta"
        Calendar.TUESDAY -> "Dá para fazer ponte na segunda"
        else -> null
    }
}

// Um feriado. A data é texto no formato AAAA-MM-DD (ex.: "2026-12-25").
data class Feriado(val nome: String, val data: String)
