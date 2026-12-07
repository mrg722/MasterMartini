package cl.duoc.mastermartini.data.repository

import android.content.Context
import cl.duoc.mastermartini.data.local.PreferenciasUsuario
import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.model.TamanoTexto
import cl.duoc.mastermartini.data.model.TemaApp
import kotlinx.coroutines.flow.Flow

/**
 * Soy el intermediario entre los ViewModels y el almacenamiento local.
 *
 * Expongo la cuenta, el perfil, los intereses, las favoritas y los ajustes como
 * flujos, y escondo que por debajo todo eso vive en DataStore. Los ViewModels
 * me hablan a mí y nunca a [PreferenciasUsuario].
 */
class UsuarioRepository(contexto: Context) {

    private val preferencias = PreferenciasUsuario(contexto.applicationContext)

    // --- Cuenta y sesión ---

    val nombreUsuario: Flow<String> = preferencias.nombreUsuario
    val existeCuenta: Flow<Boolean> = preferencias.existeCuenta
    val sesionActiva: Flow<Boolean> = preferencias.sesionActiva
    val registroCompleto: Flow<Boolean> = preferencias.registroCompleto

    /** Guardo una cuenta nueva y dejo la sesión abierta. */
    suspend fun crearCuenta(nombre: String, correo: String) = preferencias.guardarCuenta(nombre, correo)

    /** Marco la sesión como iniciada sin tocar el resto de los datos. */
    suspend fun iniciarSesion() = preferencias.iniciarSesion()

    /** Cierro la sesión conservando la cuenta, los intereses y los ajustes. */
    suspend fun cerrarSesion() = preferencias.cerrarSesion()

    /** Elimino por completo la cuenta guardada en el dispositivo. */
    suspend fun eliminarCuenta() = preferencias.eliminarCuenta()

    // --- Perfil ---

    val perfil: Flow<PerfilUsuario> = preferencias.perfilUsuario

    /** Guardo los datos del perfil editado. */
    suspend fun guardarPerfil(perfil: PerfilUsuario) = preferencias.guardarPerfil(perfil)

    // --- Intereses elegidos ---

    val interesesElegidos: Flow<Set<String>> = preferencias.interesesUsuario

    /** Guardo los intereses y doy por terminado el onboarding. */
    suspend fun guardarIntereses(intereses: Set<String>) = preferencias.guardarIntereses(intereses)

    // --- Recetas favoritas ---

    val favoritas: Flow<Set<String>> = preferencias.recetasFavoritas

    /** Agrego o quito una receta de favoritas. */
    suspend fun alternarFavorita(recetaId: String) = preferencias.alternarFavorita(recetaId)

    // --- Ajustes de la aplicación ---

    val tema: Flow<TemaApp> = preferencias.temaApp
    val notificacionesActivas: Flow<Boolean> = preferencias.notificacionesActivas

    /** Guardo la apariencia elegida en Ajustes. */
    suspend fun guardarTema(tema: TemaApp) = preferencias.guardarTema(tema)

    /** Guardo si la persona quiere recibir avisos. */
    suspend fun guardarNotificaciones(activas: Boolean) = preferencias.guardarNotificaciones(activas)

    // --- Accesibilidad ---

    val tamanoTexto: Flow<TamanoTexto> = preferencias.tamanoTexto
    val altoContraste: Flow<Boolean> = preferencias.altoContraste

    /** Guardo el tamaño de letra elegido. */
    suspend fun guardarTamanoTexto(tamano: TamanoTexto) = preferencias.guardarTamanoTexto(tamano)

    /** Guardo si queda activado el alto contraste. */
    suspend fun guardarAltoContraste(activo: Boolean) = preferencias.guardarAltoContraste(activo)
}
