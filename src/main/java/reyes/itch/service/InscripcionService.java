package reyes.itch.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reyes.itch.model.Evento;
import reyes.itch.model.Inscripcion;
import reyes.itch.model.Usuario;
import reyes.itch.repository.InscripcionRepository;

@Service
public class InscripcionService {

	private final InscripcionRepository repo;
	private final EventoService eventoService;
	private final UsuarioService usuarioService;
	private final NotificacionService notificacionService;
	private final EntityManager entityManager;

	public InscripcionService(InscripcionRepository repo, EventoService eventoService, UsuarioService usuarioService,
			NotificacionService notificacionService, EntityManager entityManager) {
		this.repo = repo;
		this.eventoService = eventoService;
		this.usuarioService = usuarioService;
		this.notificacionService = notificacionService;
		this.entityManager = entityManager;
	}

	@Transactional(readOnly = true)
	public List<Inscripcion> buscar(Integer eventoId, String estado, String estudiante) {
		return repo.findByEstatus(1).stream().filter(i -> eventoId == null || i.getEvento().getId().equals(eventoId))
				.filter(i -> estado == null || estado.isBlank() || i.getEstado().equals(estado))
				.filter(i -> estudiante == null || estudiante.isBlank()
						|| i.getEstudiante().getNombreCompleto().toLowerCase().contains(estudiante.toLowerCase())
						|| (i.getEstudiante().getNumeroControl() != null && i.getEstudiante().getNumeroControl()
								.toLowerCase().contains(estudiante.toLowerCase())))
				.sorted(Comparator
						.comparing((Inscripcion i) -> i.getEvento().getTitulo(), String.CASE_INSENSITIVE_ORDER)
						.thenComparing(Inscripcion::getFechaInscripcion).thenComparing(Inscripcion::getId))
				.toList();
	}

	@Transactional(readOnly = true)
	public long contar(Integer eventoId, String estado) {
		return repo.countByEventoIdAndEstadoAndEstatus(eventoId, estado, 1);
	}

	@Transactional(readOnly = true)
	public List<Inscripcion> inscritos(Integer eventoId) {
		return repo.findByEventoIdAndEstadoAndEstatusOrderByFechaInscripcionAscIdAsc(eventoId, "INSCRITO", 1);
	}

	@Transactional(readOnly = true)
	public Optional<Inscripcion> buscarPorId(Integer id) {
		return repo.findByIdAndEstatus(id, 1);
	}

	@Transactional(readOnly = true)
	public Optional<Inscripcion> buscarPorEventoYEstudiante(Integer eventoId, Integer estudianteId) {
		return repo.findByEventoIdAndEstudianteId(eventoId, estudianteId);
	}

	@Transactional(readOnly = true)
	public List<Inscripcion> delEstudiante(Integer estudianteId) {
		return repo.findByEstatus(1).stream().filter(i -> i.getEstudiante().getId().equals(estudianteId))
				.sorted(Comparator.comparing(Inscripcion::getFechaInscripcion).reversed()).toList();
	}

