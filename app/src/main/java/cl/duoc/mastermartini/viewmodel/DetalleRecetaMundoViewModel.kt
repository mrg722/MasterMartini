package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.RecetaDelMundo
import cl.duoc.mastermartini.data.repository.RecetasMundoRepository
import cl.duoc.mastermartini.data.repository.TraductorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guardo la receta internacional que se está viendo y su traducción.
 *
 * Mantengo las dos versiones a la vez para poder alternar entre el original y
 * el español sin volver a pedir nada.
 */
data class EstadoRecetaMundo(
    val original: RecetaDelMundo? = null,
    val traducida: RecetaDelMundo? = null,
    val mostrandoTraduccion: Boolean = false,
    val cargando: Boolean = true,
    val traduciendo: Boolean = false,
    val error: String? = null,
    val avisoTraduccion: String? = null
) {
    /** Entrego la versión que corresponde mostrar en este momento. */
    val receta: RecetaDelMundo?
        get() = if (mostrandoTraduccion) traducida ?: original else original

    /** Ya traduje antes, así que alternar es inmediato. */
    val yaTraducida: Boolean get() = traducida != null
}

/**
 * Busco la ficha completa de una receta internacional y la traduzco al español
 * cuando me lo piden.
 *
 * El identificador de la receta lo leo del [SavedStateHandle], que Navigation
 * Compose rellena con el argumento de la ruta.
 */
class DetalleRecetaMundoViewModel(estadoGuardado: SavedStateHandle) : ViewModel() {

    private val recetas = RecetasMundoRepository()
    private val traductor = TraductorRepository()

    private val recetaId: String = estadoGuardado["recetaMundoId"] ?: ""

    private val estadoMutable = MutableStateFlow(EstadoRecetaMundo())
    val estado: StateFlow<EstadoRecetaMundo> = estadoMutable.asStateFlow()

    init {
        cargar()
    }

    /** Pido la ficha completa al recetario internacional. */
    fun cargar() {
        estadoMutable.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val encontrada = recetas.buscarPorId(recetaId)
                estadoMutable.update {
                    it.copy(
                        cargando = false,
                        original = encontrada,
                        error = if (encontrada == null) "No se encontró esta receta." else null
                    )
                }
            } catch (_: Exception) {
                estadoMutable.update {
                    it.copy(cargando = false, error = "No se pudo conectar con el recetario.")
                }
            }
        }
    }

    /**
     * Alterno entre el original en inglés y la versión en español.
     *
     * La primera vez pido la traducción; después solo cambio lo que muestro.
     */
    fun alternarTraduccion() {
        val actual = estadoMutable.value
        val original = actual.original ?: return

        if (actual.mostrandoTraduccion) {
            estadoMutable.update { it.copy(mostrandoTraduccion = false, avisoTraduccion = null) }
            return
        }
        if (actual.yaTraducida) {
            estadoMutable.update { it.copy(mostrandoTraduccion = true) }
            return
        }

        estadoMutable.update { it.copy(traduciendo = true, avisoTraduccion = null) }
        viewModelScope.launch {
            val titulo = traductor.aEspanol(original.titulo)
            val instrucciones = traductor.aEspanol(original.instrucciones)
            // Mando los ingredientes juntos, separados por punto y coma, para
            // gastar una sola llamada en vez de una por ingrediente.
            val ingredientes = if (original.ingredientes.isEmpty()) {
                emptyList()
            } else {
                traductor.aEspanol(original.ingredientes.joinToString("; "))
                    ?.split(";")
                    ?.map { it.trim() }
                    ?.filter { it.isNotBlank() }
                    ?: original.ingredientes
            }

            if (titulo == null && instrucciones == null) {
                estadoMutable.update {
                    it.copy(
                        traduciendo = false,
                        avisoTraduccion = "No se pudo traducir ahora. Se muestra el texto original."
                    )
                }
                return@launch
            }

            val traducida = original.copy(
                titulo = titulo ?: original.titulo,
                instrucciones = instrucciones ?: original.instrucciones,
                ingredientes = ingredientes
            )
            estadoMutable.update {
                it.copy(
                    traduciendo = false,
                    traducida = traducida,
                    mostrandoTraduccion = true,
                    avisoTraduccion = if (instrucciones == null) {
                        "Solo se pudo traducir una parte del texto."
                    } else {
                        null
                    }
                )
            }
        }
    }
}
