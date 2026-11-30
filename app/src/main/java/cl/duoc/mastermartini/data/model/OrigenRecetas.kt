package cl.duoc.mastermartini.data.model

/** Indico de dónde salieron las recetas que la aplicación está mostrando. */
enum class OrigenRecetas {
    /** Vienen de la copia que la aplicación trae incluida. */
    LOCAL,

    /** Vienen del servicio de recetas, que respondió correctamente. */
    SERVIDOR
}
