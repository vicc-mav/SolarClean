package br.com.solarclean.app.ui

/** Estados possíveis de uma tela que busca dados na API. */
sealed interface EstadoTela<out T> {
    data object Carregando : EstadoTela<Nothing>
    data class Sucesso<T>(val dados: T) : EstadoTela<T>
    data class Vazio(val mensagem: String) : EstadoTela<Nothing>
    data class Erro(val mensagem: String) : EstadoTela<Nothing>
}

/** Mensagem curta exibida depois de uma ação (salvar, cancelar, enviar...). */
data class Aviso(val texto: String, val sucesso: Boolean)
