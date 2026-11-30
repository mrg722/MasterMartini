package cl.duoc.mastermartini.data.model

/**
 * Represento un interés de cocina que la persona puede elegir en el onboarding.
 *
 * Guardo qué es el interés, no cómo se dibuja: el icono y el color los decide la
 * pantalla, porque son decisiones de presentación.
 */
data class Interest(
    val id: String,
    val titulo: String
)
