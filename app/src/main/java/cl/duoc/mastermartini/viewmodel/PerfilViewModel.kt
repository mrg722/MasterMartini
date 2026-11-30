package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guardo lo que muestra la pantalla de perfil: los datos de la cuenta y el
 * resumen de actividad que va arriba.
 */
data class EstadoResumenPerfil(
    val perfil: PerfilUsuario = PerfilUsuario(),
    val intereses: Set<String> = emptySet(),
    val favoritas: Set<String> = emptySet()
) {
    val totalFavoritas: Int get() = favoritas.size
    val totalIntereses: Int get() = intereses.size

    /** Armo el texto de los intereses listo para mostrar: "Cocina facil · Recetas rapidas". */
    val interesesLegibles: String
        get() = intereses.sorted().joinToString(" · ") { interes ->
            interes.replace('_', ' ').replaceFirstChar(Char::uppercase)
        }
}

/**
 * Reúno lo que muestra la pantalla de perfil.
 *
 * Antes esta pantalla leía DataStore por su cuenta. Ahora me pregunta a mí, y
 * yo le pregunto al repositorio de usuario.
 */
class PerfilViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)

    private val estadoMutable = MutableStateFlow(EstadoResumenPerfil())
    val estado: StateFlow<EstadoResumenPerfil> = estadoMutable.asStateFlow()

    init {
        // Escucho los tres flujos juntos para que el resumen se mantenga al día.
        viewModelScope.launch {
            combine(
                usuarios.perfil,
                usuarios.interesesElegidos,
                usuarios.favoritas
            ) { perfil, intereses, favoritas -> EstadoResumenPerfil(perfil, intereses, favoritas) }
                .collect { nuevo -> estadoMutable.update { nuevo } }
        }
    }
}
