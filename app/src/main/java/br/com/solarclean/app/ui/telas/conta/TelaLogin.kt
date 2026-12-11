package br.com.solarclean.app.ui.telas.conta

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.dominio.Validacoes
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.componentes.*

@Composable
fun TelaLogin(
    aoEntrar: () -> Unit,
    aoCriarConta: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    var tentou by rememberSaveable { mutableStateOf(false) } // só mostra erros depois do 1º envio

    LaunchedEffect(estado.concluido) { if (estado.concluido) aoEntrar() }

    val erroEmail = if (tentou) Validacoes.email(email) else null
    val erroSenha = if (tentou) Validacoes.obrigatorio(senha, "a senha") else null
    val enviar = {
        tentou = true
        if (Validacoes.email(email) == null && senha.isNotEmpty()) viewModel.entrar(email, senha)
    }

    Pagina {
        Titulo("Área do cliente", "Entrar", "Acesse sua conta para agendar e acompanhar seus serviços.")
        estado.erro?.let { FaixaMensagem(it, TipoFaixa.ERRO, estado.detalhes) }
        CampoTexto(email, { email = it.trim() }, "E-mail", erro = erroEmail, teclado = KeyboardType.Email)
        CampoTexto(senha, { senha = it }, "Senha", erro = erroSenha, senha = true, acaoTeclado = ImeAction.Done, aoConfirmar = enviar)
        BotaoAcao("Entrar", enviar, carregando = estado.carregando, icone = Icons.AutoMirrored.Filled.Login)
        TextButton(onClick = aoCriarConta, modifier = Modifier.fillMaxWidth()) {
            Text("Ainda não tem conta? Criar conta")
        }
    }
}
