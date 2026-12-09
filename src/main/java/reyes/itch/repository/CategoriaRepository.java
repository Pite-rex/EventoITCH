package reyes.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

	List<Categoria> findByEstatus(Integer estatus);

	List<Categoria> findByNombreContainingIgnoreCaseAndEstatus(String nombre, Integer estatus);

	Optional<Categoria> findByIdAndEstatus(Integer id, Integer estatus);

	Optional<Categoria> findByNombreIgnoreCase(String nombre);
}