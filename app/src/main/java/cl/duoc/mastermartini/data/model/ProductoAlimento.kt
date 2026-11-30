package cl.duoc.mastermartini.data.model

/**
 * Represento un producto de supermercado consultado por su código de barras.
 *
 * Los campos llegan incompletos con frecuencia, porque la base de datos es
 * colaborativa, así que casi todos pueden venir vacíos.
 */
data class ProductoAlimento(
    val codigo: String,
    val nombre: String,
    val marca: String,
    val cantidad: String,
    val ingredientes: String,
    val notaNutricional: String
) {
    /** Indico si llegó la lista de ingredientes, que es lo que más interesa al cocinar. */
    val tieneIngredientes: Boolean get() = ingredientes.isNotBlank()

    /** Indico si el producto trae la nota nutricional de la A a la E. */
    val tieneNotaNutricional: Boolean get() = notaNutricional.isNotBlank()
}
