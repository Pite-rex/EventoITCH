package reyes.itch.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reyes.itch.model.Agenda;
import reyes.itch.model.Asistencia;
import reyes.itch.model.Inscripcion;
import reyes.itch.repository.AsistenciaRepository;

@Service
public class AsistenciaService {

	// La asistencia se abre este tiempo antes de la hora de inicio del evento
	private static final int MINUTOS_ANTES = 30;

	/** Una celda de la tabla: un estudiante en un día. */
	public static class Celda {
		private final LocalDate fecha;
		private final Asistencia asistencia; // null si no hay asistencia
		private final boolean futura;
		private final boolean pasada;
		private final boolean editable; // se puede registrar o quitar en este momento

		public Celda(LocalDate fecha, Asistencia asistencia, boolean futura, boolean pasada, boolean editable) {
			this.fecha = fecha;
			this.asistencia = asistencia;
			this.futura = futura;
			this.pasada = pasada;
			this.editable = editable;
		}

		public LocalDate getFecha() {
			return fecha;
		}

		public Asistencia getAsistencia() {
			return asistencia;
		}

		public boolean isFutura() {
			return futura;
		}

		public boolean isPasada() {
			return pasada;
		}

		public boolean isEditable() {
			return editable;
		}
	}

	/** Una fila de la tabla: un estudiante con sus días. */
	public static class Fila {
		private final Inscripcion inscripcion;
		private final List<Celda> celdas;

		public Fila(Inscripcion inscripcion, List<Celda> celdas) {
			this.inscripcion = inscripcion;
			this.celdas = celdas;
		}

		public Inscripcion getInscripcion() {
			return inscripcion;
		}

		public List<Celda> getCeldas() {
			return celdas;
		}

		public long getTotalAsistencias() {
			return celdas.stream().filter(c -> c.getAsistencia() != null).count();
		}
	}

	private final AsistenciaRepository repo;
	private final InscripcionService inscripcionService;
	private final AgendaService agendaService;

	public AsistenciaService(AsistenciaRepository repo, InscripcionService inscripcionService,
			AgendaService agendaService) {
		this.repo = repo;
		this.inscripcionService = inscripcionService;
		this.agendaService = agendaService;
	}

	public long contarDelDia(LocalDate fecha) {
		return repo.countByFechaAndEstatus(fecha, 1);
	}

	// ---------- Ventana de horario ----------

	private static LocalTime apertura(LocalTime inicio) {
		return inicio.isBefore(LocalTime.of(0, MINUTOS_ANTES)) ? LocalTime.MIDNIGHT
				: inicio.minusMinutes(MINUTOS_ANTES);
	}

	/** true si, a esa hora, se puede tomar asistencia del evento en esa fecha. */
	private boolean ventanaAbierta(Integer eventoId, LocalDate fecha, LocalTime ahora) {
		return agendaService.agendasDelDia(eventoId, fecha).stream()
				.anyMatch(a -> !ahora.isBefore(apertura(a.getHoraInicio())) && !ahora.isAfter(a.getHoraFin()));
	}

	/**
	 * Horario en que se puede tomar asistencia hoy, o null si hoy el evento no
	 * tiene sesión.
	 */
	public String ventanaDeHoy(Integer eventoId) {
		LocalDate hoy = LocalDate.now();
		if (!agendaService.diasDelEvento(eventoId).contains(hoy)) {
			return null;
		}
		return agendaService.agendasDelDia(eventoId, hoy).stream()
				.map(a -> apertura(a.getHoraInicio()) + " a " + a.getHoraFin()).collect(Collectors.joining(" · "));
	}

	/**
	 * Valida que sea hoy y que la asistencia esté abierta. Lanza
	 * IllegalArgumentException si no.
	 */
	private void validarVentana(Integer eventoId, LocalDate fecha, LocalDate hoy) {
		if (!fecha.equals(hoy)) {
			throw error(
					"La asistencia solo se toma del día actual. " + "Para otros días, solicítalo al administrador.");
		}
		LocalTime ahora = LocalTime.now();
		if (ventanaAbierta(eventoId, fecha, ahora)) {
			return;
		}

		List<Agenda> agendas = agendaService.agendasDelDia(eventoId, fecha);
		LocalTime abre = agendas.stream().map(a -> apertura(a.getHoraInicio())).min(Comparator.naturalOrder())
				.orElse(null);
		LocalTime cierra = agendas.stream().map(Agenda::getHoraFin).max(Comparator.naturalOrder()).orElse(null);

		if (abre != null && ahora.isBefore(abre)) {
			throw error("Aún no se abre la asistencia: se puede registrar desde las " + abre + " (" + MINUTOS_ANTES
					+ " minutos antes del evento).");
		}
		if (cierra != null && ahora.isAfter(cierra)) {
			throw error("La asistencia ya se cerró: el evento terminó a las " + cierra + ".");
		}
		throw error("Fuera del horario del evento.");
	}

