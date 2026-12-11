package br.com.solarclean.app.ui.telas.simulador

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.dominio.CalculadoraSolar
import br.com.solarclean.app.dominio.Validacoes
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.telas.servicos.ConteudoCatalogo
import br.com.solarclean.app.ui.telas.servicos.ServicosViewModel
import br.com.solarclean.app.ui.theme.Muted
import br.com.solarclean.app.ui.theme.Navy
import br.com.solarclean.app.util.Formatos

/**
 * Simulador: estima a energia perdida com placas sujas (cálculo local, sem internet)
 * e o preço da limpeza usando os preços e regras recebidos da API.
 */
@Composable
fun TelaSimulador(
    aoAgendar: () -> Unit,
    viewModel: ServicosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    var qtd by rememberSaveable { mutableStateOf("12") }
    var watts by rememberSaveable { mutableStateOf("550") }
    var sol by rememberSaveable { mutableStateOf("5") }
    var tarifa by rememberSaveable { mutableStateOf("0,95") }
    var meses by rememberSaveable { mutableStateOf("6") }
    var perda by rememberSaveable { mutableIntStateOf(10) }
    var tipo by rememberSaveable { mutableStateOf("residencial") }
    var alto by rememberSaveable { mutableStateOf(false) }

    fun decimal(v: String) = v.replace(',', '.').toDoubleOrNull()
    val placas = (qtd.toIntOrNull() ?: 1).coerceIn(1, 500)
    val horas = (decimal(sol) ?: 5.0).coerceIn(2.0, 8.0)
    val valorKwh = (decimal(tarifa) ?: 0.95).coerceIn(0.1, 5.0)
    val periodo = (meses.toIntOrNull() ?: 1).coerceIn(1, 36)
    val sim = CalculadoraSolar.simular(placas, watts.toDouble(), horas, valorKwh, perda.toDouble())

    Pagina {
        Titulo("Simulador", "O que você perde", "Preencha os dados para estimar a geração que deixa de acontecer com placas sujas.")
        CartaoBranco {
            CampoTexto(
                qtd, { qtd = it.filter(Char::isDigit).take(3) }, "Quantidade de placas",
                erro = Validacoes.quantidadePlacas(qtd), teclado = KeyboardType.Number
            )
            Text("Potência de cada placa", color = Navy, fontWeight = FontWeight.SemiBold)
            LinhaOpcoes(listOf("400", "450", "550", "600", "700").map { it to "$it W" }, watts) { watts = it }
            CampoTexto(sol, { sol = it.take(4) }, "Horas de sol forte por dia", dica = "Entre 2 e 8 horas", teclado = KeyboardType.Decimal)
            CampoTexto(tarifa, { tarifa = it.take(5) }, "Tarifa de energia (R$/kWh)", dica = "Veja na sua conta de luz", teclado = KeyboardType.Decimal)
            CampoTexto(meses, { meses = it.filter(Char::isDigit).take(2) }, "Meses sem limpeza", dica = "De 1 a 36", teclado = KeyboardType.Number)
            Text("Como estão as placas?", color = Navy, fontWeight = FontWeight.Bold)
            listOf(4 to "Pouca sujeira", 10 to "Sujeira visível", 20 to "Sujeira pesada").forEach { (valor, rotulo) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .selectable(selected = perda == valor, role = Role.RadioButton, onClick = { perda = valor }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = perda == valor, onClick = null)
                    Spacer(Modifier.width(8.dp))
                    Text("$rotulo • perda estimada de $valor%", color = Muted, fontSize = 14.sp)
                }
            }
        }

        Titulo("Resultado estimado", "Sua geração por mês")
        CartaoInfo("Placas limpas", "${Formatos.numero(sim.geracaoLimpa)} kWh/mês", Icons.Default.WbSunny)
        CartaoInfo("Placas sujas", "${Formatos.numero(sim.geracaoSuja)} kWh/mês", Icons.Default.Cloud)
        CartaoInfo("Você deixa de gerar", "${Formatos.numero(sim.perdaKwh)} kWh/mês", Icons.Default.Bolt)
        CartaoInfo("Valor perdido", "${Formatos.moeda(sim.perdaReais)} por mês", Icons.Default.Payments)
        CartaoInfo("No período sem limpeza", "${Formatos.moeda(sim.perdaReais * periodo)} em $periodo meses", Icons.Default.DateRange)

        Titulo("Quanto custa", "Valor da limpeza", "Calculado com os preços e regras do servidor.")
        ConteudoCatalogo(estado, viewModel::carregar) { catalogo ->
            val servicos = catalogo.dados.servicos
            val servico = servicos.firstOrNull { it.tipo == tipo } ?: servicos.first()
            LinhaOpcoes(servicos.map { it.tipo to it.nome }, servico.tipo) { tipo = it }
            LinhaCheckbox(alto, { alto = it }, "Telhado alto (+${Formatos.percentual(catalogo.dados.regras.adicionalTelhadoAlto)})")
            val preco = CalculadoraSolar.precoLimpeza(servico.precoPlaca, placas, alto, catalogo.dados.regras)
            CartaoInfo("Uma limpeza custa", Formatos.moeda(preco), Icons.Default.CleaningServices)
            val perdaNoPeriodo = sim.perdaReais * periodo
            FaixaMensagem(
                if (perdaNoPeriodo >= preco) "A perda em $periodo meses (${Formatos.moeda(perdaNoPeriodo)}) já paga a limpeza."
                else "A perda em $periodo meses é de ${Formatos.moeda(perdaNoPeriodo)}. Compare com o valor da limpeza.",
                TipoFaixa.INFO
            )
        }
        Text(
            "Estimativa com rendimento do sistema de 80% e perda constante. Chuva, inclinação, sombra e inversor alteram o resultado real.",
            color = Muted, fontSize = 12.sp
        )
        BotaoAcao("Agendar limpeza", aoAgendar, icone = Icons.Default.Event)
    }
}
