package com.example.feriados

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

// Barra no topo, comum aos três ecrãs, com o menu dos três pontos.
// A TopAppBar do Material 3 ainda é "experimental" nesta versão, por isso o OptIn.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraTopo(aoTerminarSessao: () -> Unit) {
    // Diz se o menu dos três pontos está aberto.
    var menuAberto by remember { mutableStateOf(false) }

    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        actions = {
            IconButton(onClick = { menuAberto = true }) {
                Icon(
                    painterResource(R.drawable.baseline_more_vert_24),
                    contentDescription = "Mais opções"
                )
            }
            DropdownMenu(expanded = menuAberto, onDismissRequest = { menuAberto = false }) {
                DropdownMenuItem(
                    text = { Text("Terminar sessão") },
                    onClick = {
                        menuAberto = false
                        aoTerminarSessao()
                    }
                )
            }
        },
        // As mesmas cores da barra de navegação em baixo.
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colorResource(id = R.color.azul_principal),
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}
