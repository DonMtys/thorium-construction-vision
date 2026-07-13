package br.com.wallmeter.core.math

import br.com.wallmeter.core.model.PackageSuggestion
import kotlin.math.ceil

/**
 * Sugere a combinação de embalagens que cobre a quantidade necessária
 * com o menor desperdício; em caso de empate, com menos embalagens.
 *
 * Trabalha em mililitros inteiros para evitar erros de ponto flutuante (decisão D8).
 */
object PackageSuggester {

    val DEFAULT_SIZES_LITERS: List<Double> = listOf(0.9, 3.6, 18.0)

    fun suggest(
        requiredLiters: Double,
        sizesLiters: List<Double> = DEFAULT_SIZES_LITERS,
    ): List<PackageSuggestion> {
        if (requiredLiters <= 0.0) return emptyList()
        val sizes = sizesLiters.filter { it > 0.0 }.distinct().sortedDescending()
        if (sizes.isEmpty()) return emptyList()

        val sizesMl = sizes.map { Math.round(it * 1000.0) }
        val requiredMl = ceil(requiredLiters * 1000.0 - EPSILON).toLong()
        if (requiredMl <= 0L) return emptyList()

        var bestCounts: IntArray? = null
        var bestWasteMl = Long.MAX_VALUE
        var bestPackageCount = Int.MAX_VALUE
        val counts = IntArray(sizes.size)

        fun evaluate(totalMl: Long) {
            val wasteMl = totalMl - requiredMl
            val packageCount = counts.sum()
            val better = wasteMl < bestWasteMl ||
                (wasteMl == bestWasteMl && packageCount < bestPackageCount)
            if (better) {
                bestWasteMl = wasteMl
                bestPackageCount = packageCount
                bestCounts = counts.copyOf()
            }
        }

        fun explore(index: Int, totalMl: Long) {
            if (index == sizes.lastIndex) {
                val remainingMl = requiredMl - totalMl
                val needed = if (remainingMl <= 0L) 0L else ceilDiv(remainingMl, sizesMl[index])
                counts[index] = needed.toInt()
                evaluate(totalMl + needed * sizesMl[index])
                counts[index] = 0
                return
            }
            val remainingMl = (requiredMl - totalMl).coerceAtLeast(0L)
            val maxCount = ceilDiv(remainingMl, sizesMl[index]).toInt()
            for (count in 0..maxCount) {
                counts[index] = count
                explore(index + 1, totalMl + count.toLong() * sizesMl[index])
            }
            counts[index] = 0
        }

        explore(0, 0L)

        val result = bestCounts ?: return emptyList()
        return sizes.indices.mapNotNull { i ->
            if (result[i] > 0) PackageSuggestion(sizeLiters = sizes[i], quantity = result[i]) else null
        }
    }

    private const val EPSILON = 1e-6

    private fun ceilDiv(a: Long, b: Long): Long = (a + b - 1) / b
}
