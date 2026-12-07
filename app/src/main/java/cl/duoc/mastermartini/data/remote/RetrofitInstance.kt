package cl.duoc.mastermartini.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Armo los clientes de Retrofit que hablan con el servicio de Master Martini.
 *
 * Uso tiempos de espera cortos para que la aplicación no se quede pegada cuando
 * el servicio no está levantado, y `by lazy` para no construir nada hasta la
 * primera llamada de verdad.
 */
object RetrofitInstance {

    /**
     * Direcciones donde puede estar el servicio, en orden de intento.
     *
     * Las pruebo en orden y me quedo con la primera que responda:
     *
     * 1. `10.0.2.2` es la forma habitual en que el emulador alcanza el equipo
     *    donde corre el servidor.
     * 2. `127.0.0.1` funciona en el emulador ejecutando antes
     *    `adb reverse tcp:8080 tcp:8080`, útil cuando el cortafuegos bloquea la
     *    primera.
     * 3. La dirección del equipo en la red local, que es la que necesita un
     *    teléfono físico conectado al mismo wifi. Si la red cambia, esta hay
     *    que actualizarla; mientras tanto la aplicación igual funciona con su
     *    copia local del catálogo.
     */
    val DIRECCIONES = listOf(
        "http://10.0.2.2:8080/",
        "http://127.0.0.1:8080/",
        "http://192.168.1.86:8080/"
    )

    /** Dirección del servicio oEmbed de YouTube, que confirma la ficha de un video. */
    const val URL_VIDEOS = "https://www.youtube.com/"

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Cliente para los servicios de internet.
     *
     * Le doy más tiempo de espera que al de la red local, porque sale a
     * internet y la latencia es otra.
     */
    private val clienteInternet: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    /** Entrego el servicio que confirma la ficha de los videos en YouTube. */
    val videos: VideosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_VIDEOS)
            .client(clienteInternet)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VideosApiService::class.java)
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
