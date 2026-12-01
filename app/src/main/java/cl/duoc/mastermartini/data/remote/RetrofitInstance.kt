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

    /** Dirección de Open Food Facts, la base pública de productos que consulto. */
    const val URL_PRODUCTOS = "https://world.openfoodfacts.org/"

    /** Dirección de TheMealDB, el recetario internacional que consulto. */
    const val URL_RECETAS_MUNDO = "https://www.themealdb.com/"

    /** Dirección de MyMemory, el servicio con el que traduzco al español. */
    const val URL_TRADUCTOR = "https://api.mymemory.translated.net/"

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Cliente para el servicio público de productos.
     *
     * Le pongo un identificador de la aplicación en la cabecera porque ese
     * servicio lo exige a quienes lo consultan, y le doy más tiempo de espera
     * porque sale a internet y no a la red local.
     */
    private val clienteProductos: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { cadena ->
                val peticion = cadena.request().newBuilder()
                    .header("User-Agent", "MasterMartini/1.0 (Android)")
                    .build()
                cadena.proceed(peticion)
            }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /** Entrego el servicio que consulta productos por código de barras. */
    val productos: ProductosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_PRODUCTOS)
            .client(clienteProductos)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductosApiService::class.java)
    }

    /** Entrego el servicio que busca en el recetario internacional. */
    val recetasDelMundo: RecetasMundoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_RECETAS_MUNDO)
            .client(clienteProductos)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecetasMundoApiService::class.java)
    }

    /** Entrego el servicio de traducción al español. */
    val traductor: TraductorApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_TRADUCTOR)
            .client(clienteProductos)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TraductorApiService::class.java)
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
