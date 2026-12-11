package br.com.solarclean.app.ui.telas.servidor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.repository.ServidorRepository
import br.com.solarclean.app.ui.Aviso
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

data class ServidorUiState(val testando: Boolean = false, val resultado: Aviso? = null)

/** Endereço do servidor salvo no DataStore + teste (GET status.php). */
class ServidorViewModel(private val repositorio: ServidorRepository) : ViewModel() {

    val url: StateFlow<String> = repositorio.urlServidor
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

    private val _estado = MutableStateFlow(ServidorUiState())
    val estado: StateFlow<ServidorUiState> = _estado.asStateFlow()

    fun urlDaApi(url: String): String = repositorio.urlDaApi(url)

    fun urlValida(url: String): Boolean =
        (url.startsWith("http://") || url.startsWith("https://")) && urlDaApi(url).toHttpUrlOrNull() != null

    fun salvarETestar(novaUrl: String) {
        if (_estado.value.testando) return
        _estado.update { ServidorUiState(testando = true) }
        viewModelScope.launch {
            repositorio.salvar(novaUrl)
            testar()
        }
    }

    fun restaurarPadrao() {
        _estado.update { ServidorUiState(testando = true) }
        viewModelScope.launch {
            repositorio.restaurarPadrao()
            testar()
        }
    }

    private suspend fun testar() {
        val aviso = when (val r = repositorio.testar()) {
            is Resultado.Sucesso -> Aviso("Conectado! ${r.dados.msg} (PHP ${r.dados.versaoPhp})", true)
            is Resultado.Falha -> Aviso(r.mensagem, false)
        }
        _estado.update { ServidorUiState(resultado = aviso) }
    }
}
