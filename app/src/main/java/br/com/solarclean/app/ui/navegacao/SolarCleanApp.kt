package br.com.solarclean.app.ui.navegacao

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.solarclean.app.ui.AppViewModel
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.telas.agendamentos.TelaAgendamentos
import br.com.solarclean.app.ui.telas.agendar.TelaAgendar
import br.com.solarclean.app.ui.telas.conta.ExigeLogin
import br.com.solarclean.app.ui.telas.conta.TelaCadastro
import br.com.solarclean.app.ui.telas.conta.TelaLogin
import br.com.solarclean.app.ui.telas.conta.TelaPerfil
import br.com.solarclean.app.ui.telas.contato.TelaContato
import br.com.solarclean.app.ui.telas.faq.TelaFaq
import br.com.solarclean.app.ui.telas.inicio.TelaInicio
import br.com.solarclean.app.ui.telas.menu.TelaMenu
import br.com.solarclean.app.ui.telas.servicos.TelaServicos
import br.com.solarclean.app.ui.telas.servidor.TelaServidor
import br.com.solarclean.app.ui.telas.simulador.TelaSimulador
import br.com.solarclean.app.ui.theme.Blue
import br.com.solarclean.app.ui.theme.Navy
import br.com.solarclean.app.ui.theme.Pale
import br.com.solarclean.app.ui.theme.Yellow

/**
 * Estrutura principal: barra superior, barra inferior e o NavHost com todas as telas.
 * As telas recebem "ações" (lambdas) em vez do NavController: assim elas não dependem
 * da navegação e ficam mais fáceis de entender e de testar.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SolarCleanApp(appViewModel: AppViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val nav = rememberNavController()
    val sessao by appViewModel.sessao.collectAsStateWithLifecycle()
    val entradaAtual by nav.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route?.substringBefore('?')
    val ehAba = ItemBarra.entries.any { it.rota == rotaAtual }

    val irParaLogin = { nav.navigate(Rotas.LOGIN) { launchSingleTop = true } }
    val irParaCadastro = { nav.navigate(Rotas.CADASTRO) { launchSingleTop = true } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (rotaAtual == null || rotaAtual == Rotas.INICIO) Logo()
                    else Text(Rotas.titulo(rotaAtual), color = Navy, fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    if (!ehAba && nav.previousBackStackEntry != null) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Navy)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { nav.navigate(Rotas.MENU) { launchSingleTop = true } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Abrir menu", tint = Navy)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                ItemBarra.entries.forEach { item ->
                    NavigationBarItem(
                        selected = rotaAtual == item.rota,
                        onClick = { nav.irParaAba(item.rota) },
                        icon = { Icon(item.icone, contentDescription = null) },
                        label = { Text(item.rotulo) }
                    )
                }
            }
        },
        containerColor = Pale
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Rotas.INICIO,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding()
        ) {
            composable(Rotas.INICIO) {
                TelaInicio(
                    sessao = sessao,
                    aoAgendar = { nav.navigate(Rotas.AGENDAR) },
                    aoSimular = { nav.navigate(Rotas.SIMULADOR) },
                    aoVerServicos = { nav.irParaAba(Rotas.SERVICOS) }
                )
            }
            composable(Rotas.SERVICOS) {
                TelaServicos(
                    aoSimular = { nav.navigate(Rotas.SIMULADOR) },
                    aoAgendar = { nav.navigate(Rotas.AGENDAR) }
                )
            }
            composable(Rotas.SIMULADOR) { TelaSimulador(aoAgendar = { nav.navigate(Rotas.AGENDAR) }) }
            composable(Rotas.FAQ) { TelaFaq(aoContato = { nav.navigate(Rotas.CONTATO) }) }
            composable(Rotas.CONTATO) { TelaContato() }
            composable(Rotas.SERVIDOR) { TelaServidor() }
            composable(Rotas.MENU) {
                TelaMenu(sessao = sessao, aoNavegar = { rota -> nav.navigate(rota) { launchSingleTop = true } })
            }
            composable(Rotas.LOGIN) {
                TelaLogin(
                    aoEntrar = { nav.voltarDepoisDoLogin() },
                    aoCriarConta = { nav.navigate(Rotas.CADASTRO) { popUpTo(Rotas.LOGIN) { inclusive = true } } }
                )
            }
            composable(Rotas.CADASTRO) {
                TelaCadastro(
                    aoCadastrar = { nav.voltarDepoisDoLogin() },
                    aoEntrar = { nav.navigate(Rotas.LOGIN) { popUpTo(Rotas.CADASTRO) { inclusive = true } } }
                )
            }
            composable(Rotas.AGENDAR) {
                ExigeLogin(sessao, "Entre para agendar uma limpeza e acompanhar o serviço.", irParaLogin, irParaCadastro) {
                    TelaAgendar(
                        aoConcluir = {
                            nav.navigate("${Rotas.AGENDAMENTOS}?${Rotas.ARG_NOVO}=true") {
                                popUpTo(Rotas.INICIO)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
            composable(
                Rotas.AGENDAMENTOS_COM_ARG,
                arguments = listOf(navArgument(Rotas.ARG_NOVO) { type = NavType.BoolType; defaultValue = false })
            ) { entrada ->
                val novo = entrada.arguments?.getBoolean(Rotas.ARG_NOVO) ?: false
                ExigeLogin(sessao, "Entre para ver seus agendamentos.", irParaLogin, irParaCadastro) {
                    TelaAgendamentos(novoAgendamento = novo, aoAgendar = { nav.navigate(Rotas.AGENDAR) })
                }
            }
            composable(Rotas.PERFIL) {
                ExigeLogin(sessao, "Entre para ver e alterar seus dados.", irParaLogin, irParaCadastro) { atual ->
                    TelaPerfil(sessao = atual)
                }
            }
        }
    }
}

/** Troca de aba sem empilhar telas repetidas (padrão da barra de navegação). */
private fun NavHostController.irParaAba(rota: String) {
    navigate(rota) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Depois de entrar ou criar a conta, volta para a tela que pediu o login. */
private fun NavHostController.voltarDepoisDoLogin() {
    if (!popBackStack()) navigate(Rotas.AGENDAMENTOS)
}

@Composable
private fun Logo() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Yellow, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.WbSunny, contentDescription = null, tint = Navy)
        }
        Spacer(Modifier.width(9.dp))
        Text("Solar", color = Navy, fontWeight = FontWeight.Bold)
        Text("Clean", color = Blue, fontWeight = FontWeight.ExtraBold)
    }
}
