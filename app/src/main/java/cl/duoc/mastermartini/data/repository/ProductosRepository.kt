package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.ProductoAlimento
import cl.duoc.mastermartini.data.remote.ProductosApiService
import cl.duoc.mastermartini.data.remote.RetrofitInstance

/**
 * Consulto productos de supermercado en una base de datos pública de alimentos.
 *
 * Soy el único que sabe cómo viene la respuesta del servicio: traduzco sus
 * campos al modelo de la aplicación para que el resto del proyecto no tenga que
 * lidiar con nombres en inglés ni con campos vacíos. Recibo el servicio por
 * parámetro para poder reemplazarlo en las pruebas.
 */
class ProductosRepository(private val api: ProductosApiService = RetrofitInstance.productos) {

    /**
     * Busco un producto por su código de barras.
     *
     * Devuelvo `null` cuando el servicio no lo tiene registrado. Si la llamada
     * falla dejo subir el error, porque esa distinción le importa a quien busca.
     */
    suspend fun buscarPorCodigo(codigo: String): ProductoAlimento? {
        val respuesta = api.obtenerProducto(codigo.trim())
        val encontrado = respuesta.producto
        if (!respuesta.encontrado || encontrado == null) return null
        return ProductoAlimento(
            codigo = respuesta.code.orEmpty().ifBlank { codigo.trim() },
            nombre = encontrado.nombre.orEmpty().trim(),
            marca = encontrado.marcas.orEmpty().trim(),
            cantidad = encontrado.cantidad.orEmpty().trim(),
            ingredientes = encontrado.ingredientes.orEmpty().trim(),
            notaNutricional = encontrado.notaNutricional.orEmpty().trim().uppercase()
        )
    }
}
