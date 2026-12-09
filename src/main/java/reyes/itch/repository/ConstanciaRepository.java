package reyes.itch.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Constancia;

public interface ConstanciaRepository extends JpaRepository<Constancia, Integer> {

    Optional<Constancia> findByInscripcionId(Integer inscripcionId);
}