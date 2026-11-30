package cl.duoc.mastermartini.data.model

/**
 * Represento una receta del recetario con todo lo que la describe: tiempo,
 * dificultad, ingredientes, pasos y los videos asociados.
 *
 * No sé nada de pantallas ni de Compose: soy solo información.
 */
data class Receta(
    val id: String,
    val titulo: String,
    val minutos: Int,
    val dificultad: String,
    val descripcion: String,
    val ingredientes: List<String>,
    val pasos: List<PasoPreparacion>,
    /**
     * Video principal de la preparación. La correspondencia entre cada receta y
     * su video está documentada y verificada en `recursos/videos-recetas/README.md`.
     */
    val video: VideoReceta? = null,
    /**
     * Clip breve complementario. No reemplaza al video principal: muestra solo
     * una parte de la preparación.
     */
    val videoComplementario: VideoReceta? = null
) {
    /** Indico si esta receta tiene algún video asociado. */
    val tieneVideo: Boolean get() = video != null

    /** Reviso si el texto buscado aparece en el título, la descripción o los ingredientes. */
    fun coincideCon(texto: String): Boolean =
        titulo.contains(texto, ignoreCase = true) ||
            descripcion.contains(texto, ignoreCase = true) ||
            ingredientes.any { it.contains(texto, ignoreCase = true) }
}
