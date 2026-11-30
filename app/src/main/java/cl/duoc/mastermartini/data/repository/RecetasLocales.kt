package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.VideoReceta

/**
 * Guardo la copia del recetario que viaja dentro de la aplicación.
 *
 * La uso cuando el servicio de recetas no está disponible, para que el catálogo
 * nunca quede vacío. Cada video que aparece aquí está verificado y documentado
 * en `recursos/videos-recetas/README.md`.
 */
internal object RecetasLocales {

    val listado = listOf(
        Receta(
            id = "empanadas_pino",
            titulo = "Empanadas de pino",
            minutos = 70,
            dificultad = "Fácil",
            descripcion = "Masa horneada rellena de carne, cebolla, huevo y aceituna.",
            ingredientes = listOf("Masa para empanadas", "Carne picada", "Cebolla", "Huevo duro", "Aceitunas", "Pasas"),
            pasos = listOf(
                PasoPreparacion("Prepara el pino", "Cocina la cebolla y la carne hasta que estén bien cocidas."),
                PasoPreparacion("Rellena la masa", "Agrega pino, huevo, aceituna y pasas a cada disco de masa."),
                PasoPreparacion("Hornea", "Cierra las empanadas y hornéalas hasta que estén doradas.")
            ),
            video = VideoReceta(
                youtubeId = "BaqZU8LIClc",
                titulo = "Empanada de pino chilena · receta completa",
                canal = "Javiera Reymont",
                duracion = "13 min"
            ),
            videoComplementario = VideoReceta(
                youtubeId = "OTsHlTlPcAE",
                titulo = "Preparación del pino en 1 minuto",
                canal = "Ricky Cocina",
                duracion = "1 min"
            )
        ),
        Receta(
            id = "porotos_granados",
            titulo = "Porotos granados con mazamorra",
            minutos = 50,
            dificultad = "Fácil",
            descripcion = "Guiso de porotos frescos, zapallo y choclo molido.",
            ingredientes = listOf("Porotos granados", "Zapallo", "Choclo", "Albahaca", "Cebolla", "Ajo"),
            pasos = listOf(
                PasoPreparacion("Cocina los porotos", "Hierve los porotos con zapallo hasta que estén blandos."),
                PasoPreparacion("Prepara la mazamorra", "Muele el choclo y mézclalo con albahaca."),
                PasoPreparacion("Integra y sirve", "Agrega la mazamorra a la olla, cocina unos minutos y sirve caliente.")
            ),
            video = VideoReceta(
                youtubeId = "PHTveSdrBdk",
                titulo = "Porotos granados con mazamorra (cocina chilena)",
                canal = "Slucook"
            )
        ),
        Receta(
            id = "pastel_choclo",
            titulo = "Pastel de choclo",
            minutos = 75,
            dificultad = "Media",
            descripcion = "Preparación horneada de choclo molido sobre pino de carne y pollo.",
            ingredientes = listOf("Choclo", "Carne picada", "Pollo", "Cebolla", "Huevo duro", "Aceitunas"),
            pasos = listOf(
                PasoPreparacion("Prepara el pino", "Cocina carne, cebolla y aliños hasta formar el relleno."),
                PasoPreparacion("Muele el choclo", "Procesa el choclo con albahaca hasta obtener una pasta."),
                PasoPreparacion("Arma el pastel", "Dispón el relleno en una fuente y cúbrelo con choclo."),
                PasoPreparacion("Hornea", "Hornea hasta que la cubierta quede dorada.")
            ),
            video = VideoReceta(
                youtubeId = "ZV4WS3AlAS0",
                titulo = "Pastel de choclo",
                canal = "Jon Michelena"
            )
        ),
        Receta(
            id = "cazuela_vacuno",
            titulo = "Cazuela de vacuno",
            minutos = 60,
            dificultad = "Fácil",
            descripcion = "Caldo de carne con papas, zapallo, choclo y verduras.",
            ingredientes = listOf("Asado de tira", "Papas", "Zapallo", "Choclo", "Zanahoria", "Porotos verdes"),
            pasos = listOf(
                PasoPreparacion("Cocina la carne", "Hierve la carne con cebolla y aliños hasta formar un caldo."),
                PasoPreparacion("Agrega verduras", "Incorpora papas, zapallo, zanahoria y choclo."),
                PasoPreparacion("Termina la cocción", "Añade porotos verdes y cocina hasta que todo esté blando.")
            ),
            video = VideoReceta(
                youtubeId = "Bz2A99mpa8A",
                titulo = "Cazuela chilena de vacuno en olla a presión",
                canal = "Magefesa MGF"
            )
        ),
        Receta(
            id = "charquican",
            titulo = "Charquicán",
            minutos = 45,
            dificultad = "Fácil",
            descripcion = "Guiso de carne, papas, zapallo y choclo.",
            ingredientes = listOf("Carne en cubos", "Papas", "Zapallo", "Choclo", "Cebolla", "Ajo"),
            pasos = listOf(
                PasoPreparacion("Sofríe la carne", "Cocina la carne con cebolla y ajo."),
                PasoPreparacion("Incorpora verduras", "Agrega papas, zapallo y caldo hasta que hiervan."),
                PasoPreparacion("Termina el guiso", "Añade el choclo y cocina hasta que las verduras estén tiernas.")
            ),
            video = VideoReceta(
                youtubeId = "Bgob5Lje4Js",
                titulo = "Receta fácil de charquicán",
                canal = "Silvana Cocina",
                duracion = "Menos de 6 min"
            )
        )
    )
}
