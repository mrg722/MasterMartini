package cl.duoc.mastermartini.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Declaro la consulta de productos contra Open Food Facts, una base de datos
 * pública y colaborativa de alimentos.
 *
 * Solo describo la llamada: Retrofit se encarga de implementarme.
 */
interface ProductosApiService {

    /**
     * Pido un producto por su código de barras.
     *
     * Acoto los campos para no descargar la ficha completa, que es enorme, y
     * pido el idioma español con `lc`.
     */
    @GET("api/v2/product/{codigo}")
    suspend fun obtenerProducto(
        @Path("codigo") codigo: String,
        @Query("fields") campos: String = CAMPOS,
        @Query("lc") idioma: String = "es"
    ): RespuestaProducto

    companion object {
        const val CAMPOS = "product_name,brands,quantity,ingredients_text_es,nutriscore_grade"
    }
}

/**
 * Represento la respuesta tal como la entrega el servicio.
 *
 * `status` vale 1 cuando encontró el producto y 0 cuando no, y en ese caso
 * `producto` viene vacío.
 */
data class RespuestaProducto(
    val code: String? = null,
    val status: Int = 0,
    @SerializedName("product") val producto: ProductoRemoto? = null
) {
    val encontrado: Boolean get() = status == 1 && producto != null
}

/**
 * Represento el producto con los nombres de campo que usa el servicio.
 *
 * Existo aparte del modelo de la aplicación para que esos nombres en inglés no
 * se filtren al resto del proyecto.
 */
data class ProductoRemoto(
    @SerializedName("product_name") val nombre: String? = null,
    @SerializedName("brands") val marcas: String? = null,
    @SerializedName("quantity") val cantidad: String? = null,
    @SerializedName("ingredients_text_es") val ingredientes: String? = null,
    @SerializedName("nutriscore_grade") val notaNutricional: String? = null
)
