package cl.duoc.mastermartini.ui.screens.publicaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.ui.components.MartiniAviso
import cl.duoc.mastermartini.ui.components.MartiniEstadoVacio
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.MartiniTituloSeccion
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.viewmodel.PostViewModel

/**
 * Compruebo que la aplicación puede consumir una API REST externa y muestro el
 * resultado de la llamada.
 *
 * Soy una herramienta técnica, no contenido de Master Martini, por eso vivo
 * dentro de Ajustes. Muestro en español el resultado de la llamada y no el
 * texto que devuelve el servicio, porque ese servicio entrega relleno en latín.
 * Todo lo que enseño me lo entrega [PostViewModel].
 */
@Composable
fun PostScreen(
    alVolver: () -> Unit,
    modelo: PostViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = "Prueba de conexión",
                subtitulo = "Consumo de una API REST externa",
                alVolver = alVolver
            )
        }
    ) { relleno ->
        when {
            // Mientras espero la respuesta de la red dejo la rueda al centro.
            estado.cargando -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            // Si la llamada falló muestro el motivo y un botón para reintentar.
            estado.error != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(relleno)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                MartiniEstadoVacio(
                    titulo = "Sin conexión con el servicio",
                    mensaje = estado.error.orEmpty(),
                    icono = Icons.Filled.CloudOff
                )
                MartiniPrimaryButton(
                    text = "Volver a probar",
                    onClick = modelo::cargarPublicaciones,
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
                item {
                    MartiniTituloSeccion(
                        titulo = "Conexión correcta",
                        detalle = "La aplicación pidió los datos por internet y los convirtió " +
                            "en objetos de Kotlin"
                    )
                }

                item {
                    ResumenDeLaLlamada(
                        registrosRecibidos = estado.total,
                        primerIdentificador = estado.publicaciones.firstOrNull()?.id
                    )
                }

                item {
                    MartiniAviso(
                        mensaje = "El servicio consultado es público y de prueba: devuelve textos " +
                            "de relleno en latín. Por eso muestro el resultado de la llamada y no " +
                            "su contenido. Las recetas de la aplicación no salen de aquí."
                    )
                }

                item {
                    MartiniPrimaryButton(
                        text = "Volver a probar",
                        onClick = modelo::cargarPublicaciones,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/** Muestro en español qué se pidió y qué llegó, sin repetir el texto del servicio. */
@Composable
private fun ResumenDeLaLlamada(registrosRecibidos: Int, primerIdentificador: Int?) {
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
            DatoDeLaLlamada("Dirección consultada", "jsonplaceholder.typicode.com/posts")
            DatoDeLaLlamada("Tipo de petición", "GET")
            DatoDeLaLlamada("Registros recibidos", registrosRecibidos.toString())
            DatoDeLaLlamada("Datos de cada registro", "autor, identificador, título y cuerpo")
            if (primerIdentificador != null) {
                DatoDeLaLlamada("Primer identificador leído", primerIdentificador.toString())
            }
        }
    }
}

/** Dibujo una fila del resumen: a la izquierda el nombre del dato y a la derecha su valor. */
@Composable
private fun DatoDeLaLlamada(nombre: String, valor: String) {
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
