package cl.duoc.mastermartini.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represento una clase dentro de un curso.
 *
 * @param recetaId receta del catálogo con la que se corresponde la clase, para
 *   poder saltar desde el curso a la ficha completa. Queda en `null` cuando la
 *   clase es teórica.
 * @param video queda en `null` mientras la receta no tenga material audiovisual.
 */
data class ClaseCurso(
    val orden: Int = 0,
    val titulo: String,
    @SerializedName("descripcion") val resumen: String = "",
    @SerializedName("receta") val recetaId: String? = null,
    val video: VideoReceta? = null
) {
    /** Indico si la clase se puede ver en video. */
    val tieneVideo: Boolean get() = video != null
}
