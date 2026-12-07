package cl.duoc.mastermartini.data.model

/**
 * Represento una especialidad del catálogo: chocolatería, pastelería de
 * vitrina, heladería y las demás que define el servicio.
 *
 * Soy pura información: no sé nada de pantallas ni de Compose.
 *
 * @param recetas cuántas recetas tiene la especialidad, para mostrarlo sin
 *   tener que pedir el listado completo.
 */
data class Categoria(
    val id: String,
    val nombre: String,
    val descripcion: String = "",
    val icono: String = "",
    val recetas: Int = 0,
    val cursos: Int = 0
) {
    /** Armo el texto corto del listado: "4 recetas · 1 curso". */
    val resumenCorto: String
        get() = buildString {
            append("$recetas ${if (recetas == 1) "receta" else "recetas"}")
            if (cursos > 0) append(" · $cursos ${if (cursos == 1) "curso" else "cursos"}")
        }
}
