package com.example.feriados

import java.util.GregorianCalendar
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

// Testes das contas com datas (Feriado.kt). Correm no PC, sem emulador.
class DatasTest {
    private lateinit var fusoOriginal: TimeZone

    // Usa o fuso de Lisboa em todos os testes, para o resultado ser igual em qualquer computador.
    @Before
    fun usarFusoDeLisboa() {
        fusoOriginal = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Lisbon"))
    }

    @After
    fun repor() {
        TimeZone.setDefault(fusoOriginal)
    }

    // --- diasAte ---

    @Test
    fun diasAte_hojeSaiZero() {
        assertEquals(0, diasAte("2026-12-25", hoje = "2026-12-25"))
    }

    @Test
    fun diasAte_amanhaSaiUm() {
        assertEquals(1, diasAte("2026-12-26", hoje = "2026-12-25"))
    }

    @Test
    fun diasAte_contaOsDiasDoNatalAoAnoNovo() {
        assertEquals(7, diasAte("2027-01-01", hoje = "2026-12-25"))
    }

    @Test
    fun diasAte_dataPassadaSaiNegativo() {
        assertEquals(-3, diasAte("2026-12-22", hoje = "2026-12-25"))
    }

    // A 28 de março de 2027 os relógios andam 1 hora para a frente, e esse dia tem 23 horas.
    // Sem arredondar, o resultado seria 1 dia em vez de 2.
    @Test
    fun diasAte_naMudancaDeHoraContaDiasInteiros() {
        assertEquals(2, diasAte("2027-03-29", hoje = "2027-03-27"))
    }

    @Test
    fun diasAte_naMudancaDeHoraDeOutono() {
        // A 31 de outubro de 2027 os relógios andam 1 hora para trás (dia de 25 horas).
        assertEquals(2, diasAte("2027-11-01", hoje = "2027-10-30"))
    }

    // --- textoDias ---

    @Test
    fun textoDias_trataCadaCaso() {
        assertEquals("Já passou", textoDias(-1))
        assertEquals("É hoje", textoDias(0))
        assertEquals("Amanhã", textoDias(1))
        assertEquals("Faltam 2 dias", textoDias(2))
        assertEquals("Faltam 116 dias", textoDias(116))
    }

    // --- avisoDiaDaSemana ---
    // 7 de dezembro de 2026 é uma segunda-feira; os dias seguintes dão a semana toda.

    @Test
    fun avisoDiaDaSemana_segundaESextaDaoFimDeSemanaProlongado() {
        assertEquals("Fim de semana prolongado", avisoDiaDaSemana("2026-12-07")) // segunda
        assertEquals("Fim de semana prolongado", avisoDiaDaSemana("2026-12-25")) // sexta
    }

    @Test
    fun avisoDiaDaSemana_tercaEQuintaDaoPonte() {
        assertEquals("Dá para fazer ponte na segunda", avisoDiaDaSemana("2026-12-08")) // terça
        assertEquals("Dá para fazer ponte na sexta", avisoDiaDaSemana("2026-12-10")) // quinta
    }

    @Test
    fun avisoDiaDaSemana_quartaNaoTemAviso() {
        assertNull(avisoDiaDaSemana("2026-12-09"))
    }

    @Test
    fun avisoDiaDaSemana_sabadoEDomingo() {
        assertEquals("Calha a um sábado", avisoDiaDaSemana("2027-05-01"))
        assertEquals("Calha a um domingo", avisoDiaDaSemana("2027-03-28"))
    }

    @Test
    fun avisoDiaDaSemana_dataInvalidaNaoRebenta() {
        assertNull(avisoDiaDaSemana("isto-nao-e-uma-data"))
    }

    // --- formatarData e hojeEmTexto ---

    @Test
    fun formatarData_escreveEmPortugues() {
        assertEquals("Sexta-feira, 25 de dezembro de 2026", formatarData("2026-12-25"))
        assertEquals("Domingo, 28 de março de 2027", formatarData("2027-03-28"))
    }

    @Test
    fun formatarData_dataInvalidaDevolveOTextoOriginal() {
        assertEquals("lixo", formatarData("lixo"))
    }

    @Test
    fun hojeEmTexto_usaOFormatoAnoMesDia() {
        // Em GregorianCalendar os meses começam em 0, por isso 11 = dezembro.
        assertEquals("2026-12-04", hojeEmTexto(GregorianCalendar(2026, 11, 4)))
        assertEquals("2027-01-09", hojeEmTexto(GregorianCalendar(2027, 0, 9)))
    }
}
