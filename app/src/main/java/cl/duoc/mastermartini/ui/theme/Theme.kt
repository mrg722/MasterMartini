package cl.duoc.mastermartini.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Defino las esquinas redondeadas del tema: chips y campos chicos (12dp),
 * tarjetas (20dp) y hojas o contenedores grandes (28dp).
 */
val MartiniShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Armo el esquema claro: fondos crema, verde de marca como primario y cobre como acento. */
private val coloresClaros = lightColorScheme(
    primary = MartiniGreen,
    onPrimary = Color.White,
    primaryContainer = MartiniGreenLight,
    onPrimaryContainer = MartiniGreenDark,
    inversePrimary = Color(0xFF8ED99F),

    secondary = MartiniOrange,
    onSecondary = Color.White,
    secondaryContainer = MartiniOrangeLight,
    onSecondaryContainer = Color(0xFF4A1D00),

    tertiary = Color(0xFF7A5A12),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6E7BD),
    onTertiaryContainer = Color(0xFF3D2C00),

    background = MartiniCream,
    onBackground = MartiniTextPrimary,

    surface = MartiniSurface,
    onSurface = MartiniTextPrimary,
    surfaceVariant = MartiniCreamAlt,
    onSurfaceVariant = MartiniTextSecondary,
    surfaceTint = MartiniGreen,
    surfaceBright = Color(0xFFFFFCF6),
    surfaceDim = Color(0xFFE4DCCB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF8EF),
    surfaceContainer = Color(0xFFF6F0E2),
    surfaceContainerHigh = Color(0xFFF0E8D7),
    surfaceContainerHighest = Color(0xFFE9E0CC),

    inverseSurface = Color(0xFF32352E),
    inverseOnSurface = Color(0xFFF4F0E5),

    outline = MartiniBorder,
    outlineVariant = MartiniBorderSuave,

    error = MartiniError,
    onError = Color.White,
    errorContainer = Color(0xFFFCDAD5),
    onErrorContainer = Color(0xFF480A05),

    scrim = Color(0xFF000000)
)

/** Armo el esquema oscuro: fondos casi negros con el verde y el cobre aclarados. */
private val coloresOscuros = darkColorScheme(
    primary = Color(0xFF8ED99F),
    onPrimary = Color(0xFF063819),
    primaryContainer = Color(0xFF1E6A38),
    onPrimaryContainer = Color(0xFFC9F2D3),
    inversePrimary = MartiniGreen,

    secondary = Color(0xFFFFB68A),
    onSecondary = Color(0xFF4A1D00),
    secondaryContainer = Color(0xFF7A3610),
    onSecondaryContainer = Color(0xFFFFDBC4),

    tertiary = Color(0xFFE8C86A),
    onTertiary = Color(0xFF3C2D00),
    tertiaryContainer = Color(0xFF5A4208),
    onTertiaryContainer = Color(0xFFFBE9B8),

    background = Color(0xFF141612),
    onBackground = Color(0xFFEDE8DB),

    surface = Color(0xFF1B1E19),
    onSurface = Color(0xFFEDE8DB),
    surfaceVariant = Color(0xFF3A3F36),
    onSurfaceVariant = Color(0xFFD3CDBE),
    surfaceTint = Color(0xFF8ED99F),
    surfaceBright = Color(0xFF3A3E36),
    surfaceDim = Color(0xFF131511),
    surfaceContainerLowest = Color(0xFF0F110D),
    surfaceContainerLow = Color(0xFF1E211C),
    surfaceContainer = Color(0xFF22251F),
    surfaceContainerHigh = Color(0xFF2B2F28),
    surfaceContainerHighest = Color(0xFF363A33),

    inverseSurface = Color(0xFFEDE8DB),
    inverseOnSurface = Color(0xFF2F322B),

    outline = Color(0xFF9A9385),
    outlineVariant = Color(0xFF474A41),

    error = Color(0xFFFFB4A8),
    onError = Color(0xFF5C0A05),
    errorContainer = Color(0xFF8C1A13),
    onErrorContainer = Color(0xFFFFDAD5),

    scrim = Color(0xFF000000)
)

/**
 * Envuelvo la app con la paleta, la tipografía y las formas de Master Martini.
 * Elijo el esquema claro u oscuro según lo que diga el sistema, salvo que me
 * indiquen otra cosa.
 */
@Composable
fun MasterMartiniTheme(
    modoOscuro: Boolean = isSystemInDarkTheme(),
    escalaTexto: Float = 1f,
    altoContraste: Boolean = false,
    content: @Composable () -> Unit
) {
    val esquema = when {
        modoOscuro && altoContraste -> coloresOscurosContraste
        modoOscuro -> coloresOscuros
        altoContraste -> coloresClarosContraste
        else -> coloresClaros
    }
    MaterialTheme(
        colorScheme = esquema,
        typography = escalarTipografia(MartiniTypography, escalaTexto),
        shapes = MartiniShapes,
        content = content
    )
}

/**
 * Armo el esquema claro de alto contraste: mismo fondo claro, pero con texto
 * casi negro, bordes marcados y el verde de marca oscurecido.
 *
 * Lo pide el caso: los usuarios pueden tener dificultades visuales.
 */
private val coloresClarosContraste = coloresClaros.copy(
    primary = Color(0xFF0B4F23),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBFE6C9),
    onPrimaryContainer = Color(0xFF042112),

    secondary = Color(0xFF7A3000),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD6BC),
    onSecondaryContainer = Color(0xFF2E1100),

    background = Color(0xFFFFFDF7),
    onBackground = Color(0xFF14130F),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF14130F),
    surfaceVariant = Color(0xFFF2EDE0),
    onSurfaceVariant = Color(0xFF2E2C26),

    outline = Color(0xFF4A473E),
    outlineVariant = Color(0xFF6E6A5E),

    error = Color(0xFF8C0B03),
    onError = Color.White
)

/**
 * Armo el esquema oscuro de alto contraste: fondo negro puro y texto blanco,
 * con los acentos bien claros para que se despeguen del fondo.
 */
private val coloresOscurosContraste = coloresOscuros.copy(
    primary = Color(0xFFA8F0B8),
    onPrimary = Color(0xFF00220D),
    primaryContainer = Color(0xFF14512A),
    onPrimaryContainer = Color(0xFFE2FBE8),

    secondary = Color(0xFFFFCBA8),
    onSecondary = Color(0xFF2E1100),

    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),

    surface = Color(0xFF0C0E0A),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2A2E26),
    onSurfaceVariant = Color(0xFFF0ECE0),

    outline = Color(0xFFCFC9BA),
    outlineVariant = Color(0xFF8A857A),

    error = Color(0xFFFFC8BF),
    onError = Color(0xFF3C0300)
)
