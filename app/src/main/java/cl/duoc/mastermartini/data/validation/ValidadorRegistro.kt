package cl.duoc.mastermartini.data.validation

/**
 * Reviso los datos del formulario de registro y devuelvo el mensaje de error de
 * cada campo, o `null` cuando el campo está correcto.
 */
object ValidadorRegistro {

    private val PATRON_CORREO = Regex("^[A-Za-z0-9_%+-]+(?:\\.[A-Za-z0-9_%+-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$")
    private const val LARGO_MINIMO_CONTRASENA = 6

    /** Junto los errores de los cinco campos del formulario en un solo resultado. */
    data class Resultado(
        val errorNombre: String?,
        val errorCorreo: String?,
        val errorContrasena: String?,
        val errorConfirmacion: String?,
        val errorTerminos: String?
    ) {
        /** Soy válido solo si ningún campo trae mensaje de error. */
        val esValido: Boolean
            get() = errorNombre == null && errorCorreo == null && errorContrasena == null &&
                errorConfirmacion == null && errorTerminos == null
    }

    /** Reviso los cinco campos de una pasada y devuelvo todos los errores juntos. */
    fun validarFormulario(
        nombre: String,
        correo: String,
        contrasena: String,
        confirmacion: String,
        terminosAceptados: Boolean
    ) = Resultado(
        errorNombre = validarNombre(nombre),
        errorCorreo = validarCorreo(correo),
        errorContrasena = validarContrasena(contrasena),
        errorConfirmacion = validarConfirmacion(contrasena, confirmacion),
        errorTerminos = validarTerminos(terminosAceptados)
    )

    /** Exijo que el nombre no venga vacío y que tenga al menos 3 caracteres sin contar espacios de borde. */
    fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Ingresa tu nombre completo"
        nombre.trim().length < 3 -> "El nombre es demasiado corto"
        else -> null
    }

    /** Pido un correo no vacío que calce completo con [PATRON_CORREO] (usuario@dominio con TLD de 2 letras o más). */
    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Ingresa tu correo electrónico"
        !PATRON_CORREO.matches(correo.trim()) -> "Ingresa un correo válido"
        else -> null
    }

    /** Pido una contraseña no vacía de al menos [LARGO_MINIMO_CONTRASENA] caracteres; no exijo otro formato. */
    fun validarContrasena(contrasena: String): String? = when {
        contrasena.isBlank() -> "Ingresa una contraseña"
        contrasena.length < LARGO_MINIMO_CONTRASENA -> "Debe tener al menos $LARGO_MINIMO_CONTRASENA caracteres"
        else -> null
    }

    /** Reviso que la confirmación venga escrita y sea idéntica a la contraseña. */
    fun validarConfirmacion(contrasena: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Confirma tu contraseña"
        confirmacion != contrasena -> "Las contraseñas no coinciden"
        else -> null
    }

    /** Devuelvo error mientras no se acepten los términos y condiciones. */
    fun validarTerminos(aceptado: Boolean): String? =
        if (!aceptado) "Debes aceptar los términos y condiciones" else null
}
