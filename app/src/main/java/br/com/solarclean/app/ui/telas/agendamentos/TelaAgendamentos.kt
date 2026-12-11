package br.com.solarclean.app.ui.telas.agendamentos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.data.remote.AgendamentoDto
import br.com.solarclean.app.dispositivo.AcoesDispositivo
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.EstadoTela
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.*
import br.com.solarclean.app.util.Formatos

@Composable
fun TelaAgendamentos(
    novoAgendamento: Boolean,
    aoAgendar: () -> Unit,
    viewModel: AgendamentosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var paraCancelar by remember { mutableStateOf<AgendamentoDto?>(null) }

    // Sempre que a tela aparece, busca a lista atualizada no servidor
    LaunchedEffect(Unit) { viewModel.carregar() }

    Pagina {
        Titulo("Área do cliente", "Meus serviços", "Acompanhe seus serviços e cancele os que ainda não aconteceram.")
        if (novoAgendamento && estado.aviso == null) {
            FaixaMensagem("Agendamento confirmado! A equipe vai até o endereço na data escolhida.", TipoFaixa.SUCESSO)
        }
        FaixaAviso(estado.aviso)

        when (val lista = estado.lista) {
            EstadoTela.Carregando -> EstadoCarregando("Buscando seus agendamentos...")
            is EstadoTela.Erro -> EstadoErro(lista.mensagem) { viewModel.carregar() }
            is EstadoTela.Vazio -> EstadoVazio(
                "Você ainda não tem agendamentos", lista.mensagem,
                textoBotao = "Agendar limpeza", aoClicar = aoAgendar
            )
            is EstadoTela.Sucesso -> {
                val resumo = lista.dados.resumo
                LinhaOpcoes(
                    listOf(
                        "todos" to "Todos (${lista.dados.agendamentos.size})",
                        "agendado" to "Agendados (${resumo.agendado})",
                        "concluido" to "Concluídos (${resumo.concluido})",
                        "cancelado" to "Cancelados (${resumo.cancelado})"
                    ),
                    estado.filtro,
                    viewModel::filtrar
                )
                val filtrados = lista.dados.agendamentos.filter { estado.filtro == "todos" || it.situacao == estado.filtro }
                if (filtrados.isEmpty()) Text("Nenhum agendamento neste filtro.", color = Muted)
                filtrados.forEach { ag ->
                    CartaoAgendamento(
                        ag = ag,
                        cancelando = estado.cancelandoId == ag.id,
                        aoCancelar = { paraCancelar = ag },
                        aoAbrirMapa = {
                            AcoesDispositivo.abrirNoMapa(context, ag.endereco)?.let { viewModel.mostrarAviso(it, false) }
                        },
                        aoAdicionarAgenda = {
                            AcoesDispositivo.adicionarNaAgenda(context, ag)?.let { viewModel.mostrarAviso(it, false) }
                        }
                    )
                }
                BotaoAcao("Novo agendamento", aoAgendar, secundario = true, icone = Icons.Default.Add)
                TextButton(onClick = { viewModel.carregar() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Atualizar lista")
                }
            }
        }
    }

    // Confirmação antes de cancelar (prevenção de erro: ação que não pode ser desfeita pelo app)
    paraCancelar?.let { ag ->
        AlertDialog(
            onDismissRequest = { paraCancelar = null },
            icon = { Icon(Icons.Default.EventBusy, contentDescription = null, tint = Danger) },
            title = { Text("Cancelar agendamento?") },
            text = { Text("Limpeza de ${Formatos.dataApi(ag.dataServico)} em ${ag.endereco}. Essa ação não pode ser desfeita pelo app.") },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelar(ag.id); paraCancelar = null }) {
                    Text("Sim, cancelar", color = Danger)
                }
            },
            dismissButton = { TextButton(onClick = { paraCancelar = null }) { Text("Manter") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartaoAgendamento(
    ag: AgendamentoDto,
    cancelando: Boolean,
    aoCancelar: () -> Unit,
    aoAbrirMapa: () -> Unit,
    aoAdicionarAgenda: () -> Unit
) {
    CartaoBranco {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(Formatos.dataApi(ag.dataServico), color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "${ag.tipoRotulo} • ${ag.qtdPlacas} placas" + if (ag.telhadoAlto) " • telhado alto" else "",
                    color = Muted, fontSize = 14.sp
                )
            }
            Selo(ag.situacao, ag.situacaoRotulo)
        }
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Place, contentDescription = null, tint = Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(ag.endereco, color = Muted, fontSize = 14.sp)
        }
        LinhaValor("Valor", Formatos.moeda(ag.valor), negrito = true, cor = Blue)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = aoAbrirMapa) {
                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Ver no mapa")
            }
            if (ag.situacao == "agendado") {
                TextButton(onClick = aoAdicionarAgenda) {
                    Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Adicionar à agenda")
                }
            }
            if (ag.podeCancelar) {
                TextButton(
                    onClick = aoCancelar,
                    enabled = !cancelando,
                    colors = ButtonDefaults.textButtonColors(contentColor = Danger)
                ) {
                    if (cancelando) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Danger)
                    else Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (cancelando) "Cancelando..." else "Cancelar")
                }
            }
        }
        if (ag.situacao == "agendado" && !ag.podeCancelar) {
            Text("Cancelamento pelo app só com pelo menos 1 dia de antecedência.", color = Muted, fontSize = 12.sp)
        }
    }
}

/** Selo de situação: cor + texto (a cor nunca é a única informação). */
@Composable
private fun Selo(situacao: String, rotulo: String) {
    val (fundo, cor) = when (situacao) {
        "agendado" -> InfoSoft to Blue
        "concluido" -> SuccessSoft to Success
        else -> DangerSoft to Danger
    }
    Text(
        rotulo,
        color = cor,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.background(fundo, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp)
    )
}
