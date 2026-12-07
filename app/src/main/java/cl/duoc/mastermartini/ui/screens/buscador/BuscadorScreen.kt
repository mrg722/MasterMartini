package cl.duoc.mastermartini.ui.screens.buscador

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.ui.components.MartiniAviso
import cl.duoc.mastermartini.ui.components.MartiniEstadoVacio
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.MartiniTarjetaReceta
import cl.duoc.mastermartini.ui.components.PortadasRecetas
import cl.duoc.mastermartini.ui.components.MartiniTextField
import cl.duoc.mastermartini.ui.components.MartiniTituloSeccion
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.viewmodel.BuscadorViewModel

/**
 * Busco en el catálogo de Master Martini por texto, por especialidad o
 * quedándome solo con las recetas vegetarianas.
 *
 * Todo sale del servicio propio. Yo no decido nada: muestro lo que me entrega
 * [BuscadorViewModel] y le aviso lo que la persona toca.
 */
@Composable
fun BuscadorScreen(
    alVolver: () -> Unit,
    alAbrirReceta: (String) -> Unit,
    modelo: BuscadorViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = "Buscador",
                subtitulo = "Recetas, insumos y especialidades",
                alVolver = alVolver
            )
        }
    ) { relleno ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                MartiniTextField(
                    valor = estado.texto,
                    alCambiar = modelo::cambiarTexto,
                    etiqueta = "Nombre de la receta o del insumo"
                )
            }

            item {
                // Dejo las especialidades en una fila que se desliza, para que
                // quepan las nueve sin apretar la pantalla.
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = estado.soloVegetarianas,
                        onClick = modelo::alternarVegetarianas,
                        label = { Text("Vegetarianas") }
                    )
                    estado.categorias.forEach { categoria ->
                        FilterChip(
                            selected = estado.categoriaElegida == categoria.id,
                            onClick = { modelo.elegirCategoria(categoria.id) },
                            label = { Text(categoria.nombre) }
                        )
                    }
                }
            }

            item {
                MartiniPrimaryButton(
                    text = if (estado.buscando) "Buscando…" else "Buscar",
                    onClick = modelo::buscar,
                    enabled = estado.puedeBuscar
                )
            }

            item {
                Text(
                    text = descripcionDelFiltro(
                        estado.nombreCategoriaElegida,
                        estado.soloVegetarianas
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            estado.error?.let { mensaje ->
                item { MartiniAviso(mensaje = mensaje) }
            }

            if (estado.buscando) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (estado.resultados.isNotEmpty()) {
                item {
                    MartiniTituloSeccion(
                        titulo = "Resultados",
                        detalle = "${estado.resultados.size} " +
                            if (estado.resultados.size == 1) "receta encontrada" else "recetas encontradas"
                    )
                }
                items(estado.resultados, key = { it.id }) { receta ->
                    MartiniTarjetaReceta(
                        titulo = receta.titulo,
                        descripcion = receta.descripcion,
                        minutos = receta.minutos,
                        dificultad = receta.dificultad,
                        urlMiniatura = receta.video?.urlMiniatura,
                        tieneVideo = receta.tieneVideo,
                        esFavorita = false,
                        alAbrir = { alAbrirReceta(receta.id) },
                        ilustracion = PortadasRecetas.de(receta.id, receta.categoria),
                        alAlternarFavorita = {}
                    )
                }
            }

            if (estado.sinResultados) {
                item {
                    MartiniEstadoVacio(
                        titulo = "Sin resultados",
                        mensaje = "No encontré recetas con esos filtros. Prueba con otra palabra o quita la especialidad.",
                        icono = Icons.Filled.SearchOff
                    )
                }
            }
        }
    }
}

/** Explico en una línea de dónde salen los resultados y con qué filtros. */
private fun descripcionDelFiltro(categoria: String?, soloVegetarianas: Boolean): String {
    val partes = buildList {
        if (categoria != null) add("especialidad $categoria")
        if (soloVegetarianas) add("solo vegetarianas")
    }
    val base = "Catálogo propio de Master Martini, servido por su microservicio."
    return if (partes.isEmpty()) base else "$base Filtrando por ${partes.joinToString(" y ")}."
}
