package br.com.solarclean.app.ui.telas.agendar

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.data.remote.PrecoResponse
import br.com.solarclean.app.dispositivo.Notificacoes
import br.com.solarclean.app.dominio.Validacoes
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.EstadoTela
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.*
import br.com.solarclean.app.util.Formatos
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun TelaAgendar(
    aoConcluir: () -> Unit,
    viewModel: AgendarViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var tentou by rememberSaveable { mutableStateOf(false) }
    var mostrarCalendario by rememberSaveable { mutableStateOf(false) }

    // Permissão de notificação (Android 13+): pedida com explicação, não de surpresa
    var podeNotificar by remember { mutableStateOf(Notificacoes.permissaoConcedida(context)) }
    val pedirPermissao = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->
        podeNotificar = concedida
    }

    // Agendamento gravado: mostra a notificação e vai para "Meus serviços"
    LaunchedEffect(estado.concluido) {
        if (estado.concluido) {
            estado.agendamento?.let { Notificacoes.agendamentoConfirmado(context, it) }
            aoConcluir()
        }
    }

    val disponibilidade = (estado.preco as? EstadoTela.Sucesso)?.dados?.data
    val erroData = when {
        tentou && estado.data == null -> "Escolha a data do serviço."
        disponibilidade != null && !disponibilidade.disponivel -> disponibilidade.msg
        else -> null
    }
    val erroQtd = if (tentou || estado.qtd.isNotEmpty()) Validacoes.quantidadePlacas(estado.qtd) else null
    val erroEndereco = if (tentou) Validacoes.endereco(estado.endereco) else null

    Pagina {
        Titulo("Área do cliente", "Agendar limpeza", "O valor e a disponibilidade da data são consultados no servidor enquanto você preenche.")

        if (!podeNotificar && Notificacoes.precisaPedirPermissao()) {
            CartaoBranco {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Blue)
                    Spacer(Modifier.width(10.dp))
                    Text("Quer receber a confirmação do agendamento como notificação no celular?", color = Navy)
                }
                TextButton(onClick = { pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text("Permitir notificações")
                }
            }
        }

        when (val catalogo = estado.catalogo) {
            EstadoTela.Carregando -> EstadoCarregando("Carregando tipos de serviço...")
            is EstadoTela.Erro -> EstadoErro(catalogo.mensagem, viewModel::carregarCatalogo)
            is EstadoTela.Vazio -> EstadoErro(catalogo.mensagem, viewModel::carregarCatalogo)
            is EstadoTela.Sucesso -> {
                val dados = catalogo.dados.dados
                if (catalogo.dados.doCache) {
                    FaixaMensagem("Sem conexão com o servidor. Você só conseguirá confirmar quando a conexão voltar.", TipoFaixa.INFO)
                }
                estado.erroEnvio?.let { FaixaMensagem(it, TipoFaixa.ERRO, estado.detalhesErro) }

                CartaoBranco {
                    Text("1. Data do serviço", color = Navy, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { mostrarCalendario = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(estado.data?.let { "${Formatos.dataPorExtenso(it)} (${Formatos.data(it)})" } ?: "Escolher data")
                    }
                    when {
                        erroData != null -> Text(erroData, color = Danger, fontSize = 14.sp)
                        disponibilidade?.disponivel == true -> Text(disponibilidade?.msg.orEmpty(), color = Success, fontSize = 14.sp)
                        else -> Text(
                            "Agendamentos a partir de amanhã, até ${dados.regras.maxAgendamentosDia} serviços por dia.",
                            color = Muted, fontSize = 14.sp
                        )
                    }
                }

                CartaoBranco {
                    Text("2. Sua instalação", color = Navy, fontWeight = FontWeight.Bold)
                    LinhaOpcoes(
                        dados.servicos.map { it.tipo to "${it.nome} • ${Formatos.moeda(it.precoPlaca)}" },
                        estado.tipo,
                        viewModel::alterarTipo
                    )
                    CampoTexto(
                        estado.qtd, viewModel::alterarQtd, "Quantidade de placas",
                        erro = erroQtd, teclado = KeyboardType.Number
                    )
                    LinhaCheckbox(estado.telhadoAlto, viewModel::alterarTelhado, "Telhado alto (acima de 2 andares)")
                    CampoTexto(
                        estado.endereco, viewModel::alterarEndereco, "Endereço completo",
                        erro = erroEndereco, dica = "Rua, número, bairro e cidade", acaoTeclado = ImeAction.Done
                    )
                }

                ResumoPreco(estado.preco, viewModel::tentarCalcularDeNovo)

                BotaoAcao(
                    "Confirmar agendamento",
                    {
                        tentou = true
                        val valido = estado.data != null && disponibilidade?.disponivel != false &&
                            Validacoes.quantidadePlacas(estado.qtd) == null && Validacoes.endereco(estado.endereco) == null
                        if (valido) viewModel.confirmar()
                    },
                    carregando = estado.enviando,
                    icone = Icons.Default.EventAvailable
                )
                Text("Cancelamento grátis pelo app com pelo menos 1 dia de antecedência.", color = Muted, fontSize = 13.sp)
            }
        }
    }

    if (mostrarCalendario) {
        SeletorData(
            atual = estado.data,
            aoEscolher = { viewModel.alterarData(it); mostrarCalendario = false },
            aoFechar = { mostrarCalendario = false }
        )
    }
}