	/**
	 * Inscribe al estudiante. Lanza IllegalArgumentException si algo no es válido.
	 */
	@Transactional
	public Inscripcion inscribir(Integer eventoId, Integer estudianteId) {
		if (eventoId == null || estudianteId == null) {
			throw new IllegalArgumentException("Selecciona el evento y el estudiante.");
		}

		Evento evento = entityManager.find(Evento.class, eventoId, LockModeType.PESSIMISTIC_WRITE)
				;
			if (evento == null) {
				throw new IllegalArgumentException("El evento no existe.");
			}
		if ("CANCELADO".equals(evento.getEstado()) || "FINALIZADO".equals(evento.getEstado())) {
			throw new IllegalArgumentException(
					"El evento está " + evento.getEstado().toLowerCase() + " y no admite inscripciones.");
		}

		Usuario estudiante = usuarioService.buscarPorId(estudianteId)
				.orElseThrow(() -> new IllegalArgumentException("El estudiante no existe."));
		if (!"ESTUDIANTE".equals(estudiante.getNombreTipo()) && !"INVITADO".equals(estudiante.getNombreTipo())) {
			throw new IllegalArgumentException("Solo estudiantes e invitados pueden inscribirse a un evento.");
		}

		// ¿Ya tiene un registro en este evento?
		Inscripcion existente = repo.findByEventoIdAndEstudianteId(eventoId, estudianteId).orElse(null);
		if (existente != null && Integer.valueOf(1).equals(existente.getEstatus())
				&& !"CANCELADO".equals(existente.getEstado())) {
			throw new IllegalArgumentException("El estudiante ya está "
					+ ("INSCRITO".equals(existente.getEstado()) ? "inscrito" : "en la lista de espera")
					+ " en este evento.");
		}

		// Cupo: hay lugar si hay menos inscritos que el cupo y nadie esperando
		Integer cupo = evento.getCupoMaximo();
		long inscritos = contar(eventoId, "INSCRITO");
		long enEspera = contar(eventoId, "EN_LISTA_ESPERA");
		boolean hayLugar = cupo == null || (inscritos < cupo && enEspera == 0);

		// Si se había cancelado (o eliminado), se reutiliza el registro y va al final
		// de la fila
		Inscripcion i = (existente != null) ? existente : new Inscripcion();
		i.setEvento(evento);
		i.setEstudiante(estudiante);
		i.setFechaInscripcion(LocalDateTime.now());
		i.setEstado(hayLugar ? "INSCRITO" : "EN_LISTA_ESPERA");
		i.setEstatus(1);
		Inscripcion guardada = repo.save(i);

		if (hayLugar) {
			notificacionService.notificar(estudiante, "Inscripción confirmada",
					"Tu lugar en el evento \"" + evento.getTitulo() + "\" está confirmado.");
		} else {
			notificacionService.notificar(estudiante, "En lista de espera", "El evento \"" + evento.getTitulo()
					+ "\" ya no tiene lugares. Quedaste en lista de espera " + "y te avisaremos si se libera uno.");
		}
		return guardada;
	}

	/**
	 * Cancela la inscripción. Devuelve a quienes pasaron de la lista de espera a
	 * inscritos.
	 */
	@Transactional
	public List<Inscripcion> cancelar(Integer id) {
		Inscripcion i = repo.findByIdAndEstatus(id, 1).orElse(null);
		if (i == null || "CANCELADO".equals(i.getEstado())) {
			return List.of();
		}
		boolean liberaLugar = "INSCRITO".equals(i.getEstado());
		i.setEstado("CANCELADO");
		repo.save(i);

		notificacionService.notificar(i.getEstudiante(), "Inscripción cancelada",
				"Tu inscripción al evento \"" + i.getEvento().getTitulo() + "\" fue cancelada.");

		return liberaLugar ? promover(i.getEvento()) : List.of();
	}

	/** Borrado lógico. Si era un inscrito, también libera su lugar. */
	@Transactional
	public List<Inscripcion> eliminar(Integer id) {
		Inscripcion i = repo.findByIdAndEstatus(id, 1).orElse(null);
		if (i == null) {
			return List.of();
		}
		boolean liberaLugar = "INSCRITO".equals(i.getEstado());
		i.setEstatus(0);
		repo.save(i);
		return liberaLugar ? promover(i.getEvento()) : List.of();
	}

	// Pasa de la lista de espera a inscritos mientras haya lugares, en orden de
	// llegada.
	private List<Inscripcion> promover(Evento evento) {
		List<Inscripcion> promovidos = new ArrayList<>();
		Integer cupo = evento.getCupoMaximo();
		if (cupo == null) {
			return promovidos;
		}
		long inscritos = contar(evento.getId(), "INSCRITO");
		List<Inscripcion> espera = repo.findByEventoIdAndEstadoAndEstatusOrderByFechaInscripcionAscIdAsc(evento.getId(),
				"EN_LISTA_ESPERA", 1);
		for (Inscripcion e : espera) {
			if (inscritos >= cupo) {
				break;
			}
			e.setEstado("INSCRITO");
			repo.save(e);
			promovidos.add(e);
			inscritos++;

			notificacionService.notificar(e.getEstudiante(), "Lugar confirmado",
					"Se liberó un lugar en el evento \"" + evento.getTitulo() + "\" y ahora estás inscrito.");
		}
		return promovidos;
	}

	public long contarPorEstado(String estado) {
		return repo.countByEstadoAndEstatus(estado, 1);
	}
}