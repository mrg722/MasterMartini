package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.repository.RecetasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Guardo lo que muestra el buscador: qué se pidió, con qué filtros y qué llegó. */
data class EstadoBuscador(
    val texto: String = "",
    val categorias: List<Categoria> = emptyList(),
    val categoriaElegida: String? = null,
    val soloVegetarianas: Boolean = false,
    val buscando: Boolean = false,
    val yaBusco: Boolean = false,
    val resultados: List<Receta> = emptyList(),
    val error: String? = null
) {
    /** Dejo buscar con tres letras, o sin texto cuando hay algún filtro puesto. */
    val puedeBuscar: Boolean
        get() {
            if (buscando) return false
            val limpio = texto.trim()
            return limpio.length >= 3 || limpio.isEmpty()
        }

    /** Digo si la búsqueda terminó sin encontrar nada. */
    val sinResultados: Boolean
        get() = yaBusco && !buscando && error == null && resultados.isEmpty()

    /** Armo el nombre de la especialidad elegida para mostrarlo en pantalla. */
    val nombreCategoriaElegida: String?
        get() = categorias.firstOrNull { it.id == categoriaElegida }?.nombre
}

/**
 * Atiendo el buscador del catálogo.
 *
 * Todo lo que muestro sale del servicio de Master Martini: no consulto ninguna
 * fuente externa. Hago las llamadas en `viewModelScope`, así que viajan fuera
 * del hilo principal y se cancelan solas si la pantalla desaparece.
 */
class BuscadorViewModel(
    private val recetas: RecetasRepository = RecetasRepository()
) : ViewModel() {

    private val estadoMutable = MutableStateFlow(EstadoBuscador())
    val estado: StateFlow<EstadoBuscador> = estadoMutable.asStateFlow()

    init {
        // Dejo las especialidades listas apenas se abre la pantalla.
        estadoMutable.update { it.copy(categorias = recetas.obtenerCategorias()) }
    }

    /** Recojo lo que se escribe en el campo de búsqueda. */
    fun cambiarTexto(valor: String) {
        estadoMutable.update { it.copy(texto = valor, error = null) }
    }

    /** Elijo una especialidad, o la quito si se vuelve a tocar la misma. */
    fun elegirCategoria(codigo: String?) {
        estadoMutable.update {
            it.copy(categoriaElegida = if (it.categoriaElegida == codigo) null else codigo)
        }
        buscar()
    }

    /** Activo o desactivo el filtro de recetas vegetarianas. */
    fun alternarVegetarianas() {
        estadoMutable.update { it.copy(soloVegetarianas = !it.soloVegetarianas) }
        buscar()
    }

    /**
     * Lanzo la búsqueda.
     *
     * El servicio resuelve un filtro a la vez, así que le mando el más
     * específico que tenga y termino de afinar el resultado aquí.
     */
    fun buscar() {
        val actual = estadoMutable.value
        if (actual.buscando) return
        val consulta = actual.texto.trim()
        estadoMutable.update { it.copy(buscando = true, error = null) }
        viewModelScope.launch {
            try {
                val encontradas = when {
                    consulta.isNotEmpty() -> recetas.buscar(consulta)
                    actual.categoriaElegida != null -> recetas.porCategoria(actual.categoriaElegida)
                    actual.soloVegetarianas -> recetas.vegetarianas()
                    else -> recetas.obtenerRecetas()
                }
                estadoMutable.update {
                    it.copy(buscando = false, yaBusco = true, resultados = afinar(encontradas, it))
                }
            } catch (_: IOException) {
                fallar("No se pudo conectar con el servicio. Revisa tu conexión.")
            } catch (_: Exception) {
                fallar("No se pudo leer la respuesta del servicio. Intenta nuevamente.")
            }
        }
    }

    // Aplico los filtros que el servicio no alcanzó a resolver en la consulta.
    private fun afinar(encontradas: List<Receta>, estado: EstadoBuscador): List<Receta> =
        encontradas
            .filter { estado.categoriaElegida == null || it.categoria == estado.categoriaElegida }
            .filter { !estado.soloVegetarianas || it.vegetariana }

    private fun fallar(mensaje: String) {
        estadoMutable.update { it.copy(buscando = false, yaBusco = true, error = mensaje) }
    }
}
