package br.com.wallmeter.core.math

import br.com.wallmeter.core.model.Opening
import kotlin.math.max

/** Cálculos de área. Funções puras, testáveis na JVM. */
object AreaCalculator {

    /** grossArea = largura × altura */
    fun grossArea(widthMeters: Double, heightMeters: Double): Double {
        require(widthMeters > 0.0) { "A largura da parede deve ser maior que zero." }
        require(heightMeters > 0.0) { "A altura da parede deve ser maior que zero." }
        return widthMeters * heightMeters
    }

    /** Área de uma abertura = largura × altura */
    fun openingArea(widthMeters: Double, heightMeters: Double): Double {
        require(widthMeters > 0.0) { "A largura da abertura deve ser maior que zero." }
        require(heightMeters > 0.0) { "A altura da abertura deve ser maior que zero." }
        return widthMeters * heightMeters
    }

    /** Soma das áreas de todas as aberturas. */
    fun totalOpeningsArea(openings: List<Opening>): Double =
        openings.sumOf { it.areaSquareMeters }

    /** netArea = max(área bruta − área das aberturas, 0). Nunca negativa. */
    fun netArea(grossAreaSquareMeters: Double, openingsAreaSquareMeters: Double): Double =
        max(grossAreaSquareMeters - openingsAreaSquareMeters, 0.0)
}
