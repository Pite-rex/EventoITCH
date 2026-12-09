package reyes.itch.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.DiaExcepcional;

public interface DiaExcepcionalRepository extends JpaRepository<DiaExcepcional, Integer> {

	List<DiaExcepcional> findByEstatus(Integer estatus);

	List<DiaExcepcional> findByEstatusOrderByFechaAsc(Integer estatus);

	Optional<DiaExcepcional> findByFecha(LocalDate fecha);
}