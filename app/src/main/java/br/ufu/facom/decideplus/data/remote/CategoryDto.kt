package br.ufu.facom.decideplus.data.remote

import br.ufu.facom.decideplus.data.model.Category
import br.ufu.facom.decideplus.data.model.Criterion
import br.ufu.facom.decideplus.data.model.CriterionType
import br.ufu.facom.decideplus.data.model.Product

/**
 * DTOs do JSON. Todos os campos são anuláveis porque o Gson não respeita
 * a nulidade do Kotlin; a conversão para o domínio valida e aplica padrões.
 */
data class CategoriesResponseDto(val categories: List<CategoryDto>?)

data class CategoryDto(
    val id: String?,
    val name: String?,
    val description: String?,
    val icon: String?,
    val criteria: List<CriterionDto>?,
    val pairwiseMatrix: List<List<Double>>?,
    val products: List<ProductDto>?
)

data class CriterionDto(
    val id: String?,
    val name: String?,
    val shortName: String?,
    val type: String?,
    val unit: String?,
    val description: String?
)

data class ProductDto(
    val id: String?,
    val name: String?,
    val model: String?,
    val manufacturer: String?,
    val tagline: String?,
    val imageUrl: String?,
    val values: Map<String, Double>?
)

fun CategoriesResponseDto.toDomain(): List<Category> =
    categories.orEmpty().mapNotNull { it.toDomainOrNull() }

private fun CategoryDto.toDomainOrNull(): Category? {
    val id = id ?: return null
    val criteria = criteria.orEmpty().mapNotNull { c ->
        val cid = c.id ?: return@mapNotNull null
        Criterion(
            id = cid,
            name = c.name ?: cid,
            shortName = c.shortName ?: c.name ?: cid,
            type = if (c.type.equals("COST", ignoreCase = true)) CriterionType.COST else CriterionType.BENEFIT,
            unit = c.unit.orEmpty(),
            description = c.description.orEmpty()
        )
    }
    if (criteria.size < 2) return null
    val n = criteria.size
    // Matriz ausente ou malformada -> identidade (todos os critérios iguais).
    val matrix = pairwiseMatrix
        ?.takeIf { m -> m.size == n && m.all { it.size == n } }
        ?: List(n) { i -> List(n) { 1.0 } }
    val products = products.orEmpty().mapNotNull { p ->
        val pid = p.id ?: return@mapNotNull null
        Product(
            id = pid,
            name = p.name ?: pid,
            model = p.model.orEmpty(),
            manufacturer = p.manufacturer.orEmpty(),
            tagline = p.tagline.orEmpty(),
            imageUrl = p.imageUrl.orEmpty(),
            values = p.values.orEmpty()
        )
    }
    if (products.size < 2) return null
    return Category(
        id = id,
        name = name ?: id,
        description = description.orEmpty(),
        icon = icon.orEmpty(),
        criteria = criteria,
        pairwiseMatrix = matrix,
        products = products
    )
}
