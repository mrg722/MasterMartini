package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.AvancePreparacion
import cl.duoc.mastermartini.data.model.SolicitudAvance
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.repository.PreparacionRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.io.IOException

/**
 * Compruebo que el avance de preparación se mande al servicio y que la
 * aplicación no se caiga cuando el servicio no responde.
 */
class PreparacionRepositoryTest : StringSpec({

    "mando el avance al servicio y confirmo el guardado" {
        val servicio = mockk<ApiService>()
        val guardado = AvancePreparacion("martin", "bombon_relleno", 2, false, "2026-12-07T00:00:00Z")
        coEvery { servicio.guardarAvance(any()) } returns guardado

        val repositorio = PreparacionRepository(listOf(servicio))

        runTest {
            repositorio.guardarAvance("martin", "bombon_relleno", 2, false) shouldBe true
            coVerify {
                servicio.guardarAvance(SolicitudAvance("martin", "bombon_relleno", 2, false))
            }
        }
    }

    "aviso que no se pudo guardar cuando ninguna dirección responde" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.guardarAvance(any()) } throws IOException("sin conexión")

        val repositorio = PreparacionRepository(listOf(servicio))

        runTest {
            repositorio.guardarAvance("martin", "bombon_relleno", 1, false) shouldBe false
        }
    }

    "recupero el avance guardado de una receta" {
        val servicio = mockk<ApiService>()
        val guardado = AvancePreparacion("martin", "hojaldre_base", 3, true, "2026-12-07T00:00:00Z")
        coEvery { servicio.obtenerAvance("martin", "hojaldre_base") } returns guardado

        val repositorio = PreparacionRepository(listOf(servicio))

        runTest {
            val encontrado = repositorio.obtenerAvance("martin", "hojaldre_base")
            encontrado shouldBe guardado
            encontrado?.completada shouldBe true
        }
    }

    "devuelvo null cuando no hay avance guardado" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.obtenerAvance(any(), any()) } throws IOException("404")

        val repositorio = PreparacionRepository(listOf(servicio))

        runTest {
            repositorio.obtenerAvance("martin", "sin_avance") shouldBe null
        }
    }
})