	// ---------- Tabla de asistencia ----------

	/**
	 * Arma la tabla: estudiantes inscritos en filas, días del evento en columnas.
	 */
	public List<Fila> matriz(Integer eventoId, List<LocalDate> dias, boolean esAdmin, boolean puedeEditar) {
		LocalDate hoy = LocalDate.now();
		boolean abiertaHoy = ventanaAbierta(eventoId, hoy, LocalTime.now());

		Map<String, Asistencia> porClave = new HashMap<>();
		for (Asistencia a : repo.findByEventoIdAndEstatus(eventoId, 1)) {
			porClave.put(a.getInscripcion().getId() + "_" + a.getFecha(), a);
		}

		List<Fila> filas = new ArrayList<>();
		for (Inscripcion i : inscripcionService.inscritos(eventoId)) {
			List<Celda> celdas = new ArrayList<>();
			for (LocalDate d : dias) {
				boolean futura = d.isAfter(hoy);
				boolean pasada = d.isBefore(hoy);
				// El admin edita cualquier día que no sea futuro; los demás, solo hoy y con la
				// ventana abierta
				boolean editable = puedeEditar && !futura && (esAdmin || (d.equals(hoy) && abiertaHoy));
				celdas.add(new Celda(d, porClave.get(i.getId() + "_" + d), futura, pasada, editable));
			}
			filas.add(new Fila(i, celdas));
		}

		filas.sort(Comparator.comparing((Fila f) -> f.getInscripcion().getEstudiante().getNombreCompleto(),
				String.CASE_INSENSITIVE_ORDER));
		return filas;
	}

	// ---------- Registrar y quitar ----------

	/**
	 * La usa el QR: siempre sigue las reglas normales (sin permisos de
	 * administrador).
	 */
	public Asistencia registrar(Integer inscripcionId, LocalDate fecha, String metodo) {
		return registrar(inscripcionId, fecha, metodo, false);
	}

	/**
	 * Registra la asistencia de un día. Lanza IllegalArgumentException si no es
	 * válida.
	 */
	@Transactional
	public Asistencia registrar(Integer inscripcionId, LocalDate fecha, String metodo, boolean esAdmin) {
		if (inscripcionId == null || fecha == null) {
			throw error("Faltan datos para registrar la asistencia.");
		}

		Inscripcion ins = inscripcionService.buscarPorId(inscripcionId)
				.orElseThrow(() -> error("La inscripción no existe."));
		if (!"INSCRITO".equals(ins.getEstado())) {
			throw error("Solo los estudiantes inscritos pueden registrar asistencia (estado actual: " + ins.getEstado()
					+ ").");
		}

		Integer eventoId = ins.getEvento().getId();
		if (!agendaService.diasDelEvento(eventoId).contains(fecha)) {
			throw error("El " + fecha + " no es un día del evento.");
		}

		LocalDate hoy = LocalDate.now();
		if (fecha.isAfter(hoy)) {
			throw error("No se puede registrar asistencia de un día que aún no llega.");
		}
		if (!esAdmin) {
			validarVentana(eventoId, fecha, hoy);
		}

		Asistencia a = repo.findByInscripcionIdAndFecha(inscripcionId, fecha).orElse(null);
		if (a != null && Integer.valueOf(1).equals(a.getEstatus())) {
			throw error("El estudiante ya tiene asistencia registrada el " + fecha + ".");
		}

		// Si había una asistencia eliminada ese día, se reactiva en lugar de duplicar
		if (a == null) {
			a = new Asistencia();
			a.setInscripcion(ins);
			a.setEvento(ins.getEvento());
			a.setEstudiante(ins.getEstudiante());
			a.setFecha(fecha);
		}
		a.setFechaHoraEntrada(fecha.equals(hoy) ? LocalDateTime.now() : fecha.atStartOfDay());
		a.setMetodoValidacion(metodo);
		a.setAsistio(true);
		a.setEstatus(1);
		return repo.save(a);
	}

	/**
	 * Borrado lógico de una asistencia. Fuera de la ventana, solo el administrador.
	 */
	@Transactional
	public void quitar(Integer id, boolean esAdmin) {
		Asistencia a = repo.findByIdAndEstatus(id, 1).orElse(null);
		if (a == null) {
			return;
		}
		if (!esAdmin) {
			validarVentana(a.getEvento().getId(), a.getFecha(), LocalDate.now());
		}
		a.setAsistio(false);
		a.setEstatus(0);
		repo.save(a);
	}

	private static IllegalArgumentException error(String mensaje) {
		return new IllegalArgumentException(mensaje);
	}
}