package br.ufu.facom.decideplus.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.util.concurrent.TimeUnit

/** Endpoint remoto que serve o dataset de categorias (GitHub raw, Firebase Hosting, API...). */
interface DecisionApi {
    @GET
    suspend fun getCategories(@Url url: String): CategoriesResponseDto

    companion object {
        fun create(): DecisionApi {
            val client = OkHttpClient.Builder()
                .connectTimeout(6, TimeUnit.SECONDS)
                .readTimeout(6, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                // Ignorada quando o @Url é absoluto; exigida pelo Retrofit.
                .baseUrl("https://raw.githubusercontent.com/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DecisionApi::class.java)
        }
    }
}
