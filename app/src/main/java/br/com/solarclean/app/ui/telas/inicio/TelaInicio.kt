package br.com.solarclean.app.ui.telas.inicio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.EstadoSessao
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.telas.servicos.ConteudoCatalogo
import br.com.solarclean.app.ui.telas.servicos.ResumoRegras
import br.com.solarclean.app.ui.telas.servicos.ServicosViewModel
import br.com.solarclean.app.ui.theme.Navy
import br.com.solarclean.app.ui.theme.Yellow
import br.com.solarclean.app.util.Formatos

@Composable
fun TelaInicio(
    sessao: EstadoSessao,
    aoAgendar: () -> Unit,
    aoSimular: () -> Unit,
    aoVerServicos: () -> Unit,
    viewModel: ServicosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val saudacao = if (sessao is EstadoSessao.Logado) "Olá, ${sessao.sessao.primeiroNome}!" else "Energia solar • cuidado inteligente"

    Pagina {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Navy)) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Text(saudacao.uppercase(), color = Yellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Placa limpa\nrende mais.", color = Color.White, fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "Poeira, folhas e resíduos reduzem o rendimento das placas. A SolarClean ajuda você a recuperar a eficiência com preço transparente.",
                    color = Color.White.copy(alpha = .88f), lineHeight = 22.sp
                )
                Button(
                    onClick = aoAgendar,
                    colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = Navy),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Agendar limpeza", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = aoSimular,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = .7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) { Text("Calcular minha perda") }
            }
        }

        Titulo("Simples e transparente", "Do agendamento à placa limpa", "Você escolhe o serviço, consulta o valor e acompanha tudo pelo aplicativo.")
        CartaoInfo("1. Crie sua conta", "Cadastro com nome, e-mail e senha.", Icons.Default.PersonAdd)
        CartaoInfo("2. Informe sua instalação", "Tipo de local, quantidade de placas, endereço e altura.", Icons.Default.Home)
        CartaoInfo("3. Escolha a data", "O app consulta a disponibilidade antes de confirmar.", Icons.Default.CalendarMonth)
        CartaoInfo("4. Acompanhe", "Veja, cancele e leve seus serviços para a agenda do celular.", Icons.AutoMirrored.Filled.FactCheck)

        Titulo("Preços por placa", "Quanto custa limpar?", "Valores consultados no servidor SolarClean.")
        ConteudoCatalogo(estado, viewModel::carregar) { catalogo ->
            catalogo.dados.servicos.forEach { s ->
                CartaoPreco(s.nome, Formatos.moeda(s.precoPlaca), s.para)
            }
            ResumoRegras(catalogo)
        }
        BotaoAcao("Ver serviços e detalhes", aoVerServicos, secundario = true)
    }
}
