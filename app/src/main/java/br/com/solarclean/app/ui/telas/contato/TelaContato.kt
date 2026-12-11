package br.com.solarclean.app.ui.telas.contato

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.dominio.Validacoes
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.Navy

/** Assuntos aceitos pela tabela contatos (ENUM no MySQL) e seus rótulos. */
private val ASSUNTOS = listOf(
    "duvida" to "Dúvida",
    "orcamento" to "Orçamento",
    "agendamento" to "Agendamento",
    "outro" to "Outro"
)

@Composable
fun TelaContato(viewModel: ContatoViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var assunto by rememberSaveable { mutableStateOf("duvida") }
    var mensagem by rememberSaveable { mutableStateOf("") }
    var tentou by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(estado.nomeSugerido, estado.emailSugerido) {
        if (nome.isBlank()) nome = estado.nomeSugerido
        if (email.isBlank()) email = estado.emailSugerido
    }
    // Mensagem enviada: limpa o texto para evitar reenvio acidental
    LaunchedEffect(estado.enviados) {
        if (estado.enviados > 0) { mensagem = ""; tentou = false }
    }

    val erroNome = if (tentou) Validacoes.nome(nome) else null
    val erroEmail = if (tentou) Validacoes.email(email) else null
    val erroMensagem = if (tentou) Validacoes.mensagem(mensagem) else null

    Pagina {
        Titulo("Atendimento", "Fale com a SolarClean", "Envie sua dúvida, elogio ou pedido especial. A mensagem fica registrada no sistema.")
        estado.aviso?.let { FaixaMensagem(it.texto, if (it.sucesso) TipoFaixa.SUCESSO else TipoFaixa.ERRO, estado.detalhes) }
        CampoTexto(nome, { nome = it }, "Nome", erro = erroNome)
        CampoTexto(email, { email = it.trim() }, "E-mail", erro = erroEmail, teclado = KeyboardType.Email)
        Text("Assunto", color = Navy, fontWeight = FontWeight.Bold)
        LinhaOpcoes(ASSUNTOS, assunto) { assunto = it }
        CampoTexto(
            mensagem, { mensagem = it.take(2000) }, "Mensagem",
            erro = erroMensagem, dica = "${mensagem.length}/2000 caracteres", linhas = 5
        )
        BotaoAcao(
            "Enviar mensagem",
            {
                tentou = true
                if (Validacoes.nome(nome) == null && Validacoes.email(email) == null && Validacoes.mensagem(mensagem) == null) {
                    viewModel.enviar(nome, email, assunto, mensagem)
                }
            },
            carregando = estado.enviando,
            icone = Icons.Default.Email
        )
        estado.canais?.let { canais ->
            Titulo(titulo = "Outros canais")
            CartaoInfo("E-mail", canais.email, Icons.Default.Email)
            CartaoInfo("WhatsApp", canais.whatsapp, Icons.AutoMirrored.Filled.Chat)
            CartaoInfo("Horário", canais.horario, Icons.Default.Schedule)
        }
    }
}
