package cl.duoc.mastermartini.data.repository

import android.util.Log
import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.OrigenRecetas
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.VideoReceta
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.remote.RetrofitInstance

/**
 * Entrego el catálogo de Master Martini y resuelvo las búsquedas sobre él.
 *
 * Soy el único lugar del proyecto que sabe de dónde sale el contenido. Primero
 * se lo pido al servicio; si no responde, uso la copia reducida que viaja
 * dentro de la aplicación. Ni los ViewModels ni las pantallas se enteran de
 * cuál de las dos fuentes se usó.
 */
class RecetasRepository(
    private val servicios: List<ApiService> = RetrofitInstance.servicios,
    private val almacen: AlmacenRecetas = AlmacenRecetas.compartido
) {

    /** Devuelvo el catálogo completo de recetas. */
    fun obtenerRecetas(): List<Receta> = almacen.recetas

    /** Devuelvo las especialidades del catálogo. */
    fun obtenerCategorias(): List<Categoria> = almacen.categorias

    /** Digo de dónde salió el contenido que estoy entregando. */
    fun origen(): OrigenRecetas = almacen.origen

    /**
     * Le pido al servicio el catálogo completo: recetas, especialidades y cursos.
     *
     * Devuelvo `true` cuando logré actualizar. Si la llamada falla no propago el
     * error: me quedo con la copia local, que es lo que le sirve a la persona.
     */
    suspend fun actualizarDesdeServidor(): Boolean {
        servicios.forEach { servicio ->
            try {
                val recetas = servicio.obtenerRecetas()
                if (recetas.isNotEmpty()) {
                    // Las especialidades y los cursos son secundarios: si alguno
                    // falla me quedo con lo que ya tenía en vez de perderlo todo.
                    val categorias = intentar { servicio.obtenerCategorias() }
                    val cursos = intentar { servicio.obtenerCursos() }
                    almacen.guardarDelServidor(recetas, categorias, cursos)
                    return true
                }
            } catch (error: Exception) {
                // Dejo constancia del motivo y sigo con la dirección siguiente.
                anotar(error)
            }
        }
        return false
    }

    /**
     * Le pido al servicio que busque él mismo y me devuelva solo lo que calza.
     *
     * Si ninguna dirección responde, hago la búsqueda sobre el catálogo que
     * tengo cargado, para que el buscador funcione igual sin servidor.
     */
    suspend fun buscar(texto: String): List<Receta> {
        val limpio = texto.trim()
        servicios.forEach { servicio ->
            try {
                return servicio.obtenerRecetas(buscar = limpio)
            } catch (error: Exception) {
                anotar(error)
            }
        }
        return almacen.recetas.filter { it.coincideCon(limpio) }
    }

    /** Pido las recetas de una especialidad; si no hay servicio, filtro localmente. */
    suspend fun porCategoria(codigoCategoria: String): List<Receta> {
        servicios.forEach { servicio ->
            try {
                return servicio.obtenerRecetas(categoria = codigoCategoria)
            } catch (error: Exception) {
                anotar(error)
            }
        }
        return almacen.recetas.filter { it.categoria == codigoCategoria }
    }

    /** Pido solo las recetas aptas para cocina vegetariana. */
    suspend fun vegetarianas(): List<Receta> {
        servicios.forEach { servicio ->
            try {
                return servicio.obtenerVegetarianas()
            } catch (error: Exception) {
                anotar(error)
            }
        }
        return almacen.recetas.filter { it.vegetariana }
    }

    /** Busco una receta por su identificador; devuelvo `null` si no existe. */
    fun buscarReceta(recetaId: String?): Receta? =
        almacen.recetas.firstOrNull { it.id == recetaId }

    /** Busco un video por su id de YouTube en todo el catálogo. */
    fun buscarVideo(youtubeId: String?): VideoReceta? {
        if (youtubeId.isNullOrBlank()) return null
        almacen.recetas.forEach { receta ->
            receta.video?.let { if (it.youtubeId == youtubeId) return it }
            receta.videoComplementario?.let { if (it.youtubeId == youtubeId) return it }
        }
        almacen.cursos.forEach { curso ->
            curso.clases.forEach { clase ->
                clase.video?.let { if (it.youtubeId == youtubeId) return it }
            }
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

    // Ejecuto una llamada secundaria y devuelvo una lista vacía si falla.
    private inline fun <T> intentar(llamada: () -> List<T>): List<T> =
        try {
            llamada()
        } catch (error: Exception) {
            anotar(error)
            emptyList()
        }

    private fun anotar(error: Exception) {
        Log.w(ETIQUETA, "No respondió una dirección del servicio: ${error.javaClass.simpleName} ${error.message}")
    }

    private companion object {
        const val ETIQUETA = "RecetasRepository"
    }
}
