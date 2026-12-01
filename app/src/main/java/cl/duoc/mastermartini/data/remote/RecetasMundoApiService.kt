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

    /** Pido la ficha completa de una receta por su identificador. */
    @GET("api/json/v1/1/lookup.php")
    suspend fun buscarPorId(@Query("i") id: String): RespuestaComidas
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
    @SerializedName("strInstructions") val instrucciones: String? = null,
    // El servicio entrega los ingredientes y sus medidas en veinte campos sueltos.
    @SerializedName("strIngredient1") val ingrediente1: String? = null,
    @SerializedName("strIngredient2") val ingrediente2: String? = null,
    @SerializedName("strIngredient3") val ingrediente3: String? = null,
    @SerializedName("strIngredient4") val ingrediente4: String? = null,
    @SerializedName("strIngredient5") val ingrediente5: String? = null,
    @SerializedName("strIngredient6") val ingrediente6: String? = null,
    @SerializedName("strIngredient7") val ingrediente7: String? = null,
    @SerializedName("strIngredient8") val ingrediente8: String? = null,
    @SerializedName("strIngredient9") val ingrediente9: String? = null,
    @SerializedName("strIngredient10") val ingrediente10: String? = null,
    @SerializedName("strIngredient11") val ingrediente11: String? = null,
    @SerializedName("strIngredient12") val ingrediente12: String? = null,
    @SerializedName("strIngredient13") val ingrediente13: String? = null,
    @SerializedName("strIngredient14") val ingrediente14: String? = null,
    @SerializedName("strIngredient15") val ingrediente15: String? = null,
    @SerializedName("strIngredient16") val ingrediente16: String? = null,
    @SerializedName("strIngredient17") val ingrediente17: String? = null,
    @SerializedName("strIngredient18") val ingrediente18: String? = null,
    @SerializedName("strIngredient19") val ingrediente19: String? = null,
    @SerializedName("strIngredient20") val ingrediente20: String? = null,
    @SerializedName("strMeasure1") val medida1: String? = null,
    @SerializedName("strMeasure2") val medida2: String? = null,
    @SerializedName("strMeasure3") val medida3: String? = null,
    @SerializedName("strMeasure4") val medida4: String? = null,
    @SerializedName("strMeasure5") val medida5: String? = null,
    @SerializedName("strMeasure6") val medida6: String? = null,
    @SerializedName("strMeasure7") val medida7: String? = null,
    @SerializedName("strMeasure8") val medida8: String? = null,
    @SerializedName("strMeasure9") val medida9: String? = null,
    @SerializedName("strMeasure10") val medida10: String? = null,
    @SerializedName("strMeasure11") val medida11: String? = null,
    @SerializedName("strMeasure12") val medida12: String? = null,
    @SerializedName("strMeasure13") val medida13: String? = null,
    @SerializedName("strMeasure14") val medida14: String? = null,
    @SerializedName("strMeasure15") val medida15: String? = null,
    @SerializedName("strMeasure16") val medida16: String? = null,
    @SerializedName("strMeasure17") val medida17: String? = null,
    @SerializedName("strMeasure18") val medida18: String? = null,
    @SerializedName("strMeasure19") val medida19: String? = null,
    @SerializedName("strMeasure20") val medida20: String? = null
) {
    /** Junto los veinte campos de ingrediente con su medida y descarto los vacíos. */
    fun ingredientesConMedida(): List<String> {
        val ingredientes = listOf(
            ingrediente1, ingrediente2, ingrediente3, ingrediente4, ingrediente5,
            ingrediente6, ingrediente7, ingrediente8, ingrediente9, ingrediente10,
            ingrediente11, ingrediente12, ingrediente13, ingrediente14, ingrediente15,
            ingrediente16, ingrediente17, ingrediente18, ingrediente19, ingrediente20
        )
        val medidas = listOf(
            medida1, medida2, medida3, medida4, medida5,
            medida6, medida7, medida8, medida9, medida10,
            medida11, medida12, medida13, medida14, medida15,
            medida16, medida17, medida18, medida19, medida20
        )
        return ingredientes.mapIndexedNotNull { posicion, ingrediente ->
            val nombre = ingrediente?.trim().orEmpty()
            if (nombre.isBlank()) return@mapIndexedNotNull null
            val medida = medidas.getOrNull(posicion)?.trim().orEmpty()
            if (medida.isBlank()) nombre else "$medida $nombre"
        }
    }
}
