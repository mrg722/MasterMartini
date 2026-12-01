package cl.duoc.mastermartini.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Declaro la traducción de textos contra MyMemory, un servicio de traducción
 * de acceso público.
 *
 * Solo describo la llamada: Retrofit se encarga de implementarme.
 */
interface TraductorApiService {

    /**
     * Pido la traducción de un trozo de texto.
     *
     * El servicio acepta tramos cortos, así que los textos largos hay que
     * mandarlos por partes.
     */
    @GET("get")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("langpair") parDeIdiomas: String = "en|es"
    ): RespuestaTraduccion
}

/**
 * Represento la respuesta del traductor.
 *
 * `estado` vale 200 cuando la traducción salió bien, y `cuotaAgotada` se vuelve
 * `true` cuando se acabó el cupo gratuito del día.
 */
data class RespuestaTraduccion(
    @SerializedName("responseData") val datos: DatosTraduccion? = null,
    @SerializedName("responseStatus") val estado: Int = 0,
    @SerializedName("quotaFinished") val cuotaAgotada: Boolean = false
) {
    /** Entrego el texto traducido solo si la respuesta vino correcta y con contenido. */
    val textoTraducido: String?
        get() = datos?.texto?.takeIf { estado == 200 && !cuotaAgotada && it.isNotBlank() }
}

/** Represento el bloque de la respuesta que trae el texto ya traducido. */
data class DatosTraduccion(
    @SerializedName("translatedText") val texto: String? = null
)
