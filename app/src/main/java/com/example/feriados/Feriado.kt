package com.example.feriados

import java.text.SimpleDateFormat
import java.util.Locale

// Converte "2026-12-25" em "Sexta-feira, 25 de dezembro de 2026".
// Usa SimpleDateFormat porque o java.time só existe a partir do Android 8 (a app suporta o 7).
fun formatarData(data: String): String {
    val portugues = Locale.forLanguageTag("pt-PT")
    val lida = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(data) ?: return data
    return SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", portugues)
        .format(lida)
        .replaceFirstChar { it.titlecase(portugues) }
}

// Um feriado. A data é texto no formato AAAA-MM-DD (ex.: "2026-12-25").
data class Feriado(val nome: String, val data: String)