@Composable
private fun ResumoPreco(preco: EstadoTela<PrecoResponse>?, aoTentarNovamente: () -> Unit) {
    CartaoBranco {
        Text("3. Resumo do valor", color = Navy, fontWeight = FontWeight.Bold)
        when (preco) {
            null -> Text("Informe uma quantidade válida de placas para ver o valor.", color = Muted)
            EstadoTela.Carregando -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Blue)
                Spacer(Modifier.width(10.dp))
                Text("Calculando no servidor...", color = Muted)
            }
            is EstadoTela.Erro -> {
                Text(preco.mensagem, color = Danger)
                TextButton(onClick = aoTentarNovamente) { Text("Tentar novamente") }
            }
            is EstadoTela.Vazio -> Text(preco.mensagem, color = Muted)
            is EstadoTela.Sucesso -> {
                val p = preco.dados
                LinhaValor("Valor base", Formatos.moeda(p.base))
                if (p.adicional > 0) LinhaValor("Telhado alto", "+ ${Formatos.moeda(p.adicional)}")
                if (p.desconto > 0) LinhaValor("Desconto por volume", "- ${Formatos.moeda(p.desconto)}", cor = Success)
                if (p.minimoAplicado) Text("Aplicado o valor mínimo por serviço.", color = Muted, fontSize = 13.sp)
                HorizontalDivider()
                LinhaValor("Total", Formatos.moeda(p.total), negrito = true, cor = Blue)
            }
        }
    }
}

/** Calendário que só permite datas a partir de amanhã (prevenção de erro). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeletorData(atual: LocalDate?, aoEscolher: (LocalDate) -> Unit, aoFechar: () -> Unit) {
    val amanha = remember { LocalDate.now().plusDays(1) }
    val limite = remember { LocalDate.now().plusDays(180) }
    val estado = rememberDatePickerState(
        initialSelectedDateMillis = (atual ?: amanha).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        yearRange = amanha.year..limite.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val dia = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
                return !dia.isBefore(amanha) && !dia.isAfter(limite)
            }

            override fun isSelectableYear(year: Int): Boolean = year in amanha.year..limite.year
        }
    )
    DatePickerDialog(
        onDismissRequest = aoFechar,
        confirmButton = {
            TextButton(
                onClick = {
                    estado.selectedDateMillis?.let {
                        aoEscolher(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                },
                enabled = estado.selectedDateMillis != null
            ) { Text("Confirmar") }
        },
        dismissButton = { TextButton(onClick = aoFechar) { Text("Cancelar") } }
    ) {
        DatePicker(state = estado)
    }
}
