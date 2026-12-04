package com.example.feriados

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// Testes da regra dos lembretes (Lembretes.kt). Correm no PC, sem emulador.
class LembretesTest {
    private lateinit var fusoOriginal: TimeZone

    @Before
    fun usarFusoDeLisboa() {
        fusoOriginal = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Lisbon"))
    }

    @After
    fun repor() {
        TimeZone.setDefault(fusoOriginal)
    }

    private val natal = Feriado("Natal", "2026-12-25")
    private val anoNovo = Feriado("Ano Novo", "2027-01-01")

    // --- feriadoDeAmanha ---

    @Test
    fun feriadoDeAmanha_avisaNaVespera() {
        assertEquals(natal, feriadoDeAmanha(listOf(anoNovo, natal), hoje = "2026-12-24"))
    }

    @Test
    fun feriadoDeAmanha_noDiaDoFeriadoNaoAvisa() {
        assertNull(feriadoDeAmanha(listOf(natal), hoje = "2026-12-25"))
    }

    @Test
    fun feriadoDeAmanha_antesDaVesperaNaoAvisa() {
        assertNull(feriadoDeAmanha(listOf(natal), hoje = "2026-12-23"))
    }

    @Test
    fun feriadoDeAmanha_comListaVaziaNaoAvisa() {
        assertNull(feriadoDeAmanha(emptyList(), hoje = "2026-12-24"))
    }

    @Test
    fun feriadoDeAmanha_funcionaNaViradaDoAno() {
        assertEquals(anoNovo, feriadoDeAmanha(listOf(anoNovo), hoje = "2026-12-31"))
    }

    // --- textoLembrete ---

    @Test
    fun textoLembrete_juntaONomeEOAviso() {
        // 25 de dezembro de 2026 é sexta-feira.
        assertEquals("Natal · Fim de semana prolongado", textoLembrete(natal))
    }

    @Test
    fun textoLembrete_semAvisoTemSoONome() {
        // 6 de janeiro de 2027 é quarta-feira: não há aviso.
        assertEquals("Reis", textoLembrete(Feriado("Reis", "2027-01-06")))
    }

    // --- milissegundosAteAoLembrete ---

    private fun dia(ano: Int, mes: Int, dia: Int, hora: Int, minuto: Int) =
        GregorianCalendar(ano, mes - 1, dia, hora, minuto)

    @Test
    fun ateAoLembrete_deManhaCedoEsperaAteAsNoveDeHoje() {
        assertEquals(2 * 60 * 60 * 1000L, milissegundosAteAoLembrete(dia(2026, 12, 4, 7, 0)))
    }

    @Test
    fun ateAoLembrete_depoisDasNoveEsperaAteAsNoveDeAmanha() {
        assertEquals(22 * 60 * 60 * 1000L, milissegundosAteAoLembrete(dia(2026, 12, 4, 11, 0)))
    }

    @Test
    fun ateAoLembrete_exatamenteAsNoveEsperaUmDia() {
        assertEquals(24 * 60 * 60 * 1000L, milissegundosAteAoLembrete(dia(2026, 12, 4, 9, 0)))
    }

    @Test
    fun ateAoLembrete_naMudancaDeHoraContaAsHorasReais() {
        // Em 2027-03-28 os relógios avançam 1h às 1h: de 28/03 0h até às 9h só passam 8 horas reais.
        assertEquals(8 * 60 * 60 * 1000L, milissegundosAteAoLembrete(dia(2027, 3, 28, 0, 0)))
    }

    @Test
    fun ateAoLembrete_naoMudaOCalendarioRecebido() {
        val agora = dia(2026, 12, 4, 7, 0)
        milissegundosAteAoLembrete(agora)
        assertEquals(7, agora.get(Calendar.HOUR_OF_DAY))
    }
}
