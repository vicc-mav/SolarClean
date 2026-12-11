package br.com.solarclean.app.ui.telas.conta

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.Composable
import br.com.solarclean.app.data.local.Sessao
import br.com.solarclean.app.ui.EstadoSessao
import br.com.solarclean.app.ui.componentes.*

/**
 * Protege as telas que exigem conta. Sem login, mostra uma explicação e os botões
 * Entrar/Criar conta em vez de uma tela quebrada ou vazia.
 */
@Composable
fun ExigeLogin(
    sessao: EstadoSessao,
    motivo: String,
    aoEntrar: () -> Unit,
    aoCriarConta: () -> Unit,
    conteudo: @Composable (Sessao) -> Unit
) {
    when (sessao) {
        EstadoSessao.Carregando -> Pagina { EstadoCarregando() }
        EstadoSessao.Deslogado -> Pagina {
            Titulo("Área do cliente", "Entre na sua conta", motivo)
            CartaoInfo("Seus dados ficam protegidos", "O acesso usa e-mail e senha cadastrados no SolarClean.", Icons.Default.Lock)
            BotaoAcao("Entrar", aoEntrar)
            BotaoAcao("Criar conta", aoCriarConta, secundario = true)
        }
        is EstadoSessao.Logado -> conteudo(sessao.sessao)
    }
}
