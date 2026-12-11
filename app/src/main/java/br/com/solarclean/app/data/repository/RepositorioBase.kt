package br.com.solarclean.app.data.repository

import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.remote.SolarCleanApi
import br.com.solarclean.app.data.remote.TipoFalha
import br.com.solarclean.app.data.remote.chamarApi
import retrofit2.Response

/**
 * Base dos repositórios: sabe qual servidor usar e qual token enviar.
 * As telas nunca falam direto com o Retrofit; elas pedem aos repositórios.
 */
abstract class RepositorioBase(
    private val apiProvider: ApiProvider,
    protected val sessaoStore: SessaoStore
) {
    protected suspend fun api(): SolarCleanApi = apiProvider.api(sessaoStore.urlServidorAtual())

    /** Chamada pública (não precisa de login). */
    protected suspend fun <T> publica(chamada: suspend (SolarCleanApi) -> Response<T>): Resultado<T> =
        chamarApi { chamada(api()) }

    /**
     * Chamada que exige login: envia o token salvo.
     * Se a API responder 401 (token vencido/inválido), a sessão local é encerrada
     * e o app volta a mostrar a tela de login.
     */
    protected suspend fun <T> autenticada(chamada: suspend (SolarCleanApi, String) -> Response<T>): Resultado<T> {
        val token = sessaoStore.sessaoAtual()?.token
            ?: return Resultado.Falha("Faça login para continuar.", TipoFalha.NAO_AUTORIZADO)
        val resultado = chamarApi { chamada(api(), token) }
        if (resultado is Resultado.Falha && resultado.tipo == TipoFalha.NAO_AUTORIZADO) {
            sessaoStore.encerrarSessao()
        }
        return resultado
    }
}
