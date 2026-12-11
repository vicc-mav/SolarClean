package br.com.solarclean.app.ui.telas.agendamentos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.AgendamentosResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.repository.AgendamentoRepository
import br.com.solarclean.app.ui.Aviso
import br.com.solarclean.app.ui.EstadoTela
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AgendamentosUiState(
    val lista: EstadoTela<AgendamentosResponse> = EstadoTela.Carregando,
    val filtro: String = "todos",
    val cancelandoId: Int? = null,
    val aviso: Aviso? = null
)

/** Lista (GET agendamentos.php) e cancelamento (PATCH agendamentos.php?id=). */
class AgendamentosViewModel(private val repositorio: AgendamentoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(AgendamentosUiState())
    val estado: StateFlow<AgendamentosUiState> = _estado.asStateFlow()

    fun carregar(mostrarCarregando: Boolean = true) {
        if (mostrarCarregando) _estado.update { it.copy(lista = EstadoTela.Carregando) }
        viewModelScope.launch {
            val lista = when (val r = repositorio.listar()) {
                is Resultado.Sucesso ->
                    if (r.dados.agendamentos.isEmpty()) EstadoTela.Vazio("Escolha uma data e veja o valor na hora.")
                    else EstadoTela.Sucesso(r.dados)
                is Resultado.Falha -> EstadoTela.Erro(r.mensagem)
            }
            _estado.update { it.copy(lista = lista) }
        }
    }

    fun filtrar(filtro: String) = _estado.update { it.copy(filtro = filtro) }

    fun mostrarAviso(texto: String, sucesso: Boolean) = _estado.update { it.copy(aviso = Aviso(texto, sucesso)) }

    fun cancelar(id: Int) {
        if (_estado.value.cancelandoId != null) return
        _estado.update { it.copy(cancelandoId = id, aviso = null) }
        viewModelScope.launch {
            val aviso = when (val r = repositorio.cancelar(id)) {
                is Resultado.Sucesso -> Aviso(r.dados.msg.ifBlank { "Agendamento cancelado." }, true)
                is Resultado.Falha -> Aviso(r.mensagem, false)
            }
            _estado.update { it.copy(cancelandoId = null, aviso = aviso) }
            carregar(mostrarCarregando = false) // lista e contadores sempre iguais aos do servidor
        }
    }
}
