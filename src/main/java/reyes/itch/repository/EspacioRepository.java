package reyes.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Espacio;

public interface EspacioRepository extends JpaRepository<Espacio, Integer> {

    List<Espacio> findByEstatus(Integer estatus);

    List<Espacio> findByNombreContainingIgnoreCaseAndEstatus(String nombre, Integer estatus);

    Optional<Espacio> findByIdAndEstatus(Integer id, Integer estatus);

    Optional<Espacio> findByNombreIgnoreCase(String nombre);
}
