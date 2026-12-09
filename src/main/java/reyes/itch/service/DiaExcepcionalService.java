package reyes.itch.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import reyes.itch.model.DiaExcepcional;
import reyes.itch.repository.AgendaRepository;
import reyes.itch.repository.DiaExcepcionalRepository;

@Service
public class DiaExcepcionalService {

	private final DiaExcepcionalRepository repo;
	private final AgendaRepository agendaRepo;

	public DiaExcepcionalService(DiaExcepcionalRepository repo, AgendaRepository agendaRepo) {
		this.repo = repo;
		this.agendaRepo = agendaRepo;
	}

	public static boolean esFinDeSemana(LocalDate fecha) {
		DayOfWeek d = fecha.getDayOfWeek();
		return d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY;
	}

	public List<DiaExcepcional> listar() {
		return repo.findByEstatusOrderByFechaAsc(1);
	}

	public Set<LocalDate> fechasActivas() {
		return repo.findByEstatus(1).stream().map(DiaExcepcional::getFecha).collect(Collectors.toSet());
	}

	/** Devuelve null si se guardó bien, o el mensaje de error. */
	public String guardar(LocalDate fecha, String motivo) {
		if (fecha == null) {
			return "Elige una fecha.";
		}
		if (fecha.isBefore(LocalDate.now())) {
			return "No se puede activar un día que ya pasó.";
		}
		if (!esFinDeSemana(fecha)) {
			return "Solo se pueden activar sábados y domingos.";
		}

		DiaExcepcional existente = repo.findByFecha(fecha).orElse(null);
		if (existente != null && Integer.valueOf(1).equals(existente.getEstatus())) {
			return "Ese día ya está activado.";
		}

		// Si existía desactivado, se reactiva en lugar de duplicar
		DiaExcepcional d = (existente != null) ? existente : new DiaExcepcional();
		d.setFecha(fecha);
		d.setMotivo(motivo);
		d.setEstatus(1);
		repo.save(d);
		return null;
	}

	//	Borrado lógico.
	public String eliminar(Integer id) {
		DiaExcepcional d = repo.findById(id).orElse(null);
		if (d == null) {
			return null;
		}
		LocalDate f = d.getFecha();
		boolean hayAgenda = agendaRepo.findByEstatus(1).stream().anyMatch(a -> a.getFechaInicio() != null
				&& a.getFechaFin() != null && !f.isBefore(a.getFechaInicio()) && !f.isAfter(a.getFechaFin()));
		if (hayAgenda) {
			return "Hay eventos agendados el " + f + ". No se puede desactivar ese día.";
		}
		d.setEstatus(0);
		repo.save(d);
		return null;
	}
}