package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.Curso
import cl.duoc.mastermartini.data.model.OrigenRecetas
import cl.duoc.mastermartini.data.model.Receta

/**
 * Guardo en memoria el catálogo que la aplicación está usando y de dónde salió.
 *
 * Existo para que todas las pantallas vean lo mismo sin importar cuántos
 * repositorios se creen, y para que las pruebas puedan trabajar con su propio
 * catálogo sin pisar el de la aplicación.
 */
class AlmacenRecetas(
    recetasIniciales: List<Receta> = RecetasLocales.listado,
    categoriasIniciales: List<Categoria> = RecetasLocales.categorias,
    cursosIniciales: List<Curso> = RecetasLocales.cursos
) {

    @Volatile
    var recetas: List<Receta> = recetasIniciales
        private set

    @Volatile
    var categorias: List<Categoria> = categoriasIniciales
        private set

    @Volatile
    var cursos: List<Curso> = cursosIniciales
        private set

    @Volatile
    var origen: OrigenRecetas = OrigenRecetas.LOCAL
        private set

    /** Reemplazo el catálogo con el que llegó del servicio. */
    fun guardarDelServidor(
        recibidas: List<Receta>,
        categoriasRecibidas: List<Categoria>,
        cursosRecibidos: List<Curso>
    ) {
        recetas = recibidas
        if (categoriasRecibidas.isNotEmpty()) categorias = categoriasRecibidas
        if (cursosRecibidos.isNotEmpty()) cursos = cursosRecibidos
        origen = OrigenRecetas.SERVIDOR
    }

    companion object {
        /** El catálogo que comparte toda la aplicación. */
        val compartido = AlmacenRecetas()
    }
}
