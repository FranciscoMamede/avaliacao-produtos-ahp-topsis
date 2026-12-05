package br.ufu.facom.decideplus.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Ícones próprios da marca CompareAI. */
object DecideIcons {

    /** Marca CompareAI: eixos + pontos de dispersão (o maior é a alternativa vencedora). */
    val Mark: ImageVector by lazy {
        ImageVector.Builder(
            name = "CompareAIMark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val ink = SolidColor(Color.Black)
            path(stroke = ink, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 3.5f); lineTo(4f, 20f); lineTo(20.5f, 20f)
            }
            path(fill = ink) {
                fun dot(x: Float, y: Float, r: Float) {
                    moveTo(x - r, y)
                    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = x + r, y1 = y)
                    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = x - r, y1 = y)
                    close()
                }
                dot(8f, 15.5f, 1.4f)
                dot(11.5f, 11.5f, 1.4f)
                dot(10f, 8f, 1.4f)
                dot(15f, 12.5f, 1.4f)
                dot(18f, 6f, 2.1f)
            }
        }.build()
    }

    /** Balança (logo): haste, travessa e dois pratos. Linha de 1,8 em grade 24×24. */
    val Scale: ImageVector by lazy {
        ImageVector.Builder(
            name = "DecideScale",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            val stroke = SolidColor(Color.Black)
            // haste e base
            path(stroke = stroke, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 4f); lineTo(12f, 20f)
                moveTo(8f, 20f); lineTo(16f, 20f)
                // travessa
                moveTo(5f, 7f); lineTo(19f, 7f)
                // cordas esquerda
                moveTo(5f, 7f); lineTo(2.5f, 13f)
                moveTo(5f, 7f); lineTo(7.5f, 13f)
                // cordas direita
                moveTo(19f, 7f); lineTo(16.5f, 13f)
                moveTo(19f, 7f); lineTo(21.5f, 13f)
            }
            // pratos
            path(fill = stroke) {
                moveTo(2f, 13f); lineTo(8f, 13f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 2f, y1 = 13f)
                close()
                moveTo(16f, 13f); lineTo(22f, 13f)
                arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 16f, y1 = 13f)
                close()
            }
        }.build()
    }
}
