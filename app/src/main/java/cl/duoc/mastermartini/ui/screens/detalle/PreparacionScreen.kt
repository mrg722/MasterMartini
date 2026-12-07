package cl.duoc.mastermartini.ui.screens.detalle

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.VideoReceta
import cl.duoc.mastermartini.ui.components.MartiniPortada
import cl.duoc.mastermartini.ui.components.PortadasRecetas
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.MartiniTopBar
import cl.duoc.mastermartini.ui.components.StepDots
import cl.duoc.mastermartini.viewmodel.EstadoPreparacion

/**
 * Muestro la preparación paso a paso y dejo el video de la receta siempre a la
 * vista, para poder consultarlo en cualquier momento de la cocción.
 *
 * El paso en el que va la persona lo lleva el ViewModel: yo solo dibujo el
 * estado que me entrega y aviso cuando pulsan Anterior o Siguiente.
 */
@Composable
fun PreparacionScreen(
    estado: EstadoPreparacion,
    alVolver: () -> Unit,
    alPasoSiguiente: () -> Unit,
    alPasoAnterior: () -> Unit,
    alReproducirVideo: (VideoReceta) -> Unit = {}
) {
    // Sin receta no tengo nada que dibujar, así que no pinto nada.
    val receta = estado.receta ?: return
    val video = receta.video

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MartiniTopBar(
                titulo = receta.titulo,
                subtitulo = "Paso ${estado.pasoActual + 1} de ${estado.totalPasos}",
                alVolver = alVolver
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
                .padding(horizontal = 20.dp)
        ) {
            LinearProgressIndicator(
                progress = { estado.avance },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .height(8.dp)
            )

            Spacer(Modifier.height(14.dp))

            StepDots(totalPasos = estado.totalPasos, pasoActual = estado.pasoActual)

            // Aviso si el servicio alcanzó a registrar el avance de la persona.
            estado.avisoGuardado?.let { aviso ->
                Spacer(Modifier.height(10.dp))
                Text(
                    text = aviso,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(20.dp))

            MartiniPortada(
                urlMiniatura = video?.urlMiniatura,
                descripcion = "Imagen de ${receta.titulo}",
                mostrarBotonPlay = video != null,
                ilustracion = PortadasRecetas.de(receta.id, receta.categoria),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(MaterialTheme.shapes.large)
            )

            if (video != null) {
                TextButton(
                    onClick = { alReproducirVideo(video) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "  Ver el video completo",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Cambio la tarjeta del paso con un fundido para que no salte de golpe.
            AnimatedContent(
                targetState = estado.pasoActual,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220))) togetherWith
                        (fadeOut(animationSpec = tween(160)))
                },
                label = "cambioDePaso"
            ) { indice ->
                val pasoMostrado = receta.pasos.getOrNull(indice)
                if (pasoMostrado != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = pasoMostrado.titulo,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = pasoMostrado.detalle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // "Anterior" solo aparece si hay un paso atrás; en el último, "Siguiente" cierra.
                if (!estado.esPrimerPaso) {
                    TextButton(
                        onClick = alPasoAnterior,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Anterior", fontWeight = FontWeight.SemiBold)
                    }
                }
                MartiniPrimaryButton(
                    text = if (estado.esUltimoPaso) "Finalizar" else "Siguiente",
                    onClick = { if (estado.esUltimoPaso) alVolver() else alPasoSiguiente() },
                    modifier = Modifier.weight(2f)
                )
            }
        }
    }
}
