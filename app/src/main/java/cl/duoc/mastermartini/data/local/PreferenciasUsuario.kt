package cl.duoc.mastermartini.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.model.TamanoTexto
import cl.duoc.mastermartini.data.model.TemaApp

private val Context.almacen by preferencesDataStore(name = "master_martini_prefs")

/**
 * Soy la fuente de datos local de la app (Preferences DataStore). Guardo los
 * datos de la cuenta y el perfil, los intereses del onboarding, las recetas
 * favoritas y los ajustes (apariencia y notificaciones).
 *
 * Expongo todo como [Flow] para que los cambios se propaguen solos. Solo los
 * repositorios me conocen: los ViewModels no hablan conmigo directamente.
 */
class PreferenciasUsuario(private val contexto: Context) {

    // Nombres con que identifico cada dato dentro del DataStore.
    private object Claves {
        val NOMBRE = stringPreferencesKey("nombre_completo")
        val CORREO = stringPreferencesKey("correo")
        val INTERESES = stringSetPreferencesKey("intereses")
        val ONBOARDING_COMPLETO = booleanPreferencesKey("onboarding_completo")
        val FECHA_NACIMIENTO = stringPreferencesKey("fecha_nacimiento")
        val PREFERENCIAS_ALIMENTARIAS = stringPreferencesKey("preferencias_alimentarias")
        // Datos del negocio, que el caso pide para segmentar a los clientes.
        val TELEFONO = stringPreferencesKey("telefono")
        val DIRECCION = stringPreferencesKey("direccion")
        val RUT_EMPRESA = stringPreferencesKey("rut_empresa")
        val TIPO_NEGOCIO = stringPreferencesKey("tipo_negocio")
        val TAMANO_NEGOCIO = stringPreferencesKey("tamano_negocio")
        val FOTO_PERFIL = stringPreferencesKey("foto_perfil")
        val TEMA = stringPreferencesKey("tema_app")
        val NOTIFICACIONES = booleanPreferencesKey("notificaciones_activas")
        // Accesibilidad: el caso pide pensar en personas con dificultades visuales.
        val TAMANO_TEXTO = stringPreferencesKey("tamano_texto")
        val ALTO_CONTRASTE = booleanPreferencesKey("alto_contraste")
        val SESION_ACTIVA = booleanPreferencesKey("sesion_activa")
        val FAVORITAS = stringSetPreferencesKey("recetas_favoritas")
    }

    // Cuenta y sesión: datos locales de demostración, sin backend detrás. Si no
    // hay nada guardado, entrego texto vacío.
    val nombreUsuario: Flow<String> = contexto.almacen.data.map { it[Claves.NOMBRE] ?: "" }
    val correoUsuario: Flow<String> = contexto.almacen.data.map { it[Claves.CORREO] ?: "" }
    // Intereses elegidos en el onboarding y si ese paso ya quedó terminado.
    val interesesUsuario: Flow<Set<String>> = contexto.almacen.data.map { it[Claves.INTERESES] ?: emptySet() }
    val registroCompleto: Flow<Boolean> = contexto.almacen.data.map { it[Claves.ONBOARDING_COMPLETO] ?: false }

    /** Entrego `true` mientras la persona no cierre sesión. Al cerrarla, la cuenta se conserva. */
    val sesionActiva: Flow<Boolean> = contexto.almacen.data.map { it[Claves.SESION_ACTIVA] ?: false }

    /** Entrego `true` cuando hay un nombre o un correo guardado, o sea, cuando existe cuenta en el dispositivo. */
    val existeCuenta: Flow<Boolean> = contexto.almacen.data.map { preferencias ->
        !preferencias[Claves.CORREO].isNullOrBlank() || !preferencias[Claves.NOMBRE].isNullOrBlank()
    }

    // Ajustes de la app. Si nunca se tocaron, uso tema según el sistema y
    // notificaciones encendidas.
    val temaApp: Flow<TemaApp> = contexto.almacen.data.map { TemaApp.desdeClave(it[Claves.TEMA]) }

    val notificacionesActivas: Flow<Boolean> = contexto.almacen.data.map { it[Claves.NOTIFICACIONES] ?: true }

    // Accesibilidad. Si nunca se tocaron, uso el tamaño normal y sin alto contraste.
    val tamanoTexto: Flow<TamanoTexto> = contexto.almacen.data.map { TamanoTexto.desdeClave(it[Claves.TAMANO_TEXTO]) }

    val altoContraste: Flow<Boolean> = contexto.almacen.data.map { it[Claves.ALTO_CONTRASTE] ?: false }

    // Favoritas: entrego los identificadores de las recetas marcadas.
    val recetasFavoritas: Flow<Set<String>> = contexto.almacen.data.map { it[Claves.FAVORITAS] ?: emptySet() }

