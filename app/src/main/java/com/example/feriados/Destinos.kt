package com.example.feriados

sealed class Destino(val route: String, val icon: Int, val title: String) {
    object EcraFeriados : Destino(route = "ecraferiados",
        icon = R.drawable.baseline_event_24, title = "Feriados")
    object EcraDetalhe : Destino(route = "ecradetalhe",
        icon = R.drawable.baseline_info_24, title = "Detalhe")
    object EcraPlanos : Destino(route = "ecraplanos",
        icon = R.drawable.baseline_bookmark_24, title = "Planos")
    companion object {
        val toList = listOf(EcraFeriados, EcraDetalhe, EcraPlanos)
    }
}
