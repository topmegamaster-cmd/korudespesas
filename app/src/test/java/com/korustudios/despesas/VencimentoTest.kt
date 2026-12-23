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

    @Test fun diaQueJaPassouVaiParaOMesSeguinte() =
        assertEquals(LocalDate.of(2027, 1, 15), dataDeVencimento("Dia 15", hoje))

    @Test fun diaDeHojeOuFuturoFicaNoMes() {
        val dia10 = LocalDate.of(2026, 12, 10)
        assertEquals(dia10, dataDeVencimento("Dia 10", dia10))
        assertEquals(LocalDate.of(2026, 12, 20), dataDeVencimento("Dia 20", dia10))
    }
}
