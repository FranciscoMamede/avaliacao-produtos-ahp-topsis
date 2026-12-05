package br.ufu.facom.decideplus.domain

import kotlin.math.abs
import kotlin.math.pow

/** Resultado da Fase 1 (AHP). */
data class AhpResult(
    val weights: List<Double>,
    val lambdaMax: Double,
    val ci: Double,
    val ri: Double,
    val rc: Double
) {
    val isConsistent: Boolean get() = rc <= AhpEngine.RC_THRESHOLD
}

/**
 * Motor AHP: vetor de prioridades pelo método da média geométrica e validação
 * da consistência lógica (λmax, IC, RC).
 */
object AhpEngine {

    const val RC_THRESHOLD = 0.10

    /** Índice Aleatório (RI) de Saaty, indexado por n. */
    private val RANDOM_INDEX = mapOf(
        1 to 0.0, 2 to 0.0, 3 to 0.58, 4 to 0.90, 5 to 1.12,
        6 to 1.24, 7 to 1.32, 8 to 1.41, 9 to 1.45, 10 to 1.49
    )

    fun calculate(matrix: List<List<Double>>): AhpResult {
        val n = matrix.size
        require(n >= 1) { "A matriz deve ter pelo menos um critério." }
        require(matrix.all { it.size == n }) { "A matriz de comparação deve ser quadrada." }
        validateReciprocity(matrix)

        // 1) média geométrica de cada linha
        val geometricMeans = List(n) { i -> matrix[i].fold(1.0) { acc, v -> acc * v }.pow(1.0 / n) }
        // 2) normalização -> pesos (soma = 1)
        val sum = geometricMeans.sum()
        val weights = geometricMeans.map { it / sum }
        // 3) λmax = média de (A·w)_i / w_i
        val aw = List(n) { i -> (0 until n).sumOf { j -> matrix[i][j] * weights[j] } }
        val lambdaMax = (0 until n).sumOf { i -> aw[i] / weights[i] } / n
        // 4) IC e RC
        val ci = if (n > 1) (lambdaMax - n) / (n - 1) else 0.0
        val ri = RANDOM_INDEX[n]
            ?: throw IllegalArgumentException("Não há RI tabelado para n=$n (máximo 10).")
        val rc = if (ri == 0.0) 0.0 else ci / ri

        return AhpResult(weights, lambdaMax, ci, ri, rc)
    }

    private fun validateReciprocity(matrix: List<List<Double>>, tolerance: Double = 1e-4) {
        val n = matrix.size
        for (i in 0 until n) for (j in 0 until n) {
            val expected = 1.0 / matrix[j][i]
            require(abs(matrix[i][j] - expected) < tolerance) {
                "Matriz não recíproca em [$i][$j]: esperado $expected, encontrado ${matrix[i][j]}"
            }
        }
    }
}

/**
 * Conversão entre a posição do controle deslizante e a escala de Saaty.
 *
 * Posição de -8 a 8: negativa = critério da esquerda (i) mais importante,
 * 0 = igual, positiva = critério da direita (j) mais importante.
 */
object SaatyScale {
    const val MAX_STEP = 8

    fun positionToValue(position: Int): Double =
        if (position <= 0) 1.0 - position else 1.0 / (1 + position)

    fun valueToPosition(value: Double): Int =
        if (value >= 1.0) -(value.roundToIntSafe() - 1).coerceIn(0, MAX_STEP)
        else ((1.0 / value).roundToIntSafe() - 1).coerceIn(0, MAX_STEP)

    /** Intensidade 1..9 representada pela posição. */
    fun intensity(position: Int): Int = 1 + abs(position)

    fun label(intensity: Int): String = when (intensity) {
        1 -> "Igual"
        2 -> "Igual a moderada"
        3 -> "Moderada"
        4 -> "Moderada a forte"
        5 -> "Forte"
        6 -> "Forte a muito forte"
        7 -> "Muito forte"
        8 -> "Muito forte a extrema"
        else -> "Extrema"
    }

    /** Monta a matriz recíproca n×n a partir das posições dos pares (i<j). */
    fun buildMatrix(n: Int, positions: Map<Pair<Int, Int>, Int>): List<List<Double>> =
        List(n) { i ->
            List(n) { j ->
                when {
                    i == j -> 1.0
                    i < j -> positionToValue(positions[i to j] ?: 0)
                    else -> 1.0 / positionToValue(positions[j to i] ?: 0)
                }
            }
        }

    private fun Double.roundToIntSafe(): Int = kotlin.math.round(this).toInt()
}
