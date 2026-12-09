package reyes.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Inscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Integer> {

    @EntityGraph(attributePaths = {"evento", "estudiante"})
    List<Inscripcion> findByEstatus(Integer estatus);

    @EntityGraph(attributePaths = {"evento", "estudiante"})
    Optional<Inscripcion> findByIdAndEstatus(Integer id, Integer estatus);

    long countByEstadoAndEstatus(String estado, Integer estatus);

    Optional<Inscripcion> findByEventoIdAndEstudianteId(Integer eventoId, Integer estudianteId);

    long countByEventoIdAndEstadoAndEstatus(Integer eventoId, String estado, Integer estatus);

    @EntityGraph(attributePaths = {"evento", "estudiante"})
    List<Inscripcion> findByEventoIdAndEstatus(Integer eventoId, Integer estatus);

    @EntityGraph(attributePaths = {"evento", "estudiante"})
    List<Inscripcion> findByEventoIdAndEstadoAndEstatusOrderByFechaInscripcionAscIdAsc(
            Integer eventoId, String estado, Integer estatus);
}