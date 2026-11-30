package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.repository.RecetasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Guardo la receta que se está preparando y en qué paso va.
 *
 * @param receta `null` cuando la ruta trae un identificador que no existe.
 */
data class EstadoPreparacion(
    val receta: Receta? = null,
    val pasoActual: Int = 0
) {
    val totalPasos: Int get() = receta?.pasos?.size ?: 0

    /** Devuelvo el paso que toca mostrar ahora. */
    val paso: PasoPreparacion? get() = receta?.pasos?.getOrNull(pasoActual)

    /** Calculo cuánto se ha avanzado, entre 0 y 1, para la barra de progreso. */
    val avance: Float get() = if (totalPasos == 0) 0f else (pasoActual + 1).toFloat() / totalPasos

    val esPrimerPaso: Boolean get() = pasoActual == 0
    val esUltimoPaso: Boolean get() = totalPasos > 0 && pasoActual == totalPasos - 1
}

/**
 * Llevo la cuenta del paso en el que va la preparación.
 *
 * El paso actual vive aquí y no en la pantalla, así se conserva aunque la
 * pantalla se vuelva a componer o el teléfono rote.
 */
class PreparacionViewModel(estadoGuardado: SavedStateHandle) : ViewModel() {

    private val estadoMutable = MutableStateFlow(
        EstadoPreparacion(receta = RecetasRepository().buscarReceta(estadoGuardado["recetaId"]))
    )
    val estado: StateFlow<EstadoPreparacion> = estadoMutable.asStateFlow()

    /** Avanzo al paso siguiente, si queda alguno. */
    fun pasoSiguiente() {
        estadoMutable.update {
            if (it.esUltimoPaso) it else it.copy(pasoActual = it.pasoActual + 1)
        }
    }

    /** Vuelvo al paso anterior, si no estoy en el primero. */
    fun pasoAnterior() {
        estadoMutable.update {
            if (it.esPrimerPaso) it else it.copy(pasoActual = it.pasoActual - 1)
        }
    }
}
