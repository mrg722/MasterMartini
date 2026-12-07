package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.Interest

/**
 * Entrego las preferencias de contenido que se ofrecen en la encuesta inicial.
 *
 * Están alineadas con las especialidades del catálogo, así la empresa puede
 * segmentar a quién invitar a cada capacitación. Guardo solo el identificador,
 * el nombre y la especialidad: con qué icono y color se pinta cada una lo
 * decide la pantalla, no yo.
 */
class InteresesRepository {

    /** Devuelvo todas las preferencias que la persona puede elegir. */
    fun obtenerIntereses(): List<Interest> = intereses

    /** Traduzco una lista de identificadores a sus nombres. */
    fun nombresDe(ids: Collection<String>): List<String> =
        intereses.filter { it.id in ids }.map { it.titulo }

    private companion object {
        val intereses = listOf(
            Interest("chocolateria", "Chocolatería", "Coberturas, templado y bombonería", "chocolateria"),
            Interest("pasteleria_vitrina", "Pastelería de vitrina", "Tortas y porciones para exhibición", "pasteleria_vitrina"),
            Interest("heladeria", "Heladería", "Bases, sorbetes y helados de crema", "heladeria"),
            Interest("bolleria", "Bollería", "Berlines, donas y masas dulces", "bolleria"),
            Interest("masas_hoja", "Masas de hoja", "Hojaldre y productos laminados", "masas_hoja"),
            Interest("galletas", "Galletas", "Galletería de mantequilla y rellenas", "galletas"),
            Interest("empanadas", "Empanadas", "Masas y rellenos de horno y fritas", "empanadas"),
            Interest("horneo", "Productos de horneo", "Panadería diaria", "horneo"),
            Interest("vegetariano", "Vegetariano", "Preparaciones sin ingredientes de origen animal", "vegetariano")
        )
    }
}
