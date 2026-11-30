package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.Post
import retrofit2.http.GET

/**
 * Declaro los endpoints HTTP que consume la aplicación.
 *
 * Solo describo la llamada: Retrofit se encarga de implementarme.
 */
interface ApiService {

    /** Pido la lista completa de publicaciones al endpoint `/posts`. */
    @GET("posts")
    suspend fun getPosts(): List<Post>
}
