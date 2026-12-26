package com.korustudios.despesas

import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class RepeticaoTest {
    private val serie = Serie("a", 31, YearMonth.of(2027, 1), "Aluguel", "Aluguel", 100, "Pix")

    @Test fun geraAteOMesQueVemERespeitaMesCurto() {
        val (novas, depois) = gerar(serie, LocalDate.of(2027, 1, 5))
        assertEquals(
            listOf(LocalDate.of(2027, 1, 31), LocalDate.of(2027, 2, 28)),
            novas.map { it.vencimento }
        )
        assertEquals(YearMonth.of(2027, 3), depois.proximo)
    }

    @Test fun naoRepeteOQueJaFoiCriado() {
        val hoje = LocalDate.of(2027, 1, 5)
        assertEquals(emptyList<Despesa>(), gerar(gerar(serie, hoje).second, hoje).first)
    }
}
