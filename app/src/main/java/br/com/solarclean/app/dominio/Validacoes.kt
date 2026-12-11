package br.com.solarclean.app.dominio

/**
 * Validações feitas no aparelho ANTES de chamar a API (prevenção de erros).
 * São as mesmas regras do PHP; o servidor continua validando tudo de novo.
 * Cada função devolve a mensagem de erro, ou null quando o valor está correto.
 */
object Validacoes {
    private val EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

    fun nome(valor: String): String? =
        if (valor.trim().length !in 3..100) "O nome deve ter entre 3 e 100 caracteres." else null

    fun email(valor: String): String? =
        if (!EMAIL.matches(valor.trim()) || valor.trim().length > 120) "Informe um e-mail válido." else null

    fun senha(valor: String): String? =
        if (valor.length < 6) "A senha deve ter pelo menos 6 caracteres." else null

    fun obrigatorio(valor: String, campo: String): String? =
        if (valor.isBlank()) "Informe $campo." else null

    fun quantidadePlacas(valor: String, min: Int = 1, max: Int = 500): String? {
        val n = valor.toIntOrNull()
        return if (n == null || n !in min..max) "Informe de $min a $max placas." else null
    }

    fun endereco(valor: String): String? =
        if (valor.trim().length !in 8..200) "O endereço deve ter entre 8 e 200 caracteres." else null

    fun mensagem(valor: String): String? = when {
        valor.trim().length < 10 -> "Escreva pelo menos 10 caracteres."
        valor.trim().length > 2000 -> "A mensagem pode ter no máximo 2000 caracteres."
        else -> null
    }
}
