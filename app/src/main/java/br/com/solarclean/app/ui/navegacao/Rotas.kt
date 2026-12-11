package br.com.solarclean.app.ui.navegacao

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.ui.graphics.vector.ImageVector

/** Nomes das rotas (telas) usadas pelo NavHost. */
object Rotas {
    const val INICIO = "inicio"
    const val SERVICOS = "servicos"
    const val SIMULADOR = "simulador"
    const val FAQ = "faq"
    const val CONTATO = "contato"
    const val LOGIN = "login"
    const val CADASTRO = "cadastro"
    const val AGENDAR = "agendar"
    const val AGENDAMENTOS = "agendamentos"
    const val PERFIL = "perfil"
    const val SERVIDOR = "servidor"
    const val MENU = "menu"

    /** Rota com argumento opcional: agendamentos?novo=true mostra o aviso de confirmação. */
    const val ARG_NOVO = "novo"
    const val AGENDAMENTOS_COM_ARG = "$AGENDAMENTOS?$ARG_NOVO={$ARG_NOVO}"

    fun titulo(rota: String?): String = when (rota) {
        SERVICOS -> "Serviços"
        SIMULADOR -> "Simulador"
        FAQ -> "Dúvidas"
        CONTATO -> "Contato"
        LOGIN -> "Entrar"
        CADASTRO -> "Criar conta"
        AGENDAR -> "Agendar limpeza"
        AGENDAMENTOS -> "Meus serviços"
        PERFIL -> "Minha conta"
        SERVIDOR -> "Servidor"
        MENU -> "Menu"
        else -> "SolarClean"
    }
}

/** Itens da barra inferior: as 4 tarefas principais do cliente. */
enum class ItemBarra(val rota: String, val rotulo: String, val icone: ImageVector) {
    INICIO(Rotas.INICIO, "Início", Icons.Default.Home),
    SERVICOS(Rotas.SERVICOS, "Serviços", Icons.Default.SolarPower),
    AGENDAMENTOS(Rotas.AGENDAMENTOS, "Meus serviços", Icons.Default.CalendarMonth),
    CONTA(Rotas.PERFIL, "Conta", Icons.Default.AccountCircle)
}
