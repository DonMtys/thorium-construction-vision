package br.com.wallmeter.core.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DecimalInputTest {

    private val delta = 1e-9

    // Cenário 9: conversão de vírgula decimal
    @Test
    fun `aceita virgula como separador decimal`() {
        assertEquals(2.5, DecimalInput.parse("2,5")!!, delta)
        assertEquals(0.9, DecimalInput.parse("0,9")!!, delta)
        assertEquals(3.75, DecimalInput.parse(" 3,75 ")!!, delta)
    }

    @Test
    fun `aceita ponto como separador decimal`() {
        assertEquals(2.5, DecimalInput.parse("2.5")!!, delta)
        assertEquals(18.0, DecimalInput.parse("18")!!, delta)
    }

    @Test
    fun `entrada vazia ou nula retorna null`() {
        assertNull(DecimalInput.parse(""))
        assertNull(DecimalInput.parse("   "))
        assertNull(DecimalInput.parse(null))
    }

    @Test
    fun `entrada invalida retorna null`() {
        assertNull(DecimalInput.parse("abc"))
        assertNull(DecimalInput.parse("1,2,3"))
        assertNull(DecimalInput.parse("2,5m"))
    }
}
