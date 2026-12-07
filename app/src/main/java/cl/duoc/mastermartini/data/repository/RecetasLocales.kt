package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.ClaseCurso
import cl.duoc.mastermartini.data.model.Curso
import cl.duoc.mastermartini.data.model.PasoPreparacion
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.Receta
import cl.duoc.mastermartini.data.model.VideoReceta

/**
 * Guardo una copia reducida del catálogo dentro de la aplicación.
 *
 * Existo solo como respaldo: cuando el servicio no responde, la persona ve
 * contenido en vez de una pantalla vacía. El catálogo completo siempre vive en
 * la base de datos del servicio.
 *
 * El contenido es ficticio, como exige el caso: los insumos son del rubro pero
 * no corresponden al catálogo comercial real de la empresa.
 */
internal object RecetasLocales {

    /** Las especialidades del catálogo. */
    val categorias = listOf(
        Categoria("chocolateria", "Chocolatería", "Coberturas, templado y bombonería.", "chocolate", 1, 1),
        Categoria("pasteleria_vitrina", "Pastelería de vitrina", "Tortas y porciones para exhibición.", "torta", 1, 0),
        Categoria("heladeria", "Heladería", "Bases, sorbetes y helados de crema.", "helado", 1, 0),
        Categoria("bolleria", "Bollería", "Masas dulces fermentadas.", "pan_dulce", 0, 0),
        Categoria("masas_hoja", "Masas de hoja", "Hojaldre y laminados.", "hojaldre", 1, 0),
        Categoria("galletas", "Galletas", "Galletería de mantequilla y rellenas.", "galleta", 0, 0),
        Categoria("empanadas", "Empanadas", "Masas y rellenos para empanada.", "empanada", 1, 1),
        Categoria("horneo", "Productos de horneo", "Panadería diaria.", "pan", 0, 0),
        Categoria("vegetariano", "Vegetariano", "Preparaciones sin ingredientes de origen animal.", "hoja", 1, 0)
    )

    private val coberturaSemiamarga = Producto(
        "cobertura_semiamarga", "Cobertura semiamarga 58%",
        "Cobertura de alto contenido de cacao para templado y bañado.",
        "Caja 5 kg", "Coberturas", "chocolateria"
    )
    private val cremaAvellana = Producto(
        "crema_avellana", "Crema de avellanas para relleno",
        "Relleno untuoso listo para usar, estable al corte.",
        "Balde 6 kg", "Rellenos", "chocolateria"
    )
    private val premezclaBrownie = Producto(
        "premezcla_brownie", "Premezcla para brownie",
        "Premezcla de cacao para brownie de vitrina.",
        "Bolsa 10 kg", "Premezclas", "pasteleria_vitrina"
    )
    private val pastaFrutilla = Producto(
        "pasta_frutilla", "Pasta concentrada de frutilla",
        "Pasta saborizante para helados y rellenos.",
        "Pote 3 kg", "Pastas", "heladeria"
    )
    private val margarinaHojaldre = Producto(
        "margarina_hojaldre", "Margarina para hojaldre",
        "Margarina de alto punto de fusión para laminado.",
        "Caja 10 kg", "Grasas", "masas_hoja"
    )
    private val premezclaEmpanada = Producto(
        "premezcla_empanada", "Premezcla para masa de empanada",
        "Premezcla que entrega una masa elástica y fácil de estirar.",
        "Bolsa 10 kg", "Premezclas", "empanadas"
    )
    private val bebidaAvena = Producto(
        "bebida_avena", "Bebida vegetal de avena para pastelería",
        "Reemplaza la leche en masas y cremas.",
        "Caja 12 litros", "Bases", "vegetariano"
    )

