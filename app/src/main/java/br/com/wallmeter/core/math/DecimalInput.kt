package br.com.wallmeter.core.math

/** Converte texto digitado pelo usuário em número, aceitando vírgula ou ponto decimal. */
object DecimalInput {

    /** "2,5" -> 2.5 | "2.5" -> 2.5 | inválido/vazio -> null */
    fun parse(raw: String?): Double? {
        if (raw.isNullOrBlank()) return null
        val normalized = raw.trim().replace(" ", "").replace(',', '.')
        if (normalized.count { it == '.' } > 1) return null
        return normalized.toDoubleOrNull()
    }
}
