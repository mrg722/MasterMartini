package cl.duoc.mastermartini.servidor.modelo;

// Informo que estoy en linea y cuanto contenido tengo cargado en la base.
public record EstadoServicio(
        String servicio,
        String baseDatos,
        int categorias,
        int productos,
        int recetas,
        int cursos) {
}
