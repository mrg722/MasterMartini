package cl.duoc.mastermartini.data.model

/**
 * Represento un video de YouTube asociado a una receta o a una clase de un curso.
 * Soy pura información: no sé nada de pantallas ni de Compose.
 *
 * No descargo ni alojo el video en el proyecto: solo guardo sus metadatos y su
 * identificador público, y la reproducción ocurre contra YouTube. Cada
 * identificador que uso está documentado y verificado en
 * `recursos/videos-recetas/README.md`.
 *
 * @param youtubeId identificador público del video (lo que viene después de `watch?v=`).
 * @param titulo título original publicado por el canal.
 * @param canal canal que publicó el contenido, para dar el crédito correspondiente.
 * @param duracion duración declarada; se usa [DURACION_NO_VERIFICADA] cuando la
 *   fuente consultada no permitió confirmarla.
 */
data class VideoReceta(
    val youtubeId: String,
    val titulo: String,
    val canal: String,
    val duracion: String = DURACION_NO_VERIFICADA
) {
    /** Devuelvo el enlace para abrir el video en la aplicación de YouTube o en el navegador. */
    val urlPublica: String
        get() = "https://www.youtube.com/watch?v=$youtubeId"

    /** Devuelvo el enlace del reproductor embebido que usa la pantalla interna de reproducción. */
    val urlEmbebida: String
        get() = "https://www.youtube-nocookie.com/embed/$youtubeId?rel=0&playsinline=1"

    /** Devuelvo la miniatura oficial del video, que se usa como portada de la receta. */
    val urlMiniatura: String
        get() = "https://img.youtube.com/vi/$youtubeId/hqdefault.jpg"

    /** Aviso con `true` cuando la duración pudo confirmarse en la fuente consultada. */
    val duracionVerificada: Boolean
        get() = duracion != DURACION_NO_VERIFICADA

    companion object {
        /** Texto que uso como duración cuando no pude confirmarla. */
        const val DURACION_NO_VERIFICADA = "Duración no verificada"
    }
}
