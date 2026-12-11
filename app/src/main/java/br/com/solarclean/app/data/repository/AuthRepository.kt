package br.com.solarclean.app.data.repository

import br.com.solarclean.app.data.local.Sessao
import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.remote.AuthResponse
import br.com.solarclean.app.data.remote.CadastroRequest
import br.com.solarclean.app.data.remote.LoginRequest
import br.com.solarclean.app.data.remote.MensagemResponse
import br.com.solarclean.app.data.remote.NomeRequest
import br.com.solarclean.app.data.remote.PerfilResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.remote.SenhaRequest
import br.com.solarclean.app.data.remote.UsuarioDto
import kotlinx.coroutines.flow.Flow

/** Conta do usuário: cadastro, login, perfil, senha e saída. */
class AuthRepository(apiProvider: ApiProvider, sessaoStore: SessaoStore) :
    RepositorioBase(apiProvider, sessaoStore) {

    val sessao: Flow<Sessao?> = sessaoStore.sessao

    suspend fun sessaoAtual(): Sessao? = sessaoStore.sessaoAtual()

    suspend fun entrar(email: String, senha: String): Resultado<AuthResponse> =
        guardarSessao(publica { it.login(LoginRequest(email.trim(), senha)) })

    suspend fun cadastrar(nome: String, email: String, senha: String): Resultado<AuthResponse> =
        guardarSessao(publica { it.cadastrar(CadastroRequest(nome.trim(), email.trim(), senha)) })

    /** Login e cadastro devolvem o token; ele é salvo no DataStore para manter o usuário logado. */
    private suspend fun guardarSessao(resultado: Resultado<AuthResponse>): Resultado<AuthResponse> {
        if (resultado is Resultado.Sucesso) {
            val resposta = resultado.dados
            sessaoStore.salvarSessao(resposta.token, resposta.usuario ?: UsuarioDto())
        }
        return resultado
    }

    suspend fun perfil(): Resultado<PerfilResponse> = autenticada { api, token -> api.perfil(token) }

    suspend fun alterarNome(nome: String): Resultado<PerfilResponse> {
        val resultado = autenticada { api, token -> api.alterarNome(token, NomeRequest(nome.trim())) }
        if (resultado is Resultado.Sucesso) {
            resultado.dados.usuario?.let { sessaoStore.atualizarNome(it.nome) }
        }
        return resultado
    }

    suspend fun alterarSenha(atual: String, nova: String, confirmacao: String): Resultado<MensagemResponse> =
        autenticada { api, token -> api.alterarSenha(token, SenhaRequest(atual, nova, confirmacao)) }

    suspend fun sair() = sessaoStore.encerrarSessao()
}
