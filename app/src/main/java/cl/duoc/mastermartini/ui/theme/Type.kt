package cl.duoc.mastermartini.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

/*
 * Armo la escala tipográfica de Master Martini usando solo fuentes del sistema.
 * La pienso para lectura cómoda en adultos mayores: cuerpo desde 15sp, nada
 * bajo 13sp, interlineado holgado y jerarquía marcada por peso y tamaño, no
 * por color.
 */

/** Uso esta familia del sistema para los títulos. */
private val Titulos = FontFamily.Default
/** Uso esta otra familia del sistema para el texto corrido. */
private val Cuerpo = FontFamily.SansSerif

/** Centro cada línea dentro de su alto y no recorto el espacio sobrante. */
private val alineacionLinea = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/** Armo un estilo de título con la familia de títulos y el tamaño, alto, peso y espaciado que me pasen. */
private fun titulo(
    tamano: Int,
    alto: Int,
    peso: FontWeight,
    espaciado: Double = 0.0
) = TextStyle(
    fontFamily = Titulos,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
    letterSpacing = espaciado.sp,
    lineHeightStyle = alineacionLinea
)

/** Armo un estilo de texto con la familia de cuerpo; por omisión va en peso normal y espaciado 0.1. */
private fun cuerpo(
    tamano: Int,
    alto: Int,
    peso: FontWeight = FontWeight.Normal,
    espaciado: Double = 0.1
) = TextStyle(
    fontFamily = Cuerpo,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
    letterSpacing = espaciado.sp,
    lineHeightStyle = alineacionLinea
)

/** Expongo la escala completa que toma el tema, de las portadas a las etiquetas chicas. */
val MartiniTypography = Typography(
    // Portadas y splash
    displayLarge = titulo(44, 52, FontWeight.Bold, -0.5),
    displayMedium = titulo(38, 46, FontWeight.Bold, -0.4),
    displaySmall = titulo(32, 40, FontWeight.Bold, -0.2),

    // Encabezados de pantalla
    headlineLarge = titulo(30, 38, FontWeight.Bold, -0.2),
    headlineMedium = titulo(26, 34, FontWeight.Bold),
    headlineSmall = titulo(22, 30, FontWeight.Bold),

    // Títulos de sección y de tarjeta
    titleLarge = titulo(20, 28, FontWeight.SemiBold),
    titleMedium = titulo(18, 26, FontWeight.SemiBold, 0.1),
    titleSmall = titulo(16, 22, FontWeight.Medium, 0.1),

    // Texto corrido
    bodyLarge = cuerpo(17, 26),
    bodyMedium = cuerpo(15, 23, espaciado = 0.15),
    bodySmall = cuerpo(13, 19, espaciado = 0.2),

    // Botones, chips y etiquetas
    labelLarge = cuerpo(16, 22, FontWeight.SemiBold, 0.3),
    labelMedium = cuerpo(14, 20, FontWeight.Medium, 0.4),
    labelSmall = cuerpo(13, 18, FontWeight.Medium, 0.4)
)

/**
 * Multiplico el tamaño y el alto de línea de cada estilo por el factor que me
 * pasen, para que la persona pueda agrandar el texto desde Ajustes.
 *
 * Si el factor es 1 devuelvo la escala tal cual, sin crear objetos de más.
 */
fun escalarTipografia(base: Typography, factor: Float): Typography {
    if (factor == 1f) return base
    fun TextStyle.escalado() = copy(
        fontSize = fontSize * factor,
        lineHeight = lineHeight * factor
    )
    return Typography(
        displayLarge = base.displayLarge.escalado(),
        displayMedium = base.displayMedium.escalado(),
        displaySmall = base.displaySmall.escalado(),
        headlineLarge = base.headlineLarge.escalado(),
        headlineMedium = base.headlineMedium.escalado(),
        headlineSmall = base.headlineSmall.escalado(),
        titleLarge = base.titleLarge.escalado(),
        titleMedium = base.titleMedium.escalado(),
        titleSmall = base.titleSmall.escalado(),
        bodyLarge = base.bodyLarge.escalado(),
        bodyMedium = base.bodyMedium.escalado(),
        bodySmall = base.bodySmall.escalado(),
        labelLarge = base.labelLarge.escalado(),
        labelMedium = base.labelMedium.escalado(),
        labelSmall = base.labelSmall.escalado()
    )
}
