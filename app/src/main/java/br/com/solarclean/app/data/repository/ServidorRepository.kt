package br.com.solarclean.app.data.repository

import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.remote.StatusResponse
import kotlinx.coroutines.flow.Flow

/** Endereço do servidor (salvo no aparelho) e teste de conexão com a API. */
class ServidorRepository(private val apiProvider: ApiProvider, sessaoStore: SessaoStore) :
    RepositorioBase(apiProvider, sessaoStore) {

    val urlServidor: Flow<String> = sessaoStore.urlServidor

    fun urlDaApi(urlServidor: String): String = ApiProvider.montarUrlApi(urlServidor)

    suspend fun salvar(url: String) = sessaoStore.salvarUrlServidor(url)

    suspend fun restaurarPadrao() = sessaoStore.restaurarUrlPadrao()

    suspend fun testar(): Resultado<StatusResponse> = publica { it.status() }
}
