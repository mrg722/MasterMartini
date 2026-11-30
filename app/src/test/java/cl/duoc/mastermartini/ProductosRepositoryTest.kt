package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.remote.ProductoRemoto
import cl.duoc.mastermartini.data.remote.ProductosApiService
import cl.duoc.mastermartini.data.remote.RespuestaProducto
import cl.duoc.mastermartini.data.repository.ProductosRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import java.io.IOException

/**
 * Compruebo que el repositorio de productos traduzca bien la respuesta del
 * servicio público y que distinga entre "no existe" y "falló la consulta".
 */
class ProductosRepositoryTest : StringSpec({

    "traduzco la respuesta del servicio al modelo de la aplicación" {
        val api = mockk<ProductosApiService>()
        coEvery { api.obtenerProducto(any(), any(), any()) } returns RespuestaProducto(
            code = "3017620422003",
            status = 1,
            producto = ProductoRemoto(
                nombre = "Nutella",
                marcas = "Ferrero",
                cantidad = "400 g",
                ingredientes = "AZÚCAR, ACEITE VEGETAL, AVELLANAS",
                notaNutricional = "e"
            )
        )

        val repositorio = ProductosRepository(api)

        runTest {
            val producto = repositorio.buscarPorCodigo("3017620422003")
            producto?.nombre shouldBe "Nutella"
            producto?.marca shouldBe "Ferrero"
            producto?.cantidad shouldBe "400 g"
            producto?.tieneIngredientes shouldBe true
            // La nota viene en minúscula desde el servicio y la muestro en mayúscula.
            producto?.notaNutricional shouldBe "E"
        }
    }

    "devuelvo nulo cuando el servicio no tiene el producto" {
        val api = mockk<ProductosApiService>()
        coEvery { api.obtenerProducto(any(), any(), any()) } returns RespuestaProducto(
            code = "0000000000000",
            status = 0,
            producto = null
        )

        val repositorio = ProductosRepository(api)

        runTest {
            repositorio.buscarPorCodigo("0000000000000") shouldBe null
        }
    }

    "dejo subir el error cuando la consulta falla" {
        val api = mockk<ProductosApiService>()
        coEvery { api.obtenerProducto(any(), any(), any()) } throws IOException("sin conexión")

        val repositorio = ProductosRepository(api)

        runTest {
            shouldThrow<IOException> { repositorio.buscarPorCodigo("3017620422003") }
        }
    }

    "relleno el código cuando el servicio no lo devuelve" {
        val api = mockk<ProductosApiService>()
        coEvery { api.obtenerProducto(any(), any(), any()) } returns RespuestaProducto(
            code = null,
            status = 1,
            producto = ProductoRemoto(nombre = "Producto sin código")
        )

        val repositorio = ProductosRepository(api)

        runTest {
            repositorio.buscarPorCodigo(" 7801234567890 ")?.codigo shouldBe "7801234567890"
        }
    }
})
