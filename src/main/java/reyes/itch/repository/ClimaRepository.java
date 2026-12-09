package reyes.itch.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Clima;

public interface ClimaRepository extends JpaRepository<Clima, Integer> {

    Optional<Clima> findFirstByEventoIdAndEstatusOrderByFechaConsultaDesc(Integer eventoId, Integer estatus);
}