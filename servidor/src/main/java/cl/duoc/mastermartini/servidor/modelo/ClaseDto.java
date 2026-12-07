package cl.duoc.mastermartini.servidor.modelo;

// Entrego una clase de un curso. "receta" queda en null si la clase es teorica.
public record ClaseDto(
        int orden,
        String titulo,
        String descripcion,
        String receta,
        VideoReceta video) {
}
