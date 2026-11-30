package cl.duoc.mastermartini.data.model

/**
 * Represento una publicación tal como la entrega la API REST externa.
 *
 * Los nombres de los campos calzan con el JSON que devuelve el servicio, porque
 * Gson los empareja por nombre.
 */
data class Post(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String
)
