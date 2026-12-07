package cl.duoc.mastermartini.servidor.modelo;

// Entrego el avance guardado de una preparacion.
public record PreparacionDto(
        String usuario,
        String receta,
        int pasoActual,
        boolean completada,
        String actualizado) {
}
