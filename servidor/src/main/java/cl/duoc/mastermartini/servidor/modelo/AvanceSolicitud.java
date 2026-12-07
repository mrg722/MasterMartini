package cl.duoc.mastermartini.servidor.modelo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Recibo lo que la app me manda cuando guarda su avance en una receta.
 * Valido aqui para no dejar entrar datos incompletos a la base.
 */
public record AvanceSolicitud(
        @NotBlank String usuario,
        @NotBlank String receta,
        @Min(0) int pasoActual,
        boolean completada) {
}
