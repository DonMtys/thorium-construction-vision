package br.com.wallmeter.core.math

/**
 * Validações de entrada. Retornam a mensagem de erro em português
 * ou null quando o valor é válido.
 */
object Validators {

    fun requiredText(value: String, fieldName: String): String? =
        if (value.isBlank()) "Informe $fieldName." else null

    /** Número obrigatório e maior que zero (aceita vírgula ou ponto). */
    fun positiveNumber(raw: String, fieldName: String): String? {
        if (raw.isBlank()) return "Informe $fieldName."
        val value = DecimalInput.parse(raw)
            ?: return "Valor inválido para $fieldName. Use números como 2,50."
        if (value <= 0.0) return "O valor de $fieldName deve ser maior que zero."
        return null
    }

    /** Inteiro obrigatório e maior que zero (ex.: número de demãos). */
    fun positiveInt(raw: String, fieldName: String): String? {
        if (raw.isBlank()) return "Informe $fieldName."
        val value = raw.trim().toIntOrNull()
            ?: return "Valor inválido para $fieldName. Use um número inteiro, como 2."
        if (value <= 0) return "O valor de $fieldName deve ser maior que zero."
        return null
    }

    /** Margem de desperdício: obrigatória, entre 0 e 100. */
    fun wastePercentage(raw: String): String? {
        if (raw.isBlank()) return "Informe a margem de desperdício."
        val value = DecimalInput.parse(raw)
            ?: return "Margem de desperdício inválida. Use números como 10."
        if (value < 0.0 || value > 100.0) {
            return "A margem de desperdício deve estar entre 0 e 100."
        }
        return null
    }

    /** Número opcional; quando informado, não pode ser negativo (ex.: preço). */
    fun optionalNonNegativeNumber(raw: String, fieldName: String): String? {
        if (raw.isBlank()) return null
        val value = DecimalInput.parse(raw)
            ?: return "Valor inválido para $fieldName. Use números como 89,90."
        if (value < 0.0) return "O valor de $fieldName não pode ser negativo."
        return null
    }

    /** A área das aberturas não pode tornar a área líquida negativa. */
    fun openingsFitWall(grossAreaSquareMeters: Double, openingsAreaSquareMeters: Double): String? =
        if (openingsAreaSquareMeters > grossAreaSquareMeters) {
            "A área total das aberturas não pode ser maior que a área da parede."
        } else {
            null
        }
}
