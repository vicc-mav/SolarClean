package br.com.solarclean.app.data.repository

import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.remote.ContatoRequest
import br.com.solarclean.app.data.remote.MensagemResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.remote.chamarApi

/** Envio de mensagens para a equipe (tabela contatos). Funciona com ou sem login. */
class ContatoRepository(apiProvider: ApiProvider, sessaoStore: SessaoStore) :
    RepositorioBase(apiProvider, sessaoStore) {

    suspend fun enviar(nome: String, email: String, assunto: String, mensagem: String): Resultado<MensagemResponse> {
        val token = sessaoStore.sessaoAtual()?.token
        return chamarApi {
            api().enviarContato(token, ContatoRequest(nome.trim(), email.trim(), assunto, mensagem.trim()))
        }
    }
}
