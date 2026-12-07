package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.FichaVideo
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.repository.RecetasRepository
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import cl.duoc.mastermartini.data.repository.VideosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Guardo el estado de la ficha de una receta: la receta y si está en favoritas.
 *
 * @param receta `null` cuando la ruta trae un identificador que no existe.
 */
data class EstadoDetalleReceta(
    val receta: Receta? = null,
    val esFavorita: Boolean = false,
    val fichaVideo: FichaVideo? = null,
    val confirmandoVideo: Boolean = false,
    val error: String? = null
) {
    /** Digo si YouTube confirmó que el video sigue publicado. */
    val videoConfirmado: Boolean get() = fichaVideo != null
}

/**
 * Preparo la ficha de una receta: la busco por el id de la ruta y sigo si está
 * marcada como favorita.
 *
 * También soy quien agrega o quita la favorita, para que la pantalla y el grafo
 * de navegación no toquen el almacenamiento.
 */
class DetalleRecetaViewModel(
    aplicacion: Application,
    estadoGuardado: SavedStateHandle
) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)
    private val videos = VideosRepository()
    private val recetaId: String? = estadoGuardado["recetaId"]

    private val estadoMutable = MutableStateFlow(
        EstadoDetalleReceta(receta = RecetasRepository().buscarReceta(recetaId))
    )
    val estado: StateFlow<EstadoDetalleReceta> = estadoMutable.asStateFlow()

    init {
        confirmarVideo()
        // Me quedo escuchando las favoritas para que el corazón refleje siempre lo guardado.
        viewModelScope.launch {
            usuarios.favoritas.collect { favoritas ->
                estadoMutable.update { it.copy(esFavorita = recetaId != null && recetaId in favoritas) }
            }
        }
    }

    /**
     * Le pregunto a YouTube si el video de esta receta sigue publicado y con
     * qué nombre. Es la única consulta que hago a un servicio de terceros.
     *
     * Si no responde no pasa nada: la ficha sigue mostrando lo que ya tenía.
     */
    private fun confirmarVideo() {
        val id = estadoMutable.value.receta?.video?.youtubeId ?: return
        estadoMutable.update { it.copy(confirmandoVideo = true) }
        viewModelScope.launch {
            val ficha = videos.confirmar(id)
            estadoMutable.update { it.copy(confirmandoVideo = false, fichaVideo = ficha) }
        }
    }

    /** Guardo o quito esta receta de favoritas. */
    fun alternarFavorita() {
        val id = recetaId ?: return
        viewModelScope.launch {
            try {
                usuarios.alternarFavorita(id)
            } catch (_: IOException) {
                estadoMutable.update { it.copy(error = "No se pudo guardar la receta en favoritas.") }
            }
        }
    }
}
