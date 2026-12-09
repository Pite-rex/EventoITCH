package reyes.itch.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import reyes.itch.model.Agenda;

public interface AgendaRepository extends JpaRepository<Agenda, Integer> {

	List<Agenda> findByEstatus(Integer estatus);

	List<Agenda> findByEventoIdAndEstatus(Integer eventoId, Integer estatus);

	Optional<Agenda> findByIdAndEstatus(Integer id, Integer estatus);

	// Para revisar traslapes: todas las reservas activas de un espacio
	List<Agenda> findByEspacioIdAndEstatus(Integer espacioId, Integer estatus);

	@org.springframework.data.jpa.repository.Query("SELECT a FROM Agenda a WHERE a.estatus = 1 AND a.estadoDisponibilidad = 'RESERVADO' AND a.espacio.id = :espacioId AND (:aId IS NULL OR a.id != :aId) AND a.fechaInicio <= :fechaFin AND a.fechaFin >= :fechaInicio AND a.horaInicio < :horaFin AND a.horaFin > :horaInicio")
	List<Agenda> buscarTraslapes(Integer espacioId, Integer aId, LocalDate fechaInicio, LocalDate fechaFin, LocalTime horaInicio, LocalTime horaFin);

	// Para reactivar un registro idéntico que fue "eliminado"
	Optional<Agenda> findByEventoIdAndEspacioIdAndFechaInicioAndFechaFinAndHoraInicioAndHoraFin(Integer eventoId,
			Integer espacioId, LocalDate fechaInicio, LocalDate fechaFin, LocalTime horaInicio, LocalTime horaFin);
}