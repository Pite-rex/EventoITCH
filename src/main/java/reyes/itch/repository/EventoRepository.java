package reyes.itch.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Evento;

public interface EventoRepository extends JpaRepository<Evento, Integer> {

    List<Evento> findByEstatus(Integer estatus);

    List<Evento> findByTituloContainingIgnoreCaseAndEstatus(String titulo, Integer estatus);

    List<Evento> findByEspacioNombreContainingIgnoreCaseAndEstatus(String lugar, Integer estatus);

    Optional<Evento> findByIdAndEstatus(Integer id, Integer estatus);

    Optional<Evento> findByTituloIgnoreCase(String titulo);
}