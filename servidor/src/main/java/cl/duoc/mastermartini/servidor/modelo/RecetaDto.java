package cl.duoc.mastermartini.servidor.modelo;

import java.util.List;

// Entrego una receta completa: su ficha, sus pasos y los insumos que usa.
public record RecetaDto(
        String id,
        String titulo,
        String descripcion,
        int minutos,
        String dificultad,
        boolean vegetariana,
        String categoria,
        String categoriaNombre,
        List<String> ingredientes,
        List<ProductoDto> productos,
        List<PasoPreparacionDto> pasos,
        VideoReceta video) {
}
