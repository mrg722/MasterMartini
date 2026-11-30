package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.repository.InteresesRepository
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
    val favoritas: Set<String> = emptySet(),
    val nombresDeIntereses: Map<String, String> = emptyMap()
) {
    val totalFavoritas: Int get() = favoritas.size
    val totalIntereses: Int get() = intereses.size

    /**
     * Armo el texto de los intereses con sus nombres de verdad, por ejemplo
     * "Cocina fácil · Recetas rápidas". Si alguno no está en el catálogo, muestro
     * su identificador legible en vez de dejar un hueco.
     */
    val interesesLegibles: String
        get() = intereses
            .map { id -> nombresDeIntereses[id] ?: id.replace('_', ' ').replaceFirstChar(Char::uppercase) }
            .sorted()
            .joinToString(" · ")
}

/**
 * Reúno lo que muestra la pantalla de perfil.
 *
 * Antes esta pantalla leía DataStore por su cuenta. Ahora me pregunta a mí, y
 * yo le pregunto al repositorio de usuario.
 */
class PerfilViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)
    private val catalogoDeIntereses = InteresesRepository()

    // Dejo preparado el diccionario de identificador a nombre para mostrarlos bien escritos.
    private val nombresDeIntereses =
        catalogoDeIntereses.obtenerIntereses().associate { it.id to it.titulo }

    private val estadoMutable = MutableStateFlow(EstadoResumenPerfil(nombresDeIntereses = nombresDeIntereses))
    val estado: StateFlow<EstadoResumenPerfil> = estadoMutable.asStateFlow()

    init {
        // Escucho los tres flujos juntos para que el resumen se mantenga al día.
        viewModelScope.launch {
            combine(
                usuarios.perfil,
                usuarios.interesesElegidos,
                usuarios.favoritas
            ) { perfil, intereses, favoritas ->
                EstadoResumenPerfil(perfil, intereses, favoritas, nombresDeIntereses)
            }
                .collect { nuevo -> estadoMutable.update { nuevo } }
        }
    }
}
