package cl.duoc.mastermartini.data.model

/**
 * Represento un insumo del catálogo de la empresa. Es la pieza comercial: las
 * recetas existen para mostrar estos productos.
 *
 * @param formato cómo se vende el insumo, por ejemplo "Caja de 5 kg".
 * @param linea familia comercial a la que pertenece, por ejemplo "Coberturas".
 */
data class Producto(
    val id: String,
    val nombre: String,
    val descripcion: String = "",
    val formato: String = "",
    val linea: String = "",
    val categoria: String = ""
)
