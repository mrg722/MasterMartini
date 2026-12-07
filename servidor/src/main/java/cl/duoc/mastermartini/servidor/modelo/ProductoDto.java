package cl.duoc.mastermartini.servidor.modelo;

// Entrego un insumo de Master Martini con su linea y su formato de venta.
public record ProductoDto(
        String id,
        String nombre,
        String descripcion,
        String formato,
        String linea,
        String categoria) {
}
