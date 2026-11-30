package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.Interest

/**
 * Entrego el catálogo de intereses de cocina que se ofrecen en el onboarding.
 *
 * Guardo solo el identificador y el nombre. Con qué icono y color se pinta cada
 * uno lo decide la pantalla, no yo.
 */
class InteresesRepository {

    /** Devuelvo todos los intereses que la persona puede elegir. */
    fun obtenerIntereses(): List<Interest> = intereses

    private companion object {
        val intereses = listOf(
            Interest("recetas_saludables", "Recetas saludables"),
            Interest("cocina_facil", "Cocina fácil"),
            Interest("alimentacion_salud", "Alimentación para la salud"),
            Interest("cocina_internacional", "Cocina internacional"),
            Interest("postres_saludables", "Postres saludables"),
            Interest("recetas_rapidas", "Recetas rápidas")
        )
    }
}
