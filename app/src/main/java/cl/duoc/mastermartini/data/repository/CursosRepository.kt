package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.Curso

/**
 * Entrego los cursos de especialidad.
 *
 * Los cursos los arma el servicio en su base de datos; yo solo los leo del
 * almacén compartido, que es donde quedan después de actualizar el catálogo.
 */
class CursosRepository(private val almacen: AlmacenRecetas = AlmacenRecetas.compartido) {

    /** Devuelvo todos los cursos disponibles. */
    fun obtenerCursos(): List<Curso> = almacen.cursos

    /** Busco un curso por su identificador; devuelvo `null` si no existe. */
    fun buscarCurso(cursoId: String?): Curso? = almacen.cursos.firstOrNull { it.id == cursoId }

    /** Devuelvo los cursos de una especialidad. */
    fun porCategoria(codigoCategoria: String): List<Curso> =
        almacen.cursos.filter { it.categoria == codigoCategoria }
}
