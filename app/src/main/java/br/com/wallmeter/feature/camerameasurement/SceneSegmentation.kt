package br.com.wallmeter.feature.camerameasurement

data class SceneSegmentationResult(
    val labels: ByteArray,
    val maskWidth: Int,
    val maskHeight: Int,
    val frameWidth: Int,
    val frameHeight: Int,
    val suggestedWallQuad: WallQuad?,
    val wallCoverage: Double,
    val detectedClasses: Set<SceneClass>,
    val timestampMillis: Long = System.currentTimeMillis(),
)

enum class SceneClass(val ade20kId: Int, val displayName: String) {
    WALL(0, "parede"),
    FLOOR(3, "piso"),
    CEILING(5, "teto"),
    WINDOW(8, "janela"),
    DOOR(14, "porta"),
}

object WallMaskGeometry {
    private const val MIN_COVERAGE = 0.08

    fun suggestQuad(
        labels: ByteArray,
        width: Int,
        height: Int,
        frameWidth: Int,
        frameHeight: Int,
        wallLabel: Int = SceneClass.WALL.ade20kId,
    ): WallQuad? {
        if (labels.size != width * height || width <= 0 || height <= 0 || frameWidth <= 0 || frameHeight <= 0) return null
        val component = largestComponent(labels, width, height, wallLabel)
        if (component.size < labels.size * MIN_COVERAGE) return null
        val rows = component.groupBy { it / width }
        val topY = rows.keys.minOrNull() ?: return null
        val bottomY = rows.keys.maxOrNull() ?: return null
        if (bottomY - topY < height * 0.15) return null
        val upperBand = rows.filterKeys { it <= topY + (bottomY - topY) * 0.18 }
        val lowerBand = rows.filterKeys { it >= bottomY - (bottomY - topY) * 0.18 }
        val topLeft = upperBand.values.flatten().minOfOrNull { it % width } ?: return null
        val topRight = upperBand.values.flatten().maxOfOrNull { it % width } ?: return null
        val bottomLeft = lowerBand.values.flatten().minOfOrNull { it % width } ?: return null
        val bottomRight = lowerBand.values.flatten().maxOfOrNull { it % width } ?: return null
        val sx = frameWidth.toFloat() / width
        val sy = frameHeight.toFloat() / height
        return WallQuad(
            topLeft = QuadPoint(topLeft * sx, topY * sy),
            topRight = QuadPoint((topRight + 1) * sx, topY * sy),
            bottomRight = QuadPoint((bottomRight + 1) * sx, (bottomY + 1) * sy),
            bottomLeft = QuadPoint(bottomLeft * sx, (bottomY + 1) * sy),
        ).takeIf { PerspectiveCalculator.isValidQuad(it.points()) }
    }

    fun coverage(labels: ByteArray, wallLabel: Int = SceneClass.WALL.ade20kId): Double =
        if (labels.isEmpty()) 0.0 else labels.count { it.toInt() and 0xFF == wallLabel }.toDouble() / labels.size

    private fun largestComponent(labels: ByteArray, width: Int, height: Int, wallLabel: Int): List<Int> {
        val visited = BooleanArray(labels.size)
        var largest = emptyList<Int>()
        for (start in labels.indices) {
            if (visited[start] || (labels[start].toInt() and 0xFF) != wallLabel) continue
            val queue = ArrayDeque<Int>()
            val component = ArrayList<Int>()
            queue.add(start)
            visited[start] = true
            while (queue.isNotEmpty()) {
                val current = queue.removeFirst()
                component += current
                val x = current % width
                val y = current / width
                if (x > 0) enqueue(current - 1, labels, wallLabel, visited, queue)
                if (x + 1 < width) enqueue(current + 1, labels, wallLabel, visited, queue)
                if (y > 0) enqueue(current - width, labels, wallLabel, visited, queue)
                if (y + 1 < height) enqueue(current + width, labels, wallLabel, visited, queue)
            }
            if (component.size > largest.size) largest = component
        }
        return largest
    }

    private fun enqueue(index: Int, labels: ByteArray, wallLabel: Int, visited: BooleanArray, queue: ArrayDeque<Int>) {
        if (!visited[index] && (labels[index].toInt() and 0xFF) == wallLabel) {
            visited[index] = true
            queue.add(index)
        }
    }
}
