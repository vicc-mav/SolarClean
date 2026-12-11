package br.com.solarclean.app.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Formatação no padrão brasileiro (R$ 1.234,56 e 31/12/2026). */
object Formatos {
    private val BRASIL: Locale = Locale.forLanguageTag("pt-BR")
    private val DATA_BR: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val DATA_EXTENSO: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", BRASIL)

    fun moeda(valor: Double): String = NumberFormat.getCurrencyInstance(BRASIL).format(valor)

    fun numero(valor: Double, casas: Int = 1): String = String.format(BRASIL, "%.${casas}f", valor)

    fun percentual(fracao: Double): String = "${(fracao * 100).toInt()}%"

    fun data(data: LocalDate): String = data.format(DATA_BR)

    fun dataPorExtenso(data: LocalDate): String =
        data.format(DATA_EXTENSO).replaceFirstChar { it.titlecase(BRASIL) }

    /** "2026-12-15" ou "2026-12-15 10:30:00" -> LocalDate (ou null se inválida). */
    fun lerData(texto: String): LocalDate? = try {
        LocalDate.parse(texto.take(10))
    } catch (e: DateTimeParseException) {
        null
    }

    /** "2026-12-15" -> "15/12/2026" */
    fun dataApi(texto: String): String = lerData(texto)?.let { data(it) } ?: texto
}
