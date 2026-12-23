package com.korustudios.despesas

import org.junit.Assert.assertEquals
import org.junit.Test

class ValorTest {
    private fun digitarTudo(vararg teclas: String) = teclas.fold("", ::digitar)

    @Test fun inteiro() = assertEquals(34200L, paraCentavos(digitarTudo("3", "4", "2")))
    @Test fun comVirgula() = assertEquals(18990L, paraCentavos(digitarTudo("1", "8", "9", ",", "9")))
    @Test fun soDuasCasas() = assertEquals("1,23", digitarTudo("1", ",", "2", "3", "4"))
    @Test fun umaVirgula() = assertEquals("0,5", digitarTudo(",", ",", "5"))
    @Test fun semZeroAEsquerda() = assertEquals("7", digitarTudo("0", "7"))
    @Test fun apagar() = assertEquals(0L, paraCentavos(digitarTudo("5", "⌫", "⌫")))
    @Test fun limite() = assertEquals("9999999", digitarTudo(*Array(10) { "9" }))
}
