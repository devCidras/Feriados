package com.example.feriados

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

// Barra de navegação inferior, reutilizável. Recebe o controlador e a lista de destinos.
@Composable
fun BottomNavigationBar(navController: NavController, appItems: List<Destino>) {
    // Fundo azul (cor definida em res/values/colors.xml) e conteúdo branco.
    // windowInsets: afasta os botões da barra de navegação do Android (gestos ou 3 botões) e pinta o fundo por baixo dela.
    BottomNavigation(
        backgroundColor = colorResource(id = R.color.azul_principal),
        contentColor = Color.White,
        windowInsets = WindowInsets.navigationBars
    ) {
        // Observa o ecrã atual; quando muda, a barra atualiza-se sozinha.
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        // Cria um botão para cada destino.
        appItems.forEach { item ->
            BottomNavigationItem(
                // Ícone: branco se for o ecrã atual, esbatido (70%) se não for.
                icon = { Icon(painterResource(id = item.icon), contentDescription = item.title, tint = if (currentRoute == item.route) Color.White else Color.White.copy(.7F)) },
                // Texto por baixo do ícone, com a mesma lógica de cor (70% para ler bem sobre o azul).
                label = { Text(text = item.title, fontSize = 10.sp, color = if (currentRoute == item.route) Color.White else Color.White.copy(.7F)) },
                alwaysShowLabel = true,
                // Marca o botão como selecionado se a rota atual for a dele.
                selected = currentRoute == item.route,
                // Ao tocar no botão, navega para o ecrã correspondente.
                onClick = {
                    navController.navigate(item.route) {
                        // Volta ao ecrã inicial e guarda o estado, para não acumular ecrãs na pilha.
                        navController.graph.startDestinationRoute?.let { route -> popUpTo(route) { saveState = true } }
                        // Evita abrir o mesmo ecrã duas vezes seguidas.
                        launchSingleTop = true
                        // Recupera o estado guardado ao voltar a um ecrã.
                        restoreState = true
                    }
                }
            )
        }
    }
}
