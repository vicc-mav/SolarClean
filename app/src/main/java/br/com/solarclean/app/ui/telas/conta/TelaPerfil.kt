package br.com.solarclean.app.ui.telas.conta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.data.local.Sessao
import br.com.solarclean.app.data.remote.PerfilResponse
import br.com.solarclean.app.dominio.Validacoes
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.EstadoTela
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.*
import br.com.solarclean.app.util.Formatos

@Composable
fun TelaPerfil(
    sessao: Sessao,
    viewModel: PerfilViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var confirmarSaida by remember { mutableStateOf(false) }

    Pagina {
        when (val perfil = estado.perfil) {
            EstadoTela.Carregando -> EstadoCarregando("Carregando seus dados...")
            is EstadoTela.Erro -> EstadoErro(perfil.mensagem, viewModel::carregar)
            is EstadoTela.Vazio -> EstadoErro(perfil.mensagem, viewModel::carregar)
            is EstadoTela.Sucesso -> CabecalhoPerfil(perfil.dados)
        }
        FormularioNome(sessao.nome, estado, viewModel::salvarNome)
        FormularioSenha(estado, viewModel::alterarSenha)
        OutlinedButton(
            onClick = { confirmarSaida = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Sair da conta")
        }
    }

    if (confirmarSaida) {
        AlertDialog(
            onDismissRequest = { confirmarSaida = false },
            title = { Text("Sair da conta?") },
            text = { Text("Você precisará entrar de novo para agendar ou ver seus serviços.") },
            confirmButton = {
                TextButton(onClick = { confirmarSaida = false; viewModel.sair() }) { Text("Sair", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { confirmarSaida = false }) { Text("Continuar logado") } }
        )
    }
}

@Composable
private fun CabecalhoPerfil(dados: PerfilResponse) {
    val usuario = dados.usuario ?: return
    CartaoBranco {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).background(Yellow, CircleShape), contentAlignment = Alignment.Center) {
                Text(usuario.nome.take(1).uppercase(), color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(usuario.nome, color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(usuario.email, color = Muted)
            }
        }
        HorizontalDivider()
        LinhaValor("Cliente desde", Formatos.dataApi(usuario.criadoEm))
        LinhaValor("Agendamentos feitos", dados.estatisticas.total.toString())
        LinhaValor("Próximos serviços", dados.estatisticas.agendados.toString())
    }
}

@Composable
private fun FormularioNome(nomeAtual: String, estado: PerfilUiState, aoSalvar: (String) -> Unit) {
    var nome by rememberSaveable(nomeAtual) { mutableStateOf(nomeAtual) }
    var tentou by rememberSaveable { mutableStateOf(false) }
    val erro = if (tentou) Validacoes.nome(nome) else null
    CartaoBranco {
        Text("Dados pessoais", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        FaixaAviso(estado.avisoNome)
        CampoTexto(nome, { nome = it }, "Nome completo", erro = erro, acaoTeclado = ImeAction.Done)
        BotaoAcao(
            "Salvar nome",
            { tentou = true; if (Validacoes.nome(nome) == null) aoSalvar(nome) },
            secundario = true,
            carregando = estado.salvandoNome,
            habilitado = nome.trim() != nomeAtual
        )
    }
}

@Composable
private fun FormularioSenha(estado: PerfilUiState, aoAlterar: (String, String, String) -> Unit) {
    var atual by rememberSaveable { mutableStateOf("") }
    var nova by rememberSaveable { mutableStateOf("") }
    var confirmacao by rememberSaveable { mutableStateOf("") }
    var tentou by rememberSaveable { mutableStateOf(false) }

    // Depois de uma troca bem-sucedida, limpa os campos
    LaunchedEffect(estado.senhasAlteradas) {
        if (estado.senhasAlteradas > 0) { atual = ""; nova = ""; confirmacao = ""; tentou = false }
    }

    val erroAtual = if (tentou) Validacoes.obrigatorio(atual, "a senha atual") else null
    val erroNova = if (tentou) Validacoes.senha(nova) else null
    val erroConf = if (tentou && confirmacao != nova) "A confirmação não é igual à nova senha." else null

    CartaoBranco {
        Text("Alterar senha", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        FaixaAviso(estado.avisoSenha)
        CampoTexto(atual, { atual = it }, "Senha atual", erro = erroAtual, senha = true)
        CampoTexto(nova, { nova = it }, "Nova senha", erro = erroNova, dica = "Mínimo de 6 caracteres", senha = true)
        CampoTexto(confirmacao, { confirmacao = it }, "Confirmar nova senha", erro = erroConf, senha = true, acaoTeclado = ImeAction.Done)
        BotaoAcao(
            "Alterar senha",
            {
                tentou = true
                if (atual.isNotEmpty() && Validacoes.senha(nova) == null && confirmacao == nova) aoAlterar(atual, nova, confirmacao)
            },
            secundario = true,
            carregando = estado.salvandoSenha
        )
    }
}
