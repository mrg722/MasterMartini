package cl.duoc.mastermartini

import androidx.compose.material3.Typography
import cl.duoc.mastermartini.data.model.TamanoTexto
import cl.duoc.mastermartini.ui.theme.MartiniTypography
import cl.duoc.mastermartini.ui.theme.escalarTipografia
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.comparables.shouldBeGreaterThan

/**
 * Compruebo las opciones de accesibilidad: que el tamaño de letra se guarde y
 * se recupere bien, y que la tipografía crezca de verdad al escalarla.
 */
class AccesibilidadTest : StringSpec({

    "reconozco las tres claves de tamaño de letra" {
        TamanoTexto.desdeClave("normal") shouldBe TamanoTexto.NORMAL
        TamanoTexto.desdeClave("grande") shouldBe TamanoTexto.GRANDE
        TamanoTexto.desdeClave("muy_grande") shouldBe TamanoTexto.MUY_GRANDE
    }

    "vuelvo al tamaño normal si la clave guardada no existe" {
        TamanoTexto.desdeClave("gigante") shouldBe TamanoTexto.NORMAL
        TamanoTexto.desdeClave(null) shouldBe TamanoTexto.NORMAL
    }

    "los factores crecen de menor a mayor" {
        TamanoTexto.NORMAL.factor shouldBe 1.0f
        TamanoTexto.GRANDE.factor shouldBeGreaterThan TamanoTexto.NORMAL.factor
        TamanoTexto.MUY_GRANDE.factor shouldBeGreaterThan TamanoTexto.GRANDE.factor
    }

    "no creo una tipografía nueva cuando el factor es uno" {
        escalarTipografia(MartiniTypography, 1f) shouldBe MartiniTypography
    }

    "el cuerpo del texto crece al aplicar el factor" {
        val base: Typography = MartiniTypography
        val grande = escalarTipografia(base, TamanoTexto.MUY_GRANDE.factor)

        grande shouldNotBe base
        grande.bodyLarge.fontSize.value shouldBeGreaterThan base.bodyLarge.fontSize.value
        grande.titleLarge.fontSize.value shouldBeGreaterThan base.titleLarge.fontSize.value
        grande.labelSmall.fontSize.value shouldBeGreaterThan base.labelSmall.fontSize.value
    }

    "el alto de línea crece junto con el tamaño" {
        val grande = escalarTipografia(MartiniTypography, TamanoTexto.GRANDE.factor)
        grande.bodyLarge.lineHeight.value shouldBeGreaterThan MartiniTypography.bodyLarge.lineHeight.value
    }
})
