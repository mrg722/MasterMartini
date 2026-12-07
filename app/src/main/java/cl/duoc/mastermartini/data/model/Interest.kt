package cl.duoc.mastermartini.data.model

/**
 * Represento una preferencia de contenido que la persona puede elegir en la
 * encuesta inicial.
 *
 * Guardo qué es la preferencia y a qué especialidad del catálogo corresponde,
 * para poder segmentar después. El icono y el color los decide la pantalla,
 * porque son decisiones de presentación.
 *
 * @param categoria código de la especialidad del catálogo con la que calza,
 *   o vacío cuando la preferencia es transversal.
 */
data class Interest(
    val id: String,
    val titulo: String,
    val detalle: String = "",
    val categoria: String = ""
)
