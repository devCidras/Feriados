package com.example.feriados

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

internal class LoginViewModel : ViewModel() {
    val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // True enquanto há um pedido ao Firebase por responder.
    var aAutenticar by mutableStateOf(false)
        private set

    // Mensagem de erro a mostrar no ecrã, ou null se não houver erro.
    var erro by mutableStateOf<String?>(null)
        private set

    // Apaga o erro quando o utilizador volta a escrever.
    fun limparErro() {
        erro = null
    }

    // Pede ao Firebase que envie um email com um link para definir uma nova palavra-passe.
    // "aoConcluir" é chamada com a mensagem a mostrar quando o pedido corre bem.
    fun recuperarPalavraPasse(email: String, aoConcluir: (String) -> Unit) {
        // Se já houver um pedido a decorrer, não começa outro.
        if (aAutenticar) return

        // Tira os espaços no início e no fim do email.
        val emailNormalizado = email.trim()
        // Valida o email antes de contactar o Firebase (aqui não é preciso a palavra-passe).
        erro = when {
            emailNormalizado.isEmpty() -> "Preenche o email para recuperar a palavra-passe."
            !Patterns.EMAIL_ADDRESS.matcher(emailNormalizado).matches() -> "Introduz um email válido."
            else -> null
        }
        if (erro != null) return

        // Enquanto o pedido decorre, os campos e botões ficam desativados e aparece o indicador.
        aAutenticar = true
        auth.sendPasswordResetEmail(emailNormalizado).addOnCompleteListener { resultado ->
            aAutenticar = false
            if (resultado.isSuccessful) {
                // A mensagem não confirma se a conta existe, para não revelar quem está registado.
                aoConcluir("Se existir uma conta com este email, vais receber um link. Vê também o spam.")
            } else {
                erro = when (resultado.exception) {
                    is FirebaseNetworkException -> "Verifica a ligação à internet e tenta novamente."
                    else -> "Não foi possível enviar o email. Tenta novamente."
                }
            }
        }
    }

    // Inicia sessão ou cria uma conta nova, conforme o valor de "registar".
    // "aoConcluir" só é chamada quando corre bem, com a mensagem de sucesso.
    fun autenticar(
        email: String,
        palavraPasse: String,
        registar: Boolean,
        aoConcluir: (String) -> Unit
    ) {
        // Ignora toques repetidos enquanto o pedido anterior não termina.
        if (aAutenticar) return

        // Valida os campos antes de contactar o Firebase.
        val emailNormalizado = email.trim()
        erro = when {
            emailNormalizado.isEmpty() || palavraPasse.isEmpty() -> "Preenche o email e a palavra-passe."
            !Patterns.EMAIL_ADDRESS.matcher(emailNormalizado).matches() -> "Introduz um email válido."
            else -> null
        }
        if (erro != null) return

        aAutenticar = true
        // O Firebase Authentication cria a conta ou confirma o email e a palavra-passe.
        val pedido = if (registar) {
            auth.createUserWithEmailAndPassword(emailNormalizado, palavraPasse)
        } else {
            auth.signInWithEmailAndPassword(emailNormalizado, palavraPasse)
        }

        // A resposta do Firebase chega mais tarde; este bloco corre quando ela chega.
        pedido.addOnCompleteListener { resultado ->
            aAutenticar = false
            if (resultado.isSuccessful) {
                // Entrega a mensagem de sucesso a quem chamou a função, que a mostra num Toast.
                aoConcluir(if (registar) "Conta criada com sucesso!" else "Sessão iniciada com sucesso!")
            } else {
                // Traduz o erro do Firebase para uma mensagem que o utilizador entenda.
                erro = when (resultado.exception) {
                    is FirebaseNetworkException -> "Verifica a ligação à internet e tenta novamente."
                    is FirebaseAuthWeakPasswordException -> "A palavra-passe não cumpre os requisitos do Firebase."
                    // O Firebase bloqueia durante uns minutos depois de muitas tentativas seguidas.
                    is FirebaseTooManyRequestsException -> "Demasiadas tentativas. Espera uns minutos e tenta novamente."
                    else -> if (registar) {
                        "Não foi possível registar a conta. Verifica os dados e tenta novamente."
                    } else {
                        "Não foi possível iniciar sessão. Confirma o email e a palavra-passe."
                    }
                }
            }
        }
    }
}

// Desenha o ecrã de login e liga os botões ao LoginViewModel.
@Composable
internal fun EcraLogin(login: LoginViewModel) {
    // O email mantém-se ao rodar o telemóvel; a palavra-passe não é guardada, por segurança.
    var email by rememberSaveable { mutableStateOf("") }
    var palavraPasse by remember { mutableStateOf("") }
    val contexto = LocalContext.current.applicationContext
    val foco = LocalFocusManager.current

    // Fecha o teclado, pede o login ou o registo e mostra o Toast se correr bem.
    fun autenticar(registar: Boolean) {
        foco.clearFocus()
        login.autenticar(email, palavraPasse, registar) { mensagem ->
            Toast.makeText(contexto, mensagem, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // O logo da app, por cima do título.
                Image(
                    painter = painterResource(R.drawable.logo_feriados),
                    contentDescription = "Logótipo da app Feriados",
                    modifier = Modifier.size(120.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text("Iniciar sessão", fontSize = 28.sp)
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        login.limparErro()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !login.aAutenticar,
                    singleLine = true,
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = palavraPasse,
                    onValueChange = {
                        palavraPasse = it
                        login.limparErro()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !login.aAutenticar,
                    singleLine = true,
                    label = { Text("Palavra-passe") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { autenticar(registar = false) })
                )
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { autenticar(registar = false) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !login.aAutenticar
                ) {
                    Text("Entrar")
                }
                Spacer(Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { autenticar(registar = true) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !login.aAutenticar
                ) {
                    Text("Registar nova conta")
                }

                // Botão para recuperar a palavra-passe: usa o email escrito no campo acima.
                TextButton(
                    onClick = {
                        // Fecha o teclado antes de fazer o pedido.
                        foco.clearFocus()
                        login.recuperarPalavraPasse(email) { mensagem ->
                            Toast.makeText(contexto, mensagem, Toast.LENGTH_LONG).show()
                        }
                    },
                    enabled = !login.aAutenticar
                ) {
                    Text("Esqueci-me da palavra-passe")
                }

                if (login.aAutenticar) {
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(Modifier.size(24.dp))
                }

                login.erro?.let { mensagem ->
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = mensagem,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }
            }
        }
    }
}
