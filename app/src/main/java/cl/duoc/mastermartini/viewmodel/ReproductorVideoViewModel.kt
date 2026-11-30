package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import cl.duoc.mastermartini.data.model.VideoReceta
import cl.duoc.mastermartini.data.repository.RecetasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guardo el video que hay que reproducir y de qué receta viene.
 *
 * @param video `null` cuando la ruta trae un identificador que no existe.
 * @param tituloReceta nombre de la receta a la que pertenece el video, para dar contexto.
 */
data class EstadoReproductor(
    val video: VideoReceta? = null,
    val tituloReceta: String? = null
)

/**
 * Resuelvo qué video hay que reproducir y a qué receta pertenece.
 *
 * Esa búsqueda la hacía antes el grafo de navegación; ahora la hago yo pidiendo
 * los datos al repositorio.
 */
class ReproductorVideoViewModel(estadoGuardado: SavedStateHandle) : ViewModel() {

    private val recetas = RecetasRepository()

    private val estadoMutable = MutableStateFlow(
        estadoGuardado.get<String>("videoId").let { videoId ->
            EstadoReproductor(
                video = recetas.buscarVideo(videoId),
                tituloReceta = recetas.buscarRecetaDelVideo(videoId)?.titulo
            )
        }
    )
    val estado: StateFlow<EstadoReproductor> = estadoMutable.asStateFlow()
}
