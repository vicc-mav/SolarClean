package br.com.solarclean.app.data.repository

import br.com.solarclean.app.data.local.SessaoStore
import br.com.solarclean.app.data.remote.AgendamentoResponse
import br.com.solarclean.app.data.remote.AgendamentosResponse
import br.com.solarclean.app.data.remote.ApiProvider
import br.com.solarclean.app.data.remote.NovoAgendamentoRequest
import br.com.solarclean.app.data.remote.PrecoResponse
import br.com.solarclean.app.data.remote.Resultado
import br.com.solarclean.app.data.remote.StatusRequest
import java.time.LocalDate

/** Agendamentos do usuário logado e cálculo de preço/disponibilidade no servidor. */
class AgendamentoRepository(apiProvider: ApiProvider, sessaoStore: SessaoStore) :
    RepositorioBase(apiProvider, sessaoStore) {

    suspend fun listar(): Resultado<AgendamentosResponse> =
        autenticada { api, token -> api.listarAgendamentos(token) }

    suspend fun criar(
        data: LocalDate,
        tipo: String,
        qtdPlacas: Int,
        telhadoAlto: Boolean,
        endereco: String
    ): Resultado<AgendamentoResponse> = autenticada { api, token ->
        api.criarAgendamento(
            token,
            NovoAgendamentoRequest(data.toString(), tipo, qtdPlacas, telhadoAlto, endereco.trim())
        )
    }

    suspend fun cancelar(id: Int): Resultado<AgendamentoResponse> =
        autenticada { api, token -> api.alterarStatus(token, id, StatusRequest("cancelado")) }

    /** O valor oficial é sempre o calculado pelo servidor (includes/regras.php). */
    suspend fun calcularPreco(tipo: String, qtd: Int, alto: Boolean, data: LocalDate?): Resultado<PrecoResponse> =
        publica { it.preco(tipo, qtd, if (alto) 1 else 0, data?.toString()) }
}
