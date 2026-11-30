package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.ClaseCurso
import cl.duoc.mastermartini.data.model.Curso

/**
 * Armo los cursos a partir de las recetas que ya existen en el recetario.
 *
 * Lo hago así para que cada clase tenga un video real y alineado con la
 * preparación que enseña, en vez de inventar enlaces nuevos.
 */
class CursosRepository(private val recetas: RecetasRepository = RecetasRepository()) {

    /** Devuelvo todos los cursos disponibles. */
    fun obtenerCursos(): List<Curso> = construirCursos()

    /** Busco un curso por su identificador; devuelvo `null` si no existe. */
    fun buscarCurso(cursoId: String?): Curso? = construirCursos().firstOrNull { it.id == cursoId }

    /**
     * Construyo una clase a partir de una receta. Si la receta no existe o no
     * tiene video, devuelvo `null` y la clase simplemente no se agrega.
     */
    private fun claseDesdeReceta(recetaId: String, titulo: String, resumen: String): ClaseCurso? {
        val receta = recetas.buscarReceta(recetaId) ?: return null
        val video = receta.video ?: return null
        return ClaseCurso(titulo = titulo, resumen = resumen, video = video, recetaId = receta.id)
    }

    /**
     * Armo los cursos cada vez que me los piden, a partir de las recetas que
     * haya en ese momento, para que reflejen lo que entregó el servicio.
     */
    private fun construirCursos(): List<Curso> = listOfNotNull(
        Curso(
            id = "chilena_tradicional",
            titulo = "Cocina chilena tradicional",
            descripcion = "Recorrido por cinco preparaciones clásicas, desde el pino hasta los guisos de olla.",
            nivel = "Nivel básico",
            clases = listOfNotNull(
                claseDesdeReceta("empanadas_pino", "Empanadas de pino", "Masa, relleno y horneado paso a paso."),
                claseDesdeReceta("pastel_choclo", "Pastel de choclo", "Pino de carne y pollo bajo una cubierta de choclo molido."),
                claseDesdeReceta("porotos_granados", "Porotos granados con mazamorra", "Porotos frescos, zapallo y choclo molido con albahaca."),
                claseDesdeReceta("cazuela_vacuno", "Cazuela de vacuno", "Caldo de carne con papas, zapallo y verduras."),
                claseDesdeReceta("charquican", "Charquicán", "Guiso de carne con papas, zapallo y choclo.")
            )
        ).takeIf { it.clases.isNotEmpty() },
        Curso(
            id = "guisos_olla",
            titulo = "Guisos y cazuelas de olla",
            descripcion = "Preparaciones de olla para días fríos, con verduras de temporada y cocciones largas.",
            nivel = "Nivel básico",
            clases = listOfNotNull(
                claseDesdeReceta("porotos_granados", "Porotos granados", "Cocción de los porotos y punto de la mazamorra."),
                claseDesdeReceta("cazuela_vacuno", "Cazuela de vacuno", "Orden de la cocción para que el caldo quede claro."),
                claseDesdeReceta("charquican", "Charquicán", "Sofrito, verduras y punto final del guiso.")
            )
        ).takeIf { it.clases.isNotEmpty() },
        Curso(
            id = "horneados",
            titulo = "Horneados chilenos",
            descripcion = "Dos preparaciones al horno: el armado de las empanadas y el pastel de choclo.",
            nivel = "Nivel intermedio",
            clases = listOfNotNull(
                claseDesdeReceta("empanadas_pino", "Armado y horneado de empanadas", "Cierre de la masa y punto de horno."),
                claseDesdeReceta("pastel_choclo", "Pastel de choclo", "Armado por capas y gratinado de la cubierta.")
            )
        ).takeIf { it.clases.isNotEmpty() },
        construirCursoDelPino()
    )

    /**
     * Armo aparte el curso de técnica del pino, porque usa el video completo de
     * las empanadas y además su clip de repaso.
     */
    private fun construirCursoDelPino(): Curso? {
        val empanadas = recetas.buscarReceta("empanadas_pino")
        val completo = empanadas?.video ?: return null
        val clip = empanadas.videoComplementario
        return Curso(
            id = "tecnica_pino",
            titulo = "Técnica: el pino paso a paso",
            descripcion = "El relleno base de la cocina chilena, con la receta completa y un repaso breve.",
            nivel = "Nivel básico",
            clases = listOfNotNull(
                ClaseCurso(
                    titulo = "Receta completa",
                    resumen = "Masa, pino y horneado en el tutorial completo.",
                    video = completo,
                    recetaId = "empanadas_pino"
                ),
                clip?.let {
                    ClaseCurso(
                        titulo = "Repaso rápido del pino",
                        resumen = "Clip breve de apoyo; no reemplaza la receta completa.",
                        video = it,
                        recetaId = "empanadas_pino"
                    )
                }
            )
        )
    }
}
