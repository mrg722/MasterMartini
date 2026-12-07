package cl.duoc.mastermartini.servidor.modelo;

// Entrego una especialidad del catalogo tal como la necesita la app.
public record CategoriaDto(
        String id,
        String nombre,
        String descripcion,
        String icono,
        int recetas,
        int cursos) {
}
