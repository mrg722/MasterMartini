package cl.duoc.mastermartini.servidor.controlador;

import cl.duoc.mastermartini.servidor.modelo.EstadoServicio;
import cl.duoc.mastermartini.servidor.modelo.Receta;
import cl.duoc.mastermartini.servidor.repositorio.RecetaRepositorio;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Atiendo las peticiones REST de la app Android y respondo en JSON.
@RestController
@RequestMapping("/api")
public class RecetaControlador {

    private final RecetaRepositorio repositorio;

    // Recibo el repositorio para no guardar los datos dentro de mí.
    public RecetaControlador(RecetaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    // Respondo con las recetas. Si llega el parámetro "buscar", filtro aquí en el
    // servidor en vez de mandar el recetario completo y que la app lo recorra.
    @GetMapping("/recetas")
    public List<Receta> listarRecetas(@RequestParam(required = false) String buscar) {
        return repositorio.buscar(buscar);
    }

    // Respondo con una receta puntual, o con 404 si no la encuentro.
    @GetMapping("/recetas/{id}")
    public ResponseEntity<Receta> obtenerReceta(@PathVariable String id) {
        return repositorio.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Informo que estoy en línea y cuántas recetas estoy sirviendo.
    @GetMapping("/estado")
    public EstadoServicio obtenerEstado() {
        return new EstadoServicio("mastermartini-servidor", repositorio.contar());
    }
}
