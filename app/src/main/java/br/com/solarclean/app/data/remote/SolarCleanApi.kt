package br.com.solarclean.app.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

/**
 * Rotas da API PHP do SolarClean (pasta solarclean/api/mobile/ no USBWebServer).
 * O Retrofit gera a implementação desta interface.
 * Rotas que exigem login recebem o token no cabeçalho "X-Token".
 */
interface SolarCleanApi {

    @GET("status.php")
    suspend fun status(): Response<StatusResponse>

    @GET("servicos.php")
    suspend fun servicos(): Response<CatalogoResponse>

    @GET("preco.php")
    suspend fun preco(
        @Query("tipo") tipo: String,
        @Query("qtd") qtd: Int,
        @Query("alto") alto: Int,
        @Query("data") data: String?
    ): Response<PrecoResponse>

    @POST("cadastro.php")
    suspend fun cadastrar(@Body corpo: CadastroRequest): Response<AuthResponse>

    @POST("login.php")
    suspend fun login(@Body corpo: LoginRequest): Response<AuthResponse>

    @GET("perfil.php")
    suspend fun perfil(@Header("X-Token") token: String): Response<PerfilResponse>

    @PUT("perfil.php")
    suspend fun alterarNome(
        @Header("X-Token") token: String,
        @Body corpo: NomeRequest
    ): Response<PerfilResponse>

    @PUT("senha.php")
    suspend fun alterarSenha(
        @Header("X-Token") token: String,
        @Body corpo: SenhaRequest
    ): Response<MensagemResponse>

    @GET("agendamentos.php")
    suspend fun listarAgendamentos(@Header("X-Token") token: String): Response<AgendamentosResponse>

    @POST("agendamentos.php")
    suspend fun criarAgendamento(
        @Header("X-Token") token: String,
        @Body corpo: NovoAgendamentoRequest
    ): Response<AgendamentoResponse>

    /** Cancela: PATCH altera só o campo status do agendamento. */
    @PATCH("agendamentos.php")
    suspend fun alterarStatus(
        @Header("X-Token") token: String,
        @Query("id") id: Int,
        @Body corpo: StatusRequest
    ): Response<AgendamentoResponse>

    /** O token é opcional: com login, a mensagem fica ligada ao usuário. */
    @POST("contato.php")
    suspend fun enviarContato(
        @Header("X-Token") token: String?,
        @Body corpo: ContatoRequest
    ): Response<MensagemResponse>
}
