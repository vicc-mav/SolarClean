package br.com.solarclean.app.ui.telas.agendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.AgendamentoDto
import br.com.solarclean.app.data.remote.PrecoResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.remote.TipoFalha
import br.com.solarclean.app.data.repository.AgendamentoRepository
import br.com.solarclean.app.data.repository.Catalogo
import br.com.solarclean.app.data.repository.CatalogoRepository
import br.com.solarclean.app.ui.EstadoTela
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class AgendarUiState(
    val catalogo: EstadoTela<Catalogo> = EstadoTela.Carregando,
    val data: LocalDate? = null,
    val tipo: String = "residencial",
    val qtd: String = "10",
    val telhadoAlto: Boolean = false,
    val endereco: String = "",
    /** null = ainda não há o que calcular (ex.: quantidade inválida) */
    val preco: EstadoTela<PrecoResponse>? = null,
    val enviando: Boolean = false,
    val erroEnvio: String? = null,
    val detalhesErro: List<String> = emptyList(),
    val concluido: Boolean = false,
    val agendamento: AgendamentoDto? = null
)

/**
 * Formulário de agendamento.
 * - GET servicos.php: tipos e preços por placa;
 * - GET preco.php: valor e disponibilidade da data, recalculados a cada alteração;
 * - POST agendamentos.php: grava o agendamento no MySQL.
 */
class AgendarViewModel(
    private val agendamentos: AgendamentoRepository,
    private val catalogoRepository: CatalogoRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(AgendarUiState())
    val estado: StateFlow<AgendarUiState> = _estado.asStateFlow()

    private var calculo: Job? = null

    init {
        carregarCatalogo()
    }

    fun carregarCatalogo() {
        _estado.update { it.copy(catalogo = EstadoTela.Carregando) }
        viewModelScope.launch {
            val r = catalogoRepository.carregar()
            _estado.update {
                it.copy(catalogo = if (r is Resultado.Sucesso) EstadoTela.Sucesso(r.dados) else EstadoTela.Erro((r as Resultado.Falha).mensagem))
            }
            recalcular(imediato = true)
        }
    }

    fun alterarData(data: LocalDate) = alterarERecalcular { it.copy(data = data) }
    fun alterarTipo(tipo: String) = alterarERecalcular { it.copy(tipo = tipo) }
    fun alterarQtd(qtd: String) = alterarERecalcular { it.copy(qtd = qtd.filter(Char::isDigit).take(3)) }
    fun alterarTelhado(alto: Boolean) = alterarERecalcular { it.copy(telhadoAlto = alto) }
    fun alterarEndereco(endereco: String) = _estado.update { it.copy(endereco = endereco.take(200)) }
    fun tentarCalcularDeNovo() = recalcular(imediato = true)

    private fun alterarERecalcular(mudanca: (AgendarUiState) -> AgendarUiState) {
        _estado.update(mudanca)
        recalcular()
    }

    /**
     * Pede ao servidor o valor e a disponibilidade da data.
     * Espera 400 ms sem novas alterações antes de chamar a API (debounce),
     * para não fazer uma requisição a cada dígito digitado.
     */
    private fun recalcular(imediato: Boolean = false) {
        calculo?.cancel()
        val s = _estado.value
        val qtd = s.qtd.toIntOrNull()
        if (qtd == null || qtd !in 1..500) {
            _estado.update { it.copy(preco = null) }
            return
        }
        calculo = viewModelScope.launch {
            if (!imediato) delay(400)
            _estado.update { it.copy(preco = EstadoTela.Carregando) }
            val r = agendamentos.calcularPreco(s.tipo, qtd, s.telhadoAlto, s.data)
            _estado.update {
                it.copy(preco = if (r is Resultado.Sucesso) EstadoTela.Sucesso(r.dados) else EstadoTela.Erro((r as Resultado.Falha).mensagem))
            }
        }
    }

    fun confirmar() {
        val s = _estado.value
        val data = s.data ?: return
        val qtd = s.qtd.toIntOrNull() ?: return
        if (s.enviando) return
        _estado.update { it.copy(enviando = true, erroEnvio = null, detalhesErro = emptyList()) }
        viewModelScope.launch {
            when (val r = agendamentos.criar(data, s.tipo, qtd, s.telhadoAlto, s.endereco)) {
                is Resultado.Sucesso -> _estado.update {
                    it.copy(enviando = false, concluido = true, agendamento = r.dados.agendamento)
                }
                is Resultado.Falha -> {
                    _estado.update { it.copy(enviando = false, erroEnvio = r.mensagem, detalhesErro = r.erros) }
                    // Data lotou enquanto o usuário preenchia: atualiza a disponibilidade
                    if (r.tipo == TipoFalha.CONFLITO) recalcular(imediato = true)
                }
            }
        }
    }
}
