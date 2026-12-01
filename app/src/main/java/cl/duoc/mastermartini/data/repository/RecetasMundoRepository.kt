package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.RecetaDelMundo
import cl.duoc.mastermartini.data.remote.ComidaRemota
import cl.duoc.mastermartini.data.remote.RecetasMundoApiService
import cl.duoc.mastermartini.data.remote.RetrofitInstance

/**
 * Busco recetas en un recetario internacional de acceso público.
 *
 * Soy el único que sabe cómo vienen sus campos: los traduzco al modelo de la
 * aplicación para que el resto del proyecto no trabaje con nombres en inglés.
 * Recibo el servicio por parámetro para poder reemplazarlo en las pruebas.
 */
class RecetasMundoRepository(
    private val api: RecetasMundoApiService = RetrofitInstance.recetasDelMundo
) {

    /** Busco recetas cuyo nombre contenga el texto. Devuelvo lista vacía si no hay ninguna. */
    suspend fun buscarPorNombre(texto: String): List<RecetaDelMundo> =
        api.buscarPorNombre(texto.trim()).comidas.orEmpty().map { it.aModelo() }

    /** Busco recetas que usen un ingrediente. Devuelvo lista vacía si no hay ninguna. */
    suspend fun buscarPorIngrediente(ingrediente: String): List<RecetaDelMundo> =
        api.buscarPorIngrediente(ingrediente.trim()).comidas.orEmpty().map { it.aModelo() }

    /** Busco una receta puntual por su identificador; devuelvo `null` si no está. */
    suspend fun buscarPorId(id: String): RecetaDelMundo? =
        api.buscarPorId(id.trim()).comidas.orEmpty().firstOrNull()?.aModelo()

    /** Paso una comida del servicio al modelo propio, rellenando lo que llegue nulo. */
    private fun ComidaRemota.aModelo() = RecetaDelMundo(
        id = id.orEmpty(),
        titulo = nombre.orEmpty().trim(),
        categoria = categoria.orEmpty().trim(),
        pais = pais.orEmpty().trim(),
        urlMiniatura = miniatura.orEmpty().trim(),
        instrucciones = instrucciones.orEmpty().trim(),
        ingredientes = ingredientesConMedida()
    )
}
