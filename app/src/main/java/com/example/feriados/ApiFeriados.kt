package com.example.feriados

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// Um feriado tal como vem da API. Os nomes têm de ser iguais aos do JSON.
data class FeriadoApi(
    val date: String, // formato AAAA-MM-DD
    val localName: String, // nome em português
    val global: Boolean, // false nos feriados que são só de uma região
    val types: List<String> // ex.: "Public" ou "Optional"
)

// Pedidos disponíveis na API Nager.Date (https://date.nager.at).
interface ServicoFeriados {
    // Todos os feriados de Portugal num ano. O "suspend" é para a app não bloquear enquanto espera pela resposta.
    @GET("api/v3/PublicHolidays/{ano}/PT")
    suspend fun obterFeriados(@Path("ano") ano: Int): List<FeriadoApi>
}

// Prepara o Retrofit, que faz os pedidos à API e transforma o JSON em objetos.
object ApiFeriados {
    // "by lazy" = o serviço só é criado quando for usado pela primeira vez.
    val servico: ServicoFeriados by lazy {
        Retrofit.Builder()
            .baseUrl("https://date.nager.at/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicoFeriados::class.java)
    }
}