    /** Armo el perfil completo juntando los campos guardados y rellenando los que falten. */
    val perfilUsuario: Flow<PerfilUsuario> = contexto.almacen.data.map { preferencias ->
        PerfilUsuario(
            nombre = preferencias[Claves.NOMBRE].orEmpty(),
            correo = preferencias[Claves.CORREO].orEmpty(),
            telefono = preferencias[Claves.TELEFONO].orEmpty(),
            direccion = preferencias[Claves.DIRECCION].orEmpty(),
            rutEmpresa = preferencias[Claves.RUT_EMPRESA].orEmpty(),
            tipoNegocio = preferencias[Claves.TIPO_NEGOCIO].orEmpty(),
            tamanoNegocio = preferencias[Claves.TAMANO_NEGOCIO].orEmpty(),
            fechaNacimiento = preferencias[Claves.FECHA_NACIMIENTO].orEmpty(),
            preferenciasAlimentarias = preferencias[Claves.PREFERENCIAS_ALIMENTARIAS] ?: "Sin restricciones",
            fotoUri = preferencias[Claves.FOTO_PERFIL]
        )
    }

    /** Guardo los campos del perfil sin espacios de más; la foto solo si viene. */
    suspend fun guardarPerfil(perfil: PerfilUsuario) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.NOMBRE] = perfil.nombre.trim()
            preferencias[Claves.CORREO] = perfil.correo.trim()
            preferencias[Claves.TELEFONO] = perfil.telefono.trim()
            preferencias[Claves.DIRECCION] = perfil.direccion.trim()
            preferencias[Claves.RUT_EMPRESA] = perfil.rutEmpresa.trim()
            preferencias[Claves.TIPO_NEGOCIO] = perfil.tipoNegocio.trim()
            preferencias[Claves.TAMANO_NEGOCIO] = perfil.tamanoNegocio.trim()
            preferencias[Claves.FECHA_NACIMIENTO] = perfil.fechaNacimiento.trim()
            preferencias[Claves.PREFERENCIAS_ALIMENTARIAS] = perfil.preferenciasAlimentarias.trim()
            perfil.fotoUri?.let { preferencias[Claves.FOTO_PERFIL] = it }
        }
    }

    /** Guardo la cuenta recién creada y dejo la sesión iniciada al tiro. */
    suspend fun guardarCuenta(nombre: String, correo: String) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.NOMBRE] = nombre
            preferencias[Claves.CORREO] = correo
            preferencias[Claves.SESION_ACTIVA] = true
        }
    }

    /** Guardo los intereses y con eso doy el onboarding por terminado y la sesión por iniciada. */
    suspend fun guardarIntereses(intereses: Set<String>) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.INTERESES] = intereses
            preferencias[Claves.ONBOARDING_COMPLETO] = true
            preferencias[Claves.SESION_ACTIVA] = true
        }
    }

    /** Guardo la apariencia elegida usando la clave del tema. */
    suspend fun guardarTema(tema: TemaApp) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.TEMA] = tema.clave
        }
    }

    /** Guardo el tamaño de letra elegido en Ajustes. */
    suspend fun guardarTamanoTexto(tamano: TamanoTexto) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.TAMANO_TEXTO] = tamano.clave
        }
    }

    /** Guardo si queda activado el modo de alto contraste. */
    suspend fun guardarAltoContraste(activo: Boolean) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.ALTO_CONTRASTE] = activo
        }
    }

    /** Guardo si las notificaciones quedan activadas o desactivadas. */
    suspend fun guardarNotificaciones(activas: Boolean) {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.NOTIFICACIONES] = activas
        }
    }

    /** Marco la sesión como iniciada sin tocar el resto de los datos de la cuenta. */
    suspend fun iniciarSesion() {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.SESION_ACTIVA] = true
        }
    }

    /**
     * Cierro la sesión conservando la cuenta, los intereses y los ajustes, para
     * que al volver a entrar no haya que registrarse de nuevo.
     */
    suspend fun cerrarSesion() {
        contexto.almacen.edit { preferencias ->
            preferencias[Claves.SESION_ACTIVA] = false
        }
    }

    /**
     * Borro por completo la cuenta guardada en el dispositivo: perfil,
     * intereses, favoritas y estado de onboarding. Conservo el tema y las
     * notificaciones porque son preferencias del dispositivo, no de la cuenta.
     */
    suspend fun eliminarCuenta() {
        contexto.almacen.edit { preferencias ->
            val temaGuardado = preferencias[Claves.TEMA]
            val notificaciones = preferencias[Claves.NOTIFICACIONES]
            preferencias.clear()
            temaGuardado?.let { preferencias[Claves.TEMA] = it }
            notificaciones?.let { preferencias[Claves.NOTIFICACIONES] = it }
        }
    }

    /** Agrego la receta a favoritas si no estaba, y la saco si ya estaba. */
    suspend fun alternarFavorita(recetaId: String) {
        contexto.almacen.edit { preferencias ->
            val actuales = preferencias[Claves.FAVORITAS] ?: emptySet()
            preferencias[Claves.FAVORITAS] =
                if (actuales.contains(recetaId)) actuales - recetaId else actuales + recetaId
        }
    }
}
