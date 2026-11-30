package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.Post
import cl.duoc.mastermartini.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Guardo lo que muestra la pantalla de publicaciones: la lista, si está cargando y el error. */
data class EstadoPublicaciones(
    val publicaciones: List<Post> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
) {
    val total: Int get() = publicaciones.size
}

/**
 * Pido las publicaciones al repositorio y dejo el resultado en un estado que la
 * pantalla observa.
 *
 * Hago la llamada en `viewModelScope`, así que viaja fuera del hilo principal y
 * se cancela sola si la pantalla desaparece.
 */
class PostViewModel(private val repositorio: PostRepository = PostRepository()) : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoPublicaciones())
    val estado: StateFlow<EstadoPublicaciones> = estadoMutable.asStateFlow()

    init {
        cargarPublicaciones()
    }

    /** Traigo las publicaciones desde la API y aviso si la llamada falla. */
    fun cargarPublicaciones() {
        estadoMutable.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val publicaciones = repositorio.getPosts()
                estadoMutable.update { it.copy(publicaciones = publicaciones, cargando = false) }
            } catch (_: IOException) {
                // Sin conexión o el servidor no respondió.
                estadoMutable.update {
                    it.copy(cargando = false, error = "No se pudo conectar. Revisa tu conexión a internet.")
                }
            } catch (_: Exception) {
                // La respuesta llegó, pero no se pudo leer.
                estadoMutable.update {
                    it.copy(cargando = false, error = "No se pudieron cargar las publicaciones. Intenta nuevamente.")
                }
            }
        }
    }
}
