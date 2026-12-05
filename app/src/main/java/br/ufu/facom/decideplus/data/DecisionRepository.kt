package br.ufu.facom.decideplus.data

import android.content.Context
import android.util.Log
import br.ufu.facom.decideplus.data.model.Category
import br.ufu.facom.decideplus.data.model.DataSource
import br.ufu.facom.decideplus.data.remote.CategoriesResponseDto
import br.ufu.facom.decideplus.data.remote.DecisionApi
import br.ufu.facom.decideplus.data.remote.toDomain
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CategoriesLoad(val categories: List<Category>, val source: DataSource)

/**
 * Camada de dados: busca o dataset na base remota e, se não houver rede ou a URL
 * não estiver configurada, recorre ao JSON embarcado em `assets/`.
 */
class DecisionRepository(
    private val context: Context,
    private val api: DecisionApi,
    private val remoteUrl: String
) {
    suspend fun loadCategories(): CategoriesLoad = withContext(Dispatchers.IO) {
        val remote = runCatching {
            require(remoteUrl.isNotBlank() && !remoteUrl.contains("SEU_USUARIO")) {
                "URL remota não configurada"
            }
            api.getCategories(remoteUrl).toDomain()
        }.onFailure { Log.w(TAG, "Base remota indisponível, usando dados locais: ${it.message}") }
            .getOrNull()

        if (!remote.isNullOrEmpty()) {
            CategoriesLoad(remote, DataSource.REMOTE)
        } else {
            CategoriesLoad(loadLocal(), DataSource.LOCAL)
        }
    }

    private fun loadLocal(): List<Category> {
        val json = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
        return Gson().fromJson(json, CategoriesResponseDto::class.java).toDomain()
    }

    companion object {
        private const val TAG = "DecisionRepository"
        const val ASSET_FILE = "dados-categorias-ahp-topsis.json"
    }
}
