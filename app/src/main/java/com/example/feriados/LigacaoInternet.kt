package com.example.feriados

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

// Diz se o telemóvel tem ligação à internet neste momento.
private fun temInternet(gestor: ConnectivityManager): Boolean {
    // Em modo avião não há rede ativa, por isso devolve false.
    val rede = gestor.activeNetwork ?: return false
    return gestor.getNetworkCapabilities(rede)
        ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
}

// Um Flow é uma sequência de valores ao longo do tempo: emite true quando há ligação
// e false quando se perde. O primeiro valor é o estado atual; os seguintes só aparecem
// quando o estado muda (por exemplo, ao ligar ou desligar o modo avião).
fun ligacaoInternet(contexto: Context): Flow<Boolean> = callbackFlow {
    val gestor = contexto.getSystemService(ConnectivityManager::class.java)

    // O Android chama estes métodos sempre que a rede principal aparece ou desaparece.
    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            trySend(true)
        }

        override fun onLost(network: Network) {
            trySend(false)
        }
    }
    gestor.registerDefaultNetworkCallback(callback)
    trySend(temInternet(gestor))

    // Quando ninguém estiver a ouvir, deixa de pedir avisos ao Android.
    awaitClose { gestor.unregisterNetworkCallback(callback) }
}.distinctUntilChanged()
