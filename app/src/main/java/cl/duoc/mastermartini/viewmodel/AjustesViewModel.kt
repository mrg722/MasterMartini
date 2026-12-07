package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.model.TamanoTexto
import cl.duoc.mastermartini.data.model.TemaApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Llevo lo que la pantalla de ajustes necesita mostrar: apariencia,
 * notificaciones, perfil, estado de la cuenta y los avisos de cada acción.
 *
 * @param cuentaEliminada me vuelvo `true` una sola vez para que la interfaz
 *   navegue de salida; se limpia con [AjustesViewModel.consumirSalida].
 */
data class EstadoAjustes(
    val tema: TemaApp = TemaApp.SISTEMA,
    val notificacionesActivas: Boolean = true,
    val tamanoTexto: TamanoTexto = TamanoTexto.NORMAL,
    val altoContraste: Boolean = false,
    val perfil: PerfilUsuario = PerfilUsuario(),
    val existeCuenta: Boolean = false,
    val sesionActiva: Boolean = false,
    val procesando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null,
    val sesionCerrada: Boolean = false,
    val cuentaEliminada: Boolean = false
)

/**
 * Manejo la pantalla de ajustes: observo los datos que entrega
 * [UsuarioRepository] y, cuando se cambia algo, le pido a él que lo guarde. No
 * toco el almacenamiento local por mi cuenta.
 */
class AjustesViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)

    private val estadoMutable = MutableStateFlow(EstadoAjustes())
    /** Expongo el estado de solo lectura para que la pantalla lo observe. */
    val estado: StateFlow<EstadoAjustes> = estadoMutable.asStateFlow()

    init {
        // Junto los siete flujos del repositorio y vuelco cada cambio al estado.
        viewModelScope.launch {
            combine(
                usuarios.tema,
                usuarios.notificacionesActivas,
                usuarios.perfil,
                usuarios.existeCuenta,
                usuarios.sesionActiva,
                usuarios.tamanoTexto,
                usuarios.altoContraste
            ) { valores ->
                Datos(
                    tema = valores[0] as TemaApp,
                    notificaciones = valores[1] as Boolean,
                    perfil = valores[2] as PerfilUsuario,
                    existeCuenta = valores[3] as Boolean,
                    sesionActiva = valores[4] as Boolean,
                    tamanoTexto = valores[5] as TamanoTexto,
                    altoContraste = valores[6] as Boolean
                )
            }.collect { datos ->
                estadoMutable.update {
                    it.copy(
                        tema = datos.tema,
                        notificacionesActivas = datos.notificaciones,
                        perfil = datos.perfil,
                        existeCuenta = datos.existeCuenta,
                        sesionActiva = datos.sesionActiva,
                        tamanoTexto = datos.tamanoTexto,
                        altoContraste = datos.altoContraste
                    )
                }
            }
        }
    }

    // Agrupo los valores combinados, porque combine solo entrega uno.
    private data class Datos(
        val tema: TemaApp,
        val notificaciones: Boolean,
        val perfil: PerfilUsuario,
        val existeCuenta: Boolean,
        val sesionActiva: Boolean,
        val tamanoTexto: TamanoTexto,
        val altoContraste: Boolean
    )

    /** Guardo el tamaño de letra elegido. Si ya era ese, no hago nada. */
    fun cambiarTamanoTexto(tamano: TamanoTexto) {
        if (tamano == estadoMutable.value.tamanoTexto) return
        viewModelScope.launch {
            try {
                usuarios.guardarTamanoTexto(tamano)
                estadoMutable.update {
                    it.copy(mensaje = "Tamaño de letra: ${tamano.etiqueta.lowercase()}", error = null)
                }
            } catch (_: IOException) {
                estadoMutable.update {
                    it.copy(error = "No se pudo guardar el tamaño de letra. Intenta nuevamente.")
                }
            }
        }
    }

    /** Activo o desactivo el alto contraste y dejo constancia del cambio. */
    fun alternarAltoContraste() {
        val nuevo = !estadoMutable.value.altoContraste
        viewModelScope.launch {
            try {
                usuarios.guardarAltoContraste(nuevo)
                estadoMutable.update {
                    it.copy(
                        mensaje = if (nuevo) "Alto contraste activado" else "Alto contraste desactivado",
                        error = null
                    )
                }
            } catch (_: IOException) {
                estadoMutable.update {
                    it.copy(error = "No se pudo guardar el contraste. Intenta nuevamente.")
                }
            }
        }
    }

    /** Guardo la apariencia elegida y dejo un mensaje de confirmación. Si ya era esa, no hago nada. */
    fun cambiarTema(tema: TemaApp) {
        if (tema == estadoMutable.value.tema) return
        viewModelScope.launch {
            try {
                usuarios.guardarTema(tema)
                estadoMutable.update { it.copy(mensaje = "Apariencia: ${tema.etiqueta.lowercase()}", error = null) }
            } catch (_: IOException) {
                estadoMutable.update { it.copy(error = "No se pudo guardar la apariencia. Intenta nuevamente.") }
            }
        }
    }

    /** Guardo si las notificaciones quedan activadas y aviso el resultado. */
    fun cambiarNotificaciones(activas: Boolean) {
        viewModelScope.launch {
            try {
                usuarios.guardarNotificaciones(activas)
                estadoMutable.update {
                    it.copy(
                        mensaje = if (activas) "Notificaciones activadas" else "Notificaciones desactivadas",
                        error = null
                    )
                }
            } catch (_: IOException) {
                estadoMutable.update { it.copy(error = "No se pudo guardar la preferencia. Intenta nuevamente.") }
            }
        }
    }

    /** Cierro la sesión conservando la cuenta y marco la bandera para que la pantalla navegue. */
    fun cerrarSesion() {
        if (estadoMutable.value.procesando) return
        estadoMutable.update { it.copy(procesando = true, error = null, mensaje = null) }
        viewModelScope.launch {
            try {
                usuarios.cerrarSesion()
                estadoMutable.update { it.copy(procesando = false, sesionCerrada = true) }
            } catch (_: IOException) {
                estadoMutable.update { it.copy(procesando = false, error = "No se pudo cerrar la sesión. Intenta nuevamente.") }
            }
        }
    }

    /** Pido borrar la cuenta del dispositivo y marco la bandera para que la pantalla navegue. */
    fun eliminarCuenta() {
        if (estadoMutable.value.procesando) return
        estadoMutable.update { it.copy(procesando = true, error = null, mensaje = null) }
        viewModelScope.launch {
            try {
                usuarios.eliminarCuenta()
                estadoMutable.update { it.copy(procesando = false, cuentaEliminada = true) }
            } catch (_: IOException) {
                estadoMutable.update { it.copy(procesando = false, error = "No se pudo eliminar la cuenta. Intenta nuevamente.") }
            }
        }
    }

    /** Limpio las banderas de navegación una vez que la interfaz ya reaccionó. */
    fun consumirSalida() {
        estadoMutable.update { it.copy(sesionCerrada = false, cuentaEliminada = false) }
    }

    /** Borro el mensaje y el error una vez que ya se mostraron. */
    fun consumirMensaje() {
        estadoMutable.update { it.copy(mensaje = null, error = null) }
    }
}
