package com.example.feriados

import org.junit.Assert.assertEquals
import org.junit.Test

class PontesTest {
    // 8 de dezembro de 2026 é terça-feira.
    private val feriados = listOf(Feriado("Imaculada Conceição", "2026-12-08"))

    @Test
    fun feriadoATercaSugereMarcarASegunda() {
        val pontes = sugerirPontes(feriados, hoje = "2026-11-30", diasDisponiveis = 1)

        assertEquals(listOf(Ponte("2026-12-05", "2026-12-08", listOf("2026-12-07"), 4)), pontes)
    }

    @Test
    fun comDoisDiasUsaOsDoisNaMesmaPonte() {
        val pontes = sugerirPontes(feriados, hoje = "2026-11-30", diasDisponiveis = 2)

        assertEquals(
            listOf(Ponte("2026-12-04", "2026-12-08", listOf("2026-12-04", "2026-12-07"), 5)),
            pontes
        )
    }

    @Test
    fun semDiasDeFeriasNaoHaSugestoes() {
        assertEquals(emptyList<Ponte>(), sugerirPontes(feriados, "2026-11-30", 0))
    }

    @Test
    fun naoSugereMarcarFeriasEmDiasQueJaPassaram() {
        // Hoje é a própria segunda-feira, por isso já não se pode marcar.
        val pontes = sugerirPontes(feriados, hoje = "2026-12-07", diasDisponiveis = 1)

        assertEquals(listOf("2026-12-09"), pontes.flatMap { it.diasFerias })
    }
}
