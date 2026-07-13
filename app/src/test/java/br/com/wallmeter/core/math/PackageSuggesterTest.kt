package br.com.wallmeter.core.math

import br.com.wallmeter.core.model.PackageSuggestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Cenário 11: combinação de embalagens
class PackageSuggesterTest {

    @Test
    fun `quantidade exata de uma embalagem usa apenas ela`() {
        assertEquals(
            listOf(PackageSuggestion(3.6, 1)),
            PackageSuggester.suggest(3.6),
        )
        assertEquals(
            listOf(PackageSuggestion(18.0, 1)),
            PackageSuggester.suggest(18.0),
        )
    }

    @Test
    fun `um litro usa duas embalagens de 0_9 por menor desperdicio`() {
        // 2 × 0,9 = 1,8 L (desperdício 0,8) vence 1 × 3,6 (desperdício 2,6)
        assertEquals(
            listOf(PackageSuggestion(0.9, 2)),
            PackageSuggester.suggest(1.0),
        )
    }

    @Test
    fun `vinte litros combinam 18 com tres de 0_9`() {
        // 18 + 3 × 0,9 = 20,7 (desperdício 0,7) vence 18 + 3,6 = 21,6 (desperdício 1,6)
        assertEquals(
            listOf(PackageSuggestion(18.0, 1), PackageSuggestion(0.9, 3)),
            PackageSuggester.suggest(20.0),
        )
    }

    @Test
    fun `dezenove litros combinam 18 com duas de 0_9`() {
        assertEquals(
            listOf(PackageSuggestion(18.0, 1), PackageSuggestion(0.9, 2)),
            PackageSuggester.suggest(19.0),
        )
    }

    @Test
    fun `empate no desperdicio prefere menos embalagens`() {
        // 7,2 L: 2 × 3,6 (2 embalagens) e 8 × 0,9 (8 embalagens) têm desperdício zero
        assertEquals(
            listOf(PackageSuggestion(3.6, 2)),
            PackageSuggester.suggest(7.2),
        )
    }

    @Test
    fun `quantidade zero ou negativa retorna lista vazia`() {
        assertTrue(PackageSuggester.suggest(0.0).isEmpty())
        assertTrue(PackageSuggester.suggest(-1.0).isEmpty())
    }

    @Test
    fun `combinacao sempre cobre a quantidade necessaria`() {
        val required = listOf(0.5, 1.0, 2.7, 4.0, 10.0, 17.9, 25.3, 54.0, 100.0)
        required.forEach { liters ->
            val packages = PackageSuggester.suggest(liters)
            val total = packages.sumOf { it.sizeLiters * it.quantity }
            assertTrue(
                "Para $liters L, a combinação $packages cobre apenas $total L",
                total + 1e-9 >= liters,
            )
        }
    }
}
