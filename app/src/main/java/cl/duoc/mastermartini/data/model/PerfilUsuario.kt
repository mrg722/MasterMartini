package cl.duoc.mastermartini.data.model

/**
 * Llevo los datos del perfil de la persona. Soy pura información: no sé nada de
 * pantallas ni de Compose.
 *
 * @param fechaNacimiento la guardo como texto en formato dd/mm/aaaa.
 * @param preferenciasAlimentarias parto en "Sin restricciones" si nadie la cambia.
 * @param fotoUri queda en `null` mientras no se elija una foto.
 */
data class PerfilUsuario(
    val nombre: String = "",
    val correo: String = "",
    val fechaNacimiento: String = "",
    val preferenciasAlimentarias: String = "Sin restricciones",
    val fotoUri: String? = null
)
