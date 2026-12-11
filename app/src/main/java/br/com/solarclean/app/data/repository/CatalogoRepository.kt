package br.com.solarclean.app.data.repository

import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.remote.CatalogoResponse
import br.com.solarclean.app.data.remote.Resultado
import com.google.gson.Gson

/** Catálogo vindo da API, com a informação se veio do servidor ou do cache local. */
data class Catalogo(
    val dados: CatalogoResponse,
    val doCache: Boolean
)

/**
 * Serviços, preços e regras.
 * Estratégia: busca no servidor e guarda uma cópia (cache) no DataStore.
 * Sem conexão, mostra a última cópia salva e avisa o usuário.
 */
class CatalogoRepository(apiProvider: ApiProvider, sessaoStore: SessaoStore) :
    RepositorioBase(apiProvider, sessaoStore) {

    private val gson = Gson()

    suspend fun carregar(): Resultado<Catalogo> {
        return when (val resultado = publica { it.servicos() }) {
            is Resultado.Sucesso -> {
                sessaoStore.salvarCacheCatalogo(gson.toJson(resultado.dados))
                Resultado.Sucesso(Catalogo(resultado.dados, doCache = false))
            }
            is Resultado.Falha -> {
                val cache = lerCache()
                if (cache != null) Resultado.Sucesso(Catalogo(cache, doCache = true)) else resultado
            }
        }
    }

    private suspend fun lerCache(): CatalogoResponse? = try {
        sessaoStore.lerCacheCatalogo()?.let { gson.fromJson(it, CatalogoResponse::class.java) }
            ?.takeIf { it.servicos.isNotEmpty() }
    } catch (e: Exception) {
        null
    }
}
