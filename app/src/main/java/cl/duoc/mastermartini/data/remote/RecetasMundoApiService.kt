package cl.duoc.mastermartini.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Declaro la búsqueda contra TheMealDB, un recetario internacional de acceso
 * público.
 *
 * Solo describo la llamada: Retrofit se encarga de implementarme.
 */
interface RecetasMundoApiService {

    /** Busco recetas cuyo nombre contenga el texto indicado. */
    @GET("api/json/v1/1/search.php")
    suspend fun buscarPorNombre(@Query("s") texto: String): RespuestaComidas

    /** Busco recetas que usen un ingrediente determinado. */
    @GET("api/json/v1/1/filter.php")
    suspend fun buscarPorIngrediente(@Query("i") ingrediente: String): RespuestaComidas
}

/**
 * Represento la respuesta del recetario internacional.
 *
 * Cuando no hay coincidencias, `comidas` llega nulo en vez de llegar vacío.
 */
data class RespuestaComidas(
    @SerializedName("meals") val comidas: List<ComidaRemota>? = null
)

/**
 * Represento una receta con los nombres de campo que usa el servicio.
 *
 * Existo aparte del modelo de la aplicación para que esos nombres en inglés no
 * se filtren al resto del proyecto. En la búsqueda por ingrediente el servicio
 * devuelve solo el nombre, la imagen y el identificador: el resto llega nulo.
 */
data class ComidaRemota(
    @SerializedName("idMeal") val id: String? = null,
    @SerializedName("strMeal") val nombre: String? = null,
    @SerializedName("strCategory") val categoria: String? = null,
    @SerializedName("strArea") val pais: String? = null,
    @SerializedName("strMealThumb") val miniatura: String? = null,
    @SerializedName("strInstructions") val instrucciones: String? = null
)
