package com.example.feriados

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Testes dos filtros da lista de feriados (ProximosFeriados.kt). Correm no PC, sem emulador.
class FiltrosTest {
    private fun feriadoApi(
        data: String,
        nome: String,
        global: Boolean = true,
        tipos: List<String> = listOf("Public")
    ) = FeriadoApi(date = data, localName = nome, global = global, types = tipos)

    // --- filtrarProximos ---

    @Test
    fun filtrarProximos_tiraOsQueJaPassaram() {
        val resultado = filtrarProximos(
            listOf(feriadoApi("2026-12-01", "Passado"), feriadoApi("2026-12-25", "Natal")),
            hoje = "2026-12-04"
        )
        assertEquals(listOf("Natal"), resultado.map { it.nome })
    }

    @Test
    fun filtrarProximos_oDeHojeConta() {
        val resultado = filtrarProximos(listOf(feriadoApi("2026-12-04", "Hoje")), hoje = "2026-12-04")
        assertEquals(listOf("Hoje"), resultado.map { it.nome })
    }

    @Test
    fun filtrarProximos_tiraOsQueSaoSoDeUmaRegiao() {
        val resultado = filtrarProximos(
            listOf(
                feriadoApi("2027-06-13", "Santo António", global = false),
                feriadoApi("2027-06-10", "Dia de Portugal")
            ),
            hoje = "2026-12-04"
        )
        assertEquals(listOf("Dia de Portugal"), resultado.map { it.nome })
    }

    @Test
    fun filtrarProximos_tiraOsQueNaoSaoPublicos() {
        val resultado = filtrarProximos(
            listOf(
                feriadoApi("2027-02-16", "Carnaval", tipos = listOf("Optional")),
                feriadoApi("2027-04-25", "Dia da Liberdade", tipos = listOf("Public", "Bank"))
            ),
            hoje = "2026-12-04"
        )
        assertEquals(listOf("Dia da Liberdade"), resultado.map { it.nome })
    }

    @Test
    fun filtrarProximos_ordenaPorData() {
        val resultado = filtrarProximos(
            listOf(
                feriadoApi("2027-04-25", "Dia da Liberdade"),
                feriadoApi("2026-12-25", "Natal"),
                feriadoApi("2027-01-01", "Ano Novo")
            ),
            hoje = "2026-12-04"
        )
        assertEquals(listOf("Natal", "Ano Novo", "Dia da Liberdade"), resultado.map { it.nome })
    }

    @Test
    fun filtrarProximos_converteNomeEDataParaOModeloDaApp() {
        val resultado = filtrarProximos(listOf(feriadoApi("2026-12-25", "Natal")), hoje = "2026-12-04")
        assertEquals(listOf(Feriado(nome = "Natal", data = "2026-12-25")), resultado)
    }

    @Test
    fun filtrarProximos_listaVaziaSaiVazia() {
        assertTrue(filtrarProximos(emptyList(), hoje = "2026-12-04").isEmpty())
    }

    // --- semPassados (usado na lista guardada na cache) ---

    @Test
    fun semPassados_tiraOsPassadosEMantemAOrdem() {
        val guardados = listOf(
            Feriado("Passado", "2026-12-01"),
            Feriado("Hoje", "2026-12-04"),
            Feriado("Natal", "2026-12-25")
        )
        assertEquals(
            listOf(Feriado("Hoje", "2026-12-04"), Feriado("Natal", "2026-12-25")),
            semPassados(guardados, hoje = "2026-12-04")
        )
    }

    @Test
    fun semPassados_comTudoPassadoSaiVazio() {
        assertTrue(semPassados(listOf(Feriado("Velho", "2020-01-01")), hoje = "2026-12-04").isEmpty())
    }
}
