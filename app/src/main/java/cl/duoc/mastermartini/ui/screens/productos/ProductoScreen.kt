package cl.duoc.mastermartini.ui.screens.productos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.data.model.ProductoAlimento
import cl.duoc.mastermartini.ui.components.MartiniAviso
import cl.duoc.mastermartini.ui.components.MartiniEstadoVacio
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.MartiniTextField
import cl.duoc.mastermartini.ui.components.MartiniTituloSeccion
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.viewmodel.ProductoViewModel

/**
 * Permito revisar qué trae un producto de supermercado escribiendo el código de
 * barras del envase.
 *
 * Sirve al cocinar para comprobar los ingredientes de algo antes de usarlo.
 * Todo lo que muestro me lo entrega [ProductoViewModel].
 */
@Composable
fun ProductoScreen(
    alVolver: () -> Unit,
    modelo: ProductoViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = "Consultar un producto",
                subtitulo = "Revisa los ingredientes por su código de barras",
                alVolver = alVolver
            )
        }
    ) { relleno ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                MartiniTextField(
                    valor = estado.codigo,
                    alCambiar = modelo::cambiarCodigo,
                    etiqueta = "Código de barras",
                    tipoTeclado = KeyboardType.Number,
                    habilitado = !estado.buscando
                )
            }

            item {
                MartiniPrimaryButton(
                    text = if (estado.buscando) "Buscando…" else "Buscar producto",
                    onClick = modelo::buscar,
                    enabled = estado.puedeBuscar,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                MartiniAviso(mensaje = estado.error, esError = true)
            }

            // Mientras espero la respuesta dejo la rueda bajo el botón.
            if (estado.buscando) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            // El servicio respondió, pero no tiene ese producto registrado.
            if (estado.sinResultado) {
                item {
                    MartiniEstadoVacio(
                        titulo = "Producto no encontrado",
                        mensaje = "La base de datos es colaborativa y no tiene este código. " +
                            "Prueba con otro envase.",
                        icono = Icons.Filled.Inventory2
                    )
                }
            }

            estado.producto?.let { producto ->
                item { FichaDelProducto(producto = producto) }
                item {
                    Text(
                        text = "Los datos provienen de Open Food Facts, una base de datos pública " +
                            "y colaborativa de alimentos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
            if (producto.marca.isNotBlank()) {
                DatoDelProducto("Marca", producto.marca)
            }
            if (producto.cantidad.isNotBlank()) {
                DatoDelProducto("Contenido", producto.cantidad)
            }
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
