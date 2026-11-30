package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import cl.duoc.mastermartini.data.model.Curso
import cl.duoc.mastermartini.data.repository.CursosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Guardo el estado de la pantalla de cursos: la lista que hay que mostrar. */
data class EstadoCursos(
    val cursos: List<Curso> = emptyList()
) {
    val totalCursos: Int get() = cursos.size
}

/**
 * Entrego a la pantalla de cursos la lista que me da el repositorio.
 *
 * Antes la pantalla leía la lista de cursos directamente; ahora pasa por aquí.
 */
class CursosViewModel : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoCursos(CursosRepository().obtenerCursos()))
    val estado: StateFlow<EstadoCursos> = estadoMutable.asStateFlow()
}
