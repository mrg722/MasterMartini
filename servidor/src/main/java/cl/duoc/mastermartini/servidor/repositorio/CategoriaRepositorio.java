package cl.duoc.mastermartini.servidor.repositorio;

import cl.duoc.mastermartini.servidor.entidad.Categoria;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consulto la tabla de categorias. Spring arma las consultas por mi. */
public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {

    List<Categoria> findAllByOrderByOrdenAsc();

    Optional<Categoria> findByCodigo(String codigo);
}
