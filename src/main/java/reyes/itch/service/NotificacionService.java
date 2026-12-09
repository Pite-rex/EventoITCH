package reyes.itch.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reyes.itch.model.Evento;
import reyes.itch.model.Inscripcion;
import reyes.itch.model.Notificacion;
import reyes.itch.model.Usuario;
import reyes.itch.repository.InscripcionRepository;
import reyes.itch.repository.NotificacionRepository;

@Service
public class NotificacionService {

	private final NotificacionRepository repo;
	private final InscripcionRepository inscripcionRepo;

	public NotificacionService(NotificacionRepository repo, InscripcionRepository inscripcionRepo) {
		this.repo = repo;
		this.inscripcionRepo = inscripcionRepo;
	}

	/** estado: "NOLEIDAS", "LEIDAS" o vacío (todas). */
	public List<Notificacion> buscar(Integer usuarioId, String estado) {
		return repo.findByEstatus(1).stream().filter(n -> usuarioId == null || n.getUsuario().getId().equals(usuarioId))
				.filter(n -> estado == null || estado.isBlank() || ("NOLEIDAS".equals(estado) && !n.getLeido())
						|| ("LEIDAS".equals(estado) && n.getLeido()))
				.sorted(Comparator.comparing(Notificacion::getFechaEnvio).reversed()
						.thenComparing(Comparator.comparing(Notificacion::getId).reversed()))
				.toList();
	}

	public long contarNoLeidas() {
		return repo.countByLeidoAndEstatus(false, 1);
	}

	public List<Notificacion> recientesNoLeidas() {
		return repo.findTop5ByLeidoAndEstatusOrderByFechaEnvioDescIdDesc(false, 1);
	}

	/** Crea una notificación de sistema para un usuario. */
	public Notificacion notificar(Usuario usuario, String titulo, String mensaje) {
		Notificacion n = new Notificacion();
		n.setUsuario(usuario);
		n.setTitulo(titulo);
		n.setMensaje(mensaje);
		n.setTipo("SISTEMA");
		n.setFechaEnvio(LocalDateTime.now());
		n.setLeido(false);
		n.setEstatus(1);
		return repo.save(n);
	}

	/**
	 * Avisa a todos los inscritos y en lista de espera del evento. Devuelve a
	 * cuántos avisó.
	 */
	public int notificarInscritosDelEvento(Evento evento, String titulo, String mensaje) {
		int total = 0;
		for (Inscripcion i : inscripcionRepo.findByEventoIdAndEstatus(evento.getId(), 1)) {
			if ("CANCELADO".equals(i.getEstado())) {
				continue;
			}
			notificar(i.getEstudiante(), titulo, mensaje);
			total++;
		}
		return total;
	}

	@Transactional
	public void marcarLeida(Integer id) {
		repo.findByIdAndEstatus(id, 1).ifPresent(n -> {
			n.setLeido(true);
			repo.save(n);
		});
	}

	/**
	 * Marca como leídas las notificaciones (de un usuario, o de todos si es null).
	 */
	@Transactional
	public int marcarTodasLeidas(Integer usuarioId) {
		List<Notificacion> pendientes = repo.findByEstatus(1).stream().filter(n -> !n.getLeido())
				.filter(n -> usuarioId == null || n.getUsuario().getId().equals(usuarioId)).toList();
		pendientes.forEach(n -> n.setLeido(true));
		repo.saveAll(pendientes);
		return pendientes.size();
	}

	@Transactional
	public void eliminar(Integer id) {
		repo.findByIdAndEstatus(id, 1).ifPresent(n -> {
			n.setEstatus(0); // borrado lógico
			repo.save(n);
		});
	}
}