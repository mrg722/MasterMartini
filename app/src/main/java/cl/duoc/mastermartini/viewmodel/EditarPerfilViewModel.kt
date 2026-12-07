package cl.duoc.mastermartini.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.repository.FotoPerfilRepository
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import cl.duoc.mastermartini.data.validation.ErroresPerfil
import cl.duoc.mastermartini.data.validation.ValidadorPerfil
import cl.duoc.mastermartini.data.validation.ValidadorRegistro
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Guardo el estado del formulario de edición: los datos, los errores y en qué va la operación. */
data class EstadoEditarPerfil(
    val perfil: PerfilUsuario = PerfilUsuario(),
    val errores: ErroresPerfil = ErroresPerfil(),
    val cargando: Boolean = true,
    val cargaCompleta: Boolean = false,
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val fotoUri: String? = null,
    val errorOperacion: String? = null
)

/**
 * Coordino la edición del perfil: valido cada campo mientras se escribe y
 * guardo los cambios cuando se confirman.
 *
 * De los archivos de la foto no me encargo yo: eso se lo pido a
 * [FotoPerfilRepository]. Aquí solo coordino y guardo el resultado.
 */
class EditarPerfilViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val usuarios = UsuarioRepository(aplicacion)
    private val fotos = FotoPerfilRepository(aplicacion)

    private val estadoMutable = MutableStateFlow(EstadoEditarPerfil())
    val estado: StateFlow<EstadoEditarPerfil> = estadoMutable.asStateFlow()

    init {
        cargarPerfil()
    }

    /** Traigo el perfil guardado para rellenar el formulario. */
    fun cargarPerfil() {
        estadoMutable.update { it.copy(cargando = true, errorOperacion = null) }
        viewModelScope.launch {
            try {
                val perfil = usuarios.perfil.first()
                estadoMutable.value = EstadoEditarPerfil(
                    perfil = perfil,
                    fotoUri = perfil.fotoUri,
                    cargando = false,
                    cargaCompleta = true
                )
            } catch (_: IOException) {
                estadoMutable.update {
                    it.copy(cargando = false, errorOperacion = "No se pudo cargar el perfil. Intenta nuevamente.")
                }
            }
        }
    }

    fun cambiarNombre(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(nombre = valor),
                errores = it.errores.copy(nombre = ValidadorRegistro.validarNombre(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    fun cambiarCorreo(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(correo = valor),
                errores = it.errores.copy(correo = ValidadorRegistro.validarCorreo(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    fun cambiarTelefono(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(telefono = valor),
                errores = it.errores.copy(telefono = ValidadorPerfil.validarTelefono(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    fun cambiarDireccion(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(direccion = valor),
                errores = it.errores.copy(direccion = ValidadorPerfil.validarDireccion(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    fun cambiarRut(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(rutEmpresa = valor),
                errores = it.errores.copy(rutEmpresa = ValidadorPerfil.validarRut(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    /** Guardo el rubro elegido en la lista. */
    fun cambiarTipoNegocio(clave: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(tipoNegocio = clave),
                errores = it.errores.copy(tipoNegocio = ValidadorPerfil.validarTipoNegocio(clave)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    /** Guardo el tamaño de negocio elegido en la lista. */
    fun cambiarTamanoNegocio(clave: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(tamanoNegocio = clave),
                errores = it.errores.copy(tamanoNegocio = ValidadorPerfil.validarTamanoNegocio(clave)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    fun cambiarFecha(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(fechaNacimiento = valor),
                errores = it.errores.copy(fechaNacimiento = ValidadorPerfil.validarFecha(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    fun cambiarPreferencias(valor: String) {
        if (!puedeEditar()) return
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(preferenciasAlimentarias = valor),
                errores = it.errores.copy(preferenciasAlimentarias = ValidadorPerfil.validarPreferencias(valor)),
                guardado = false,
                errorOperacion = null
            )
        }
    }

    /** Me guardo el archivo que está esperando la foto mientras la cámara está abierta. */
    private var capturaEnCurso: FotoPerfilRepository.DestinoFoto? = null

    /**
     * Pido al repositorio un archivo donde la cámara pueda dejar la foto y
     * devuelvo la [Uri] que la pantalla necesita para lanzarla. Devuelvo `null`
     * e informo el error si no se pudo preparar.
     */
    fun prepararCaptura(): Uri? {
        val destino = fotos.prepararDestinoDeCaptura()
        if (destino == null) {
            informarError("No se pudo preparar la cámara.")
            return null
        }
        capturaEnCurso = destino
        return destino.uri
    }

    /**
     * Cierro la captura: si la foto se tomó la dejo como foto de perfil, y si se
     * canceló borro el archivo que había preparado.
     */
    fun confirmarCaptura(capturada: Boolean) {
        val destino = capturaEnCurso
        capturaEnCurso = null
        if (capturada && destino != null) {
            actualizarFoto(destino.uri.toString())
        } else {
            fotos.descartar(destino?.archivo)
        }
    }

    /** Le pido al repositorio que copie la imagen de la galería y me quedo con esa copia. */
    fun guardarFotoSeleccionada(uri: Uri) {
        if (!puedeEditar()) return
        viewModelScope.launch {
            try {
                actualizarFoto(fotos.copiarDesdeGaleria(uri).toString())
            } catch (_: IOException) {
                informarError("No se pudo usar la foto seleccionada. Intenta nuevamente.")
            }
        }
    }

    /** Muestro un error que viene de la pantalla, por ejemplo un permiso denegado. */
    fun informarError(mensaje: String) {
        estadoMutable.update { it.copy(errorOperacion = mensaje) }
    }

    /** Valido todo el formulario y, si está correcto, guardo los cambios. */
    fun guardarPerfil() {
        if (!puedeEditar()) return
        val perfil = estadoMutable.value.perfil
        val errores = ValidadorPerfil.validar(perfil)
        estadoMutable.update { it.copy(errores = errores, guardado = false, errorOperacion = null) }
        if (!errores.esValido) return
        estadoMutable.update { it.copy(guardando = true) }
        viewModelScope.launch {
            try {
                usuarios.guardarPerfil(perfil)
                estadoMutable.update { it.copy(guardando = false, guardado = true) }
            } catch (_: IOException) {
                estadoMutable.update {
                    it.copy(guardando = false, errorOperacion = "No se pudieron guardar los cambios. Intenta nuevamente.")
                }
            }
        }
    }

    private fun actualizarFoto(uri: String) {
        estadoMutable.update {
            it.copy(
                perfil = it.perfil.copy(fotoUri = uri),
                fotoUri = uri,
                guardado = false,
                errorOperacion = null
            )
        }
    }

    private fun puedeEditar() = estadoMutable.value.cargaCompleta && !estadoMutable.value.guardando
}
