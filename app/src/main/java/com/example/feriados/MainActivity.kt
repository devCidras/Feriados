package com.example.feriados

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.feriados.ui.theme.FeriadosTheme

// Ponto de entrada da app: o Android cria esta Activity quando a app abre.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge() // se ativo pode-se não ver barra navegação na parte de baixo do ecrã
        // setContent define o ecrã com Jetpack Compose (em vez de ficheiros XML).
        setContent {
            // Aplica o tema da app (cores e tipografia, ver pasta ui/theme).
            FeriadosTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Chama o programa principal, que tem a navegação.
                    ProgramaPrincipal()
                }
            }
        }
    }
}

// Estrutura principal: barra de navegação em baixo + conteúdo do ecrã atual.
@Composable
fun ProgramaPrincipal(modifier: Modifier = Modifier) {
    // O NavController guarda em que ecrã estamos e permite mudar de ecrã.
    val navController = rememberNavController()
    // O Scaffold organiza o layout: barra em baixo (bottomBar) e conteúdo ao centro.
    Scaffold(
        // Barra inferior com os 3 botões (Feriados, Detalhe, Planos), definidos em Destino.toList.
        bottomBar = { BottomNavigationBar(navController = navController, appItems = Destino.toList) },
        content = { padding ->
            // O padding evita que o conteúdo fique tapado pela barra de baixo.
            Box(modifier = Modifier.padding(padding)) {
                AppNavigation(navController = navController)
            }
        }
    )
}

// Define que ecrã aparece para cada rota (o "mapa" da navegação).
@Composable
fun AppNavigation(navController: NavHostController) {
    // startDestination: o primeiro ecrã a aparecer quando a app abre.
    NavHost(navController, startDestination = Destino.EcraFeriados.route) {
        // Rota "ecraferiados" -> mostra o ecrã de feriados.
        composable(Destino.EcraFeriados.route) {
            EcraFeriados()
        }
        // Rota "ecradetalhe" -> mostra o ecrã de detalhe.
        composable(Destino.EcraDetalhe.route) {
            EcraDetalhe()
        }
        // Rota "ecraplanos" -> mostra o ecrã dos planos.
        composable(Destino.EcraPlanos.route) {
            EcraPlanos()
        }
    }
}

// Permite ver o ecrã no Android Studio sem correr a app no telemóvel/emulador.
@Preview(showBackground = true)
@Composable
fun ProgramaPrincipalPreview() {
    FeriadosTheme {
        ProgramaPrincipal()
    }
}
