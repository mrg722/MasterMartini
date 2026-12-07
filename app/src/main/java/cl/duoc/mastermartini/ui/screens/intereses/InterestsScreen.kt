package cl.duoc.mastermartini.ui.screens.intereses

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.data.model.Interest
import cl.duoc.mastermartini.ui.components.MartiniPrimaryButton
import cl.duoc.mastermartini.ui.components.StepDots
import cl.duoc.mastermartini.ui.components.EstadoFormulario
import cl.duoc.mastermartini.ui.theme.MartiniBlue
import cl.duoc.mastermartini.ui.theme.MartiniPeach
import cl.duoc.mastermartini.ui.theme.MartiniPink
import cl.duoc.mastermartini.ui.theme.MartiniTeal
import cl.duoc.mastermartini.ui.theme.MasterMartiniTheme
import cl.duoc.mastermartini.viewmodel.InteresesViewModel

/**
 * Elijo con qué icono se dibuja cada interés. Es una decisión visual, por eso
 * vive aquí y no en el modelo.
 */
private fun iconoDe(interesId: String): ImageVector = when (interesId) {
    "chocolateria" -> Icons.Filled.Favorite
    "pasteleria_vitrina" -> Icons.Filled.Cake
    "heladeria" -> Icons.Filled.Icecream
    "bolleria" -> Icons.Filled.BakeryDining
    "masas_hoja" -> Icons.Filled.Layers
    "galletas" -> Icons.Filled.Cookie
    "empanadas" -> Icons.Filled.LunchDining
    "horneo" -> Icons.Filled.Kitchen
    "vegetariano" -> Icons.Filled.Eco
    else -> Icons.Filled.RestaurantMenu
}

/** Elijo el color de acento de cada preferencia, también por ser una decisión visual. */
@Composable
private fun colorDe(interesId: String): Color = when (interesId) {
    "chocolateria", "bolleria" -> MartiniPeach
    "pasteleria_vitrina", "galletas" -> MartiniPink
    "heladeria", "vegetariano" -> MartiniTeal
    else -> MartiniBlue
}

/**
 * Muestro los intereses de cocina para que la persona elija los suyos.
 *
 * La lista me la entrega [InteresesViewModel]: aquí solo decido cómo se ve cada uno.
 */
@Composable
fun InterestsScreen(
    onContinuar: () -> Unit,
    modelo: InteresesViewModel = viewModel()
) {
    val estado by modelo.estado.collectAsState()

    // Cuando el modelo termina de guardar la selección, aviso para continuar al catálogo.
    LaunchedEffect(estado.guardadoCompleto) {
        if (estado.guardadoCompleto) {
            onContinuar()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        StepDots(totalPasos = 3, pasoActual = 1)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "¿Qué contenidos te interesan?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Elige las especialidades que trabajas. Con esto te mostramos las recetas, los cursos y los insumos que te sirven.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(estado.disponibles) { interes ->
                InterestCard(
                    interes = interes,
                    seleccionado = interes.id in estado.seleccionados,
                    alSeleccionar = { modelo.seleccionarInteres(interes.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        EstadoFormulario(ocupado = estado.guardando, error = estado.errorGuardado)

        MartiniPrimaryButton(
            text = "Continuar →",
            onClick = modelo::onContinuar,
            enabled = estado.puedeContinuar
        )
    }
}

/**
 * Dibujo la tarjeta cuadrada de un interés y aviso cuando la tocan. Al estar
 * seleccionada animo su borde, su elevación y el tamaño del icono.
 */
@Composable
private fun InterestCard(
    interes: Interest,
    seleccionado: Boolean,
    alSeleccionar: () -> Unit
) {
    val colorBorde by animateColorAsState(
        targetValue = if (seleccionado) MaterialTheme.colorScheme.secondary else Color.Transparent,
        label = "bordeInteres"
    )
    val elevacionTarjeta by animateDpAsState(
        targetValue = if (seleccionado) 4.dp else 1.dp,
        animationSpec = tween(durationMillis = 180),
        label = "elevacionTarjeta"
    )
    val tamanoIcono by animateDpAsState(
        targetValue = if (seleccionado) 48.dp else 44.dp,
        animationSpec = tween(durationMillis = 180),
        label = "tamanoIcono"
    )
    val colorAcento = colorDe(interes.id)
    Card(
        onClick = alSeleccionar,
        modifier = Modifier
            .aspectRatio(1f)
            .border(width = 2.dp, color = colorBorde, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = elevacionTarjeta)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(tamanoIcono)
                    .background(colorAcento.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoDe(interes.id),
                    contentDescription = null,
                    tint = colorAcento
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = interes.titulo,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Me muestro con la grilla de intereses para revisar el diseño. */
@Preview(showBackground = true, heightDp = 800)
@Composable
private fun InterestsScreenPreview() {
    MasterMartiniTheme {
        InterestsScreen(onContinuar = {})
    }
}
