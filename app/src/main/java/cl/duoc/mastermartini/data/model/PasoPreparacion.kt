package cl.duoc.mastermartini.data.model

/**
 * Represento un paso de la preparación de una receta: el nombre del paso y la
 * explicación de qué hay que hacer en él.
 */
data class PasoPreparacion(
    val titulo: String,
    val detalle: String
)
