package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.Receta
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Declaro los endpoints del servicio de recetas que consume la aplicación.
 *
 * Solo describo las llamadas: Retrofit se encarga de implementarme.
 */
interface ApiService {

    /** Pido el recetario completo. */
    @GET("api/recetas")
    suspend fun obtenerRecetas(): List<Receta>

    /** Pido una receta puntual por su identificador. */
    @GET("api/recetas/{id}")
    suspend fun obtenerReceta(@Path("id") id: String): Receta
}
