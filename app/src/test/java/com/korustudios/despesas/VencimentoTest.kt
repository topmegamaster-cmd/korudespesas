package com.korustudios.despesas

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class VencimentoTest {
    private val hoje = LocalDate.of(2026, 12, 31)

    @Test fun hojeEAmanha() {
        assertEquals(hoje, dataDeVencimento("Hoje", hoje))
        assertEquals(LocalDate.of(2027, 1, 1), dataDeVencimento("Amanhã", hoje))
    }

    @Test fun diaFixo() = assertEquals(LocalDate.of(2026, 12, 15), dataDeVencimento("Dia 15", hoje))
}
