package cl.duoc.mastermartini.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represento un curso de especialidad: un conjunto ordenado de clases.
 *
 * Solo describo el curso. Quién arma la lista de cursos y de dónde salen es
 * trabajo del repositorio, no mío.
 */
data class Curso(
    val id: String,
    @SerializedName("nombre") val titulo: String,
    val descripcion: String,
    val nivel: String,
    val categoria: String = "",
    val categoriaNombre: String = "",
    val clases: List<ClaseCurso> = emptyList()
) {
    val totalClases: Int get() = clases.size

    /** Armo el texto corto para listados: "5 clases · Nivel básico". */
    val resumenCorto: String
        get() = "$totalClases ${if (totalClases == 1) "clase" else "clases"} · $nivel"
}
