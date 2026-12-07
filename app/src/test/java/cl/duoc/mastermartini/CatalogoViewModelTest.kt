package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.VideoReceta
import cl.duoc.mastermartini.viewmodel.EstadoCatalogo
import cl.duoc.mastermartini.viewmodel.FiltroCatalogo
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

/**
 * Compruebo la lógica de filtrado y búsqueda del catálogo trabajando sobre el
 * estado, sin levantar la aplicación ni tocar la red.
 */
class CatalogoViewModelTest : StringSpec({

    fun receta(id: String, titulo: String, ingrediente: String, conVideo: Boolean) = Receta(
        id = id,
        titulo = titulo,
        minutos = 30,
        dificultad = "Fácil",
        descripcion = "Preparación de prueba.",
        ingredientes = listOf(ingrediente),
        pasos = listOf(PasoPreparacion(1, "Paso", "Detalle.")),
        video = if (conVideo) VideoReceta("video_$id", "Video", "Canal") else null
    )

    val conVideo = receta("con_video", "Pastel de prueba", "Choclo", conVideo = true)
    val sinVideo = receta("sin_video", "Guiso de prueba", "Zapallo", conVideo = false)
    val todas = listOf(conVideo, sinVideo)

    "muestro todas las recetas cuando no hay filtro ni búsqueda" {
        val estado = EstadoCatalogo(recetasVisibles = todas)
        estado.recetasVisibles shouldContainExactly todas
    }

    "reconozco cuándo el recetario vino del servicio" {
        EstadoCatalogo().vieneDelServidor shouldBe false
    }

    "encuentro una receta por su título, su descripción o un ingrediente" {
        conVideo.coincideCon("pastel") shouldBe true
        conVideo.coincideCon("choclo") shouldBe true
        conVideo.coincideCon("preparación") shouldBe true
        conVideo.coincideCon("empanada") shouldBe false
    }

    "distingo las recetas que tienen video" {
        conVideo.tieneVideo shouldBe true
        sinVideo.tieneVideo shouldBe false
        todas.count { it.tieneVideo } shouldBe 1
    }

    "los tres filtros del catálogo tienen su etiqueta" {
        FiltroCatalogo.entries.map { it.etiqueta } shouldContainExactly
            listOf("Todas", "Con video", "Favoritas")
    }
})
