package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import cl.duoc.mastermartini.data.validation.ValidadorRegistro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Llevo todo lo que la pantalla de registro necesita mostrar: lo escrito en cada
 * campo, los errores, si las contraseñas se ven, y cómo va el guardado.
 */
data class EstadoRegistro(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmacion: String = "",
    val terminosAceptados: Boolean = false,
    val contrasenaVisible: Boolean = false,
    val confirmacionVisible: Boolean = false,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorContrasena: String? = null,
    val errorConfirmacion: String? = null,
    val errorTerminos: String? = null,
    val registroExitoso: Boolean = false,
    val guardando: Boolean = false,
    val errorGuardado: String? = null
)

/**
 * Manejo el formulario de registro: valido lo que se escribe y, al confirmar,
 * creo la cuenta a través de [UsuarioRepository]. No toco el almacenamiento local
 * por mi cuenta.
 */
class RegistroViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)

    private val estadoMutable = MutableStateFlow(EstadoRegistro())
    /** Expongo el estado del formulario de solo lectura para que la pantalla lo observe. */
    val estado: StateFlow<EstadoRegistro> = estadoMutable.asStateFlow()

    /** Anoto el nombre escrito y lo valido al tiro. Me quedo quieto mientras estoy guardando. */
    fun cambiarNombre(valor: String) {
        if (estadoMutable.value.guardando) return
        estadoMutable.update { it.copy(nombre = valor, errorNombre = ValidadorRegistro.validarNombre(valor)) }
    }

    /** Anoto el correo escrito y lo valido al tiro. Me quedo quieto mientras estoy guardando. */
    fun cambiarCorreo(valor: String) {
        if (estadoMutable.value.guardando) return
        estadoMutable.update { it.copy(correo = valor, errorCorreo = ValidadorRegistro.validarCorreo(valor)) }
    }

    /**
     * Anoto la contraseña y la valido; además reviso de nuevo la confirmación,
     * pero solo si ya había algo escrito en ella.
     */
    fun cambiarContrasena(valor: String) {
        if (estadoMutable.value.guardando) return
        estadoMutable.update {
            it.copy(
                contrasena = valor,
                errorContrasena = ValidadorRegistro.validarContrasena(valor),
                errorConfirmacion = if (it.confirmacion.isNotEmpty()) {
                    ValidadorRegistro.validarConfirmacion(valor, it.confirmacion)
                } else {
                    it.errorConfirmacion
                }
            )
        }
    }

    /** Anoto la confirmación y reviso que calce con la contraseña. */
    fun cambiarConfirmacion(valor: String) {
        if (estadoMutable.value.guardando) return
        estadoMutable.update {
            it.copy(
                confirmacion = valor,
                errorConfirmacion = ValidadorRegistro.validarConfirmacion(it.contrasena, valor)
            )
        }
    }

    /** Anoto si se aceptaron los términos y actualizo ese error. */
    fun cambiarTerminos(aceptado: Boolean) {
        if (estadoMutable.value.guardando) return
        estadoMutable.update { it.copy(terminosAceptados = aceptado, errorTerminos = ValidadorRegistro.validarTerminos(aceptado)) }
    }

    /** Muestro u oculto la contraseña. */
    fun cambiarVisibilidadContrasena() {
        estadoMutable.update { it.copy(contrasenaVisible = !it.contrasenaVisible) }
    }

    /** Muestro u oculto la confirmación de la contraseña. */
    fun cambiarVisibilidadConfirmacion() {
        estadoMutable.update { it.copy(confirmacionVisible = !it.confirmacionVisible) }
    }

    /** Valido los cinco campos juntos, dejo los errores en el estado y devuelvo si quedó válido. */
    fun validarFormularioCompleto(): Boolean {
        val actual = estadoMutable.value
        val resultado = ValidadorRegistro.validarFormulario(
            actual.nombre, actual.correo, actual.contrasena, actual.confirmacion, actual.terminosAceptados
        )
        estadoMutable.update {
            it.copy(
                errorNombre = resultado.errorNombre,
                errorCorreo = resultado.errorCorreo,
                errorContrasena = resultado.errorContrasena,
                errorConfirmacion = resultado.errorConfirmacion,
                errorTerminos = resultado.errorTerminos
            )
        }
        return resultado.esValido
    }

    /**
     * Valido todo y le pido al repositorio que cree la cuenta. Si resulta, marco
     * el registro como exitoso y limpio las contraseñas; si falla, dejo el aviso
     * de error.
     */
    fun crearCuenta() {
        if (estadoMutable.value.guardando || estadoMutable.value.registroExitoso) return
        estadoMutable.update { it.copy(errorGuardado = null) }
        if (!validarFormularioCompleto()) return
        val estadoActual = estadoMutable.value
        estadoMutable.update { it.copy(guardando = true) }
        viewModelScope.launch {
            try {
                usuarios.crearCuenta(estadoActual.nombre.trim(), estadoActual.correo.trim())
                estadoMutable.update { it.copy(registroExitoso = true, guardando = false, contrasena = "", confirmacion = "") }
            } catch (_: IOException) {
                estadoMutable.update { it.copy(guardando = false, errorGuardado = "No se pudo guardar la cuenta. Intenta nuevamente.") }
            }
        }
    }
}
