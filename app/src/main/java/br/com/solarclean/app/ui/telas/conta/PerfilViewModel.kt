package br.com.solarclean.app.ui.telas.conta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.PerfilResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.repository.AuthRepository
import br.com.solarclean.app.ui.Aviso
import br.com.solarclean.app.ui.EstadoTela
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val perfil: EstadoTela<PerfilResponse> = EstadoTela.Carregando,
    val salvandoNome: Boolean = false,
    val avisoNome: Aviso? = null,
    val salvandoSenha: Boolean = false,
    val avisoSenha: Aviso? = null,
    /** Aumenta a cada troca de senha bem-sucedida: a tela usa para limpar os campos. */
    val senhasAlteradas: Int = 0
)

/** Perfil: GET perfil.php, PUT perfil.php (nome), PUT senha.php e saída da conta. */
class PerfilViewModel(private val repositorio: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(PerfilUiState())
    val estado: StateFlow<PerfilUiState> = _estado.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        _estado.update { it.copy(perfil = EstadoTela.Carregando) }
        viewModelScope.launch {
            val r = repositorio.perfil()
            _estado.update {
                it.copy(perfil = if (r is Resultado.Sucesso) EstadoTela.Sucesso(r.dados) else EstadoTela.Erro((r as Resultado.Falha).mensagem))
            }
        }
    }

    fun salvarNome(nome: String) {
        if (_estado.value.salvandoNome) return
        _estado.update { it.copy(salvandoNome = true, avisoNome = null) }
        viewModelScope.launch {
            when (val r = repositorio.alterarNome(nome)) {
                is Resultado.Sucesso -> _estado.update {
                    it.copy(salvandoNome = false, avisoNome = Aviso(r.dados.msg.ifBlank { "Nome atualizado." }, true), perfil = EstadoTela.Sucesso(r.dados))
                }
                is Resultado.Falha -> _estado.update { it.copy(salvandoNome = false, avisoNome = Aviso(r.mensagem, false)) }
            }
        }
    }

    fun alterarSenha(atual: String, nova: String, confirmacao: String) {
        if (_estado.value.salvandoSenha) return
        _estado.update { it.copy(salvandoSenha = true, avisoSenha = null) }
        viewModelScope.launch {
            when (val r = repositorio.alterarSenha(atual, nova, confirmacao)) {
                is Resultado.Sucesso -> _estado.update {
                    it.copy(salvandoSenha = false, avisoSenha = Aviso(r.dados.msg, true), senhasAlteradas = it.senhasAlteradas + 1)
                }
                is Resultado.Falha -> _estado.update { it.copy(salvandoSenha = false, avisoSenha = Aviso(r.mensagem, false)) }
            }
        }
    }

    fun sair() {
        viewModelScope.launch { repositorio.sair() }
    }
}
