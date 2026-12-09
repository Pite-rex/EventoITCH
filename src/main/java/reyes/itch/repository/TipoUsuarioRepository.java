package reyes.itch.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.TipoUsuario;

public interface TipoUsuarioRepository extends JpaRepository<TipoUsuario, Integer> {

	Optional<TipoUsuario> findByNombre(String nombre);
}