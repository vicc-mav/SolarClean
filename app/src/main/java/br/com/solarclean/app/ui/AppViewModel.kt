package br.com.solarclean.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.local.Sessao
import br.com.solarclean.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Situação do login no aparelho. "Carregando" evita piscar a tela de login ao abrir o app. */
sealed interface EstadoSessao {
    data object Carregando : EstadoSessao
    data object Deslogado : EstadoSessao
    data class Logado(val sessao: Sessao) : EstadoSessao
}

/** ViewModel da Activity: observa o DataStore e informa a todas as telas se há usuário logado. */
class AppViewModel(authRepository: AuthRepository) : ViewModel() {
    val sessao: StateFlow<EstadoSessao> = authRepository.sessao
        .map { if (it == null) EstadoSessao.Deslogado else EstadoSessao.Logado(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EstadoSessao.Carregando)
}
