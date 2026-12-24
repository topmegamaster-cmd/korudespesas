package com.korustudios.despesas

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CodigoTest {
    private val hoje = LocalDate.of(2026, 12, 23)

    @Test fun boletoTrazValorEVencimento() = assertEquals(
        Leitura("Boleto", 18990, LocalDate.of(2027, 1, 10)),
        lerCodigo("00199168700000189901234567890123456789012345", hoje)
    )

    @Test fun boletoSemVencimento() = assertEquals(
        Leitura("Boleto", 5000), lerCodigo("00196000000000050001234567890123456789012345", hoje)
    )

    @Test fun contasDeConsumo() {
        assertEquals(
            Leitura("Conta de água", 8990, categoria = "Água"),
            lerCodigo("82640000000899012345678901234567890123456789", hoje)
        )
        // Tipo 7: o número não é um valor em reais.
        assertEquals(
            Leitura("Conta de luz ou gás"),
            lerCodigo("83760000001899012345678901234567890123456789", hoje)
        )
        assertEquals(100L, lerCodigo("84820000000010012345678901234567890123456789", hoje)?.centavos)
    }

    @Test fun digitoErradoERecusado() =
        assertNull(lerCodigo("00198168700000189901234567890123456789012345", hoje))

    @Test fun pixComValor() {
        val qr = "00020126360014br.gov.bcb.pix0114+5551999999999" +
            "52040000530398654071234.505802BR5912Padaria Sol 6007Camaqua6304ABCD"
        assertEquals(Leitura("Padaria Sol", 123450, pagamento = "Pix"), lerCodigo(qr, hoje))
    }

    @Test fun notaFiscalEDesconhecido() {
        val nota = "https://www.sefaz.rs.gov.br/NFCE?p=" + "4".repeat(44) + "|2|1|1|ABC"
        assertEquals(Leitura("Nota fiscal"), lerCodigo(nota, hoje))
        assertNull(lerCodigo("https://exemplo.com", hoje))
        assertNull(lerCodigo("000201", hoje))
    }
}
