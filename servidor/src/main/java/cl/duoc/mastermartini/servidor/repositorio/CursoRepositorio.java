package cl.duoc.mastermartini.servidor.repositorio;

import cl.duoc.mastermartini.servidor.entidad.Curso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consulto la tabla de cursos de especialidad. */
public interface CursoRepositorio extends JpaRepository<Curso, Long> {

    Optional<Curso> findByCodigo(String codigo);

    List<Curso> findByCategoriaCodigoOrderByNombreAsc(String codigoCategoria);
}
