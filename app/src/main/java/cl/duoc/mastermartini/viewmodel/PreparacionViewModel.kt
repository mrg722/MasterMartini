package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.repository.PreparacionRepository
import cl.duoc.mastermartini.data.repository.RecetasRepository
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guardo la receta que se está preparando, en qué paso va y si el servicio
 * alcanzó a registrar ese avance.
 *
 * @param receta `null` cuando la ruta trae un identificador que no existe.
 * @param avanceGuardado `true` cuando el servicio confirmó el último guardado.
 */
data class EstadoPreparacion(
    val receta: Receta? = null,
    val pasoActual: Int = 0,
    val avanceGuardado: Boolean = false,
    val avisoGuardado: String? = null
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
 * Llevo la cuenta del paso en el que va la preparación y lo mando al servicio.
 *
 * El paso actual vive aquí y no en la pantalla, así se conserva aunque la
 * pantalla se vuelva a componer o el teléfono rote. Además lo guardo en el
 * servicio para que la persona pueda retomar donde quedó.
 */
class PreparacionViewModel(
    aplicacion: Application,
    estadoGuardado: SavedStateHandle
) : AndroidViewModel(aplicacion) {

    private val recetas = RecetasRepository()
    private val preparaciones = PreparacionRepository()
    private val usuarios = UsuarioRepository(aplicacion)

    private val recetaId: String = estadoGuardado["recetaId"] ?: ""

    private val estadoMutable = MutableStateFlow(
        EstadoPreparacion(receta = recetas.buscarReceta(recetaId))
    )
    val estado: StateFlow<EstadoPreparacion> = estadoMutable.asStateFlow()

    init {
        recuperarAvance()
    }

    /** Avanzo al paso siguiente, si queda alguno, y lo registro. */
    fun pasoSiguiente() {
        val actual = estadoMutable.value
        if (actual.esUltimoPaso) return
        estadoMutable.update { it.copy(pasoActual = it.pasoActual + 1) }
        registrarAvance()
    }

    /** Vuelvo al paso anterior, si no estoy en el primero, y lo registro. */
    fun pasoAnterior() {
        val actual = estadoMutable.value
        if (actual.esPrimerPaso) return
        estadoMutable.update { it.copy(pasoActual = it.pasoActual - 1) }
        registrarAvance()
    }

    // Le pregunto al servicio si esta persona ya había avanzado en esta receta.
    private fun recuperarAvance() {
        if (recetaId.isBlank()) return
        viewModelScope.launch {
            val guardado = preparaciones.obtenerAvance(identificarUsuario(), recetaId) ?: return@launch
            val ultimo = estadoMutable.value.totalPasos - 1
            if (ultimo < 0) return@launch
            estadoMutable.update {
                it.copy(
                    pasoActual = guardado.pasoActual.coerceIn(0, ultimo),
                    avanceGuardado = true,
                    avisoGuardado = "Retomaste donde quedaste."
                )
            }
        }
    }

    // Mando al servicio en qué paso va. Si no responde no interrumpo nada.
    private fun registrarAvance() {
        if (recetaId.isBlank()) return
        viewModelScope.launch {
            val actual = estadoMutable.value
            val exito = preparaciones.guardarAvance(
                usuario = identificarUsuario(),
                recetaId = recetaId,
                pasoActual = actual.pasoActual,
                completada = actual.esUltimoPaso
            )
            estadoMutable.update {
                it.copy(
                    avanceGuardado = exito,
                    avisoGuardado = if (exito) {
                        "Avance guardado en el servicio."
                    } else {
                        "No se pudo guardar el avance. Sigue disponible en este teléfono."
                    }
                )
            }
        }
    }

    // Uso el correo del perfil como identificador; el caso solo permite datos ficticios.
    private suspend fun identificarUsuario(): String =
        usuarios.perfil.first().correo.ifBlank { "invitado" }
}
