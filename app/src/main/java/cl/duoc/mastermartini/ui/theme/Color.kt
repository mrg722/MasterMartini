package cl.duoc.mastermartini.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/*
 * Guardo la paleta de Master Martini: cocina chilena de campo, con papel crema
 * tibio, verde de hierba fresca y acento cobre/naranjo tostado. Elijo los tonos
 * de texto y de acento para cumplir 4.5:1 sobre su fondo previsto.
 *
 * Mis `val` son constantes: NO cambian con el modo oscuro. Para un color que
 * deba invertirse, usa MaterialTheme.colorScheme.
 */

// ---------------------------------------------------------------------------
// Verdes (marca)
// ---------------------------------------------------------------------------
/** Soy el verde de marca (4.8:1 sobre crema), con su versión oscura y su clara al lado. */
val MartiniGreen = Color(0xFF27803F)
val MartiniGreenDark = Color(0xFF11431F)
val MartiniGreenLight = Color(0xFFD7EDDC)

// ---------------------------------------------------------------------------
// Naranjos / cobre (acento)
// ---------------------------------------------------------------------------
/** Soy el cobre tostado del acento (5.1:1 con texto blanco encima), con su versión clara al lado. */
val MartiniOrange = Color(0xFFB9501A)
val MartiniOrangeLight = Color(0xFFFBE0CD)

// ---------------------------------------------------------------------------
// Fondos y superficies (modo claro)
// ---------------------------------------------------------------------------
/** Pongo los cremas de fondo y el blanco cálido de las superficies. */
val MartiniCream = Color(0xFFFBF6EC)
val MartiniCreamAlt = Color(0xFFF2EADA)
val MartiniSurface = Color(0xFFFFFCF6)

// ---------------------------------------------------------------------------
// Texto, bordes y estados
// ---------------------------------------------------------------------------
/** Doy los dos tonos de texto: el principal y el secundario, más apagado. */
val MartiniTextPrimary = Color(0xFF221E19)
val MartiniTextSecondary = Color(0xFF5A5146)

/** Soy el borde visible (3.6:1 sobre superficie clara) de campos y contornos de tarjeta. */
val MartiniBorder = Color(0xFF8E8373)

/** Soy la línea suave y decorativa de los divisores; no sirvo para contornos de campos. */
val MartiniBorderSuave = Color(0xFFE0D6C4)

/** Soy el rojo de los errores. */
val MartiniError = Color(0xFFB3261E)

// ---------------------------------------------------------------------------
// Colores de apoyo para iconos y chips de categoría. Son tonos medios, para
// seguir visibles tanto en claro como en oscuro.
// ---------------------------------------------------------------------------
val MartiniPeach = Color(0xFFC06A1E)
val MartiniTeal = Color(0xFF1F7A6B)
val MartiniPink = Color(0xFFC04B6E)
val MartiniBlue = Color(0xFF2E6FA8)

// ---------------------------------------------------------------------------
// Tokens nuevos para pantallas
// ---------------------------------------------------------------------------

/** Guardo los colores base de categoría para el modo CLARO, pensados con texto blanco encima. */
val coloresDeCategoria: List<Color> = listOf(
    Color(0xFFBE5A1E), // zapallo tostado
    Color(0xFF1F7A5A), // cilantro
    Color(0xFF9C3A5A), // betarraga
    Color(0xFF2B6AA3), // loza azul
    Color(0xFF8A6A12), // mostaza
    Color(0xFF6B4A8F)  // maqui
)

/** Guardo las mismas categorías, en el mismo orden, para el modo OSCURO (texto oscuro encima). */
val coloresDeCategoriaOscuro: List<Color> = listOf(
    Color(0xFFE8A05C),
    Color(0xFF66C9A3),
    Color(0xFFE590AC),
    Color(0xFF86B6E6),
    Color(0xFFD9BE5F),
    Color(0xFFBCA3DE)
)

/** Soy el velo negro semitransparente para poner texto sobre fotografías de recetas. */
val MartiniScrimImagen = Color(0xB3000000)

/** Soy el negro de horno con que oscurezco los gradientes en modo oscuro. */
private val MartiniNegroHorno = Color(0xFF141612)

/** Decido si el tema va en oscuro mirando si la luminancia del fondo baja de 0.5. */
private fun esTemaOscuro(fondo: Color): Boolean = fondo.luminance() < 0.5f

/**
 * Entrego el color base de la categoría [indice] según el tema vigente.
 * Doy vuelta el índice sobre la lista, así que cualquier entero me sirve.
 */
@Composable
fun colorDeCategoria(indice: Int): Color {
    val oscuro = esTemaOscuro(MaterialTheme.colorScheme.surface)
    val paleta = if (oscuro) coloresDeCategoriaOscuro else coloresDeCategoria
    return paleta[((indice % paleta.size) + paleta.size) % paleta.size]
}

/**
 * Entrego dos colores para `Brush.linearGradient(...)`: el base de la
 * categoría y el mismo oscurecido, según el tema vigente.
 */
@Composable
fun gradienteDeCategoria(indice: Int): List<Color> {
    val oscuro = esTemaOscuro(MaterialTheme.colorScheme.surface)
    val base = colorDeCategoria(indice)
    val fin = if (oscuro) lerp(base, MartiniNegroHorno, 0.38f) else lerp(base, Color.Black, 0.28f)
    return listOf(base, fin)
}

/** Entrego el color de texto o ícono que se lee encima de [colorDeCategoria] o su gradiente. */
@Composable
fun contenidoSobreCategoria(): Color =
    if (esTemaOscuro(MaterialTheme.colorScheme.surface)) Color(0xFF1A1206) else Color.White
