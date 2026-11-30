package cl.duoc.mastermartini.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Armo los clientes de Retrofit que hablan con el servicio de recetas.
 *
 * Uso tiempos de espera cortos para que la aplicación no se quede pegada cuando
 * el servicio no está levantado, y `by lazy` para no construir nada hasta la
 * primera llamada de verdad.
 */
object RetrofitInstance {

    /**
     * Direcciones donde puede estar el servicio de recetas, en orden de intento.
     *
     * `10.0.2.2` es la forma habitual en que el emulador alcanza el equipo donde
     * corre el servidor. Si el cortafuegos del equipo bloquea esa ruta, queda la
     * segunda, que funciona ejecutando `adb reverse tcp:8080 tcp:8080`. En un
     * teléfono físico hay que usar la dirección del equipo en la red local.
     */
    val DIRECCIONES = listOf(
        "http://10.0.2.2:8080/",
        "http://127.0.0.1:8080/"
    )

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    /** Entrego un servicio por cada dirección conocida, para poder probarlas en orden. */
    val servicios: List<ApiService> by lazy { DIRECCIONES.map { crearServicio(it) } }

    /** Entrego el servicio de la dirección principal. */
    val api: ApiService by lazy { servicios.first() }

    private fun crearServicio(direccion: String): ApiService =
        Retrofit.Builder()
            .baseUrl(direccion)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
}
