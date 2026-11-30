package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.repository.RecetasRepository
import cl.duoc.mastermartini.data.repository.UsuarioRepository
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
    val error: String? = null
)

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
    private val recetaId: String? = estadoGuardado["recetaId"]

    private val estadoMutable = MutableStateFlow(
        EstadoDetalleReceta(receta = RecetasRepository().buscarReceta(recetaId))
    )
    val estado: StateFlow<EstadoDetalleReceta> = estadoMutable.asStateFlow()

    init {
        // Me quedo escuchando las favoritas para que el corazón refleje siempre lo guardado.
        viewModelScope.launch {
            usuarios.favoritas.collect { favoritas ->
                estadoMutable.update { it.copy(esFavorita = recetaId != null && recetaId in favoritas) }
            }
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
