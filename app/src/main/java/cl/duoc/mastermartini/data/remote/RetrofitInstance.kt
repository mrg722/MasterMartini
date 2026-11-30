package cl.duoc.mastermartini.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Guardo la configuración de Retrofit y creo el servicio una sola vez.
 *
 * Uso `by lazy` para no armar el cliente hasta la primera llamada de verdad.
 */
object RetrofitInstance {

    /** URL base de la API pública que consumo. */
    private const val URL_BASE = "https://jsonplaceholder.typicode.com/"

    /** Entrego el servicio ya implementado por Retrofit, con Gson convirtiendo el JSON. */
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
