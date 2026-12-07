package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.OrigenRecetas
import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.VideoReceta
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.repository.AlmacenRecetas
import cl.duoc.mastermartini.data.repository.RecetasRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.io.IOException

/**
 * Compruebo que el repositorio de recetas se quede con lo que entrega el
 * servicio y que vuelva a la copia local cuando el servicio no responde.
 */
class RecetasRepositoryTest : StringSpec({

    val recetaDePrueba = Receta(
        id = "receta_de_prueba",
        titulo = "Receta de prueba",
        minutos = 10,
        dificultad = "Fácil",
        descripcion = "Preparación usada solo en las pruebas.",
        ingredientes = listOf("Ingrediente de prueba"),
        pasos = listOf(PasoPreparacion(1, "Paso único", "Detalle del paso.")),
        video = VideoReceta("idDePrueba", "Video de prueba", "Canal de prueba")
    )

    "me quedo con las recetas que entrega el servicio" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.obtenerRecetas() } returns listOf(recetaDePrueba)

        val repositorio = RecetasRepository(listOf(servicio), AlmacenRecetas())

        runTest {
            repositorio.actualizarDesdeServidor() shouldBe true
            repositorio.obtenerRecetas() shouldBe listOf(recetaDePrueba)
            repositorio.origen() shouldBe OrigenRecetas.SERVIDOR
            repositorio.buscarReceta("receta_de_prueba") shouldBe recetaDePrueba
            repositorio.totalConVideo() shouldBe 1
        }
    }

    "pruebo la dirección siguiente cuando la primera falla" {
        val caida = mockk<ApiService>()
        val disponible = mockk<ApiService>()
        coEvery { caida.obtenerRecetas() } throws IOException("sin conexión")
        coEvery { disponible.obtenerRecetas() } returns listOf(recetaDePrueba)

        val repositorio = RecetasRepository(listOf(caida, disponible), AlmacenRecetas())

        runTest {
            repositorio.actualizarDesdeServidor() shouldBe true
            repositorio.obtenerRecetas() shouldBe listOf(recetaDePrueba)
        }
    }

    "conservo el recetario local si ninguna dirección responde" {
        val caida = mockk<ApiService>()
        coEvery { caida.obtenerRecetas() } throws IOException("sin conexión")

        val repositorio = RecetasRepository(listOf(caida), AlmacenRecetas())

        runTest {
            repositorio.actualizarDesdeServidor() shouldBe false
            // Las recetas de respaldo que trae la aplicación siguen disponibles.
            repositorio.buscarReceta("empanada_pino") shouldNotBe null
            repositorio.buscarReceta("bombon_relleno") shouldNotBe null
        }
    }

    "encuentro un video por su identificador y sé de qué receta viene" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.obtenerRecetas() } returns listOf(recetaDePrueba)

        val repositorio = RecetasRepository(listOf(servicio), AlmacenRecetas())

        runTest {
            repositorio.actualizarDesdeServidor()
            repositorio.buscarVideo("idDePrueba")?.canal shouldBe "Canal de prueba"
            repositorio.buscarRecetaDelVideo("idDePrueba")?.titulo shouldBe "Receta de prueba"
            repositorio.buscarVideo("noExiste") shouldBe null
        }
    }
})
