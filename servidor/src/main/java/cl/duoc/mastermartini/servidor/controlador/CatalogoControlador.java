package cl.duoc.mastermartini.servidor.controlador;

import cl.duoc.mastermartini.servidor.modelo.CategoriaDto;
import cl.duoc.mastermartini.servidor.modelo.CursoDto;
import cl.duoc.mastermartini.servidor.modelo.EstadoServicio;
import cl.duoc.mastermartini.servidor.modelo.ProductoDto;
import cl.duoc.mastermartini.servidor.modelo.RecetaDto;
import cl.duoc.mastermartini.servidor.repositorio.CategoriaRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.CursoRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.ProductoRepositorio;
import cl.duoc.mastermartini.servidor.repositorio.RecetaRepositorio;
import cl.duoc.mastermartini.servidor.servicio.Mapeador;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Atiendo las consultas de lectura del catalogo: categorias, insumos, recetas
 * y cursos. Todo sale de la base de datos, nunca de una lista en memoria.
 */
@RestController
@RequestMapping("/api")
@Transactional(readOnly = true)
public class CatalogoControlador {

    private final CategoriaRepositorio categorias;
    private final ProductoRepositorio productos;
    private final RecetaRepositorio recetas;
    private final CursoRepositorio cursos;
    private final Mapeador mapeador;

    public CatalogoControlador(CategoriaRepositorio categorias, ProductoRepositorio productos,
                               RecetaRepositorio recetas, CursoRepositorio cursos,
                               Mapeador mapeador) {
        this.categorias = categorias;
        this.productos = productos;
        this.recetas = recetas;
        this.cursos = cursos;
        this.mapeador = mapeador;
    }

    /** Entrego las especialidades con cuanto contenido tiene cada una. */
    @GetMapping("/categorias")
    public List<CategoriaDto> listarCategorias() {
        return categorias.findAllByOrderByOrdenAsc().stream()
                .map(categoria -> mapeador.aDto(
                        categoria,
                        recetas.findByCategoriaCodigoOrderByTituloAsc(categoria.getCodigo()).size(),
                        cursos.findByCategoriaCodigoOrderByNombreAsc(categoria.getCodigo()).size()))
                .toList();
    }

    /** Entrego los insumos, enteros o filtrados por especialidad. */
    @GetMapping("/productos")
    public List<ProductoDto> listarProductos(@RequestParam(required = false) String categoria) {
        List<cl.duoc.mastermartini.servidor.entidad.Producto> encontrados =
                (categoria == null || categoria.isBlank())
                        ? productos.findAll()
                        : productos.findByCategoriaCodigoOrderByNombreAsc(categoria);
        return encontrados.stream().map(mapeador::aDto).toList();
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoDto> obtenerProducto(@PathVariable String id) {
        return productos.findByCodigo(id)
                .map(mapeador::aDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Entrego las recetas. Acepto tres filtros y los resuelvo aqui en el
     * servidor para no mandar el catalogo entero y que la app lo recorra.
     */
    @GetMapping("/recetas")
    public List<RecetaDto> listarRecetas(@RequestParam(required = false) String buscar,
                                         @RequestParam(required = false) String categoria,
                                         @RequestParam(required = false) Boolean vegetariana) {
        List<cl.duoc.mastermartini.servidor.entidad.Receta> encontradas;
        if (buscar != null && !buscar.isBlank()) {
            encontradas = recetas.buscar(buscar.trim());
        } else if (categoria != null && !categoria.isBlank()) {
            encontradas = recetas.findByCategoriaCodigoOrderByTituloAsc(categoria);
        } else if (Boolean.TRUE.equals(vegetariana)) {
            encontradas = recetas.findByVegetarianaTrueOrderByTituloAsc();
        } else {
            encontradas = recetas.findAll();
        }
        return encontradas.stream().map(mapeador::aDto).toList();
    }

    /** Entrego solo las recetas aptas para cocina vegetariana. */
    @GetMapping("/recetas/vegetarianas")
    public List<RecetaDto> listarVegetarianas() {
        return recetas.findByVegetarianaTrueOrderByTituloAsc().stream()
                .map(mapeador::aDto)
                .toList();
    }

    @GetMapping("/recetas/{id}")
    public ResponseEntity<RecetaDto> obtenerReceta(@PathVariable String id) {
        return recetas.findByCodigo(id)
                .map(mapeador::aDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/cursos")
    public List<CursoDto> listarCursos(@RequestParam(required = false) String categoria) {
        List<cl.duoc.mastermartini.servidor.entidad.Curso> encontrados =
                (categoria == null || categoria.isBlank())
                        ? cursos.findAll()
                        : cursos.findByCategoriaCodigoOrderByNombreAsc(categoria);
        return encontrados.stream().map(mapeador::aDto).toList();
    }

    @GetMapping("/cursos/{id}")
    public ResponseEntity<CursoDto> obtenerCurso(@PathVariable String id) {
        return cursos.findByCodigo(id)
                .map(mapeador::aDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Informo que estoy en linea y cuanto contenido tengo en la base. */
    @GetMapping("/estado")
    public EstadoServicio obtenerEstado() {
        return new EstadoServicio(
                "mastermartini-servidor",
                "H2 en archivo",
                (int) categorias.count(),
                (int) productos.count(),
                (int) recetas.count(),
                (int) cursos.count());
    }
}
