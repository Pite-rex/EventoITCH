package reyes.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

	List<Usuario> findByTipoUsuarioNombreAndEstatus(String nombreTipo, Integer estatus);
	List<Usuario> findByEstatus(Integer estatus);

	List<Usuario> findByTipoUsuarioNombreNotAndEstatus(String nombreTipo, Integer estatus);

	Optional<Usuario> findByIdAndEstatus(Integer id, Integer estatus);

	Optional<Usuario> findByNumeroControlIgnoreCase(String numeroControl);
}