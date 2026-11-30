package cl.duoc.mastermartini.data.model

/**
 * Represento un curso: un conjunto ordenado de clases con video.
 *
 * Solo describo el curso. Quién arma la lista de cursos y cómo se buscan es
 * trabajo del repositorio de cursos, no mío.
 */
data class Curso(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val nivel: String,
    val clases: List<ClaseCurso>
) {
    val totalClases: Int get() = clases.size

    /** Armo el texto corto para listados: "5 clases · Nivel básico". */
    val resumenCorto: String
        get() = "$totalClases ${if (totalClases == 1) "clase" else "clases"} · $nivel"
}
