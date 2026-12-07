package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.FichaVideo
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Declaro la llamada al servicio oEmbed de YouTube, que es público y no pide
 * clave: le paso la dirección de un video y me devuelve su ficha en JSON.
 *
 * Es el único servicio de terceros que consume la aplicación. El contenido del
 * catálogo viene siempre de nuestro propio microservicio.
 */
interface VideosApiService {

    /**
     * Pido la ficha de un video.
     *
     * Si el video fue borrado o se hizo privado, el servicio responde con un
     * error y el repositorio lo trata como "no disponible".
     */
    @GET("oembed")
    suspend fun obtenerFicha(
        @Query("url") url: String,
        @Query("format") formato: String = "json"
    ): FichaVideo
}
