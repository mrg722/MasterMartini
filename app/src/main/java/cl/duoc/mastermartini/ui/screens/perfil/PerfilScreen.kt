package cl.duoc.mastermartini.ui.screens.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import cl.duoc.mastermartini.ui.components.MartiniFilaAjuste
import cl.duoc.mastermartini.ui.components.MartiniGrupoAjustes
import cl.duoc.mastermartini.ui.components.MartiniBottomBar
import cl.duoc.mastermartini.ui.components.MartiniTituloSeccion
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.ui.components.SeccionPrincipal
import cl.duoc.mastermartini.viewmodel.PerfilViewModel

/**
 * Muestro el perfil: datos de la cuenta, resumen de actividad y accesos a
 * editar el perfil, revisar intereses y abrir los ajustes.
 *
 * Todo lo que enseño me lo entrega [PerfilViewModel]; yo no leo el almacenamiento.
 */
@Composable
fun PerfilScreen(
    alEditar: () -> Unit,
    alAbrirAjustes: () -> Unit,
    alAbrirFavoritas: () -> Unit,
    alAbrirIntereses: () -> Unit,
    alNavegar: (SeccionPrincipal) -> Unit,
    modelo: PerfilViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()
    val perfil = estado.perfil

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = "Mi perfil",
                acciones = {
                    IconButton(onClick = alAbrirAjustes) {
                        Icon(Icons.Filled.Settings, contentDescription = "Abrir ajustes")
                    }
                }
            )
        },
        bottomBar = {
            MartiniBottomBar(
                seccionActual = SeccionPrincipal.PERFIL,
                alNavegar = alNavegar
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Sin nombre guardado muestro "Invitado", y el correo solo si existe.
                        FotoPerfil(uriTexto = perfil.fotoUri)
                        Text(
                            text = perfil.nombre.ifBlank { "Invitado" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (perfil.correo.isNotBlank()) {
                            Text(
                                text = perfil.correo,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Muestro el rubro y el tamaño apenas estén cargados:
                            // es lo que permite segmentar al cliente.
                            if (perfil.negocioIdentificado) {
                                Text(
                                    text = perfil.resumenNegocio,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            DatoResumen(valor = estado.totalFavoritas.toString(), etiqueta = "Guardadas")
                            DatoResumen(valor = estado.totalIntereses.toString(), etiqueta = "Intereses")
                        }
                    }
                }
            }

            item {
                MartiniGrupoAjustes(titulo = "Tu cuenta") {
                    MartiniFilaAjuste(
                        titulo = "Editar perfil",
                        descripcion = "Datos personales, foto y datos del negocio",
                        icono = Icons.Filled.Person,
                        alPulsar = alEditar
                    )
                    MartiniFilaAjuste(
                        titulo = "Mis recetas guardadas",
                        descripcion = if (estado.totalFavoritas == 0) {
                            "Aún no guardas recetas"
                        } else {
                            "${estado.totalFavoritas} recetas en favoritas"
                        },
                        icono = Icons.Filled.Favorite,
                        alPulsar = alAbrirFavoritas
                    )
                    MartiniFilaAjuste(
                        titulo = "Mis especialidades",
                        descripcion = if (estado.totalIntereses == 0) {
                            "Elige los temas que te interesan"
                        } else {
                            estado.interesesLegibles
                        },
                        icono = Icons.Filled.Category,
                        alPulsar = alAbrirIntereses
                    )
                    MartiniFilaAjuste(
                        titulo = "Ajustes",
                        descripcion = "Apariencia, notificaciones y cuenta",
                        icono = Icons.Filled.Settings,
                        alPulsar = alAbrirAjustes
                    )
                }
            }

            item {
                MartiniTituloSeccion(
                    titulo = "Sobre la aplicación",
                    detalle = "Master Martini · recetas, cursos técnicos e insumos para tu negocio"
                )
            }

            item {
                MartiniGrupoAjustes {
                    MartiniFilaAjuste(
                        titulo = "Cursos disponibles",
                        descripcion = "Clases con video, desde guisos a horneados",
                        icono = Icons.AutoMirrored.Filled.MenuBook,
                        alPulsar = { alNavegar(SeccionPrincipal.CURSOS) }
                    )
                }
            }
        }
    }
}

/** Dibujo una cifra del resumen con su etiqueta debajo (guardadas, intereses). */
@Composable
private fun DatoResumen(valor: String, etiqueta: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = valor,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
