package cl.duoc.mastermartini.servidor.modelo;

import java.util.List;

// Entrego un curso de especialidad con sus clases en orden.
public record CursoDto(
        String id,
        String nombre,
        String descripcion,
        String nivel,
        String categoria,
        String categoriaNombre,
        List<ClaseDto> clases) {
}