    /** Las recetas de respaldo, una por especialidad representativa. */
    val listado = listOf(
        Receta(
            id = "bombon_relleno",
            titulo = "Bombón relleno de avellanas",
            minutos = 90,
            dificultad = "Intermedio",
            descripcion = "Bombón moldeado con cobertura semiamarga y relleno de crema de avellanas.",
            categoria = "chocolateria",
            categoriaNombre = "Chocolatería",
            ingredientes = listOf(
                "Cobertura semiamarga 58%, 1 kg",
                "Crema de avellanas, 400 g",
                "Manteca de cacao, 20 g"
            ),
            pasos = listOf(
                PasoPreparacion(1, "Templa la cobertura", "Funde la cobertura a 45 grados, bájala a 27 sobre mármol y súbela a 31 antes de moldear."),
                PasoPreparacion(2, "Moldea la capa exterior", "Llena el molde de policarbonato, golpea para sacar burbujas y vacía el exceso."),
                PasoPreparacion(3, "Rellena", "Deja cristalizar diez minutos y rellena hasta tres cuartos con la crema de avellanas."),
                PasoPreparacion(4, "Cierra y desmolda", "Tapa con cobertura templada, raspa el excedente y enfría a 16 grados antes de desmoldar.")
            ),
            productos = listOf(coberturaSemiamarga, cremaAvellana),
            video = VideoReceta(
                youtubeId = "jljTmkGSDXg",
                titulo = "¡Bombones de CHOCOLATE caseros, fáciles y deliciosos! | Receta Irresistible 🍫😍  | QUIERO CUPCAKES",
                canal = "Quiero Cupcakes",
                duracion = "10:28"
            )
        ),
        Receta(
            id = "brownie_vitrina",
            titulo = "Brownie de vitrina en placa",
            minutos = 70,
            dificultad = "Básico",
            descripcion = "Brownie denso cortado en porciones para exhibición diaria.",
            categoria = "pasteleria_vitrina",
            categoriaNombre = "Pastelería de vitrina",
            ingredientes = listOf(
                "Premezcla para brownie, 2 kg",
                "Huevo, 600 g",
                "Aceite, 400 g",
                "Agua, 300 g"
            ),
            pasos = listOf(
                PasoPreparacion(1, "Mezcla", "Bate la premezcla con el huevo, el aceite y el agua durante tres minutos a velocidad media."),
                PasoPreparacion(2, "Extiende", "Vacía en placa de 40 por 60 con papel y empareja a un centímetro y medio."),
                PasoPreparacion(3, "Hornea", "Hornea a 180 grados por veinticinco minutos; debe quedar húmedo al centro."),
                PasoPreparacion(4, "Corta", "Enfría por completo antes de cortar en porciones de seis por seis.")
            ),
            productos = listOf(premezclaBrownie),
            video = VideoReceta(
                youtubeId = "tuc5Ez2ISxI",
                titulo = "Brownies: receta original de Palmer´s House",
                canal = "Isabel Vermal",
                duracion = "5:17"
            )
        ),
        Receta(
            id = "sorbete_frutilla",
            titulo = "Sorbete de frutilla",
            minutos = 200,
            dificultad = "Básico",
            descripcion = "Sorbete de fruta sin lácteos, de color intenso.",
            categoria = "heladeria",
            categoriaNombre = "Heladería",
            vegetariana = true,
            ingredientes = listOf(
                "Pasta de frutilla, 400 g",
                "Agua, 2 litros",
                "Azúcar, 500 g"
            ),
            pasos = listOf(
                PasoPreparacion(1, "Prepara el jarabe", "Calienta el agua con el azúcar hasta disolver y enfría."),
                PasoPreparacion(2, "Incorpora la pasta", "Agrega la pasta de frutilla y mezcla hasta integrar."),
                PasoPreparacion(3, "Mantecado", "Mantécala y conserva a menos 14 grados.")
            ),
            productos = listOf(pastaFrutilla),
            video = VideoReceta(
                youtubeId = "RSTlsi0zBek",
                titulo = "HELADO DE FRESA CASERO CON SOLO 3 INGREDIENTES + VÁMONOS DE PASEO 🌊 | POSTRES CON IXCHEL",
                canal = "Postres con Ixchel",
                duracion = "3:35"
            )
        ),
        Receta(
            id = "hojaldre_base",
            titulo = "Masa de hoja básica",
            minutos = 300,
            dificultad = "Avanzado",
            descripcion = "Hojaldre de seis vueltas simples, base de toda la línea laminada.",
            categoria = "masas_hoja",
            categoriaNombre = "Masas de hoja",
            vegetariana = true,
            ingredientes = listOf(
                "Harina, 2 kg",
                "Margarina para hojaldre, 1,2 kg",
                "Agua fría, 900 g",
                "Sal, 40 g"
            ),
            pasos = listOf(
                PasoPreparacion(1, "Prepara el amasijo", "Mezcla harina, agua y sal sin desarrollar gluten y deja reposar en frío."),
                PasoPreparacion(2, "Empasta", "Encierra la margarina en el amasijo y estira a un centímetro."),
                PasoPreparacion(3, "Da las vueltas", "Realiza seis vueltas simples con veinte minutos de frío entre cada una."),
                PasoPreparacion(4, "Reposa antes de usar", "Deja la masa en frío dos horas antes de cortar las piezas.")
            ),
            productos = listOf(margarinaHojaldre),
            video = VideoReceta(
                youtubeId = "SqhCHnB7H-w",
                titulo = "HOJALDRE CASERO PARA PRINCIPIANTES",
                canal = "Cocina fácil con MJ",
                duracion = "5:53"
            )
        ),
        Receta(
            id = "empanada_pino",
            titulo = "Empanada de pino de horno",
            minutos = 120,
            dificultad = "Intermedio",
            descripcion = "Empanada de horno con masa de premezcla y relleno de pino.",
            categoria = "empanadas",
            categoriaNombre = "Empanadas",
            ingredientes = listOf(
                "Premezcla para masa de empanada, 2 kg",
                "Agua tibia, 800 g",
                "Carne de vacuno molida, 1 kg",
                "Cebolla, 1,5 kg",
                "Huevo duro y aceituna"
            ),
            pasos = listOf(
                PasoPreparacion(1, "Prepara el pino", "Sofríe la cebolla en cubos pequeños, agrega la carne y condimenta; deja enfriar."),
                PasoPreparacion(2, "Arma la masa", "Mezcla la premezcla con el agua tibia y amasa hasta obtener una masa elástica."),
                PasoPreparacion(3, "Arma las empanadas", "Estira discos de quince centímetros, rellena y cierra con pliegue."),
                PasoPreparacion(4, "Hornea", "Pinta con huevo y hornea a 200 grados por veinte minutos.")
            ),
            productos = listOf(premezclaEmpanada),
            video = VideoReceta(
                youtubeId = "W5SLPDdEa70",
                titulo = "PINO PARA EMPANADA CHILENA. Así se hace el PINO MÁS DELICIOSO para rellenar la empanada perfecta.",
                canal = "Alvaro Barrientos Montero",
                duracion = "14:37"
            )
        ),
        Receta(
            id = "queque_vegano",
            titulo = "Queque vegano de vainilla",
            minutos = 85,
            dificultad = "Básico",
            descripcion = "Queque sin huevo ni lácteos, con bebida de avena.",
            categoria = "vegetariano",
            categoriaNombre = "Vegetariano",
            vegetariana = true,
            ingredientes = listOf(
                "Harina, 1 kg",
                "Bebida vegetal de avena, 700 ml",
                "Aceite, 300 g",
                "Azúcar, 600 g"
            ),
            pasos = listOf(
                PasoPreparacion(1, "Mezcla los secos", "Junta la harina, el azúcar y el polvo de hornear en un bol."),
                PasoPreparacion(2, "Agrega los líquidos", "Incorpora la bebida de avena y el aceite; mezcla sin batir de más."),
                PasoPreparacion(3, "Hornea", "Vacía en molde y hornea a 175 grados por cuarenta minutos.")
            ),
            productos = listOf(bebidaAvena),
            video = VideoReceta(
                youtubeId = "B6OiyZD6NUA",
                titulo = "BIZCOCHO VEGANO DE VAINILLA | RECETA FACIL | FELIZMENTE DULCE",
                canal = "Karla | Felizmente Dulce",
                duracion = "7:15"
            )
        )
    )

    /** Los cursos de respaldo, apoyados en las recetas de arriba. */
    val cursos = listOf(
        Curso(
            id = "curso_chocolateria",
            titulo = "Chocolatería desde el templado",
            descripcion = "Ruta completa de chocolatería: curva de temperatura, moldeado y bombonería rellena.",
            nivel = "Básico",
            categoria = "chocolateria",
            categoriaNombre = "Chocolatería",
            clases = listOf(
                ClaseCurso(1, "La curva de templado", "Por qué se templa el chocolate y cómo medir cada etapa."),
                ClaseCurso(2, "Bombón relleno", "Capa exterior, relleno y cierre sin fugas.", "bombon_relleno")
            )
        ),
        Curso(
            id = "curso_empanadas",
            titulo = "Empanadas de horno y fritas",
            descripcion = "Masa, relleno y cierre para producción de empanada en volumen.",
            nivel = "Básico",
            categoria = "empanadas",
            categoriaNombre = "Empanadas",
            clases = listOf(
                ClaseCurso(
                    1, "Empanada de pino", "Pino frío, armado y horneado.", "empanada_pino",
                    VideoReceta("BaqZU8LIClc", "Empanada de pino chilena, receta completa", "Video técnico de referencia")
                )
            )
        )
    )
}
