package cl.duoc.mastermartini.servidor.repositorio;

import cl.duoc.mastermartini.servidor.entidad.Producto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Consulto la tabla de insumos, entera o filtrada por categoria. */
public interface ProductoRepositorio extends JpaRepository<Producto, Long> {

    List<Producto> findByCategoriaCodigoOrderByNombreAsc(String codigoCategoria);

    Optional<Producto> findByCodigo(String codigo);
}
