package br.com.wallmeter.feature.report

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import br.com.wallmeter.core.ui.Formatters
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Gera o relatório em PDF usando android.graphics.pdf.PdfDocument.
 * O arquivo é salvo em filesDir/reports (pasta privada do app, decisão D10).
 */
class PdfReportGenerator(private val context: Context) {

    fun generate(data: ReportData): File {
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(pageInfo(pageNumber))
        var canvas = page.canvas
        var y = MARGIN + 12f

        val titlePaint = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
            color = Color.rgb(21, 101, 192)
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.BLACK
            isAntiAlias = true
        }
        val textPaint = Paint().apply {
            textSize = 11f
            color = Color.BLACK
            isAntiAlias = true
        }
        val notePaint = Paint().apply {
            textSize = 9.5f
            color = Color.DKGRAY
            isAntiAlias = true
        }

        fun newPageIfNeeded(lineHeight: Float) {
            if (y + lineHeight > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(pageInfo(pageNumber))
                canvas = page.canvas
                y = MARGIN
            }
        }

        fun drawLine(text: String, paint: Paint) {
            val lineHeight = paint.textSize + 7f
            newPageIfNeeded(lineHeight)
            canvas.drawText(text, MARGIN, y, paint)
            y += lineHeight
        }

        fun drawWrapped(text: String, paint: Paint) {
            val maxWidth = PAGE_WIDTH - 2 * MARGIN
            var remaining = text
            while (remaining.isNotEmpty()) {
                val fitted = paint.breakText(remaining, true, maxWidth, null)
                var cut = fitted
                if (fitted < remaining.length) {
                    val lastSpace = remaining.substring(0, fitted).lastIndexOf(' ')
                    if (lastSpace > 0) cut = lastSpace
                }
                drawLine(remaining.substring(0, cut).trim(), paint)
                remaining = remaining.substring(cut).trim()
            }
        }

        fun drawSection(title: String) {
            y += 8f
            drawLine(title, sectionPaint)
        }

        // Cabeçalho
        drawLine("Thorium", titlePaint)
        drawLine("Relatório de estimativa de pintura — ${Formatters.date(System.currentTimeMillis())}", notePaint)

        drawSection("Projeto")
        drawLine("Cliente: ${data.clientName}", textPaint)
        drawLine("Obra: ${data.projectName}", textPaint)
        drawLine("Ambiente: ${data.roomName}", textPaint)

        drawSection("Medidas da parede")
        drawLine("Largura: ${Formatters.meters(data.wallWidthMeters)}", textPaint)
        drawLine("Altura: ${Formatters.meters(data.wallHeightMeters)}", textPaint)
        drawLine("Área bruta: ${Formatters.area(data.grossAreaSquareMeters)}", textPaint)

        drawSection("Portas e janelas")
        if (data.openings.isEmpty()) {
            drawLine("Nenhuma abertura cadastrada.", textPaint)
        } else {
            data.openings.forEach { opening ->
                drawLine(
                    "• ${opening.label}: ${Formatters.meters(opening.widthMeters)} × " +
                        "${Formatters.meters(opening.heightMeters)} = ${Formatters.area(opening.areaSquareMeters)}",
                    textPaint,
                )
            }
        }
        drawLine("Área total das aberturas: ${Formatters.area(data.openingsAreaSquareMeters)}", textPaint)
        drawLine("Área líquida pintável: ${Formatters.area(data.netAreaSquareMeters)}", textPaint)

        drawSection("Tinta")
        drawLine("Rendimento: ${Formatters.coverage(data.coverageSquareMetersPerLiter)}", textPaint)
        drawLine("Número de demãos: ${data.coats}", textPaint)
        drawLine("Margem de desperdício: ${Formatters.percent(data.wastePercentage)}", textPaint)
        drawLine("Litros estimados (sem margem): ${Formatters.liters(data.requiredLiters)}", textPaint)
        drawLine("Litros estimados (com margem): ${Formatters.liters(data.requiredLitersWithWaste)}", textPaint)
        drawLine("Embalagens sugeridas: ${data.packagesText}", textPaint)
        val cost = data.estimatedCost
        if (cost != null) {
            drawLine("Custo estimado: ${Formatters.money(cost)}", textPaint)
        }

        y += 12f
        drawWrapped(DISCLAIMER, notePaint)

        document.finishPage(page)

        val reportsDir = File(context.filesDir, REPORTS_DIR).apply { mkdirs() }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale("pt", "BR")).format(Date())
        val file = File(reportsDir, "wallmeter_relatorio_$timestamp.pdf")
        FileOutputStream(file).use { output -> document.writeTo(output) }
        document.close()
        return file
    }

    private fun pageInfo(pageNumber: Int): PdfDocument.PageInfo =
        PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNumber).create()

    companion object {
        const val REPORTS_DIR = "reports"

        // A4 em pontos (72 dpi)
        private const val PAGE_WIDTH = 595f
        private const val PAGE_HEIGHT = 842f
        private const val MARGIN = 40f

        const val DISCLAIMER =
            "Esta estimativa pode variar conforme o tipo de superfície, método de aplicação, " +
                "diluição, absorção da parede, fabricante e condições reais da obra."
    }
}
