package cl.duoc.mastermartini.data.model

/**
 * Represento un paso de la preparación de una receta: su número, el nombre del
 * paso y la explicación de qué hay que hacer en él.
 */
data class PasoPreparacion(
    val orden: Int = 0,
    val titulo: String,
    val detalle: String
)
