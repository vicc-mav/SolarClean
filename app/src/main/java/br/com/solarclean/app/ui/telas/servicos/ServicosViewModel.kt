package br.com.solarclean.app.ui.telas.servicos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.repository.Catalogo
import br.com.solarclean.app.data.repository.CatalogoRepository
import br.com.solarclean.app.ui.EstadoTela
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Busca o catálogo (GET servicos.php). Usado nas telas Início, Serviços e Simulador. */
class ServicosViewModel(private val repositorio: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoTela<Catalogo>>(EstadoTela.Carregando)
    val estado: StateFlow<EstadoTela<Catalogo>> = _estado.asStateFlow()

    init {
        carregar()
    }

    fun carregar() {
        _estado.value = EstadoTela.Carregando
        viewModelScope.launch {
            _estado.value = when (val r = repositorio.carregar()) {
                is Resultado.Sucesso ->
                    if (r.dados.dados.servicos.isEmpty()) EstadoTela.Vazio("Nenhum serviço disponível no momento.")
                    else EstadoTela.Sucesso(r.dados)
                is Resultado.Falha -> EstadoTela.Erro(r.mensagem)
            }
        }
    }
}
