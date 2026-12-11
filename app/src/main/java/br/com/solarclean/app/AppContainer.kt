package br.com.solarclean.app

import android.content.Context
import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.repository.AgendamentoRepository
import br.com.solarclean.app.data.repository.AuthRepository
import br.com.solarclean.app.data.repository.CatalogoRepository
import br.com.solarclean.app.data.repository.ContatoRepository
import br.com.solarclean.app.data.repository.ServidorRepository

/**
 * Injeção de dependências manual: cria UMA instância de cada repositório
 * e entrega para os ViewModels (veja ui/AppViewModelProvider.kt).
 */
class AppContainer(context: Context) {
    private val sessaoStore = SessaoStore(context.applicationContext)
    private val apiProvider = ApiProvider()

    val authRepository = AuthRepository(apiProvider, sessaoStore)
    val agendamentoRepository = AgendamentoRepository(apiProvider, sessaoStore)
    val catalogoRepository = CatalogoRepository(apiProvider, sessaoStore)
    val contatoRepository = ContatoRepository(apiProvider, sessaoStore)
    val servidorRepository = ServidorRepository(apiProvider, sessaoStore)
}
