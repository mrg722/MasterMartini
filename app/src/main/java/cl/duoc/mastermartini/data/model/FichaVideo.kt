package cl.duoc.mastermartini.data.model

import com.google.gson.annotations.SerializedName

/**
 * Represento lo que YouTube me cuenta de un video cuando le pregunto por él:
 * su título, el canal que lo publicó y la miniatura oficial.
 *
 * Lo uso para confirmar que el video sigue publicado y para dar el crédito con
 * el nombre exacto del canal, en vez de confiar en lo que tengo guardado.
 */
data class FichaVideo(
    val title: String = "",
    @SerializedName("author_name") val canal: String = "",
    @SerializedName("author_url") val urlCanal: String = "",
    @SerializedName("thumbnail_url") val miniatura: String = "",
    @SerializedName("provider_name") val servicio: String = ""
) {
    /** Digo si la respuesta trae algo útil que mostrar. */
    val tieneDatos: Boolean get() = title.isNotBlank()
}
