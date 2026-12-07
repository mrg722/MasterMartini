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
    val telefono: String? = null,
    val direccion: String? = null,
    val rutEmpresa: String? = null,
    val tipoNegocio: String? = null,
    val tamanoNegocio: String? = null,
    val fechaNacimiento: String? = null,
    val preferenciasAlimentarias: String? = null
) {
    /** Soy válido solo si ningún campo trae mensaje de error. */
    val esValido: Boolean
        get() = listOf(
            nombre, correo, telefono, direccion, rutEmpresa,
            tipoNegocio, tamanoNegocio, fechaNacimiento, preferenciasAlimentarias
        ).all { it == null }
}

/**
 * Reviso los datos del perfil y del negocio.
 *
 * Para nombre y correo reutilizo las reglas de [ValidadorRegistro]. Aparte
 * valido la fecha de nacimiento, el teléfono, la dirección y el RUT de la
 * empresa, que es el único que necesita un cálculo de verdad.
 */
object ValidadorPerfil {
    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)

    /**
     * Exijo la fecha escrita como dd/mm/aaaa, que sea un día que exista de verdad
     * (resolución estricta) y que no quede después de [hoy].
     */
    fun validarFecha(fecha: String, hoy: LocalDate = LocalDate.now()): String? {
        if (fecha.isBlank()) return "Ingresa tu fecha de nacimiento"
        if (!Regex("""\d{2}/\d{2}/\d{4}""").matches(fecha.trim())) return "Usa el formato dd/mm/aaaa"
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

    /**
     * Acepto el teléfono chileno con o sin el prefijo del país: pido entre ocho
     * y once dígitos, ignorando espacios, guiones y paréntesis.
     */
    fun validarTelefono(telefono: String): String? {
        val limpio = telefono.filter { it.isDigit() }
        return when {
            telefono.isBlank() -> "Ingresa un teléfono de contacto"
            limpio.length < 8 -> "El teléfono debe tener al menos 8 dígitos"
            limpio.length > 11 -> "El teléfono tiene demasiados dígitos"
            else -> null
        }
    }

    /** Pido una dirección con algo de contenido, para poder visitar al cliente. */
    fun validarDireccion(direccion: String): String? = when {
        direccion.isBlank() -> "Ingresa la dirección del negocio"
        direccion.trim().length < 5 -> "La dirección es demasiado corta"
        else -> null
    }

    /**
     * Valido el RUT de la empresa calculando su dígito verificador con el
     * método módulo 11, que es como se comprueba en Chile.
     *
     * Acepto que venga con puntos y con guion: los quito antes de calcular.
     */
    fun validarRut(rut: String): String? {
        if (rut.isBlank()) return "Ingresa el RUT de la empresa"
        val limpio = rut.uppercase().replace(".", "").replace("-", "").trim()
        if (limpio.length < 2) return "El RUT está incompleto"

        val cuerpo = limpio.dropLast(1)
        val verificador = limpio.last()
        if (!cuerpo.all { it.isDigit() }) return "El RUT solo lleva números y el dígito verificador"
        if (cuerpo.length < 7) return "El RUT está incompleto"

        return if (verificador == calcularVerificador(cuerpo)) {
            null
        } else {
            "El RUT no es válido: revisa el dígito verificador"
        }
    }

    /**
     * Calculo el dígito verificador: multiplico cada cifra de derecha a
     * izquierda por 2, 3, 4, 5, 6, 7 y vuelta a empezar, sumo y saco el resto
     * de dividir por 11.
     */
    private fun calcularVerificador(cuerpo: String): Char {
        var suma = 0
        var multiplicador = 2
        cuerpo.reversed().forEach { cifra ->
            suma += Character.getNumericValue(cifra) * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }
        return when (val resto = 11 - (suma % 11)) {
            11 -> '0'
            10 -> 'K'
            else -> resto.digitToChar()
        }
    }

    /** Pido que se elija un rubro de la lista. */
    fun validarTipoNegocio(tipo: String): String? =
        if (tipo.isBlank()) "Elige el rubro de tu negocio" else null

    /** Pido que se elija un tamaño de la lista. */
    fun validarTamanoNegocio(tamano: String): String? =
        if (tamano.isBlank()) "Elige el tamaño de tu negocio" else null

    /** Solo pido que el campo no quede vacío: acepto cualquier texto. */
    fun validarPreferencias(preferencias: String): String? =
        if (preferencias.isBlank()) "Indica tus preferencias o escribe Sin restricciones" else null

    /** Reviso el perfil completo de una pasada y devuelvo todos los errores juntos. */
    fun validar(perfil: PerfilUsuario) = ErroresPerfil(
        nombre = ValidadorRegistro.validarNombre(perfil.nombre),
        correo = ValidadorRegistro.validarCorreo(perfil.correo),
        telefono = validarTelefono(perfil.telefono),
        direccion = validarDireccion(perfil.direccion),
        rutEmpresa = validarRut(perfil.rutEmpresa),
        tipoNegocio = validarTipoNegocio(perfil.tipoNegocio),
        tamanoNegocio = validarTamanoNegocio(perfil.tamanoNegocio),
        fechaNacimiento = validarFecha(perfil.fechaNacimiento),
        preferenciasAlimentarias = validarPreferencias(perfil.preferenciasAlimentarias)
    )
}
