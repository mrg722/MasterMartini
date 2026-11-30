package cl.duoc.mastermartini.data.model

/**
 * Represento una clase dentro de un curso. Cada clase se apoya en un video ya
 * verificado del recetario, así que no hay enlaces inventados.
 *
 * @param recetaId receta del catálogo con la que se corresponde la clase, para
 *   poder saltar desde el curso a la ficha completa.
 */
data class ClaseCurso(
    val titulo: String,
    val resumen: String,
    val video: VideoReceta,
    val recetaId: String?
)
