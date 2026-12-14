package com.example.feriados

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// O que a pessoa quer fazer num feriado. O id é o do documento no Firestore.
data class Plano(val id: String, val feriado: Feriado, val texto: String)

// Tamanho máximo do texto de um plano. Tem de ser igual ao limite em firestore.rules.
const val MAXIMO_TEXTO_PLANO = 500

// Nome (ID) da base de dados criada na consola do Firebase.
private const val BASE_DE_DADOS = "feriados"

// Lê, cria, edita e apaga os planos da conta "uid" no Firestore, em users/{uid}/planos.
internal class PlanosViewModel(uid: String) : ViewModel() {
    // O que o ecrã mostra: os planos, se ainda está a carregar e o erro.
    var planos by mutableStateOf<List<Plano>>(emptyList())
        private set

    var aCarregar by mutableStateOf(true)
        private set

    var erro by mutableStateOf<String?>(null)
        private set

    // Sem uid (ex.: no Preview do Android Studio) não há ligação à base de dados.
    private val colecao = if (uid.isEmpty()) {
        null
    } else {
        FirebaseFirestore.getInstance(BASE_DE_DADOS)
            .collection("users").document(uid).collection("planos")
    }

    // Guarda a escuta do Firestore para a poder desligar depois.
    private var escuta: ListenerRegistration? = null

    // Fica à escuta: sempre que os planos mudam, a lista do ecrã atualiza-se.
    // É chamada sempre que se entra na parte principal da app (ex.: depois de iniciar sessão).
    fun ligar() {
        desligar()
        erro = null
        escuta = colecao?.addSnapshotListener { resultado, falha ->
            aCarregar = false
            if (falha != null) {
                erro = "Não foi possível ler os planos. Fecha a app e tenta novamente."
            } else if (resultado != null) {
                planos = resultado.documents.mapNotNull { documento ->
                    val nome = documento.getString("nome")
                    val data = documento.getString("data")
                    val texto = documento.getString("texto")
                    // Ignora documentos a que falte algum campo.
                    if (nome == null || data == null || texto == null) {
                        null
                    } else {
                        Plano(documento.id, Feriado(nome, data), texto)
                    }
                }.sortedBy { it.feriado.data }
            }
        }
    }

    // Deixa de escutar (ex.: ao terminar sessão).
    fun desligar() {
        escuta?.remove()
        escuta = null
    }

    // Sem internet, o Firestore mostra logo o plano na lista e envia-o quando houver ligação.
    fun adicionar(feriado: Feriado, texto: String) {
        erro = null
        val campos = mapOf(
            "nome" to feriado.nome,
            "data" to feriado.data,
            "texto" to texto.trim()
        )
        colecao?.add(campos)?.addOnFailureListener {
            erro = "Não foi possível guardar o plano."
        }
    }

    // Muda só o texto do plano; o feriado fica igual.
    fun editar(id: String, texto: String) {
        erro = null
        colecao?.document(id)?.update("texto", texto.trim())?.addOnFailureListener {
            erro = "Não foi possível editar o plano."
        }
    }

    // Apaga o plano pelo id.
    fun apagar(id: String) {
        erro = null
        colecao?.document(id)?.delete()?.addOnFailureListener {
            erro = "Não foi possível apagar o plano."
        }
    }

    // Deixa de escutar quando o ViewModel é destruído.
    override fun onCleared() {
        desligar()
    }
}
