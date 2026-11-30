package cl.duoc.mastermartini.servidor.modelo;

import java.util.List;

// Reúno todos los datos de una receta tal como los espera la app Android.
public record Receta(
        String id,
        String titulo,
        int minutos,
        String dificultad,
        String descripcion,
        List<String> ingredientes,
        List<PasoPreparacion> pasos,
        VideoReceta video,
        VideoReceta videoComplementario) {
}
