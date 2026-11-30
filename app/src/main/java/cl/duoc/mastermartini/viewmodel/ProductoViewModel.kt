package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.ProductoAlimento
import cl.duoc.mastermartini.data.repository.ProductosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Guardo lo que muestra la pantalla de consulta de productos. */
data class EstadoProducto(
    val codigo: String = "",
    val buscando: Boolean = false,
    val producto: ProductoAlimento? = null,
    val sinResultado: Boolean = false,
    val error: String? = null
) {
    /** Solo dejo buscar cuando el código tiene al menos ocho dígitos y no hay otra búsqueda en curso. */
    val puedeBuscar: Boolean get() = codigo.trim().length >= 8 && !buscando
}

/**
 * Consulto productos por su código de barras y dejo el resultado en un estado
 * que la pantalla observa.
 *
 * Hago la llamada en `viewModelScope`, así que viaja fuera del hilo principal y
 * se cancela sola si la pantalla desaparece.
 */
class ProductoViewModel(
    private val repositorio: ProductosRepository = ProductosRepository()
) : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoProducto())
    val estado: StateFlow<EstadoProducto> = estadoMutable.asStateFlow()

    /** Dejo solo los dígitos de lo que se escribe, porque un código de barras no tiene letras. */
    fun cambiarCodigo(valor: String) {
        val soloDigitos = valor.filter { it.isDigit() }.take(14)
        estadoMutable.update {
            it.copy(codigo = soloDigitos, sinResultado = false, error = null)
        }
    }

    /** Limpio la búsqueda y su resultado. */
    fun limpiar() {
        estadoMutable.value = EstadoProducto()
    }

    /** Busco el producto y aviso si no existe o si la consulta falló. */
    fun buscar() {
        val codigo = estadoMutable.value.codigo.trim()
        if (!estadoMutable.value.puedeBuscar) return
        estadoMutable.update { it.copy(buscando = true, error = null, sinResultado = false, producto = null) }
        viewModelScope.launch {
            try {
                val encontrado = repositorio.buscarPorCodigo(codigo)
                estadoMutable.update {
                    it.copy(buscando = false, producto = encontrado, sinResultado = encontrado == null)
                }
            } catch (_: IOException) {
                estadoMutable.update {
                    it.copy(buscando = false, error = "No se pudo conectar. Revisa tu conexión a internet.")
                }
            } catch (_: Exception) {
                estadoMutable.update {
                    it.copy(buscando = false, error = "No se pudo leer la respuesta del servicio. Intenta nuevamente.")
                }
            }
        }
    }
}
