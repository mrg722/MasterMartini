package cl.duoc.mastermartini.ui.components

import androidx.annotation.DrawableRes
import cl.duoc.mastermartini.R

/**
 * Digo qué ilustración le toca a cada receta cuando todavía no tiene video.
 *
 * Es una decisión de presentación, por eso vive en la capa de interfaz y no en
 * el modelo: el servicio entrega la receta, yo decido con qué se dibuja.
 *
 * Las ilustraciones son propias del proyecto, hechas con el motivo de cada
 * especialidad y la paleta de la marca. No hay fotografías de terceros.
 */
object PortadasRecetas {

    private val porReceta: Map<String, Int> = mapOf(
        "bombon_relleno" to R.drawable.portada_bombon_relleno,
        "brownie_vitrina" to R.drawable.portada_brownie_vitrina,
        "sorbete_frutilla" to R.drawable.portada_sorbete_frutilla,
        "hojaldre_base" to R.drawable.portada_hojaldre_base,
        "empanada_pino" to R.drawable.portada_empanada_pino,
        "queque_vegano" to R.drawable.portada_queque_vegano
    )

    // Si mañana el servicio trae una receta nueva, le pongo la ilustración de
    // su especialidad en vez de dejar la tarjeta vacía.
    private val porCategoria: Map<String, Int> = mapOf(
    )

    /** Entrego la ilustración de la receta, o la de su especialidad si no tiene propia. */
    @DrawableRes
    fun de(recetaId: String, categoria: String): Int? =
        porReceta[recetaId] ?: porCategoria[categoria]
}
