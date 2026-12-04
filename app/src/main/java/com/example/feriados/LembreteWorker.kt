package com.example.feriados

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

// Corre uma vez por dia (agendado em agendarLembretes): se amanhã é feriado, mostra uma notificação.
// Usa a lista guardada na cache, por isso funciona com a app fechada e sem internet.
class LembreteWorker(contexto: Context, parametros: WorkerParameters) : Worker(contexto, parametros) {

    // Sem a permissão (ou com as notificações desligadas) não mostra nada: é isso que areNotificationsEnabled()
    // confirma, por isso o aviso "MissingPermission" do Android Studio não se aplica aqui.
    @SuppressLint("MissingPermission")
    override fun doWork(): Result {
        val feriado = feriadoDeAmanha(CacheFeriados(applicationContext).ler()) ?: return Result.success()

        val notificacoes = NotificationManagerCompat.from(applicationContext)
        if (!notificacoes.areNotificationsEnabled()) return Result.success()

        criarCanal(applicationContext)
        // Ao tocar na notificação, abre a app.
        val abrirApp = PendingIntent.getActivity(
            applicationContext,
            0,
            Intent(applicationContext, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacao = NotificationCompat.Builder(applicationContext, CANAL)
            .setSmallIcon(R.drawable.baseline_event_24)
            .setContentTitle("Amanhã é feriado")
            .setContentText(textoLembrete(feriado))
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        // O identificador fixo faz com que um lembrete novo substitua o anterior em vez de se acumularem.
        notificacoes.notify(ID_NOTIFICACAO, notificacao)
        return Result.success()
    }

    private companion object {
        const val ID_NOTIFICACAO = 1
    }
}

const val CANAL = "lembretes_feriados"

// A partir do Android 8 as notificações têm de pertencer a um canal. Criar um canal que já existe não faz nada.
fun criarCanal(contexto: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val canal = NotificationChannel(CANAL, "Lembretes de feriados", NotificationManager.IMPORTANCE_DEFAULT)
    canal.description = "Avisa na véspera de cada feriado"
    contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
}
