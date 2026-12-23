package com.korustudios.despesas

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RendaTest {
    @Test fun formatosAceitos() {
        listOf("3000", "3000,00", "3.000", "3.000,00", "3000.00").forEach {
            assertEquals(it, 300_000L, lerRenda(it))
        }
        assertEquals(150_050L, lerRenda("1500,5"))
    }

    @Test fun formatosRecusados() {
        listOf("", "abc", "-5", "1,234", "1,2,3", "123456789").forEach { assertNull(it, lerRenda(it)) }
    }
}
