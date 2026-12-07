package cl.duoc.mastermartini.data.model

/**
 * Represento el tamaño de letra elegido en Ajustes.
 *
 * El caso advierte que buena parte de los usuarios son mayores de 50 años y
 * pueden tener dificultades visuales, así que dejo que agranden el texto sin
 * tener que cambiar la configuración del teléfono.
 *
 * @param factor cuánto se multiplica cada tamaño de la tipografía.
 * @param clave texto corto con el que me guardan en las preferencias locales.
 */
enum class TamanoTexto(val clave: String, val etiqueta: String, val detalle: String, val factor: Float) {
    NORMAL("normal", "Normal", "El tamaño habitual de la aplicación", 1.0f),
    GRANDE("grande", "Grande", "Un poco más grande, más cómodo de leer", 1.15f),
    MUY_GRANDE("muy_grande", "Muy grande", "El tamaño máximo, para leer sin esfuerzo", 1.35f);

    companion object {
        /** Devuelvo el tamaño que corresponde a la clave guardada, o [NORMAL] si no la reconozco. */
        fun desdeClave(clave: String?): TamanoTexto =
            entries.firstOrNull { it.clave == clave } ?: NORMAL
    }
}
