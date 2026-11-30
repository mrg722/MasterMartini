package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.OrigenRecetas
import cl.duoc.mastermartini.data.model.Receta

/**
 * Guardo en memoria el recetario que la aplicación está usando y de dónde salió.
 *
 * Existo para que todas las pantallas vean lo mismo sin importar cuántos
 * repositorios se creen, y para que las pruebas puedan trabajar con su propio
 * recetario sin pisar el de la aplicación.
 */
class AlmacenRecetas(recetasIniciales: List<Receta> = RecetasLocales.listado) {

    @Volatile
    var recetas: List<Receta> = recetasIniciales
        private set

    @Volatile
    var origen: OrigenRecetas = OrigenRecetas.LOCAL
        private set

    /** Reemplazo el recetario con el que llegó del servicio. */
    fun guardarDelServidor(recibidas: List<Receta>) {
        recetas = recibidas
        origen = OrigenRecetas.SERVIDOR
    }

    companion object {
        /** El recetario que comparte toda la aplicación. */
        val compartido = AlmacenRecetas()
    }
}
