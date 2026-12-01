package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.remote.RetrofitInstance
import cl.duoc.mastermartini.data.remote.TraductorApiService

/**
 * Traduzco al español los textos que llegan en inglés del recetario
 * internacional.
 *
 * El servicio que uso acepta tramos cortos, así que parto los textos largos en
 * pedazos y los vuelvo a unir. Recibo el servicio por parámetro para poder
 * reemplazarlo en las pruebas.
 */
class TraductorRepository(
    private val api: TraductorApiService = RetrofitInstance.traductor
) {

    /**
     * Traduzco un texto al español.
     *
     * Si el servicio falla o se queda sin cupo, devuelvo `null` y quien me
     * llama se queda con el texto original, que es mejor que no mostrar nada.
     */
    suspend fun aEspanol(texto: String): String? {
        val original = texto.trim()
        if (original.isBlank()) return null
        return try {
            val tramos = partirEnTramos(original)
            val traducidos = tramos.map { tramo ->
                api.traducir(tramo).textoTraducido ?: return null
            }
            traducidos.joinToString(" ").trim()
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Parto el texto en tramos que el servicio acepte, cortando en el punto o
     * en el espacio más cercano para no partir palabras ni frases a la mitad.
     */
    internal fun partirEnTramos(texto: String, largoMaximo: Int = LARGO_MAXIMO): List<String> {
        if (texto.length <= largoMaximo) return listOf(texto)
        val tramos = mutableListOf<String>()
        var resto = texto
        while (resto.length > largoMaximo) {
            val ventana = resto.take(largoMaximo)
            val corte = listOf(
                ventana.lastIndexOf(". "),
                ventana.lastIndexOf('\n'),
                ventana.lastIndexOf(' ')
            ).filter { it > largoMaximo / 3 }.maxOrNull() ?: largoMaximo
            val fin = if (corte == ventana.lastIndexOf(". ")) corte + 1 else corte
            tramos += resto.take(fin).trim()
            resto = resto.drop(fin).trim()
        }
        if (resto.isNotBlank()) tramos += resto
        return tramos
    }

    private companion object {
        /** Largo máximo por llamada que acepta el servicio sin rechazar la petición. */
        const val LARGO_MAXIMO = 450
    }
}
