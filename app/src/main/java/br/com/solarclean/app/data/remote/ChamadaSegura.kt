package br.com.solarclean.app.data.remote

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.EOFException
import java.io.IOException
import java.net.SocketTimeoutException

/** Resultado de uma operação: ou deu certo (com os dados) ou falhou (com a mensagem). */
sealed interface Resultado<out T> {
    data class Sucesso<T>(val dados: T) : Resultado<T>
    data class Falha(
        val mensagem: String,
        val tipo: TipoFalha = TipoFalha.SERVIDOR,
        val erros: List<String> = emptyList()
    ) : Resultado<Nothing>
}

enum class TipoFalha { SEM_CONEXAO, NAO_AUTORIZADO, VALIDACAO, CONFLITO, NAO_ENCONTRADO, SERVIDOR, RESPOSTA_INVALIDA }

private val gson = Gson()

/**
 * Executa uma chamada da API e transforma QUALQUER resultado em [Resultado]:
 * sucesso (2xx), erro devolvido pela API (4xx/5xx com JSON {ok, msg, erros}),
 * falta de conexão, tempo esgotado ou resposta que não é JSON.
 * Assim nenhuma tela precisa de try/catch e o app nunca fecha por erro de rede.
 */
suspend fun <T> chamarApi(chamada: suspend () -> Response<T>): Resultado<T> {
    return try {
        val resposta = chamada()
        val corpo = resposta.body()
        if (resposta.isSuccessful && corpo != null) {
            Resultado.Sucesso(corpo)
        } else {
            falhaHttp(resposta.code(), resposta.errorBody()?.string())
        }
    } catch (e: CancellationException) {
        throw e // a tela foi fechada: a corrotina precisa ser cancelada normalmente
    } catch (e: SocketTimeoutException) {
        Resultado.Falha(
            "O servidor demorou para responder. Confira se o USBWebServer está aberto.",
            TipoFalha.SEM_CONEXAO
        )
    } catch (e: MalformedJsonException) {
        respostaInvalida()
    } catch (e: EOFException) {
        respostaInvalida()
    } catch (e: IOException) {
        Resultado.Falha(
            "Sem conexão com o servidor. Confira se o USBWebServer está aberto e o endereço em Menu > Servidor.",
            TipoFalha.SEM_CONEXAO
        )
    } catch (e: JsonParseException) {
        respostaInvalida()
    } catch (e: IllegalArgumentException) {
        Resultado.Falha("Endereço do servidor inválido. Corrija em Menu > Servidor.", TipoFalha.SEM_CONEXAO)
    }
}

private fun respostaInvalida() = Resultado.Falha(
    "O servidor respondeu em um formato inesperado. Confira se o endereço aponta para a pasta solarclean.",
    TipoFalha.RESPOSTA_INVALIDA
)

/** Lê o JSON de erro da API ({"ok":false,"msg":"...","erros":[...]}) e escolhe a mensagem. */
private fun falhaHttp(codigo: Int, corpoErro: String?): Resultado.Falha {
    val erro = try {
        gson.fromJson(corpoErro, MensagemResponse::class.java)
    } catch (e: Exception) {
        null // o servidor devolveu HTML (ex.: página 404 do Apache)
    }
    val mensagem = erro?.msg?.takeIf { it.isNotBlank() } ?: when (codigo) {
        401 -> "Faça login para continuar."
        404 -> "API não encontrada (404). Confira se a pasta solarclean está dentro de USBWebServer/root."
        503 -> "Banco de dados indisponível no servidor."
        else -> "Erro no servidor (HTTP $codigo)."
    }
    val tipo = when (codigo) {
        400, 422 -> TipoFalha.VALIDACAO
        401 -> TipoFalha.NAO_AUTORIZADO
        404 -> TipoFalha.NAO_ENCONTRADO
        409 -> TipoFalha.CONFLITO
        else -> TipoFalha.SERVIDOR
    }
    return Resultado.Falha(mensagem, tipo, erro?.erros.orEmpty())
}
