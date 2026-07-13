package br.com.wallmeter.core.ui

import br.com.wallmeter.core.model.OpeningType
import br.com.wallmeter.core.model.PackageSuggestion
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Formatação de valores em português do Brasil. */
object Formatters {

    private val ptBr = Locale("pt", "BR")

    fun number(value: Double, decimals: Int = 2): String =
        String.format(ptBr, "%.${decimals}f", value)

    fun meters(value: Double): String = "${number(value)} m"

    fun area(value: Double): String = "${number(value)} m²"

    fun liters(value: Double): String = "${number(value)} L"

    fun money(value: Double): String = "R$ ${number(value)}"

    fun coverage(value: Double): String = "${number(value, 1)} m²/L"

    fun percent(value: Double): String = "${number(value, 1)}%"

    fun packageSize(sizeLiters: Double): String =
        if (sizeLiters == sizeLiters.toLong().toDouble()) {
            "${sizeLiters.toLong()} L"
        } else {
            "${number(sizeLiters, 1)} L"
        }

    fun packages(packages: List<PackageSuggestion>): String =
        if (packages.isEmpty()) {
            "—"
        } else {
            packages.joinToString(" + ") { "${it.quantity} × ${packageSize(it.sizeLiters)}" }
        }

    fun date(epochMillis: Long): String =
        SimpleDateFormat("dd/MM/yyyy", ptBr).format(Date(epochMillis))

    fun openingTypeName(type: OpeningType): String = when (type) {
        OpeningType.DOOR -> "Porta"
        OpeningType.WINDOW -> "Janela"
        OpeningType.OTHER -> "Outra abertura"
    }

    /** Número em formato editável (vírgula, sem zeros à direita), para preencher campos. */
    fun editable(value: Double): String {
        val decimal = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        return decimal.toPlainString().replace('.', ',')
    }
}
