package br.com.solarclean.app.dominio

import br.com.solarclean.app.data.remote.RegrasDto
import kotlin.math.max

/**
 * Cálculos do simulador (mesmas fórmulas do simulador.php do site).
 * Funções puras: não dependem de tela nem de internet, então são fáceis de testar.
 */
object CalculadoraSolar {

    /** Rendimento médio do sistema (perdas do inversor, cabos e temperatura). */
    const val RENDIMENTO_SISTEMA = 0.8

    data class Simulacao(
        val geracaoLimpa: Double,
        val geracaoSuja: Double,
        val perdaKwh: Double,
        val perdaReais: Double
    )

    fun simular(qtdPlacas: Int, wattsPorPlaca: Double, horasSol: Double, tarifa: Double, perdaPercentual: Double): Simulacao {
        val limpa = qtdPlacas * wattsPorPlaca / 1000.0 * horasSol * 30 * RENDIMENTO_SISTEMA
        val suja = limpa * (1 - perdaPercentual / 100.0)
        val perda = limpa - suja
        return Simulacao(limpa, suja, perda, perda * tarifa)
    }

    /**
     * Preço da limpeza com as regras recebidas da API (includes/regras.php):
     * base = preço/placa × quantidade; +adicional no telhado alto;
     * -desconto a partir de N placas; nunca abaixo do valor mínimo.
     */
    fun precoLimpeza(precoPlaca: Double, qtd: Int, telhadoAlto: Boolean, regras: RegrasDto): Double {
        if (qtd < 1) return 0.0
        val base = precoPlaca * qtd
        val adicional = if (telhadoAlto) base * regras.adicionalTelhadoAlto else 0.0
        val subtotal = base + adicional
        val desconto = if (qtd >= regras.placasParaDesconto) subtotal * regras.descontoVolume else 0.0
        return max(subtotal - desconto, regras.valorMinimo)
    }
}
