package cl.duoc.mastermartini.data.repository

import android.util.Log
import cl.duoc.mastermartini.data.model.OrigenRecetas
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.VideoReceta
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.remote.RetrofitInstance

/**
 * Entrego las recetas del recetario y resuelvo las búsquedas sobre ellas.
 *
 * Soy el único lugar del proyecto que sabe de dónde salen las recetas. Primero
 * intento traerlas del servicio de recetas; si no responde, uso la copia que
 * viaja dentro de la aplicación. Ni los ViewModels ni las pantallas se enteran
 * de cuál de las dos fuentes se usó.
 */
class RecetasRepository(
    private val servicios: List<ApiService> = RetrofitInstance.servicios,
    private val almacen: AlmacenRecetas = AlmacenRecetas.compartido
) {

    /** Devuelvo el catálogo completo de recetas. */
    fun obtenerRecetas(): List<Receta> = almacen.recetas

    /** Digo de dónde salieron las recetas que estoy entregando. */
    fun origen(): OrigenRecetas = almacen.origen

    /**
     * Pido el recetario al servicio y me quedo con él si responde.
     *
     * Devuelvo `true` cuando logré actualizar. Si la llamada falla no propago el
     * error: me quedo con la copia local, que es lo que le sirve a la persona.
     */
    suspend fun actualizarDesdeServidor(): Boolean {
        servicios.forEach { servicio ->
            try {
                val recibidas = servicio.obtenerRecetas()
                if (recibidas.isNotEmpty()) {
                    almacen.guardarDelServidor(recibidas)
                    return true
                }
            } catch (error: Exception) {
                // Dejo constancia del motivo y sigo con la dirección siguiente.
                Log.w(ETIQUETA, "No respondió una dirección del servicio: ${error.javaClass.simpleName} ${error.message}")
            }
        }
        return false
    }

    /**
     * Le pido al servicio que busque él mismo y me devuelva solo lo que calza.
     *
     * Si ninguna dirección responde, hago la búsqueda sobre el recetario que
     * tengo cargado, para que el buscador funcione igual sin servidor.
     */
    suspend fun buscar(texto: String): List<Receta> {
        servicios.forEach { servicio ->
            try {
                return servicio.obtenerRecetas(texto.trim())
            } catch (error: Exception) {
                Log.w(ETIQUETA, "No respondió una dirección del servicio: ${error.javaClass.simpleName} ${error.message}")
            }
        }
        return almacen.recetas.filter { it.coincideCon(texto.trim()) }
    }

    /** Busco una receta por su identificador; devuelvo `null` si no existe. */
    fun buscarReceta(recetaId: String?): Receta? =
        almacen.recetas.firstOrNull { it.id == recetaId }

    /** Busco un video por su id de YouTube en todo el recetario. */
    fun buscarVideo(youtubeId: String?): VideoReceta? {
        if (youtubeId.isNullOrBlank()) return null
        almacen.recetas.forEach { receta ->
            receta.video?.let { if (it.youtubeId == youtubeId) return it }
            receta.videoComplementario?.let { if (it.youtubeId == youtubeId) return it }
        }
        return null
    }

    /** Busco a qué receta pertenece un video, para poder dar contexto al reproducirlo. */
    fun buscarRecetaDelVideo(youtubeId: String?): Receta? {
        if (youtubeId.isNullOrBlank()) return null
        return almacen.recetas.firstOrNull { receta ->
            receta.video?.youtubeId == youtubeId || receta.videoComplementario?.youtubeId == youtubeId
        }
    }

    /** Cuento cuántas recetas del catálogo tienen video. */
    fun totalConVideo(): Int = almacen.recetas.count { it.tieneVideo }

    private companion object {
        const val ETIQUETA = "RecetasRepository"
    }
}
