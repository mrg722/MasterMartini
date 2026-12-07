package cl.duoc.mastermartini.data.repository

import android.util.Log
import cl.duoc.mastermartini.data.model.AvancePreparacion
import cl.duoc.mastermartini.data.model.SolicitudAvance
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.remote.RetrofitInstance

/**
 * Guardo y recupero en qué paso de una receta va la persona.
 *
 * Soy la única parte de la aplicación que escribe en el servicio. Si no hay
 * conexión no interrumpo nada: aviso que no se pudo guardar y la preparación
 * sigue funcionando igual en el teléfono.
 */
class PreparacionRepository(
    private val servicios: List<ApiService> = RetrofitInstance.servicios
) {

    /**
     * Mando al servicio el paso en el que va la persona.
     *
     * Devuelvo `true` solo si alguna dirección confirmó el guardado.
     */
    suspend fun guardarAvance(
        usuario: String,
        recetaId: String,
        pasoActual: Int,
        completada: Boolean
    ): Boolean {
        val solicitud = SolicitudAvance(usuario, recetaId, pasoActual, completada)
        servicios.forEach { servicio ->
            try {
                servicio.guardarAvance(solicitud)
                return true
            } catch (error: Exception) {
                anotar(error)
            }
        }
        return false
    }

    /** Pido el avance guardado de una receta; devuelvo `null` si no hay ninguno. */
    suspend fun obtenerAvance(usuario: String, recetaId: String): AvancePreparacion? {
        servicios.forEach { servicio ->
            try {
                return servicio.obtenerAvance(usuario, recetaId)
            } catch (error: Exception) {
                anotar(error)
            }
        }
        return null
    }

    /** Pido todo el avance guardado de una persona. */
    suspend fun obtenerAvances(usuario: String): List<AvancePreparacion> {
        servicios.forEach { servicio ->
            try {
                return servicio.obtenerAvances(usuario)
            } catch (error: Exception) {
                anotar(error)
            }
        }
        return emptyList()
    }

    private fun anotar(error: Exception) {
        Log.w(ETIQUETA, "No se pudo hablar con el servicio: ${error.javaClass.simpleName} ${error.message}")
    }

    private companion object {
        const val ETIQUETA = "PreparacionRepository"
    }
}
