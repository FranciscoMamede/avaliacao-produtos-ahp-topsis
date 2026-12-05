package br.ufu.facom.decideplus.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.ufu.facom.decideplus.DecidePlusApplication
import br.ufu.facom.decideplus.data.DecisionRepository
import br.ufu.facom.decideplus.data.model.Category
import br.ufu.facom.decideplus.data.model.DataSource
import br.ufu.facom.decideplus.data.model.DecisionResult
import br.ufu.facom.decideplus.domain.AhpEngine
import br.ufu.facom.decideplus.domain.AhpResult
import br.ufu.facom.decideplus.domain.SaatyScale
import br.ufu.facom.decideplus.domain.TopsisEngine
import br.ufu.facom.decideplus.domain.TopsisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface LoadState {
    data object Loading : LoadState
    data object Success : LoadState
    data class Error(val message: String) : LoadState
}

/** Um par de critérios (i < j) e a posição do controle na escala de Saaty (-8..8). */
data class PairComparison(val i: Int, val j: Int, val position: Int)

data class DecisionUiState(
    val loadState: LoadState = LoadState.Loading,
    val dataSource: DataSource? = null,
    val categories: List<Category> = emptyList(),
    val category: Category? = null,
    val comparisons: List<PairComparison> = emptyList(),
    val ahp: AhpResult? = null,
    /** productId -> criterionId -> texto digitado */
    val inputs: Map<String, Map<String, String>> = emptyMap(),
    val topsis: TopsisResult? = null,
    val results: List<DecisionResult> = emptyList(),
    val isProcessing: Boolean = false
) {
    val pairwiseMatrix: List<List<Double>>
        get() = category?.let { c ->
            SaatyScale.buildMatrix(
                c.criteria.size,
                comparisons.associate { (it.i to it.j) to it.position }
            )
        } ?: emptyList()

    /** Valor numérico válido (> 0) ou null. */
    fun parsedValue(productId: String, criterionId: String): Double? =
        inputs[productId]?.get(criterionId)
            ?.trim()?.replace(',', '.')
            ?.toDoubleOrNull()
            ?.takeIf { it > 0.0 && it.isFinite() }

    val inputsValid: Boolean
        get() = category?.let { c ->
            c.products.all { p -> c.criteria.all { k -> parsedValue(p.id, k.id) != null } }
        } ?: false

    val decisionMatrix: List<List<Double>>
        get() = category?.let { c ->
            c.products.map { p -> c.criteria.map { k -> parsedValue(p.id, k.id) ?: 0.0 } }
        } ?: emptyList()
}

/**
 * ViewModel compartilhado por todo o fluxo. Expõe um único [StateFlow] e orquestra
 * os motores AHP e TOPSIS (este último fora da Main Thread).
 */
class DecisionViewModel(private val repository: DecisionRepository) : ViewModel() {

    private val _state = MutableStateFlow(DecisionUiState())
    val state: StateFlow<DecisionUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loadState = LoadState.Loading) }
        viewModelScope.launch {
            runCatching { repository.loadCategories() }
                .onSuccess { load ->
                    _state.update {
                        it.copy(
                            loadState = LoadState.Success,
                            categories = load.categories,
                            dataSource = load.source
                        )
                    }
                }
                .onFailure { e ->
                    _state.update { it.copy(loadState = LoadState.Error(e.message ?: "Erro ao carregar dados")) }
                }
        }
    }

    /** Seleciona a categoria e reinicia comparações e matriz de decisão com os dados do dataset. */
    fun selectCategory(categoryId: String) {
        val category = _state.value.categories.firstOrNull { it.id == categoryId } ?: return
        if (_state.value.category?.id == categoryId) return
        val n = category.criteria.size
        val comparisons = buildList {
            for (i in 0 until n) for (j in i + 1 until n) {
                add(PairComparison(i, j, SaatyScale.valueToPosition(category.pairwiseMatrix[i][j])))
            }
        }
        val inputs = category.products.associate { p ->
            p.id to category.criteria.associate { k -> k.id to formatInput(p.values[k.id]) }
        }
        _state.update {
            it.copy(
                category = category,
                comparisons = comparisons,
                inputs = inputs,
                topsis = null,
                results = emptyList()
            )
        }
        recomputeAhp()
    }

    fun updateComparison(index: Int, position: Int) {
        _state.update { s ->
            val list = s.comparisons.toMutableList()
            if (index !in list.indices || list[index].position == position) return
            list[index] = list[index].copy(position = position.coerceIn(-SaatyScale.MAX_STEP, SaatyScale.MAX_STEP))
            s.copy(comparisons = list, topsis = null, results = emptyList())
        }
        recomputeAhp()
    }

    fun updateInput(productId: String, criterionId: String, text: String) {
        _state.update { s ->
            val product = s.inputs[productId].orEmpty() + (criterionId to text)
            s.copy(inputs = s.inputs + (productId to product), topsis = null, results = emptyList())
        }
    }

    /** Fase 2: executa o TOPSIS com os pesos AHP validados. */
    fun processTopsis(onDone: () -> Unit) {
        val s = _state.value
        val category = s.category ?: return
        val ahp = s.ahp ?: return
        if (!ahp.isConsistent || !s.inputsValid) return
        _state.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                TopsisEngine.calculate(
                    decision = s.decisionMatrix,
                    weights = ahp.weights,
                    types = category.criteria.map { it.type }
                )
            }
            val results = result.ranking.mapIndexed { position, idx ->
                DecisionResult(
                    product = category.products[idx],
                    distanceToIdeal = result.distancePositive[idx],
                    distanceToAntiIdeal = result.distanceNegative[idx],
                    closenessCoefficient = result.closeness[idx],
                    rankPosition = position + 1
                )
            }
            _state.update { it.copy(topsis = result, results = results, isProcessing = false) }
            onDone()
        }
    }

    /** Nova avaliação: limpa a seleção, mantendo os dados carregados. */
    fun reset() {
        _state.update {
            it.copy(category = null, comparisons = emptyList(), ahp = null, inputs = emptyMap(), topsis = null, results = emptyList())
        }
    }

    private fun recomputeAhp() {
        _state.update { s ->
            val ahp = runCatching { AhpEngine.calculate(s.pairwiseMatrix) }.getOrNull()
            s.copy(ahp = ahp)
        }
    }

    private fun formatInput(value: Double?): String = when {
        value == null -> ""
        value == Math.floor(value) && value < 1e12 -> value.toLong().toString()
        else -> value.toString()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DecidePlusApplication
                DecisionViewModel(app.repository)
            }
        }
    }
}
