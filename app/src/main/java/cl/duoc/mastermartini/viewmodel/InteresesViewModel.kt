package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.Interest
import cl.duoc.mastermartini.data.repository.InteresesRepository
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Guardo el estado de la selección de intereses: los que se ofrecen y los que van marcados. */
data class EstadoIntereses(
    val disponibles: List<Interest> = emptyList(),
    val seleccionados: Set<String> = emptySet(),
    val guardadoCompleto: Boolean = false,
    val guardando: Boolean = false,
    val errorGuardado: String? = null
) {
    val puedeContinuar: Boolean get() = seleccionados.isNotEmpty() && !guardando && !guardadoCompleto
}

/**
 * Manejo la selección de intereses del onboarding.
 *
 * Pido la lista de intereses al repositorio y guardo la elección a través del
 * repositorio de usuario. La pantalla ya no tiene la lista escrita adentro.
 */
class InteresesViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)
    private val catalogo = InteresesRepository()

    private val estadoMutable = MutableStateFlow(EstadoIntereses(disponibles = catalogo.obtenerIntereses()))
    val estado: StateFlow<EstadoIntereses> = estadoMutable.asStateFlow()

    /** Marco o desmarco un interés. */
    fun seleccionarInteres(id: String) {
        if (estadoMutable.value.guardando) return
        estadoMutable.update { estado ->
            val nuevos = if (id in estado.seleccionados) {
                estado.seleccionados - id
            } else {
                estado.seleccionados + id
            }
            estado.copy(seleccionados = nuevos)
        }
    }

    /** Guardo los intereses elegidos y doy por terminado el paso. */
    fun onContinuar() {
        if (!estadoMutable.value.puedeContinuar) return
        val interesesActuales = estadoMutable.value.seleccionados
        estadoMutable.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            try {
                usuarios.guardarIntereses(interesesActuales)
                estadoMutable.update { it.copy(guardadoCompleto = true, guardando = false) }
            } catch (_: IOException) {
                estadoMutable.update {
                    it.copy(guardando = false, errorGuardado = "No se pudieron guardar los intereses. Intenta nuevamente.")
                }
            }
        }
    }
}
