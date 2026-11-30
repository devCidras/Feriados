package com.example.feriados

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

// O que a pessoa quer fazer num feriado. O id é o do documento no Firestore.
data class Plano(val id: String, val feriado: Feriado, val texto: String)

// Tamanho máximo do texto de um plano. Tem de ser igual ao limite em firestore.rules.
const val MAXIMO_TEXTO_PLANO = 500

// Nome (ID) da base de dados criada na consola do Firebase.
private const val BASE_DE_DADOS = "feriados"

// Lê, cria e apaga os planos da conta "uid" no Firestore, em users/{uid}/planos.
internal class PlanosViewModel(uid: String) : ViewModel() {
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

    // Fica à escuta: sempre que os planos mudam, a lista do ecrã atualiza-se.
    // ponytail: a app ainda não tem "terminar sessão". Quando tiver, é preciso voltar a ligar
    // esta escuta depois de a mesma conta entrar outra vez.
    private val escuta = colecao?.addSnapshotListener { resultado, falha ->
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

    fun apagar(id: String) {
        erro = null
        colecao?.document(id)?.delete()?.addOnFailureListener {
            erro = "Não foi possível apagar o plano."
        }
    }

    // Deixa de escutar quando o ViewModel é destruído.
    override fun onCleared() {
        escuta?.remove()
    }
}
