package br.com.solarclean.app.ui.telas.contato

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.ContatoEmpresaDto
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.repository.AuthRepository
import br.com.solarclean.app.data.repository.CatalogoRepository
import br.com.solarclean.app.data.repository.ContatoRepository
import br.com.solarclean.app.ui.Aviso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContatoUiState(
    val enviando: Boolean = false,
    val aviso: Aviso? = null,
    val detalhes: List<String> = emptyList(),
    val enviados: Int = 0,
    val nomeSugerido: String = "",
    val emailSugerido: String = "",
    val canais: ContatoEmpresaDto? = null
)

/** Envia mensagem (POST contato.php) e mostra os canais de atendimento vindos da API. */
class ContatoViewModel(
    private val contatoRepository: ContatoRepository,
    private val catalogoRepository: CatalogoRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(ContatoUiState())
    val estado: StateFlow<ContatoUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            // Usuário logado: nome e e-mail já vêm preenchidos (menos digitação)
            authRepository.sessaoAtual()?.let { s ->
                _estado.update { it.copy(nomeSugerido = s.nome, emailSugerido = s.email) }
            }
            val catalogo = catalogoRepository.carregar()
            if (catalogo is Resultado.Sucesso) _estado.update { it.copy(canais = catalogo.dados.dados.contato) }
        }
    }

    fun enviar(nome: String, email: String, assunto: String, mensagem: String) {
        if (_estado.value.enviando) return
        _estado.update { it.copy(enviando = true, aviso = null, detalhes = emptyList()) }
        viewModelScope.launch {
            when (val r = contatoRepository.enviar(nome, email, assunto, mensagem)) {
                is Resultado.Sucesso -> _estado.update {
                    it.copy(enviando = false, aviso = Aviso(r.dados.msg, true), enviados = it.enviados + 1)
                }
                is Resultado.Falha -> _estado.update {
                    it.copy(enviando = false, aviso = Aviso(r.mensagem, false), detalhes = r.erros)
                }
            }
        }
    }
}
