package com.korustudios.despesas

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ContaTest {
    private fun t(texto: String, x: Int, y: Int, largura: Int = 200) = Trecho(texto, x, y, x + largura, y + 20)

    @Test fun valorEDataAbaixoDosRotulos() {
        val conta = lerConta(
            listOf(
                t("Emissão 01/12/2026", 0, 0),
                t("VENCIMENTO", 0, 100), t("TOTAL A PAGAR", 400, 100),
                t("10/01/2027", 0, 130), t("R$ 189,90", 400, 130),
                t("Multa 2,00%", 0, 300), t("R$ 999,00", 0, 400)
            )
        )
        assertEquals(ContaLida(18990, LocalDate.of(2027, 1, 10)), conta)
    }

    @Test fun valorNaMesmaLinha() {
        val conta = lerConta(
            listOf(t("Subtotal 10,00", 0, 0), t("TOTAL", 0, 50), t("1.234,50", 500, 50), t("Vence em 05/01/27", 0, 90))
        )
        assertEquals(ContaLida(123450, LocalDate.of(2027, 1, 5)), conta)
    }

    @Test fun semRotuloUsaOQueForSeguro() {
        assertEquals(
            ContaLida(5000, LocalDate.of(2026, 12, 20)),
            lerConta(listOf(t("20/12/2026", 0, 0), t("R$ 5,00", 0, 50), t("R$ 50,00", 0, 90)))
        )
        assertEquals(ContaLida(null, null), lerConta(listOf(t("01/12/2026 02/12/2026", 0, 0))))
    }
}
