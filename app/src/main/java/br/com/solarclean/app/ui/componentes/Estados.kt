package br.com.solarclean.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.solarclean.app.ui.Aviso
import br.com.solarclean.app.ui.theme.*

// Componentes dos estados de tela: carregando, erro, vazio e avisos de sucesso/erro.

@Composable
fun EstadoCarregando(texto: String = "Carregando...") {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp).semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(color = Blue)
        Text(texto, color = Muted)
    }
}

@Composable
fun EstadoErro(mensagem: String, aoTentarNovamente: (() -> Unit)? = null) {
    CaixaCentral(
        icone = Icons.Default.CloudOff,
        corIcone = Danger,
        fundoIcone = DangerSoft,
        titulo = "Não foi possível carregar",
        mensagem = mensagem,
        textoBotao = if (aoTentarNovamente != null) "Tentar novamente" else null,
        aoClicar = aoTentarNovamente
    )
}

@Composable
fun EstadoVazio(
    titulo: String,
    mensagem: String,
    icone: ImageVector = Icons.Default.EventAvailable,
    textoBotao: String? = null,
    aoClicar: (() -> Unit)? = null
) {
    CaixaCentral(icone, Blue, YellowSoft, titulo, mensagem, textoBotao, aoClicar)
}

@Composable
private fun CaixaCentral(
    icone: ImageVector,
    corIcone: Color,
    fundoIcone: Color,
    titulo: String,
    mensagem: String,
    textoBotao: String?,
    aoClicar: (() -> Unit)?
) {
    CartaoBranco(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(
            Modifier.fillMaxWidth().padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(56.dp).background(fundoIcone, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icone, contentDescription = null, tint = corIcone, modifier = Modifier.size(30.dp))
            }
            Text(titulo, color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp, textAlign = TextAlign.Center)
            Text(mensagem, color = Muted, textAlign = TextAlign.Center, lineHeight = 21.sp)
            if (textoBotao != null && aoClicar != null) {
                Spacer(Modifier.height(4.dp))
                BotaoAcao(textoBotao, aoClicar)
            }
        }
    }
}

/** Faixa colorida com ícone + texto. Cor nunca é a única pista: sempre há ícone e texto. */
@Composable
fun FaixaAviso(aviso: Aviso?) {
    if (aviso == null) return
    FaixaMensagem(aviso.texto, if (aviso.sucesso) TipoFaixa.SUCESSO else TipoFaixa.ERRO)
}

enum class TipoFaixa { SUCESSO, ERRO, INFO }

@Composable
fun FaixaMensagem(texto: String, tipo: TipoFaixa, detalhes: List<String> = emptyList()) {
    val (fundo, cor, icone) = when (tipo) {
        TipoFaixa.SUCESSO -> Triple(SuccessSoft, Success, Icons.Default.CheckCircle)
        TipoFaixa.ERRO -> Triple(DangerSoft, Danger, Icons.Default.Error)
        TipoFaixa.INFO -> Triple(InfoSoft, Blue, Icons.Default.Info)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(fundo, RoundedCornerShape(12.dp))
            .padding(14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.Top
    ) {
        Icon(icone, contentDescription = null, tint = cor)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(texto, color = cor, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
            detalhes.filter { it != texto }.forEach { Text("• $it", color = cor, fontSize = 13.sp) }
        }
    }
}
