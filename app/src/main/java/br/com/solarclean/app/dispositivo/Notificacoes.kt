package br.com.solarclean.app.dispositivo

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import br.com.solarclean.app.MainActivity
import br.com.solarclean.app.R
import br.com.solarclean.app.data.remote.AgendamentoDto
import br.com.solarclean.app.util.Formatos

/**
 * RECURSO DO DISPOSITIVO: notificação local.
 * Depois que a API confirma um agendamento, o aparelho mostra uma notificação
 * com data, tipo, valor e endereço do serviço.
 * No Android 13+ é preciso pedir a permissão POST_NOTIFICATIONS (feito na tela Agendar).
 */
object Notificacoes {
    private const val CANAL_AGENDAMENTOS = "agendamentos"

    fun criarCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_AGENDAMENTOS,
            "Agendamentos",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Confirmações de limpezas agendadas" }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(canal)
    }

    /** No Android 12 ou anterior a permissão é concedida na instalação. */
    fun precisaPedirPermissao(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    fun permissaoConcedida(context: Context): Boolean =
        !precisaPedirPermissao() || ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // a permissão é conferida na primeira linha
    fun agendamentoConfirmado(context: Context, agendamento: AgendamentoDto): Boolean {
        if (!permissaoConcedida(context)) return false

        val abrirApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val data = Formatos.dataApi(agendamento.dataServico)
        val resumo = "$data • ${agendamento.tipoRotulo} • ${Formatos.moeda(agendamento.valor)}"

        val notificacao = NotificationCompat.Builder(context, CANAL_AGENDAMENTOS)
            .setSmallIcon(R.drawable.ic_notificacao)
            .setContentTitle("Limpeza agendada!")
            .setContentText(resumo)
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "$resumo\n${agendamento.qtdPlacas} placas • ${agendamento.endereco}"
                )
            )
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(agendamento.id, notificacao)
        return true
    }
}
