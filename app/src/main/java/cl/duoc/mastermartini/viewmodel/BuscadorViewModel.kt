package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.ProductoAlimento
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.RecetaDelMundo
import cl.duoc.mastermartini.data.repository.ProductosRepository
import cl.duoc.mastermartini.data.repository.RecetasMundoRepository
import cl.duoc.mastermartini.data.repository.RecetasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Fuentes que puede consultar el buscador. Cada una va contra su propio servicio.
 */
enum class FuenteBusqueda(
    val etiqueta: String,
    val pista: String,
    val procedencia: String
) {
    CHILENAS(
        etiqueta = "Chilenas",
        pista = "Nombre o ingrediente",
        procedencia = "Recetario propio de Master Martini, servido por su microservicio."
    ),
    MUNDO(
        etiqueta = "Del mundo",
        pista = "Nombre de la receta",
        procedencia = "TheMealDB, recetario internacional de acceso público. " +
            "Sus recetas están escritas en inglés."
    ),
    PRODUCTOS(
        etiqueta = "Productos",
        pista = "Código de barras",
        procedencia = "Open Food Facts, base de datos pública y colaborativa de alimentos."
    );

    /** Solo la búsqueda de productos acepta exclusivamente dígitos. */
    val esCodigoDeBarras: Boolean get() = this == PRODUCTOS
}

/** Guardo lo que muestra el buscador: qué se pidió, a quién y qué llegó. */
data class EstadoBuscador(
    val fuente: FuenteBusqueda = FuenteBusqueda.CHILENAS,
    val texto: String = "",
    val buscando: Boolean = false,
    val yaBusco: Boolean = false,
    val recetasChilenas: List<Receta> = emptyList(),
    val recetasDelMundo: List<RecetaDelMundo> = emptyList(),
    val producto: ProductoAlimento? = null,
    val error: String? = null
) {
    /** Habilito la búsqueda con ocho dígitos para los códigos y con tres letras para el resto. */
    val puedeBuscar: Boolean
        get() {
            if (buscando) return false
            val limpio = texto.trim()
            return if (fuente.esCodigoDeBarras) limpio.length >= 8 else limpio.length >= 3
        }

    /** Digo si la búsqueda terminó sin encontrar nada. */
    val sinResultados: Boolean
        get() = yaBusco && !buscando && error == null &&
            recetasChilenas.isEmpty() && recetasDelMundo.isEmpty() && producto == null
}

/**
 * Atiendo el buscador: según la fuente elegida consulto el microservicio
 * propio, el recetario internacional o la base pública de productos.
 *
 * Hago las llamadas en `viewModelScope`, así que viajan fuera del hilo
 * principal y se cancelan solas si la pantalla desaparece.
 */
class BuscadorViewModel(
    private val recetasChilenas: RecetasRepository = RecetasRepository(),
    private val recetasDelMundo: RecetasMundoRepository = RecetasMundoRepository(),
    private val productos: ProductosRepository = ProductosRepository()
) : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoBuscador())
    val estado: StateFlow<EstadoBuscador> = estadoMutable.asStateFlow()

    /** Cambio de fuente y limpio lo anterior, porque los resultados no son comparables. */
    fun cambiarFuente(fuente: FuenteBusqueda) {
        if (fuente == estadoMutable.value.fuente) return
        estadoMutable.value = EstadoBuscador(fuente = fuente)
    }

    /** Recojo lo que se escribe; en productos dejo solo los dígitos del código. */
    fun cambiarTexto(valor: String) {
        estadoMutable.update { actual ->
            val limpio = if (actual.fuente.esCodigoDeBarras) {
                valor.filter { it.isDigit() }.take(14)
            } else {
                valor
            }
            actual.copy(texto = limpio, error = null)
        }
    }

    /** Lanzo la búsqueda en la fuente que esté elegida. */
    fun buscar() {
        val actual = estadoMutable.value
        if (!actual.puedeBuscar) return
        val consulta = actual.texto.trim()
        estadoMutable.update {
            it.copy(
                buscando = true,
                error = null,
                recetasChilenas = emptyList(),
                recetasDelMundo = emptyList(),
                producto = null
            )
        }
        viewModelScope.launch {
            try {
                when (actual.fuente) {
                    FuenteBusqueda.CHILENAS -> buscarEnElRecetarioPropio(consulta)
                    FuenteBusqueda.MUNDO -> buscarEnElRecetarioInternacional(consulta)
                    FuenteBusqueda.PRODUCTOS -> buscarProducto(consulta)
                }
            } catch (_: IOException) {
                fallar("No se pudo conectar. Revisa tu conexión a internet.")
            } catch (_: Exception) {
                fallar("No se pudo leer la respuesta del servicio. Intenta nuevamente.")
            }
        }
    }

    /** Le pido al microservicio que busque él; si no responde, él mismo cae al recetario local. */
    private suspend fun buscarEnElRecetarioPropio(consulta: String) {
        val encontradas = recetasChilenas.buscar(consulta)
        estadoMutable.update {
            it.copy(buscando = false, yaBusco = true, recetasChilenas = encontradas)
        }
    }

    private suspend fun buscarEnElRecetarioInternacional(consulta: String) {
        val encontradas = recetasDelMundo.buscarPorNombre(consulta)
        estadoMutable.update {
            it.copy(buscando = false, yaBusco = true, recetasDelMundo = encontradas)
        }
    }

    private suspend fun buscarProducto(consulta: String) {
        val encontrado = productos.buscarPorCodigo(consulta)
        estadoMutable.update {
            it.copy(buscando = false, yaBusco = true, producto = encontrado)
        }
    }

    private fun fallar(mensaje: String) {
        estadoMutable.update { it.copy(buscando = false, yaBusco = true, error = mensaje) }
    }
}
