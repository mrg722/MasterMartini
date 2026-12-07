package cl.duoc.mastermartini.servidor.repositorio;

import cl.duoc.mastermartini.servidor.entidad.Receta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consulto la tabla de recetas. La busqueda por texto la resuelve la base de datos. */
public interface RecetaRepositorio extends JpaRepository<Receta, Long> {

    Optional<Receta> findByCodigo(String codigo);

    List<Receta> findByCategoriaCodigoOrderByTituloAsc(String codigoCategoria);

    List<Receta> findByVegetarianaTrueOrderByTituloAsc();

    // Busco el texto en el titulo, en la descripcion y en el nombre de los
    // insumos, sin distinguir mayusculas.
    @Query("""
            select distinct r from Receta r
            left join r.productos p
            where lower(r.titulo) like lower(concat('%', :texto, '%'))
               or lower(r.descripcion) like lower(concat('%', :texto, '%'))
               or lower(p.nombre) like lower(concat('%', :texto, '%'))
            order by r.titulo asc
            """)
    List<Receta> buscar(@Param("texto") String texto);
}
