package cl.duoc.mastermartini.ui.screens.buscador

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.ui.components.MartiniAviso
import cl.duoc.mastermartini.ui.components.MartiniEtiqueta
import cl.duoc.mastermartini.ui.components.MartiniPortada
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.MartiniTituloSeccion
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.viewmodel.DetalleRecetaMundoViewModel

/**
 * Muestro la ficha completa de una receta del recetario internacional y permito
 * leerla traducida al español.
 *
 * La receta llega en inglés desde el servicio; la traducción la pide el
 * ViewModel y se puede alternar con el original cuando se quiera.
 */
@Composable
fun DetalleRecetaMundoScreen(
    alVolver: () -> Unit,
    modelo: DetalleRecetaMundoViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()
    val receta = estado.receta

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = receta?.titulo ?: "Receta",
                subtitulo = if (estado.mostrandoTraduccion) {
                    "Traducida al español"
                } else {
                    "Recetario internacional · texto original"
                },
                alVolver = alVolver
            )
        }
    ) { relleno ->
        when {
            estado.cargando -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            receta == null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                MartiniAviso(mensaje = estado.error, esError = true)
                MartiniPrimaryButton(
                    text = "Reintentar",
                    onClick = modelo::cargar,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                if (receta.urlMiniatura.isNotBlank()) {
                    item {
                        MartiniPortada(
                            urlMiniatura = receta.urlMiniatura,
                            descripcion = "Imagen de ${receta.titulo}",
                            mostrarBotonPlay = false,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.large)
                        )
                    }
                }

                if (receta.resumen.isNotBlank()) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (receta.categoria.isNotBlank()) {
                                MartiniEtiqueta(
                                    texto = receta.categoria,
                                    icono = Icons.Filled.Restaurant
                                )
                            }
                            if (receta.pais.isNotBlank()) {
                                MartiniEtiqueta(
                                    texto = receta.pais,
                                    icono = Icons.Filled.Public
                                )
                            }
                        }
                    }
                }

                // Botón para alternar entre el inglés original y el español.
                item {
                    MartiniPrimaryButton(
                        text = when {
                            estado.traduciendo -> "Traduciendo…"
                            estado.mostrandoTraduccion -> "Ver texto original"
                            else -> "Traducir al español"
                        },
                        onClick = modelo::alternarTraduccion,
                        enabled = !estado.traduciendo,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item { MartiniAviso(mensaje = estado.avisoTraduccion, esError = true) }

                if (receta.ingredientes.isNotEmpty()) {
                    item {
                        MartiniTituloSeccion(
                            titulo = "Ingredientes",
                            detalle = "${receta.ingredientes.size} ingredientes"
                        )
                    }
                    item { ListaDeIngredientes(ingredientes = receta.ingredientes) }
                }

                if (receta.instrucciones.isNotBlank()) {
                    item { MartiniTituloSeccion(titulo = "Preparación") }
                    item {
                        Text(
                            text = receta.instrucciones,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Text(
                        text = "Receta de TheMealDB, recetario internacional de acceso público. " +
                            "La traducción la entrega un servicio automático, así que puede tener " +
                            "errores.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Dibujo los ingredientes como una lista con un visto bueno por cada uno. */
@Composable
private fun ListaDeIngredientes(ingredientes: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ingredientes.forEach { ingrediente ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = ingrediente,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
