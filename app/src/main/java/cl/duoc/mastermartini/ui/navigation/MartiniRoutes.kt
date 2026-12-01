package cl.duoc.mastermartini.ui.navigation

/**
 * Guardo el nombre de cada destino en un solo lugar, para que nadie escriba la
 * ruta a mano. Las que llevan un dato lo declaran entre llaves.
 */
object MartiniRoutes {
    const val SPLASH = "splash"
    const val REGISTER = "register"
    const val INTERESTS = "interests"
    const val CATALOG = "catalog"
    const val CURSOS = "cursos"
    const val BUSCADOR = "buscador"
    const val PERFIL = "perfil"
    const val EDITAR_PERFIL = "editar_perfil"
    const val AJUSTES = "ajustes"
    const val DETALLE = "detalle/{recetaId}"
    const val PREPARACION = "preparacion/{recetaId}"
    const val DETALLE_CURSO = "curso/{cursoId}"
    const val VIDEO = "video/{videoId}"
    const val DETALLE_RECETA_MUNDO = "receta_mundo/{recetaMundoId}"

    /** Armo la ruta al detalle de una receta con su id ya puesto. */
    fun detalle(recetaId: String) = "detalle/$recetaId"
    /** Armo la ruta a la preparación paso a paso de una receta. */
    fun preparacion(recetaId: String) = "preparacion/$recetaId"
    /** Armo la ruta al detalle de un curso. */
    fun curso(cursoId: String) = "curso/$cursoId"
    /** Armo la ruta del reproductor con el id del video de YouTube. */
    fun video(videoId: String) = "video/$videoId"
    /** Armo la ruta al detalle de una receta del recetario internacional. */
    fun recetaDelMundo(recetaId: String) = "receta_mundo/$recetaId"
}
