package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.TemaApp
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guardo el estado que vale para toda la aplicación: la apariencia elegida y si
 * hay una sesión abierta.
 */
data class EstadoApp(
    val tema: TemaApp = TemaApp.SISTEMA,
    val sesionActiva: Boolean = false,
    val registroCompleto: Boolean = false
) {
    /** Digo si la persona puede entrar directo al catálogo sin volver a registrarse. */
    val puedeEntrarDirecto: Boolean get() = sesionActiva && registroCompleto
}

/**
 * Sostengo el estado que comparten la actividad y el grafo de navegación.
 *
 * Existo para que ni `MainActivity` ni `MartiniNavGraph` tengan que tocar el
 * almacenamiento: ellos me preguntan a mí y yo le pregunto al repositorio.
 */
class AppViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)

    private val estadoMutable = MutableStateFlow(EstadoApp())
    val estado: StateFlow<EstadoApp> = estadoMutable.asStateFlow()

    init {
        // Me quedo escuchando los tres datos a la vez y actualizo el estado cuando cambie cualquiera.
        viewModelScope.launch {
            combine(
                usuarios.tema,
                usuarios.sesionActiva,
                usuarios.registroCompleto
            ) { tema, sesion, registro -> EstadoApp(tema, sesion, registro) }
                .collect { nuevo -> estadoMutable.update { nuevo } }
        }
    }

    /** Abro la sesión guardada cuando la persona elige "Inicia sesión". */
    fun iniciarSesion() {
        viewModelScope.launch { usuarios.iniciarSesion() }
    }
}
