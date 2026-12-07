package cl.duoc.mastermartini.data.model

/**
 * Llevo los datos del perfil de la persona y de su negocio. Soy pura
 * información: no sé nada de pantallas ni de Compose.
 *
 * Los datos del negocio son los que pide el caso para poder segmentar a los
 * clientes y prospectos. Todos los valores que se usan en el prototipo son
 * ficticios.
 *
 * @param fechaNacimiento la guardo como texto en formato dd/mm/aaaa.
 * @param rutEmpresa RUT de la empresa, con guion y dígito verificador.
 * @param tipoNegocio rubro del negocio, de la lista de [TipoNegocio].
 * @param tamanoNegocio tamaño aproximado, de la lista de [TamanoNegocio].
 * @param fotoUri queda en `null` mientras no se elija una foto.
 */
data class PerfilUsuario(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val rutEmpresa: String = "",
    val tipoNegocio: String = "",
    val tamanoNegocio: String = "",
    val fechaNacimiento: String = "",
    val preferenciasAlimentarias: String = "Sin restricciones",
    val fotoUri: String? = null
) {
    /** Indico si ya hay suficientes datos del negocio como para segmentar. */
    val negocioIdentificado: Boolean
        get() = tipoNegocio.isNotBlank() && tamanoNegocio.isNotBlank()

    /** Armo una línea corta con el negocio, para mostrarla bajo el nombre. */
    val resumenNegocio: String
        get() = listOf(
            TipoNegocio.nombreDe(tipoNegocio),
            TamanoNegocio.nombreDe(tamanoNegocio)
        ).filter { it.isNotBlank() }.joinToString(" · ")
}

/** Rubros de negocio que nombra el caso, más una salida para el resto. */
enum class TipoNegocio(val clave: String, val nombre: String) {
    PANADERIA("panaderia", "Panadería"),
    PASTELERIA("pasteleria", "Pastelería"),
    CHOCOLATERIA("chocolateria", "Chocolatería"),
    HELADERIA("heladeria", "Heladería"),
    CASINO("casino", "Casino"),
    RESTAURANTE("restaurante", "Restaurante"),
    OTRO("otro", "Otro");

    companion object {
        /** Traduzco la clave guardada al nombre que se muestra. */
        fun nombreDe(clave: String): String =
            entries.firstOrNull { it.clave == clave }?.nombre ?: ""
    }
}

/** Tamaño aproximado del negocio, para segmentar las acciones comerciales. */
enum class TamanoNegocio(val clave: String, val nombre: String, val detalle: String) {
    EMPRENDIMIENTO("emprendimiento", "Emprendimiento", "Trabajo solo o con una persona"),
    PEQUENO("pequeno", "Pequeño", "Entre 2 y 10 personas"),
    MEDIANO("mediano", "Mediano", "Entre 11 y 50 personas"),
    GRANDE("grande", "Grande", "Más de 50 personas");

    companion object {
        fun nombreDe(clave: String): String =
            entries.firstOrNull { it.clave == clave }?.nombre ?: ""
    }
}
