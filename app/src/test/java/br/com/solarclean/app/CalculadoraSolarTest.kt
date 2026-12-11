package br.com.solarclean.app

import br.com.solarclean.app.data.remote.RegrasDto
import br.com.solarclean.app.dominio.CalculadoraSolar
import br.com.solarclean.app.dominio.Validacoes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Confere se o app calcula o preço igual ao PHP (includes/regras.php).
 * Os valores esperados são os da tabela de exemplos da página servicos.php do site.
 * Executar: botão direito nesta classe > Run 'CalculadoraSolarTest'.
 */
class CalculadoraSolarTest {
    private val regras = RegrasDto() // +20% telhado alto, -10% a partir de 20 placas, mínimo R$ 80

    @Test fun casaPequenaPagaOValorMinimo() =
        assertEquals(80.0, CalculadoraSolar.precoLimpeza(15.0, 4, false, regras), 0.001)

    @Test fun casaComTelhadoAlto() =
        assertEquals(180.0, CalculadoraSolar.precoLimpeza(15.0, 10, true, regras), 0.001)

    @Test fun lojaComDescontoPorVolume() =
        assertEquals(270.0, CalculadoraSolar.precoLimpeza(12.0, 25, false, regras), 0.001)

    @Test fun galpaoComTelhadoAltoEDesconto() =
        assertEquals(518.4, CalculadoraSolar.precoLimpeza(12.0, 40, true, regras), 0.001)

    @Test fun usinaDeMedioPorte() =
        assertEquals(1620.0, CalculadoraSolar.precoLimpeza(9.0, 200, false, regras), 0.001)

    @Test fun simulacaoDeGeracao() {
        val s = CalculadoraSolar.simular(12, 550.0, 5.0, 0.95, 10.0)
        assertEquals(792.0, s.geracaoLimpa, 0.001)   // 12 × 0,55 kW × 5 h × 30 dias × 80%
        assertEquals(79.2, s.perdaKwh, 0.001)
    }

    @Test fun validacoesDoFormulario() {
        assertNull(Validacoes.email("cliente@solarclean.com.br"))
        assertNotNull(Validacoes.email("cliente@"))
        assertNotNull(Validacoes.quantidadePlacas("0"))
        assertNotNull(Validacoes.quantidadePlacas("501"))
        assertNull(Validacoes.quantidadePlacas("20"))
        assertNotNull(Validacoes.endereco("Rua 1"))
    }
}
