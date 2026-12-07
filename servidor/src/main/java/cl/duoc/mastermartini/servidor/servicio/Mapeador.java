package cl.duoc.mastermartini.servidor.servicio;

import cl.duoc.mastermartini.servidor.entidad.Categoria;
import cl.duoc.mastermartini.servidor.entidad.Clase;
import cl.duoc.mastermartini.servidor.entidad.Curso;
import cl.duoc.mastermartini.servidor.entidad.PreparacionUsuario;
import cl.duoc.mastermartini.servidor.entidad.Producto;
import cl.duoc.mastermartini.servidor.entidad.Receta;
import cl.duoc.mastermartini.servidor.modelo.CategoriaDto;
import cl.duoc.mastermartini.servidor.modelo.ClaseDto;
import cl.duoc.mastermartini.servidor.modelo.CursoDto;
import cl.duoc.mastermartini.servidor.modelo.PasoPreparacionDto;
import cl.duoc.mastermartini.servidor.modelo.PreparacionDto;
import cl.duoc.mastermartini.servidor.modelo.ProductoDto;
import cl.duoc.mastermartini.servidor.modelo.RecetaDto;
import cl.duoc.mastermartini.servidor.modelo.VideoReceta;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Traduzco las entidades de la base de datos a los objetos que viajan en el
 * JSON. Lo hago en un solo lugar para que las tablas no se filtren hacia la app.
 */
@Component
public class Mapeador {

    public CategoriaDto aDto(Categoria categoria, int recetas, int cursos) {
        return new CategoriaDto(
                categoria.getCodigo(),
                categoria.getNombre(),
                categoria.getDescripcion(),
                categoria.getIcono(),
                recetas,
                cursos);
    }

    public ProductoDto aDto(Producto producto) {
        return new ProductoDto(
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getFormato(),
                producto.getLinea(),
                producto.getCategoria().getCodigo());
    }

    public RecetaDto aDto(Receta receta) {
        List<ProductoDto> productos = receta.getProductos().stream()
                .map(this::aDto)
                .toList();
        List<PasoPreparacionDto> pasos = receta.getPasos().stream()
                .map(paso -> new PasoPreparacionDto(paso.getOrden(), paso.getTitulo(), paso.getDetalle()))
                .toList();
        return new RecetaDto(
                receta.getCodigo(),
                receta.getTitulo(),
                receta.getDescripcion(),
                receta.getMinutos(),
                receta.getDificultad(),
                receta.isVegetariana(),
                receta.getCategoria().getCodigo(),
                receta.getCategoria().getNombre(),
                receta.getIngredientes(),
                productos,
                pasos,
                videoDe(receta));
    }

    public CursoDto aDto(Curso curso) {
        List<ClaseDto> clases = curso.getClases().stream()
                .map(this::aDto)
                .toList();
        return new CursoDto(
                curso.getCodigo(),
                curso.getNombre(),
                curso.getDescripcion(),
                curso.getNivel(),
                curso.getCategoria().getCodigo(),
                curso.getCategoria().getNombre(),
                clases);
    }

    public ClaseDto aDto(Clase clase) {
        Receta receta = clase.getReceta();
        return new ClaseDto(
                clase.getOrden(),
                clase.getTitulo(),
                clase.getDescripcion(),
                receta == null ? null : receta.getCodigo(),
                receta == null ? null : videoDe(receta));
    }

    public PreparacionDto aDto(PreparacionUsuario preparacion) {
        return new PreparacionDto(
                preparacion.getUsuario(),
                preparacion.getRecetaCodigo(),
                preparacion.getPasoActual(),
                preparacion.isCompletada(),
                preparacion.getActualizado().toString());
    }

    // Devuelvo null cuando la receta todavia no tiene material audiovisual, para
    // que la app sepa que no debe mostrar el reproductor.
    private VideoReceta videoDe(Receta receta) {
        if (receta.getVideoYoutubeId() == null || receta.getVideoYoutubeId().isBlank()) {
            return null;
        }
        return new VideoReceta(
                receta.getVideoYoutubeId(),
                receta.getVideoTitulo(),
                receta.getVideoCanal(),
                receta.getVideoDuracion());
    }
}
