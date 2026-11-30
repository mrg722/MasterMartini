package cl.duoc.mastermartini.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.mastermartini.data.model.OrigenRecetas
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.repository.RecetasRepository
import cl.duoc.mastermartini.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

/** Filtros disponibles sobre el catálogo de recetas. */
enum class FiltroCatalogo(val etiqueta: String) {
    TODAS("Todas"),
    CON_VIDEO("Con video"),
    FAVORITAS("Favoritas")
}

/**
 * Guardo el estado de la pantalla de catálogo, con las recetas ya resueltas:
 * la pantalla no vuelve a filtrar ni a buscar nada por su cuenta.
 */
data class EstadoCatalogo(
    val busqueda: String = "",
    val filtro: FiltroCatalogo = FiltroCatalogo.TODAS,
    val recetasVisibles: List<Receta> = emptyList(),
    val favoritas: Set<String> = emptySet(),
    val nombreUsuario: String = "",
    val totalConVideo: Int = 0,
    val origen: OrigenRecetas = OrigenRecetas.LOCAL,
    val error: String? = null
) {
    /** Digo si el recetario que se está mostrando llegó desde el servicio. */
    val vieneDelServidor: Boolean get() = origen == OrigenRecetas.SERVIDOR
}

/**
 * Manejo el catálogo de recetas: la búsqueda, los filtros y las favoritas.
 *
 * Pido las recetas al repositorio de recetas y las favoritas al repositorio de
 * usuario. No conozco ninguna pantalla.
 */
class CatalogoViewModel(aplicacion: Application) : AndroidViewModel(aplicacion) {

    private val recetas = RecetasRepository()
    private val usuarios = UsuarioRepository(aplicacion)

    private val estadoMutable = MutableStateFlow(
        EstadoCatalogo(
            recetasVisibles = recetas.obtenerRecetas(),
            totalConVideo = recetas.totalConVideo()
        )
    )
    val estado: StateFlow<EstadoCatalogo> = estadoMutable.asStateFlow()

    init {
        // Pido el recetario al servicio; si no responde me quedo con la copia local.
        viewModelScope.launch {
            recetas.actualizarDesdeServidor()
            estadoMutable.update {
                it.copy(origen = recetas.origen(), totalConVideo = recetas.totalConVideo())
            }
            recalcularRecetas()
        }

        // Me mantengo al día con las favoritas y el nombre de quien usa la app.
        viewModelScope.launch {
            combine(usuarios.favoritas, usuarios.nombreUsuario) { favoritas, nombre -> favoritas to nombre }
                .collect { (favoritas, nombre) ->
                    estadoMutable.update { it.copy(favoritas = favoritas, nombreUsuario = nombre) }
                    recalcularRecetas()
                }
        }
    }

    fun cambiarBusqueda(valor: String) {
        estadoMutable.update { it.copy(busqueda = valor) }
        recalcularRecetas()
    }

    fun limpiarBusqueda() {
        estadoMutable.update { it.copy(busqueda = "") }
        recalcularRecetas()
    }

    fun cambiarFiltro(filtro: FiltroCatalogo) {
        estadoMutable.update { it.copy(filtro = filtro) }
        recalcularRecetas()
    }

    /** Agrego o quito la receta de favoritas a través del repositorio. */
    fun alternarFavorita(recetaId: String) {
        viewModelScope.launch {
            try {
                usuarios.alternarFavorita(recetaId)
            } catch (_: IOException) {
                estadoMutable.update { it.copy(error = "No se pudo guardar la receta en favoritas.") }
            }
        }
    }

    fun consumirError() {
        estadoMutable.update { it.copy(error = null) }
    }

    /**
     * Aplico primero el filtro y después la búsqueda, y dejo el resultado en el
     * estado para que la pantalla solo tenga que dibujarlo.
     */
    private fun recalcularRecetas() {
        estadoMutable.update { actual ->
            val porFiltro = when (actual.filtro) {
                FiltroCatalogo.TODAS -> recetas.obtenerRecetas()
                FiltroCatalogo.CON_VIDEO -> recetas.obtenerRecetas().filter { it.tieneVideo }
                FiltroCatalogo.FAVORITAS -> recetas.obtenerRecetas().filter { actual.favoritas.contains(it.id) }
            }
            val texto = actual.busqueda.trim()
            val visibles = if (texto.isBlank()) porFiltro else porFiltro.filter { it.coincideCon(texto) }
            actual.copy(recetasVisibles = visibles)
        }
    }
}
