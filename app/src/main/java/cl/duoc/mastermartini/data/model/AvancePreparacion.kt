package cl.duoc.mastermartini.data.model

/**
 * Represento el avance guardado de una persona en una receta: en qué paso va y
 * si ya la terminó. Es lo que el servicio devuelve cuando se le consulta.
 */
data class AvancePreparacion(
    val usuario: String,
    val receta: String,
    val pasoActual: Int,
    val completada: Boolean,
    val actualizado: String = ""
)

/**
 * Represento lo que la aplicación le manda al servicio cuando guarda el avance.
 * Lo separo de [AvancePreparacion] porque al enviar no mando la fecha: esa la
 * pone el servidor.
 */
data class SolicitudAvance(
    val usuario: String,
    val receta: String,
    val pasoActual: Int,
    val completada: Boolean
)
