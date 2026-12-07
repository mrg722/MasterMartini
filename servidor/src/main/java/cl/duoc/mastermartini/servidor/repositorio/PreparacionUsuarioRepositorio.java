package cl.duoc.mastermartini.servidor.repositorio;

import cl.duoc.mastermartini.servidor.entidad.PreparacionUsuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Leo y guardo el avance de preparacion de cada usuario. */
public interface PreparacionUsuarioRepositorio extends JpaRepository<PreparacionUsuario, Long> {

    List<PreparacionUsuario> findByUsuarioOrderByActualizadoDesc(String usuario);

    Optional<PreparacionUsuario> findByUsuarioAndRecetaCodigo(String usuario, String recetaCodigo);
}
