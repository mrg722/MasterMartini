package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import cl.duoc.mastermartini.data.model.Curso
import cl.duoc.mastermartini.data.repository.CursosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guardo el curso que muestra la pantalla de detalle.
 *
 * @param curso `null` cuando la ruta trae un identificador que no existe.
 */
data class EstadoDetalleCurso(val curso: Curso? = null)

/**
 * Busco el curso que pide la ruta y lo dejo listo para la pantalla.
 *
 * Leo el `cursoId` del [SavedStateHandle], que Navigation Compose rellena con
 * los argumentos de la ruta. Así el grafo de navegación no tiene que buscar nada.
 */
class DetalleCursoViewModel(estadoGuardado: SavedStateHandle) : ViewModel() {

    private val estadoMutable = MutableStateFlow(
        EstadoDetalleCurso(CursosRepository().buscarCurso(estadoGuardado["cursoId"]))
    )
    val estado: StateFlow<EstadoDetalleCurso> = estadoMutable.asStateFlow()
}
