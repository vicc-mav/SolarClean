package br.com.solarclean.app.data.remote

import com.google.gson.annotations.SerializedName

// =============================================================
// Modelos (DTOs) que espelham o JSON da API PHP (api/mobile/).
// Todos os campos têm valor padrão: assim o Gson usa o construtor
// vazio e um campo ausente na resposta não vira null por engano.
// =============================================================

// ---------- Respostas genéricas ----------
data class MensagemResponse(
    val ok: Boolean = false,
    val msg: String = "",
    val erros: List<String>? = null
)

data class StatusResponse(
    val ok: Boolean = false,
    val msg: String = "",
    @SerializedName("data_hoje") val dataHoje: String = "",
    @SerializedName("versao_php") val versaoPhp: String = ""
)

// ---------- Conta ----------
data class UsuarioDto(
    val id: Int = 0,
    val nome: String = "",
    val email: String = "",
    @SerializedName("criado_em") val criadoEm: String = ""
)

data class LoginRequest(val email: String, val senha: String)

data class CadastroRequest(val nome: String, val email: String, val senha: String)

data class AuthResponse(
    val ok: Boolean = false,
    val msg: String = "",
    val token: String = "",
    val usuario: UsuarioDto? = null
)

data class EstatisticasDto(
    val total: Int = 0,
    val agendados: Int = 0
)

data class PerfilResponse(
    val ok: Boolean = false,
    val msg: String = "",
    val usuario: UsuarioDto? = null,
    val estatisticas: EstatisticasDto = EstatisticasDto()
)

data class NomeRequest(val nome: String)

data class SenhaRequest(
    @SerializedName("senha_atual") val senhaAtual: String,
    @SerializedName("senha_nova") val senhaNova: String,
    @SerializedName("senha_conf") val senhaConf: String
)

// ---------- Catálogo de serviços ----------
data class ServicoDto(
    val tipo: String = "",
    val nome: String = "",
    @SerializedName("preco_placa") val precoPlaca: Double = 0.0,
    val para: String = "",
    val inclui: List<String> = emptyList()
)

data class RegrasDto(
    @SerializedName("adicional_telhado_alto") val adicionalTelhadoAlto: Double = 0.20,
    @SerializedName("desconto_volume") val descontoVolume: Double = 0.10,
    @SerializedName("placas_para_desconto") val placasParaDesconto: Int = 20,
    @SerializedName("valor_minimo") val valorMinimo: Double = 80.0,
    @SerializedName("max_agendamentos_dia") val maxAgendamentosDia: Int = 3,
    @SerializedName("qtd_min") val qtdMin: Int = 1,
    @SerializedName("qtd_max") val qtdMax: Int = 500
)

data class ContatoEmpresaDto(
    val email: String = "",
    val whatsapp: String = "",
    val horario: String = ""
)

data class CatalogoResponse(
    val ok: Boolean = false,
    val servicos: List<ServicoDto> = emptyList(),
    val regras: RegrasDto = RegrasDto(),
    val contato: ContatoEmpresaDto = ContatoEmpresaDto()
)

// ---------- Preço e disponibilidade ----------
data class DisponibilidadeDto(
    val data: String = "",
    val disponivel: Boolean = false,
    val vagas: Int = 0,
    val msg: String = ""
)

data class PrecoResponse(
    val ok: Boolean = false,
    val base: Double = 0.0,
    val adicional: Double = 0.0,
    val desconto: Double = 0.0,
    @SerializedName("minimo_aplicado") val minimoAplicado: Boolean = false,
    val total: Double = 0.0,
    val data: DisponibilidadeDto? = null
)

// ---------- Agendamentos ----------
data class AgendamentoDto(
    val id: Int = 0,
    @SerializedName("data_servico") val dataServico: String = "",
    val tipo: String = "",
    @SerializedName("tipo_rotulo") val tipoRotulo: String = "",
    @SerializedName("qtd_placas") val qtdPlacas: Int = 0,
    @SerializedName("telhado_alto") val telhadoAlto: Boolean = false,
    val endereco: String = "",
    val valor: Double = 0.0,
    val status: String = "",
    /** agendado | concluido | cancelado (calculado pelo servidor) */
    val situacao: String = "",
    @SerializedName("situacao_rotulo") val situacaoRotulo: String = "",
    @SerializedName("pode_cancelar") val podeCancelar: Boolean = false,
    @SerializedName("criado_em") val criadoEm: String = ""
)

data class ResumoDto(
    val agendado: Int = 0,
    val concluido: Int = 0,
    val cancelado: Int = 0
)

data class AgendamentosResponse(
    val ok: Boolean = false,
    val agendamentos: List<AgendamentoDto> = emptyList(),
    val resumo: ResumoDto = ResumoDto()
)

data class NovoAgendamentoRequest(
    @SerializedName("data_servico") val dataServico: String,
    val tipo: String,
    @SerializedName("qtd_placas") val qtdPlacas: Int,
    @SerializedName("telhado_alto") val telhadoAlto: Boolean,
    val endereco: String
)

data class StatusRequest(val status: String)

data class AgendamentoResponse(
    val ok: Boolean = false,
    val msg: String = "",
    val agendamento: AgendamentoDto? = null
)

// ---------- Contato ----------
data class ContatoRequest(
    val nome: String,
    val email: String,
    val assunto: String,
    val mensagem: String
)
