package reyes.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Integer> {

	List<Notificacion> findByEstatus(Integer estatus);

	Optional<Notificacion> findByIdAndEstatus(Integer id, Integer estatus);

	long countByLeidoAndEstatus(Boolean leido, Integer estatus);

	List<Notificacion> findTop5ByLeidoAndEstatusOrderByFechaEnvioDescIdDesc(Boolean leido, Integer estatus);
}