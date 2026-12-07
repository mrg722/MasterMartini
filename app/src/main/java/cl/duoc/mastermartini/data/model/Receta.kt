package cl.duoc.mastermartini.data.model

/**
 * Represento una receta técnica del catálogo con todo lo que la describe:
 * tiempo, dificultad, ingredientes, pasos, los insumos que usa y su video.
 *
 * No sé nada de pantallas ni de Compose: soy solo información.
 *
 * @param vegetariana la marco cuando la preparación no lleva ingredientes de
 *   origen animal, para poder filtrarla.
 * @param productos insumos de la empresa que la receta utiliza.
 */
data class Receta(
    val id: String,
    val titulo: String,
    val minutos: Int,
    val dificultad: String,
    val descripcion: String,
    val ingredientes: List<String>,
    val pasos: List<PasoPreparacion>,
    val categoria: String = "",
    val categoriaNombre: String = "",
    val vegetariana: Boolean = false,
    val productos: List<Producto> = emptyList(),
    /** Video técnico de la preparación. Queda en `null` mientras no exista material. */
    val video: VideoReceta? = null,
    /** Clip breve complementario, cuando lo hay. */
    val videoComplementario: VideoReceta? = null
) {
    /** Indico si esta receta tiene algún video asociado. */
    val tieneVideo: Boolean get() = video != null

    /** Indico si la receta declara los insumos que utiliza. */
    val tieneProductos: Boolean get() = productos.isNotEmpty()

    /** Reviso si el texto buscado aparece en el título, la descripción, los ingredientes o los insumos. */
    fun coincideCon(texto: String): Boolean =
        titulo.contains(texto, ignoreCase = true) ||
            descripcion.contains(texto, ignoreCase = true) ||
            ingredientes.any { it.contains(texto, ignoreCase = true) } ||
            productos.any { it.nombre.contains(texto, ignoreCase = true) }
}
