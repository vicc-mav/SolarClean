package br.com.solarclean.app.ui.telas.conta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.AuthResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val carregando: Boolean = false,
    val erro: String? = null,
    val detalhes: List<String> = emptyList(),
    val concluido: Boolean = false
)

/** Login (POST login.php) e cadastro (POST cadastro.php). */
class AuthViewModel(private val repositorio: AuthRepository) : ViewModel() {

    private val _estado = MutableStateFlow(AuthUiState())
    val estado: StateFlow<AuthUiState> = _estado.asStateFlow()

    fun entrar(email: String, senha: String) = executar { repositorio.entrar(email, senha) }

    fun cadastrar(nome: String, email: String, senha: String) = executar { repositorio.cadastrar(nome, email, senha) }

    private fun executar(acao: suspend () -> Resultado<AuthResponse>) {
        if (_estado.value.carregando) return // evita envio duplo
        _estado.value = AuthUiState(carregando = true)
        viewModelScope.launch {
            _estado.value = when (val r = acao()) {
                is Resultado.Sucesso -> AuthUiState(concluido = true)
                is Resultado.Falha -> AuthUiState(erro = r.mensagem, detalhes = r.erros)
            }
        }
    }
}
