package br.com.solarclean.app.ui.telas.servicos

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.data.repository.Catalogo
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.EstadoTela
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.Muted
import br.com.solarclean.app.util.Formatos

@Composable
fun TelaServicos(
    aoSimular: () -> Unit,
    aoAgendar: () -> Unit,
    viewModel: ServicosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    Pagina {
        Titulo("SolarClean", "Serviços e preços", "Três tipos de instalação, um cálculo transparente.")
        ConteudoCatalogo(estado, viewModel::carregar) { catalogo ->
            val regras = catalogo.dados.regras
            catalogo.dados.servicos.forEach { s ->
                CartaoPreco(s.nome, Formatos.moeda(s.precoPlaca), s.para, s.inclui)
            }
            Titulo("Como o valor é calculado", "Regras do preço")
            CartaoInfo("Valor base", "Preço por placa multiplicado pela quantidade.", Icons.Default.Calculate)
            CartaoInfo(
                "Telhado alto",
                "Adicional de ${Formatos.percentual(regras.adicionalTelhadoAlto)} para instalações acima de 2 andares.",
                Icons.Default.Height
            )
            CartaoInfo(
                "Desconto por volume",
                "${Formatos.percentual(regras.descontoVolume)} de desconto a partir de ${regras.placasParaDesconto} placas.",
                Icons.Default.Discount
            )
            CartaoInfo("Valor mínimo", "Nenhum serviço custa menos que ${Formatos.moeda(regras.valorMinimo)}.", Icons.Default.Payments)
            Titulo("Regras de agendamento", "Organização sem filas")
            CartaoInfo(
                "Até ${regras.maxAgendamentosDia} serviços por dia",
                "Quando a data lota, o app avisa na hora para você escolher outro dia.",
                Icons.Default.EventAvailable
            )
            CartaoInfo("A partir de amanhã", "Precisamos de pelo menos um dia para organizar a equipe.", Icons.Default.CalendarMonth)
            CartaoInfo("Cancelamento", "Pelo app, com pelo menos 1 dia de antecedência.", Icons.Default.Cancel)
        }
        BotaoAcao("Calcular preço e economia", aoSimular, icone = Icons.Default.Calculate)
        BotaoAcao("Agendar limpeza", aoAgendar, secundario = true, icone = Icons.Default.Event)
    }
}

/** Mostra carregando / erro / vazio / conteúdo do catálogo, avisando quando os dados vêm do cache. */
@Composable
fun ConteudoCatalogo(
    estado: EstadoTela<Catalogo>,
    aoTentarNovamente: () -> Unit,
    conteudo: @Composable (Catalogo) -> Unit
) {
    when (estado) {
        EstadoTela.Carregando -> EstadoCarregando("Buscando preços no servidor...")
        is EstadoTela.Erro -> EstadoErro(estado.mensagem, aoTentarNovamente)
        is EstadoTela.Vazio -> EstadoVazio("Nenhum serviço", estado.mensagem)
        is EstadoTela.Sucesso -> {
            if (estado.dados.doCache) {
                FaixaMensagem("Sem conexão: mostrando os preços salvos no último acesso.", TipoFaixa.INFO)
            }
            conteudo(estado.dados)
        }
    }
}

@Composable
fun ResumoRegras(catalogo: Catalogo) {
    val r = catalogo.dados.regras
    Text(
        "Telhado alto: +${Formatos.percentual(r.adicionalTelhadoAlto)}  •  " +
            "A partir de ${r.placasParaDesconto} placas: -${Formatos.percentual(r.descontoVolume)}  •  " +
            "Mínimo por serviço: ${Formatos.moeda(r.valorMinimo)}",
        color = Muted,
        fontSize = 13.sp
    )
}
