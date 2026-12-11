package br.com.solarclean.app.dispositivo

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CalendarContract
import br.com.solarclean.app.data.remote.AgendamentoDto
import br.com.solarclean.app.util.Formatos
import java.time.ZoneId

/**
 * Integração com outros apps do aparelho por Intents implícitas
 * (não precisam de permissão): abrir o endereço no mapa e criar evento na agenda.
 * Cada função devolve null se deu certo, ou a mensagem para mostrar ao usuário.
 */
object AcoesDispositivo {

    fun abrirNoMapa(context: Context, endereco: String): String? = iniciar(
        context,
        Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(endereco))),
        "Nenhum aplicativo de mapas encontrado no aparelho."
    )

    fun adicionarNaAgenda(context: Context, agendamento: AgendamentoDto): String? {
        val dia = Formatos.lerData(agendamento.dataServico) ?: return "Data do agendamento inválida."
        val inicio = dia.atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, "Limpeza de placas - SolarClean")
            .putExtra(CalendarContract.Events.EVENT_LOCATION, agendamento.endereco)
            .putExtra(
                CalendarContract.Events.DESCRIPTION,
                "${agendamento.tipoRotulo} • ${agendamento.qtdPlacas} placas • ${Formatos.moeda(agendamento.valor)}"
            )
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio)
            .putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        return iniciar(context, intent, "Nenhum aplicativo de agenda encontrado no aparelho.")
    }

    private fun iniciar(context: Context, intent: Intent, mensagemErro: String): String? = try {
        context.startActivity(intent)
        null
    } catch (e: ActivityNotFoundException) {
        mensagemErro
    }
}
