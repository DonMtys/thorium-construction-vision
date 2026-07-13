package br.com.wallmeter.core.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `campo de texto vazio mostra mensagem clara`() {
        assertEquals("Informe o nome do cliente.", Validators.requiredText("", "o nome do cliente"))
        assertNull(Validators.requiredText("Maria", "o nome do cliente"))
    }

    @Test
    fun `numero obrigatorio vazio ou invalido mostra mensagem`() {
        assertEquals("Informe a largura da parede.", Validators.positiveNumber("", "a largura da parede"))
        assertNotNull(Validators.positiveNumber("abc", "a largura da parede"))
    }

    @Test
    fun `numero deve ser maior que zero`() {
        val error = Validators.positiveNumber("0", "a largura da parede")
        assertNotNull(error)
        assertTrue(error!!.contains("maior que zero"))
        assertNull(Validators.positiveNumber("2,5", "a largura da parede"))
    }

    @Test
    fun `demaos deve ser inteiro maior que zero`() {
        assertNotNull(Validators.positiveInt("0", "o número de demãos"))
        assertNotNull(Validators.positiveInt("1,5", "o número de demãos"))
        assertNull(Validators.positiveInt("2", "o número de demãos"))
    }

    @Test
    fun `margem de desperdicio deve estar entre 0 e 100`() {
        assertNull(Validators.wastePercentage("0"))
        assertNull(Validators.wastePercentage("10"))
        assertNull(Validators.wastePercentage("100"))
        assertEquals(
            "A margem de desperdício deve estar entre 0 e 100.",
            Validators.wastePercentage("150"),
        )
        assertNotNull(Validators.wastePercentage("-1"))
    }

    @Test
    fun `preco opcional pode ficar vazio mas nao pode ser negativo`() {
        assertNull(Validators.optionalNonNegativeNumber("", "o preço por litro"))
        assertNull(Validators.optionalNonNegativeNumber("89,90", "o preço por litro"))
        assertNotNull(Validators.optionalNonNegativeNumber("-5", "o preço por litro"))
    }

    @Test
    fun `aberturas maiores que a parede geram mensagem de erro`() {
        assertNotNull(Validators.openingsFitWall(4.0, 9.0))
        assertNull(Validators.openingsFitWall(9.0, 4.0))
        assertNull(Validators.openingsFitWall(4.0, 4.0))
    }
}
