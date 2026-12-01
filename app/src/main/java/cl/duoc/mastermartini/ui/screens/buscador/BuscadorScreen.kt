package cl.duoc.mastermartini.ui.screens.buscador

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.data.model.ProductoAlimento
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.RecetaDelMundo
import cl.duoc.mastermartini.ui.components.MartiniAviso
import cl.duoc.mastermartini.ui.components.MartiniEstadoVacio
import cl.duoc.mastermartini.ui.components.MartiniPortada
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.MartiniTarjetaReceta
import cl.duoc.mastermartini.ui.components.MartiniTextField
import cl.duoc.mastermartini.ui.components.MartiniTituloSeccion
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.viewmodel.BuscadorViewModel
import cl.duoc.mastermartini.viewmodel.FuenteBusqueda

/**
 * Busco en tres fuentes distintas según la opción que se elija: el recetario
 * chileno de la aplicación, un recetario internacional o una base pública de
 * productos.
 *
 * Cada opción consulta su propio servicio. Todo lo que muestro me lo entrega
 * [BuscadorViewModel].
 */
@Composable
fun BuscadorScreen(
    alVolver: () -> Unit,
    alAbrirReceta: (String) -> Unit,
    alAbrirRecetaDelMundo: (String) -> Unit,
    modelo: BuscadorViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = "Buscador",
                subtitulo = "Recetas chilenas, del mundo y productos",
                alVolver = alVolver
            )
        }
    ) { relleno ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FuenteBusqueda.entries.forEach { fuente ->
                        val elegida = fuente == estado.fuente
                        FilterChip(
                            selected = elegida,
                            onClick = { modelo.cambiarFuente(fuente) },
                            label = { Text(fuente.etiqueta) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Digo de dónde vienen los datos de la opción elegida, para no dar
            // a entender que son contenido propio de la aplicación.
            item {
                Text(
                    text = estado.fuente.procedencia,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                MartiniTextField(
                    valor = estado.texto,
                    alCambiar = modelo::cambiarTexto,
                    etiqueta = estado.fuente.pista,
                    tipoTeclado = if (estado.fuente.esCodigoDeBarras) {
                        KeyboardType.Number
                    } else {
                        KeyboardType.Text
                    },
                    habilitado = !estado.buscando
                )
            }

            item {
                MartiniPrimaryButton(
                    text = if (estado.buscando) "Buscando…" else "Buscar",
                    onClick = modelo::buscar,
                    enabled = estado.puedeBuscar,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item { MartiniAviso(mensaje = estado.error, esError = true) }

            if (estado.buscando) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        CircularProgressIndicator()
                    }
                }
            }

            if (estado.sinResultados) {
                item {
                    MartiniEstadoVacio(
                        titulo = "Sin resultados",
                        mensaje = "No encontré nada con lo que escribiste. Prueba con otra palabra.",
                        icono = Icons.AutoMirrored.Filled.MenuBook
                    )
                }
            }

            // Resultados del recetario propio: reutilizo la misma tarjeta del catálogo.
            if (estado.recetasChilenas.isNotEmpty()) {
                item {
                    MartiniTituloSeccion(
                        titulo = "Recetas chilenas",
                        detalle = "${estado.recetasChilenas.size} encontradas en el recetario"
                    )
                }
                items(estado.recetasChilenas, key = { it.id }) { receta ->
                    TarjetaRecetaChilena(receta = receta, alAbrir = { alAbrirReceta(receta.id) })
                }
            }

            if (estado.recetasDelMundo.isNotEmpty()) {
                item {
                    MartiniTituloSeccion(
                        titulo = "Recetas del mundo",
                        detalle = "${estado.recetasDelMundo.size} encontradas · contenido en inglés"
                    )
                }
                items(estado.recetasDelMundo, key = { it.id }) { receta ->
                    TarjetaRecetaDelMundo(
                        receta = receta,
                        alAbrir = { alAbrirRecetaDelMundo(receta.id) }
                    )
                }
            }

            estado.producto?.let { producto ->
                item { FichaDelProducto(producto = producto) }
            }
        }
    }
}

/** Dibujo una receta del recetario propio con la misma tarjeta que usa el catálogo. */
@Composable
private fun TarjetaRecetaChilena(receta: Receta, alAbrir: () -> Unit) {
    MartiniTarjetaReceta(
        titulo = receta.titulo,
        descripcion = receta.descripcion,
        minutos = receta.minutos,
        dificultad = receta.dificultad,
        urlMiniatura = receta.video?.urlMiniatura,
        tieneVideo = receta.tieneVideo,
        esFavorita = false,
        alAbrir = alAbrir,
        alAlternarFavorita = {}
    )
}

/**
 * Dibujo una receta del recetario internacional: portada, nombre, origen y un
 * resumen. Al tocarla se abre su ficha completa, donde se puede traducir.
 */
@Composable
private fun TarjetaRecetaDelMundo(receta: RecetaDelMundo, alAbrir: () -> Unit) {
    Card(
        onClick = alAbrir,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (receta.urlMiniatura.isNotBlank()) {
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
            Column(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = receta.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (receta.resumen.isNotBlank()) {
                    Text(
                        text = receta.resumen,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (receta.instrucciones.isNotBlank()) {
                    Text(
                        text = receta.instruccionesResumidas(180),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Toca para ver la receta completa y traducirla",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/** Dibujo la ficha del producto, saltándome los datos que el servicio no entregó. */
@Composable
private fun FichaDelProducto(producto: ProductoAlimento) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = producto.nombre.ifBlank { "Producto sin nombre registrado" },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (producto.marca.isNotBlank()) DatoDelProducto("Marca", producto.marca)
            if (producto.cantidad.isNotBlank()) DatoDelProducto("Contenido", producto.cantidad)
            DatoDelProducto("Código", producto.codigo)
            if (producto.tieneNotaNutricional) {
                DatoDelProducto("Nota nutricional", producto.notaNutricional)
            }

            if (producto.tieneIngredientes) {
                MartiniTituloSeccion(titulo = "Ingredientes")
                Text(
                    text = producto.ingredientes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Este producto todavía no tiene la lista de ingredientes cargada.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** Dibujo una fila de la ficha: a la izquierda el nombre del dato y a la derecha su valor. */
@Composable
private fun DatoDelProducto(nombre: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = nombre,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}
