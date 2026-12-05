package br.ufu.facom.decideplus.domain

import br.ufu.facom.decideplus.data.model.CriterionType.BENEFIT
import br.ufu.facom.decideplus.data.model.CriterionType.COST
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Reproduz a simulação do enunciado (notebook: 5 produtos × 8 critérios)
 * e confere os valores publicados no documento.
 */
class AhpTopsisTest {

    private val pairwise = listOf(
        listOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 2.0, 3.0, 4.0),
        listOf(3.0, 1.0, 2.0, 3.0, 4.0, 3.0, 5.0, 5.0),
        listOf(2.0, 1.0 / 2, 1.0, 2.0, 3.0, 2.0, 4.0, 4.0),
        listOf(1.0, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
        listOf(1.0 / 2, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0, 1.0 / 2, 2.0, 2.0),
        listOf(1.0 / 2, 1.0 / 3, 1.0 / 2, 1.0, 2.0, 1.0, 3.0, 3.0),
        listOf(1.0 / 3, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0),
        listOf(1.0 / 4, 1.0 / 5, 1.0 / 4, 1.0 / 3, 1.0 / 2, 1.0 / 3, 1.0, 1.0)
    )

    private val decision = listOf(
        listOf(4200.0, 8500.0, 16.0, 512.0, 9.0, 8.0, 1.4, 2.0),   // A
        listOf(3600.0, 6200.0, 8.0, 256.0, 11.0, 6.0, 1.8, 1.0),   // B
        listOf(5300.0, 9800.0, 32.0, 1024.0, 7.0, 9.0, 1.6, 3.0),  // C
        listOf(3900.0, 7000.0, 16.0, 512.0, 10.0, 7.0, 1.3, 2.0),  // D
        listOf(4800.0, 9100.0, 16.0, 512.0, 8.0, 9.0, 1.9, 3.0)    // E
    )

    private val types = listOf(COST, BENEFIT, BENEFIT, BENEFIT, BENEFIT, BENEFIT, COST, BENEFIT)

    @Test
    fun ahp_reproduzPesosEConsistenciaDoEnunciado() {
        val r = AhpEngine.calculate(pairwise)
        val expected = listOf(0.1317, 0.2974, 0.1960, 0.1165, 0.0683, 0.1068, 0.0424, 0.0409)
        expected.forEachIndexed { i, w -> assertEquals(w, r.weights[i], 1e-4) }
        assertEquals(1.0, r.weights.sum(), 1e-9)
        assertEquals(8.1467, r.lambdaMax, 1e-4)
        assertEquals(1.41, r.ri, 0.0)
        assertEquals(0.0149, r.rc, 1e-4)
        assertTrue(r.isConsistent)
    }

    @Test
    fun topsis_reproduzRankingDoEnunciado() {
        val w = AhpEngine.calculate(pairwise).weights
        val r = TopsisEngine.calculate(decision, w, types)
        // C*: A=0,4068 B=0,1570 C=0,8419 D=0,3423 E=0,4365
        listOf(0.4068, 0.1570, 0.8419, 0.3423, 0.4365).forEachIndexed { i, c ->
            assertEquals(c, r.closeness[i], 1e-4)
        }
        assertEquals(0.0266, r.distancePositive[2], 1e-4)
        assertEquals(0.1418, r.distanceNegative[2], 1e-4)
        assertEquals(listOf(2, 4, 0, 3, 1), r.ranking) // C > E > A > D > B
    }

    @Test
    fun ahp_detectaMatrizInconsistente() {
        // A>B (9), B>C (9), mas C>A (9): contradição lógica
        val m = listOf(
            listOf(1.0, 9.0, 1.0 / 9),
            listOf(1.0 / 9, 1.0, 9.0),
            listOf(9.0, 1.0 / 9, 1.0)
        )
        assertFalse(AhpEngine.calculate(m).isConsistent)
    }

    @Test(expected = IllegalArgumentException::class)
    fun ahp_rejeitaMatrizNaoReciproca() {
        AhpEngine.calculate(listOf(listOf(1.0, 3.0), listOf(3.0, 1.0)))
    }

    @Test
    fun saaty_conversaoPosicaoValorIdaEVolta() {
        for (p in -8..8) {
            assertEquals(p, SaatyScale.valueToPosition(SaatyScale.positionToValue(p)))
        }
        assertEquals(9.0, SaatyScale.positionToValue(-8), 0.0)
        assertEquals(1.0, SaatyScale.positionToValue(0), 0.0)
        assertEquals(1.0 / 9, SaatyScale.positionToValue(8), 1e-12)
    }

    @Test
    fun saaty_matrizConstruidaEhReciproca() {
        val m = SaatyScale.buildMatrix(3, mapOf((0 to 1) to -2, (0 to 2) to 4, (1 to 2) to 0))
        assertEquals(3.0, m[0][1], 1e-12)
        assertEquals(1.0 / 3, m[1][0], 1e-12)
        assertEquals(1.0 / 5, m[0][2], 1e-12)
        assertEquals(5.0, m[2][0], 1e-12)
        assertEquals(1.0, m[1][2], 1e-12)
    }
}
