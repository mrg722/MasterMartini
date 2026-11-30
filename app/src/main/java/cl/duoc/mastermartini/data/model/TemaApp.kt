package cl.duoc.mastermartini.data.model

/**
 * Represento la apariencia elegida en Ajustes. Con [SISTEMA] dejo que mande la
 * configuración del teléfono; con [CLARO] y [OSCURO] fuerzo el modo.
 *
 * @param clave texto corto con el que me guardan en las preferencias locales.
 * @param etiqueta nombre que se le muestra a la persona.
 */
enum class TemaApp(val clave: String, val etiqueta: String) {
    SISTEMA("sistema", "Según el sistema"),
    CLARO("claro", "Siempre claro"),
    OSCURO("oscuro", "Siempre oscuro");

    companion object {
        /** Devuelvo el tema que corresponde a la clave guardada, o [SISTEMA] si no la reconozco. */
        fun desdeClave(clave: String?): TemaApp =
            entries.firstOrNull { it.clave == clave } ?: SISTEMA
    }
}
