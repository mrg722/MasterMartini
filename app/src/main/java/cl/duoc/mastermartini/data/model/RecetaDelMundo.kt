package cl.duoc.mastermartini.data.model

/**
 * Represento una receta traída de un recetario internacional.
 *
 * La dejo aparte de [Receta] porque viene de otra fuente, con otros campos y en
 * inglés: no quiero mezclarla con el recetario chileno de la aplicación.
 */
data class RecetaDelMundo(
    val id: String,
    val titulo: String,
    val categoria: String,
    val pais: String,
    val urlMiniatura: String,
    val instrucciones: String,
    val ingredientes: List<String> = emptyList()
) {
    /** Armo la línea de resumen: "Beef · Argentina", saltándome lo que venga vacío. */
    val resumen: String
        get() = listOf(categoria, pais).filter { it.isNotBlank() }.joinToString(" · ")

    /** Recorto las instrucciones, que a veces llegan larguísimas. */
    fun instruccionesResumidas(largoMaximo: Int = 320): String =
        if (instrucciones.length <= largoMaximo) {
            instrucciones
        } else {
            instrucciones.take(largoMaximo).substringBeforeLast(' ') + "…"
        }
}
