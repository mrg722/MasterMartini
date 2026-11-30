package cl.duoc.mastermartini.servidor.repositorio;

import cl.duoc.mastermartini.servidor.modelo.PasoPreparacion;
import cl.duoc.mastermartini.servidor.modelo.Receta;
import cl.duoc.mastermartini.servidor.modelo.VideoReceta;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Repository;

// Guardo en memoria las recetas del recetario y las entrego cuando me las piden.
@Repository
public class RecetaRepositorio {

    // Mantengo la lista fija de recetas que conoce la aplicación.
    private final List<Receta> recetas = List.of(
            new Receta(
                    "empanadas_pino",
                    "Empanadas de pino",
                    70,
                    "Fácil",
                    "Masa horneada rellena de carne, cebolla, huevo y aceituna.",
                    List.of("Masa para empanadas", "Carne picada", "Cebolla", "Huevo duro", "Aceitunas", "Pasas"),
                    List.of(
                            new PasoPreparacion("Prepara el pino",
                                    "Cocina la cebolla y la carne hasta que estén bien cocidas."),
                            new PasoPreparacion("Rellena la masa",
                                    "Agrega pino, huevo, aceituna y pasas a cada disco de masa."),
                            new PasoPreparacion("Hornea",
                                    "Cierra las empanadas y hornéalas hasta que estén doradas.")),
                    new VideoReceta("BaqZU8LIClc", "Empanada de pino chilena · receta completa",
                            "Javiera Reymont", "13 min"),
                    new VideoReceta("OTsHlTlPcAE", "Preparación del pino en 1 minuto",
                            "Ricky Cocina", "1 min")),
            new Receta(
                    "porotos_granados",
                    "Porotos granados con mazamorra",
                    50,
                    "Fácil",
                    "Guiso de porotos frescos, zapallo y choclo molido.",
                    List.of("Porotos granados", "Zapallo", "Choclo", "Albahaca", "Cebolla", "Ajo"),
                    List.of(
                            new PasoPreparacion("Cocina los porotos",
                                    "Hierve los porotos con zapallo hasta que estén blandos."),
                            new PasoPreparacion("Prepara la mazamorra",
                                    "Muele el choclo y mézclalo con albahaca."),
                            new PasoPreparacion("Integra y sirve",
                                    "Agrega la mazamorra a la olla, cocina unos minutos y sirve caliente.")),
                    new VideoReceta("PHTveSdrBdk", "Porotos granados con mazamorra (cocina chilena)",
                            "Slucook", "Duración no verificada"),
                    null),
            new Receta(
                    "pastel_choclo",
                    "Pastel de choclo",
                    75,
                    "Media",
                    "Preparación horneada de choclo molido sobre pino de carne y pollo.",
                    List.of("Choclo", "Carne picada", "Pollo", "Cebolla", "Huevo duro", "Aceitunas"),
                    List.of(
                            new PasoPreparacion("Prepara el pino",
                                    "Cocina carne, cebolla y aliños hasta formar el relleno."),
                            new PasoPreparacion("Muele el choclo",
                                    "Procesa el choclo con albahaca hasta obtener una pasta."),
                            new PasoPreparacion("Arma el pastel",
                                    "Dispón el relleno en una fuente y cúbrelo con choclo."),
                            new PasoPreparacion("Hornea",
                                    "Hornea hasta que la cubierta quede dorada.")),
                    new VideoReceta("ZV4WS3AlAS0", "Pastel de choclo",
                            "Jon Michelena", "Duración no verificada"),
                    null),
            new Receta(
                    "cazuela_vacuno",
                    "Cazuela de vacuno",
                    60,
                    "Fácil",
                    "Caldo de carne con papas, zapallo, choclo y verduras.",
                    List.of("Asado de tira", "Papas", "Zapallo", "Choclo", "Zanahoria", "Porotos verdes"),
                    List.of(
                            new PasoPreparacion("Cocina la carne",
                                    "Hierve la carne con cebolla y aliños hasta formar un caldo."),
                            new PasoPreparacion("Agrega verduras",
                                    "Incorpora papas, zapallo, zanahoria y choclo."),
                            new PasoPreparacion("Termina la cocción",
                                    "Añade porotos verdes y cocina hasta que todo esté blando.")),
                    new VideoReceta("Bz2A99mpa8A", "Cazuela chilena de vacuno en olla a presión",
                            "Magefesa MGF", "Duración no verificada"),
                    null),
            new Receta(
                    "charquican",
                    "Charquicán",
                    45,
                    "Fácil",
                    "Guiso de carne, papas, zapallo y choclo.",
                    List.of("Carne en cubos", "Papas", "Zapallo", "Choclo", "Cebolla", "Ajo"),
                    List.of(
                            new PasoPreparacion("Sofríe la carne",
                                    "Cocina la carne con cebolla y ajo."),
                            new PasoPreparacion("Incorpora verduras",
                                    "Agrega papas, zapallo y caldo hasta que hiervan."),
                            new PasoPreparacion("Termina el guiso",
                                    "Añade el choclo y cocina hasta que las verduras estén tiernas.")),
                    new VideoReceta("Bgob5Lje4Js", "Receta fácil de charquicán",
                            "Silvana Cocina", "Menos de 6 min"),
                    null));

    // Entrego todas las recetas que tengo cargadas.
    public List<Receta> listarTodas() {
        return recetas;
    }

    // Busco una receta por su identificador y la devuelvo solo si existe.
    public Optional<Receta> buscarPorId(String id) {
        return recetas.stream().filter(receta -> receta.id().equals(id)).findFirst();
    }

    // Busco por título, descripción o ingrediente, sin distinguir mayúsculas ni tildes.
    public List<Receta> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return recetas;
        }
        String buscado = normalizar(texto);
        return recetas.stream()
                .filter(receta -> coincide(receta, buscado))
                .toList();
    }

    // Reviso si el texto aparece en el título, la descripción o algún ingrediente.
    private boolean coincide(Receta receta, String buscado) {
        if (normalizar(receta.titulo()).contains(buscado)) {
            return true;
        }
        if (normalizar(receta.descripcion()).contains(buscado)) {
            return true;
        }
        return receta.ingredientes().stream()
                .anyMatch(ingrediente -> normalizar(ingrediente).contains(buscado));
    }

    // Paso el texto a minúsculas y le quito las tildes, para que "charquican" encuentre "Charquicán".
    private String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim();
    }

    // Cuento cuántas recetas tengo disponibles.
    public int contar() {
        return recetas.size();
    }
}
