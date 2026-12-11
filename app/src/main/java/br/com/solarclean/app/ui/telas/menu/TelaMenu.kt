package br.com.solarclean.app.ui.telas.menu

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import br.com.solarclean.app.ui.EstadoSessao
import br.com.solarclean.app.ui.componentes.Pagina
import br.com.solarclean.app.ui.componentes.Titulo
import br.com.solarclean.app.ui.navegacao.Rotas
import br.com.solarclean.app.ui.theme.Blue
import br.com.solarclean.app.ui.theme.Muted
import br.com.solarclean.app.ui.theme.Navy

private data class ItemMenu(val rotulo: String, val descricao: String, val rota: String, val icone: ImageVector)

@Composable
fun TelaMenu(sessao: EstadoSessao, aoNavegar: (String) -> Unit) {
    val conta = if (sessao is EstadoSessao.Logado) listOf(
        ItemMenu("Agendar limpeza", "Escolha data, tipo e quantidade", Rotas.AGENDAR, Icons.Default.EventAvailable),
        ItemMenu("Meus serviços", "Acompanhe e cancele agendamentos", Rotas.AGENDAMENTOS, Icons.Default.CalendarMonth),
        ItemMenu("Minha conta", "Dados pessoais, senha e saída", Rotas.PERFIL, Icons.Default.AccountCircle)
    ) else listOf(
        ItemMenu("Entrar", "Acesse sua conta", Rotas.LOGIN, Icons.AutoMirrored.Filled.Login),
        ItemMenu("Criar conta", "Cadastro rápido para agendar", Rotas.CADASTRO, Icons.Default.PersonAdd)
    )
    val geral = listOf(
        ItemMenu("Simulador", "Quanto você perde com placas sujas", Rotas.SIMULADOR, Icons.Default.Calculate),
        ItemMenu("Dúvidas", "Perguntas frequentes", Rotas.FAQ, Icons.Default.QuestionAnswer),
        ItemMenu("Contato", "Envie uma mensagem para a equipe", Rotas.CONTATO, Icons.Default.Email),
        ItemMenu("Servidor", "Endereço da API e teste de conexão", Rotas.SERVIDOR, Icons.Default.Dns)
    )
    Pagina {
        Titulo("Navegação", "Menu SolarClean")
        Text("Conta", color = Blue, fontWeight = FontWeight.Bold)
        conta.forEach { ItemDoMenu(it, aoNavegar) }
        Text("Mais opções", color = Blue, fontWeight = FontWeight.Bold)
        geral.forEach { ItemDoMenu(it, aoNavegar) }
    }
}

@Composable
private fun ItemDoMenu(item: ItemMenu, aoNavegar: (String) -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable { aoNavegar(item.rota) },
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(item.icone, contentDescription = null, tint = Blue)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.rotulo, color = Navy, fontWeight = FontWeight.Bold)
                Text(item.descricao, color = Muted)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Blue)
        }
    }
}
