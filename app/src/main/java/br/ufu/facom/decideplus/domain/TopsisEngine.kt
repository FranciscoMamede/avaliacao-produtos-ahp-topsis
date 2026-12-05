package br.ufu.facom.decideplus.domain

import br.ufu.facom.decideplus.data.model.CriterionType
import kotlin.math.pow
import kotlin.math.sqrt

/** Resultado da Fase 2 (TOPSIS), com as matrizes intermediárias para a tela de detalhes. */
data class TopsisResult(
    val normalized: List<List<Double>>,
    val weighted: List<List<Double>>,
    val idealPositive: List<Double>,
    val idealNegative: List<Double>,
    val distancePositive: List<Double>,
    val distanceNegative: List<Double>,
    val closeness: List<Double>,
    /** Índices das alternativas em ordem decrescente de C*. */
    val ranking: List<Int>
)

/**
 * Motor TOPSIS: normalização vetorial, ponderação pelos pesos AHP, soluções ideais
 * A+ / A-, distâncias euclidianas e coeficiente de proximidade relativa.
 */
object TopsisEngine {

    fun calculate(
        decision: List<List<Double>>,
        weights: List<Double>,
        types: List<CriterionType>
    ): TopsisResult {
        val m = decision.size
        require(m >= 2) { "São necessárias ao menos duas alternativas." }
        val n = decision[0].size
        require(decision.all { it.size == n }) { "Todas as alternativas devem ter $n valores." }
        require(weights.size == n) { "Nº de pesos deve ser igual ao nº de critérios." }
        require(types.size == n) { "Nº de tipos deve ser igual ao nº de critérios." }

        // 1) normalização vetorial
        val norms = List(n) { j -> sqrt((0 until m).sumOf { i -> decision[i][j].pow(2) }) }
        val normalized = List(m) { i ->
            List(n) { j -> if (norms[j] == 0.0) 0.0 else decision[i][j] / norms[j] }
        }
        // 2) matriz ponderada
        val weighted = List(m) { i -> List(n) { j -> normalized[i][j] * weights[j] } }
        // 3) soluções ideais
        val column = { j: Int -> weighted.map { it[j] } }
        val idealPositive = List(n) { j ->
            if (types[j] == CriterionType.BENEFIT) column(j).max() else column(j).min()
        }
        val idealNegative = List(n) { j ->
            if (types[j] == CriterionType.BENEFIT) column(j).min() else column(j).max()
        }
        // 4) distâncias euclidianas
        val dPlus = List(m) { i -> sqrt((0 until n).sumOf { j -> (weighted[i][j] - idealPositive[j]).pow(2) }) }
        val dMinus = List(m) { i -> sqrt((0 until n).sumOf { j -> (weighted[i][j] - idealNegative[j]).pow(2) }) }
        // 5) coeficiente de proximidade
        val closeness = List(m) { i ->
            val s = dPlus[i] + dMinus[i]
            if (s == 0.0) 0.0 else dMinus[i] / s
        }
        // 6) ranking
        val ranking = closeness.indices.sortedByDescending { closeness[it] }

        return TopsisResult(normalized, weighted, idealPositive, idealNegative, dPlus, dMinus, closeness, ranking)
    }
}
