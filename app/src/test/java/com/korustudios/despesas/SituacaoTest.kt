package com.korustudios.despesas

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class SituacaoTest {
    private val hoje = LocalDate.of(2026, 12, 23)
    private fun conta(vencimento: String, pagaEm: String? = null) = Despesa(
        "Luz", "Luz", 100, "Pix", LocalDate.parse(vencimento), hoje, pagaEm?.let { LocalDate.parse(it) }
    )
    private val dezembro = YearMonth.of(2026, 12)
    private val janeiro = YearMonth.of(2027, 1)

    @Test fun pendenteContaNoMesDoVencimento() =
        assertEquals(janeiro, mesDaDespesa(conta("2027-01-10"), hoje))

    @Test fun pagaContaNoMesDoPagamento() =
        assertEquals(dezembro, mesDaDespesa(conta("2027-01-10", "2026-12-28"), hoje))

    @Test fun atrasadaContinuaNoMesAtual() {
        assertEquals(dezembro, mesDaDespesa(conta("2026-10-05"), hoje))
        assertEquals(Situacao.ATRASADA, situacao(conta("2026-10-05"), hoje))
    }

    @Test fun venceHojeAindaNaoEstaAtrasada() =
        assertEquals(Situacao.PENDENTE, situacao(conta("2026-12-23"), hoje))
}
