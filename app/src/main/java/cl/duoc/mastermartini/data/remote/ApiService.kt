package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.AvancePreparacion
import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.Curso
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.SolicitudAvance
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Declaro los endpoints del servicio de Master Martini, que es la única fuente
 * de contenido de la aplicación.
 *
 * Solo describo las llamadas: Retrofit se encarga de implementarme.
 */
interface ApiService {

    /** Pido las especialidades del catálogo. */
    @GET("api/categorias")
    suspend fun obtenerCategorias(): List<Categoria>

    /** Pido los insumos, enteros o los de una especialidad. */
    @GET("api/productos")
    suspend fun obtenerProductos(@Query("categoria") categoria: String? = null): List<Producto>

    /**
     * Pido las recetas.
     *
     * El servicio resuelve el filtro en la base de datos y me manda solo lo que
     * calza, en vez de mandarme el catálogo completo para que yo lo recorra.
     */
    @GET("api/recetas")
    suspend fun obtenerRecetas(
        @Query("buscar") buscar: String? = null,
        @Query("categoria") categoria: String? = null,
        @Query("vegetariana") vegetariana: Boolean? = null
    ): List<Receta>

    /** Pido solo las recetas aptas para cocina vegetariana. */
    @GET("api/recetas/vegetarianas")
    suspend fun obtenerVegetarianas(): List<Receta>

    /** Pido una receta puntual por su identificador. */
    @GET("api/recetas/{id}")
    suspend fun obtenerReceta(@Path("id") id: String): Receta

    /** Pido los cursos de especialidad. */
    @GET("api/cursos")
    suspend fun obtenerCursos(@Query("categoria") categoria: String? = null): List<Curso>

    /** Pido un curso con todas sus clases. */
    @GET("api/cursos/{id}")
    suspend fun obtenerCurso(@Path("id") id: String): Curso

    /** Pido todo el avance guardado de una persona. */
    @GET("api/preparaciones/{usuario}")
    suspend fun obtenerAvances(@Path("usuario") usuario: String): List<AvancePreparacion>

    /** Pido el avance de una persona en una receta puntual. */
    @GET("api/preparaciones/{usuario}/{receta}")
    suspend fun obtenerAvance(
        @Path("usuario") usuario: String,
        @Path("receta") receta: String
    ): AvancePreparacion

    /** Guardo en el servicio en qué paso va la persona. */
    @POST("api/preparaciones")
    suspend fun guardarAvance(@Body avance: SolicitudAvance): AvancePreparacion
}
