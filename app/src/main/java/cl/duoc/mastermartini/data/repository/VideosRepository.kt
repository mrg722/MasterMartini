package cl.duoc.mastermartini.data.repository

import android.util.Log
import cl.duoc.mastermartini.data.model.FichaVideo
import cl.duoc.mastermartini.data.remote.RetrofitInstance
import cl.duoc.mastermartini.data.remote.VideosApiService

/**
 * Le pregunto a YouTube por la ficha de un video.
 *
 * Soy el único lugar de la aplicación que habla con un servicio de terceros.
 * Si no hay respuesta devuelvo `null` y la pantalla sigue mostrando los datos
 * que ya tenía guardados: nunca dejo la ficha en blanco por esto.
 */
class VideosRepository(
    private val servicio: VideosApiService = RetrofitInstance.videos
) {

    /** Pido la ficha del video; devuelvo `null` si no se pudo confirmar. */
    suspend fun confirmar(youtubeId: String): FichaVideo? {
        if (youtubeId.isBlank()) return null
        return try {
            servicio.obtenerFicha("https://www.youtube.com/watch?v=$youtubeId")
                .takeIf { it.tieneDatos }
        } catch (error: Exception) {
            Log.w(ETIQUETA, "No se pudo confirmar el video: ${error.javaClass.simpleName} ${error.message}")
            null
        }
    }

    private companion object {
        const val ETIQUETA = "VideosRepository"
    }
}
