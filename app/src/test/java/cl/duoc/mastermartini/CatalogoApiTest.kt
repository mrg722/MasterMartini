package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.repository.AlmacenRecetas
import cl.duoc.mastermartini.data.repository.RecetasRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.io.IOException

/**
 * Compruebo los filtros del catálogo: por especialidad y por recetas
 * vegetarianas, con el servicio respondiendo y sin él.
 */
class CatalogoApiTest : StringSpec({

    val cobertura = Producto(
        "cobertura_semiamarga", "Cobertura semiamarga 58%",
        "Cobertura para templado.", "Caja 5 kg", "Coberturas", "chocolateria"
    )

    fun receta(id: String, categoria: String, vegetariana: Boolean) = Receta(
        id = id,
        titulo = "Receta $id",
        minutos = 30,
        dificultad = "Básico",
        descripcion = "Preparación usada solo en las pruebas.",
        ingredientes = listOf("Ingrediente de prueba"),
        pasos = listOf(PasoPreparacion(1, "Paso único", "Detalle del paso.")),
        categoria = categoria,
        categoriaNombre = categoria,
        vegetariana = vegetariana,
        productos = listOf(cobertura)
    )

    val bombon = receta("bombon", "chocolateria", false)
    val queque = receta("queque", "vegetariano", true)

    "guardo también las especialidades que entrega el servicio" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.obtenerRecetas() } returns listOf(bombon, queque)
        coEvery { servicio.obtenerCategorias() } returns listOf(
            Categoria("chocolateria", "Chocolatería", recetas = 1),
            Categoria("vegetariano", "Vegetariano", recetas = 1)
        )
        coEvery { servicio.obtenerCursos() } returns emptyList()

        val repositorio = RecetasRepository(listOf(servicio), AlmacenRecetas())

        runTest {
            repositorio.actualizarDesdeServidor() shouldBe true
            repositorio.obtenerCategorias().map { it.id } shouldBe
                listOf("chocolateria", "vegetariano")
        }
    }

    "pido al servicio las recetas de una especialidad" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.obtenerRecetas(categoria = "chocolateria") } returns listOf(bombon)

        val repositorio = RecetasRepository(listOf(servicio), AlmacenRecetas())

        runTest {
            repositorio.porCategoria("chocolateria") shouldBe listOf(bombon)
        }
    }

    "filtro las vegetarianas en el teléfono cuando el servicio no responde" {
        val servicio = mockk<ApiService>()
        coEvery { servicio.obtenerVegetarianas() } throws IOException("sin conexión")

        val almacen = AlmacenRecetas(recetasIniciales = listOf(bombon, queque))
        val repositorio = RecetasRepository(listOf(servicio), almacen)

        runTest {
            repositorio.vegetarianas() shouldBe listOf(queque)
        }
    }

    "encuentro una receta por el nombre del insumo que usa" {
        bombon.coincideCon("cobertura") shouldBe true
        queque.coincideCon("no existe") shouldBe false
    }
})
