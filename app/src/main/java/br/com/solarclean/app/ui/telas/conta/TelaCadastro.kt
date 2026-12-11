package br.com.solarclean.app.ui.telas.conta

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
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
fun TelaCadastro(
    aoCadastrar: () -> Unit,
    aoEntrar: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var senha by rememberSaveable { mutableStateOf("") }
    var tentou by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(estado.concluido) { if (estado.concluido) aoCadastrar() }

    val erroNome = if (tentou) Validacoes.nome(nome) else null
    val erroEmail = if (tentou) Validacoes.email(email) else null
    val erroSenha = if (tentou) Validacoes.senha(senha) else null
    val enviar = {
        tentou = true
        if (Validacoes.nome(nome) == null && Validacoes.email(email) == null && Validacoes.senha(senha) == null) {
            viewModel.cadastrar(nome, email, senha)
        }
    }

    Pagina {
        Titulo("Área do cliente", "Criar conta", "Com a conta você agenda pelo celular e acompanha tudo em um só lugar.")
        estado.erro?.let { FaixaMensagem(it, TipoFaixa.ERRO, estado.detalhes) }
        CampoTexto(nome, { nome = it }, "Nome completo", erro = erroNome)
        CampoTexto(email, { email = it.trim() }, "E-mail", erro = erroEmail, teclado = KeyboardType.Email)
        CampoTexto(
            senha, { senha = it }, "Senha", erro = erroSenha, dica = "Mínimo de 6 caracteres",
            senha = true, acaoTeclado = ImeAction.Done, aoConfirmar = enviar
        )
        BotaoAcao("Criar conta", enviar, carregando = estado.carregando, icone = Icons.Default.PersonAdd)
        TextButton(onClick = aoEntrar, modifier = Modifier.fillMaxWidth()) {
            Text("Já tem conta? Entrar")
        }
    }
}
