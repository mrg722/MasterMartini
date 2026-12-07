package cl.duoc.mastermartini.servidor.controlador;

import cl.duoc.mastermartini.servidor.entidad.PreparacionUsuario;
import cl.duoc.mastermartini.servidor.modelo.AvanceSolicitud;
import cl.duoc.mastermartini.servidor.modelo.PreparacionDto;
import cl.duoc.mastermartini.servidor.repositorio.PreparacionUsuarioRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.RecetaRepositorio;
import cl.duoc.mastermartini.servidor.servicio.Mapeador;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Atiendo el avance de preparacion de cada usuario. Soy la unica parte del
 * servicio que escribe en la base a peticion de la app.
 */
@RestController
@RequestMapping("/api/preparaciones")
public class PreparacionControlador {

    private final PreparacionUsuarioRepositorio preparaciones;
    private final RecetaRepositorio recetas;
    private final Mapeador mapeador;

    public PreparacionControlador(PreparacionUsuarioRepositorio preparaciones,
                                  RecetaRepositorio recetas, Mapeador mapeador) {
        this.preparaciones = preparaciones;
        this.recetas = recetas;
        this.mapeador = mapeador;
    }

    /** Devuelvo todo el avance guardado de un usuario. */
    @GetMapping("/{usuario}")
    @Transactional(readOnly = true)
    public List<PreparacionDto> listarDeUsuario(@PathVariable String usuario) {
        return preparaciones.findByUsuarioOrderByActualizadoDesc(usuario).stream()
                .map(mapeador::aDto)
                .toList();
    }

    /** Devuelvo el avance de un usuario en una receta puntual. */
    @GetMapping("/{usuario}/{receta}")
    @Transactional(readOnly = true)
    public ResponseEntity<PreparacionDto> obtener(@PathVariable String usuario,
                                                  @PathVariable String receta) {
        return preparaciones.findByUsuarioAndRecetaCodigo(usuario, receta)
                .map(mapeador::aDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Guardo el avance que me manda la app. Si ya existe un registro para ese
     * usuario y esa receta lo actualizo, y si no lo creo.
     */
    @PostMapping
    @Transactional
    public ResponseEntity<PreparacionDto> guardar(@Valid @RequestBody AvanceSolicitud solicitud) {
        // No acepto avance sobre una receta que no existe en el catalogo.
        if (recetas.findByCodigo(solicitud.receta()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        PreparacionUsuario preparacion = preparaciones
                .findByUsuarioAndRecetaCodigo(solicitud.usuario(), solicitud.receta())
                .orElseGet(() -> new PreparacionUsuario(solicitud.usuario(), solicitud.receta()));
        preparacion.registrarAvance(solicitud.pasoActual(), solicitud.completada());
        return ResponseEntity.ok(mapeador.aDto(preparaciones.save(preparacion)));
    }
}
