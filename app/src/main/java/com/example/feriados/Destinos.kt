package com.example.feriados
// teste
// Representa cada destino (ecrã) da barra de navegação.
// "sealed class" = só existem os destinos definidos neste ficheiro.
// route: nome único usado pela navegação | icon: ícone da barra | title: texto por baixo do ícone
sealed class Destino(val route: String, val icon: Int, val title: String) {
    // Primeiro ecrã: lista de feriados.
    object EcraFeriados : Destino(route = "ecraferiados",
        icon = R.drawable.baseline_event_24, title = "Feriados")
    // Segundo ecrã: detalhe de um feriado.
    object EcraDetalhe : Destino(route = "ecradetalhe",
        icon = R.drawable.baseline_info_24, title = "Detalhe")
    // Terceiro ecrã: planos do utilizador.
    object EcraPlanos : Destino(route = "ecraplanos",
        icon = R.drawable.baseline_bookmark_24, title = "Planos")
    companion object {
        // Lista com todos os destinos, na ordem em que aparecem na barra inferior.
        val toList = listOf(EcraFeriados, EcraDetalhe, EcraPlanos)
    }
}
