package com.example.feriados

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.feriados.ui.theme.FeriadosTheme
import com.google.firebase.auth.FirebaseAuth

// Ponto de entrada da app: o Android cria esta Activity quando a app abre.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ecrã inteiro com barras do sistema transparentes (igual em todas as versões do Android).
        // O Scaffold e a barra inferior já deixam espaço para as barras, por isso nada fica tapado.
        enableEdgeToEdge()
        val login = ViewModelProvider(this)[LoginViewModel::class.java]
        // Agenda o lembrete diário de feriados (ver LembreteWorker.kt).
        agendarLembretes(applicationContext)
        // setContent define o ecrã com Jetpack Compose (em vez de ficheiros XML).
        setContent {
            // Aplica o tema da app (cores e tipografia, ver pasta ui/theme).
            FeriadosTheme {
                FeriadosApp(login)
            }
        }
    }
}

@Composable
private fun FeriadosApp(login: LoginViewModel) {
    val auth = login.auth
    var temSessao by remember(auth) { mutableStateOf(auth.currentUser != null) }

    // Fica à escuta do Firebase: quando se entra ou sai da conta, muda o ecrã.
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { temSessao = it.currentUser != null }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    // Ícones da barra de estado (hora, bateria) e da barra de navegação do Android.
    // Com sessão iniciada as barras da app são azuis, por isso os ícones ficam brancos.
    // No login o fundo segue o tema: ícones escuros no modo claro e claros no modo escuro.
    val vista = LocalView.current
    val modoEscuro = isSystemInDarkTheme()
    SideEffect {
        val janela = (vista.context as Activity).window
        val controlo = WindowCompat.getInsetsController(janela, vista)
        val iconesEscuros = !temSessao && !modoEscuro
        controlo.isAppearanceLightStatusBars = iconesEscuros
        controlo.isAppearanceLightNavigationBars = iconesEscuros
    }

    // A partir do Android 13 é preciso pedir licença para mostrar notificações. Pede-se uma vez, depois do login.
    val contexto = LocalContext.current
    val pedirPermissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var jaPediu by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(temSessao) {
        val precisaDePedir = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (temSessao && precisaDePedir && !jaPediu) {
            jaPediu = true
            pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Com sessão iniciada mostra a app; sem sessão mostra o login.
    if (temSessao) {
        ProgramaPrincipal(uid = auth.currentUser?.uid.orEmpty())
    } else {
        EcraLogin(login)
    }
}

// Estrutura principal: barra de navegação em baixo + conteúdo do ecrã atual.
@Composable
fun ProgramaPrincipal(modifier: Modifier = Modifier, uid: String = "") {
    // O NavController guarda em que ecrã estamos e permite mudar de ecrã.
    val navController = rememberNavController()
    // O Scaffold organiza o layout: barra no topo, barra em baixo e conteúdo ao centro.
    Scaffold(
        // O listener em FeriadosApp deteta a saída e mostra o ecrã de login.
        topBar = { BarraTopo(aoTerminarSessao = { FirebaseAuth.getInstance().signOut() }) },
        // Barra inferior com os 3 botões (Feriados, Detalhe, Planos), definidos em Destino.toList.
        bottomBar = { BottomNavigationBar(navController = navController, appItems = Destino.toList) },
        content = { padding ->
            // O padding evita que o conteúdo fique tapado pela barra de baixo.
            Box(modifier = Modifier.padding(padding)) {
                AppNavigation(navController = navController, uid = uid)
            }
        }
    )
}

// Define que ecrã aparece para cada rota (o "mapa" da navegação).
@Composable
fun AppNavigation(navController: NavHostController, uid: String) {
    // Feriado escolhido na lista. Guardado em dois textos para sobreviver à rotação do ecrã.
    var nomeEscolhido by rememberSaveable { mutableStateOf<String?>(null) }
    var dataEscolhida by rememberSaveable { mutableStateOf<String?>(null) }

    // Criado fora do NavHost para os ecrãs Detalhe e Planos usarem os mesmos planos.
    // A chave com o uid (identificador da conta) separa os planos de cada utilizador.
    val dadosPlanos = viewModel(key = "planos_$uid") { PlanosViewModel(uid) }
    // Escuta os planos enquanto esta parte da app está no ecrã; ao terminar sessão, desliga.
    DisposableEffect(dadosPlanos) {
        dadosPlanos.ligar()
        onDispose { dadosPlanos.desligar() }
    }

    // startDestination: o primeiro ecrã a aparecer quando a app abre.
    NavHost(navController, startDestination = Destino.EcraFeriados.route) {
        // Rota "ecraferiados" -> mostra o ecrã de feriados.
        composable(Destino.EcraFeriados.route) {
            EcraFeriados(planos = dadosPlanos.planos, aoEscolher = { feriado ->
                nomeEscolhido = feriado.nome
                dataEscolhida = feriado.data
                // Mesmas opções da barra inferior, para os separadores continuarem a funcionar bem.
                navController.navigate(Destino.EcraDetalhe.route) {
                    popUpTo(Destino.EcraFeriados.route) { saveState = true }
                    launchSingleTop = true
                }
            })
        }
        // Rota "ecradetalhe" -> mostra o ecrã de detalhe.
        composable(Destino.EcraDetalhe.route) {
            val nome = nomeEscolhido
            val data = dataEscolhida
            val feriado = if (nome != null && data != null) Feriado(nome, data) else null
            EcraDetalhe(feriado, aoGuardarPlano = { escolhido, texto ->
                dadosPlanos.adicionar(escolhido, texto)
                // Depois de guardar, mostra a lista de planos.
                navController.navigate(Destino.EcraPlanos.route) {
                    popUpTo(Destino.EcraFeriados.route) { saveState = true }
                    launchSingleTop = true
                }
            })
        }
        // Rota "ecraplanos" -> mostra o ecrã dos planos.
        composable(Destino.EcraPlanos.route) {
            EcraPlanos(
                planos = dadosPlanos.planos,
                aCarregar = dadosPlanos.aCarregar,
                erro = dadosPlanos.erro,
                aoEditar = { id, texto -> dadosPlanos.editar(id, texto) },
                aoApagar = { dadosPlanos.apagar(it) }
            )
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
