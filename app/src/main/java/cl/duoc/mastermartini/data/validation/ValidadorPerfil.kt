package cl.duoc.mastermartini.data.validation

import cl.duoc.mastermartini.data.model.PerfilUsuario
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/**
 * Junto los errores de los campos del perfil; cada uno queda en `null` cuando
 * ese campo está correcto.
 */
data class ErroresPerfil(
    val nombre: String? = null,
    val correo: String? = null,
    val fechaNacimiento: String? = null,
    val preferenciasAlimentarias: String? = null
) {
    /** Soy válido solo si ninguno de los cuatro campos trae mensaje de error. */
    val esValido: Boolean
        get() = nombre == null && correo == null && fechaNacimiento == null && preferenciasAlimentarias == null
}

/**
 * Reviso los datos del perfil: para nombre y correo reutilizo las reglas de
 * [ValidadorRegistro], y aparte valido la fecha de nacimiento y las preferencias.
 */
object ValidadorPerfil {
    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)

    /**
     * Exijo la fecha escrita como dd/mm/aaaa, que sea un día que exista de verdad
     * (resolución estricta) y que no quede después de [hoy].
     */
    fun validarFecha(fecha: String, hoy: LocalDate = LocalDate.now()): String? {
        if (fecha.isBlank()) return "Ingresa tu fecha de nacimiento"
        if (!Regex("\\d{2}/\\d{2}/\\d{4}").matches(fecha.trim())) return "Usa el formato dd/mm/aaaa"
        return try {
            val nacimiento = LocalDate.parse(fecha.trim(), formatoFecha)
            when {
                nacimiento.year < 1 -> "Ingresa una fecha válida"
                nacimiento.isAfter(hoy) -> "La fecha no puede ser futura"
                else -> null
            }
        } catch (_: DateTimeParseException) {
            "Ingresa una fecha válida"
        }
    }

    /** Solo pido que el campo no quede vacío: acepto cualquier texto. */
    fun validarPreferencias(preferencias: String): String? =
        if (preferencias.isBlank()) "Indica tus preferencias o escribe Sin restricciones" else null

    /** Reviso el perfil completo de una pasada y devuelvo todos los errores juntos. */
    fun validar(perfil: PerfilUsuario) = ErroresPerfil(
        nombre = ValidadorRegistro.validarNombre(perfil.nombre),
        correo = ValidadorRegistro.validarCorreo(perfil.correo),
        fechaNacimiento = validarFecha(perfil.fechaNacimiento),
        preferenciasAlimentarias = validarPreferencias(perfil.preferenciasAlimentarias)
    )
}
