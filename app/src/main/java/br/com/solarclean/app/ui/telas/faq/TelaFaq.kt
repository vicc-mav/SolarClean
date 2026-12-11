package br.com.solarclean.app.ui.telas.faq

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.Blue
import br.com.solarclean.app.ui.theme.Muted
import br.com.solarclean.app.ui.theme.Navy

/** Perguntas frequentes: texto institucional (o mesmo da página faq.php do site). */
private val PERGUNTAS = listOf(
    "Sobre a limpeza" to listOf(
        "Com que frequência devo limpar as placas?" to "Depende do local. Regiões com poeira, obras, árvores ou aves podem exigir limpezas mais frequentes.",
        "A limpeza pode danificar as placas?" to "Quando feita corretamente, não. A SolarClean usa água e escovas macias, sem produtos abrasivos.",
        "Preciso estar em casa?" to "A presença não é obrigatória se a equipe tiver acesso ao local das placas."
    ),
    "Preços" to listOf(
        "Como o preço é calculado?" to "Preço por placa multiplicado pela quantidade. Telhado alto soma 20%, 20 placas ou mais recebem 10% de desconto e há um valor mínimo por serviço.",
        "Vejo o valor antes de confirmar?" to "Sim. Na tela Agendar o app consulta o servidor e mostra o valor enquanto você preenche."
    ),
    "Agendamento" to listOf(
        "Quantos serviços vocês fazem por dia?" to "No máximo 3 serviços por dia. Datas lotadas aparecem como indisponíveis.",
        "Posso agendar para amanhã?" to "Sim. A primeira data disponível é amanhã.",
        "Como cancelo um agendamento?" to "Em Meus serviços, com pelo menos 1 dia de antecedência."
    ),
    "Conta" to listOf(
        "Preciso de conta para agendar?" to "Sim. A conta permite acompanhar serviços, valores e histórico.",
        "Como altero meu nome ou minha senha?" to "Na aba Conta."
    )
)

@Composable
fun TelaFaq(aoContato: () -> Unit) {
    Pagina {
        Titulo("Central de ajuda", "Perguntas frequentes", "Respostas sobre limpeza, preços, agendamento e conta.")
        PERGUNTAS.forEach { (grupo, itens) ->
            Text(grupo, color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            itens.forEach { (pergunta, resposta) -> ItemFaq(pergunta, resposta) }
        }
        CartaoInfo("Ainda tem dúvidas?", "Envie uma mensagem para a equipe SolarClean.", Icons.Default.Email)
        BotaoAcao("Falar com a SolarClean", aoContato, secundario = true)
    }
}

@Composable
private fun ItemFaq(pergunta: String, resposta: String) {
    var aberto by rememberSaveable(pergunta) { mutableStateOf(false) }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClickLabel = if (aberto) "recolher resposta" else "ver resposta") { aberto = !aberto }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(pergunta, modifier = Modifier.weight(1f), color = Navy, fontWeight = FontWeight.Bold)
                Icon(if (aberto) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = Blue)
            }
            if (aberto) {
                Spacer(Modifier.height(10.dp))
                Text(resposta, color = Muted, lineHeight = 21.sp)
            }
        }
    }
}
