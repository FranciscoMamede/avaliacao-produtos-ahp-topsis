package br.ufu.facom.decideplus.data.model

/**
 * Entidades do domínio, espelhando o JSON `dados-categorias-ahp-topsis.json`.
 *
 * Diferente do exemplo do enunciado (campos fixos de notebook), [Product] guarda os
 * valores num mapa `criterionId -> valor`, para que o mesmo modelo sirva às 4 categorias.
 */

enum class CriterionType { BENEFIT, COST }

data class Criterion(
    val id: String,
    val name: String,
    val shortName: String,
    val type: CriterionType,
    val unit: String,
    val description: String
)

data class Product(
    val id: String,
    val name: String,
    val model: String,
    val manufacturer: String,
    val tagline: String,
    val imageUrl: String,
    val values: Map<String, Double>
)

data class Category(
    val id: String,
    val name: String,
    val description: String,
    val icon: String,
    val criteria: List<Criterion>,
    val pairwiseMatrix: List<List<Double>>,
    val products: List<Product>
)

/** Resultado do método híbrido para um produto (estrutura sugerida no enunciado). */
data class DecisionResult(
    val product: Product,
    val distanceToIdeal: Double,      // d+
    val distanceToAntiIdeal: Double,  // d-
    val closenessCoefficient: Double, // C*
    val rankPosition: Int
)

enum class DataSource { REMOTE, LOCAL }
