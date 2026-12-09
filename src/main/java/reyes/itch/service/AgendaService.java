package reyes.itch.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reyes.itch.model.Agenda;
import reyes.itch.model.Espacio;
import reyes.itch.model.Evento;
import reyes.itch.repository.AgendaRepository;

@Service
public class AgendaService {

	private final AgendaRepository repo;
	private final EspacioService espacioService;
	private final EventoService eventoService;
	private final DiaExcepcionalService diaExcepcionalService;

	@Value("${app.agenda.permitir-fechas-pasadas:false}")
	private boolean permitirFechasPasadas;

	public AgendaService(AgendaRepository repo, EspacioService espacioService, EventoService eventoService,
			DiaExcepcionalService diaExcepcionalService) {
		this.repo = repo;
		this.espacioService = espacioService;
		this.eventoService = eventoService;
		this.diaExcepcionalService = diaExcepcionalService;
	}

	public List<Agenda> buscar(LocalDate fecha, LocalDate desde, LocalDate hasta, LocalTime hora, LocalTime horaDesde,
			LocalTime horaHasta, String evento, String espacio) {
		return repo.findByEstatus(1).stream()
				// un día específico: el día cae dentro del rango de la agenda
				.filter(a -> fecha == null || (!fecha.isBefore(a.getFechaInicio()) && !fecha.isAfter(a.getFechaFin())))
				// rango de fechas: la agenda ocurre (aunque sea en parte) dentro del rango
				.filter(a -> desde == null || !a.getFechaFin().isBefore(desde))
				.filter(a -> hasta == null || !a.getFechaInicio().isAfter(hasta))
				.filter(a -> hora == null || (!hora.isBefore(a.getHoraInicio()) && !hora.isAfter(a.getHoraFin())))
				.filter(a -> horaDesde == null || !a.getHoraInicio().isBefore(horaDesde))
				.filter(a -> horaHasta == null || !a.getHoraFin().isAfter(horaHasta))
				.filter(a -> evento == null || evento.isBlank()
						|| a.getEvento().getTitulo().toLowerCase().contains(evento.toLowerCase()))
				.filter(a -> espacio == null || espacio.isBlank()
						|| a.getEspacio().getNombre().toLowerCase().contains(espacio.toLowerCase()))
				.sorted(Comparator.comparing(Agenda::getFechaInicio).thenComparing(Agenda::getHoraInicio)).toList();
	}

	public Optional<Agenda> buscarPorId(Integer id) {
		return repo.findByIdAndEstatus(id, 1);
	}

	/** Devuelve null si se guardó bien, o el mensaje de error. */
	public String guardar(Agenda a) {
		if (a.getFechaFin().isBefore(a.getFechaInicio())) {
			return "La fecha de fin no puede ser anterior a la fecha de inicio.";
		}
		if (!a.getHoraFin().isAfter(a.getHoraInicio())) {
			return "La hora de fin debe ser posterior a la hora de inicio.";
		}

		String errorTiempo = validarFechaHoraNoPasada(a);
		if (errorTiempo != null) {
			return errorTiempo;
		}
		String errorDias = validarDiasHabiles(a);
		if (errorDias != null) {
			return errorDias;
		}

		Evento evento = eventoService.buscarPorId(a.getEvento().getId()).orElse(null);
		if (evento == null) {
			return "El evento seleccionado no existe.";
		}

		// Lugar: el elegido en el formulario (se propone el del evento); si no hay, el
		// del evento
		Espacio espacio;
		if (a.getEspacio() != null && a.getEspacio().getId() != null) {
			espacio = espacioService.buscarPorId(a.getEspacio().getId()).orElse(null);
			if (espacio == null) {
				return "El lugar seleccionado no existe o está inactivo.";
			}
		} else {
			espacio = evento.getEspacio();
			if (espacio == null || !Integer.valueOf(1).equals(espacio.getEstatus())) {
				return "El lugar del evento ya no está activo.";
			}
		}
		if (!"DISPONIBLE".equals(espacio.getEstado())) {
			return "El lugar \"" + espacio.getNombre() + "\" no está disponible (en mantenimiento).";
		}
		if (evento.getCupoMaximo() != null && espacio.getCapacidad() != null
				&& evento.getCupoMaximo() > espacio.getCapacidad()) {
			return "El lugar \"" + espacio.getNombre() + "\" tiene capacidad para " + espacio.getCapacidad()
					+ " personas y el evento tiene un cupo de " + evento.getCupoMaximo() + ".";
		}
		a.setEspacio(espacio);

		// Prevención de traslape: se cruzan las fechas Y se cruzan las horas
		if ("RESERVADO".equals(a.getEstadoDisponibilidad())) {
			List<Agenda> traslapes = repo.buscarTraslapes(espacio.getId(), a.getId(), a.getFechaInicio(), a.getFechaFin(),
					a.getHoraInicio(), a.getHoraFin());
			if (!traslapes.isEmpty()) {
				Agenda x = traslapes.get(0);
				return "El lugar ya está reservado del " + x.getFechaInicio() + " al " + x.getFechaFin() + ", de "
						+ x.getHoraInicio() + " a " + x.getHoraFin() + ", para el evento \""
						+ x.getEvento().getTitulo() + "\".";
			}
		}

		// Si es nuevo y ya existe uno idéntico eliminado, se reactiva
		if (a.getId() == null) {
			Optional<Agenda> existente = repo
					.findByEventoIdAndEspacioIdAndFechaInicioAndFechaFinAndHoraInicioAndHoraFin(a.getEvento().getId(),
							espacio.getId(), a.getFechaInicio(), a.getFechaFin(), a.getHoraInicio(), a.getHoraFin());
			if (existente.isPresent()) {
				Agenda x = existente.get();
				x.setEstadoDisponibilidad(a.getEstadoDisponibilidad());
				x.setEstatus(1);
				repo.save(x);
				return null;
			}
		}

		a.setEstatus(1);
		repo.save(a);
		return null;
	}

	/**
	 * Fecha mínima para el formulario: hoy en agendas nuevas; sin límite al editar
	 * o si se permite.
	 */
	public LocalDate fechaMinima(Agenda a) {
		return (permitirFechasPasadas || a.getId() != null) ? null : LocalDate.now();
	}

	/**
	 * Fechas de fin de semana activadas por el administrador, para el formulario.
	 */
	public List<String> fechasExcepcionales() {
		return diaExcepcionalService.fechasActivas().stream().sorted().map(LocalDate::toString).toList();
	}

	/**
	 * Ni la fecha ni la hora de inicio pueden ser pasadas (si se editó, solo se
	 * revisa si cambiaron).
	 */
	private String validarFechaHoraNoPasada(Agenda a) {
		if (permitirFechasPasadas) {
			return null;
		}
		Agenda previa = (a.getId() != null) ? repo.findById(a.getId()).orElse(null) : null;
		boolean cambioInicio = previa == null || !a.getFechaInicio().equals(previa.getFechaInicio())
				|| !a.getHoraInicio().equals(previa.getHoraInicio());
		if (!cambioInicio) {
			return null;
		}

		LocalDate hoy = LocalDate.now();
		LocalTime ahora = LocalTime.now().withSecond(0).withNano(0);
		if (a.getFechaInicio().isBefore(hoy)) {
			return "La fecha de inicio no puede ser anterior a hoy (" + hoy + ").";
		}
		if (a.getFechaInicio().equals(hoy) && a.getHoraInicio().isBefore(ahora)) {
			return "La hora de inicio ya pasó (son las " + ahora + ").";
		}
		return null;
	}

	/**
	 * No se agenda en sábado ni domingo, salvo los días que activó el
	 * administrador.
	 */
	private String validarDiasHabiles(Agenda a) {
		Set<LocalDate> excepciones = diaExcepcionalService.fechasActivas();
		for (LocalDate f : List.of(a.getFechaInicio(), a.getFechaFin())) {
			if (DiaExcepcionalService.esFinDeSemana(f) && !excepciones.contains(f)) {
				String dia = f.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es-MX"));
				return "No se agendan eventos en sábado ni domingo (" + dia + " " + f
						+ "). Si es una excepción, pide al administrador que active ese día.";
			}
		}
		return null;
	}

	public void eliminar(Integer id) {
		repo.findById(id).ifPresent(a -> {
			a.setEstatus(0); // borrado lógico
			repo.save(a);
		});
	}

	public List<Agenda> listar() {
		return repo.findByEstatus(1);
	}

	/**
	 * Días en que ocurre el evento (sin fines de semana, salvo los activados por el
	 * administrador).
	 */
	public List<LocalDate> diasDelEvento(Integer eventoId) {
		Set<LocalDate> excepciones = diaExcepcionalService.fechasActivas();
		Set<LocalDate> dias = new TreeSet<>();
		for (Agenda a : repo.findByEventoIdAndEstatus(eventoId, 1)) {
			if (!"RESERVADO".equals(a.getEstadoDisponibilidad()) || a.getFechaInicio() == null
					|| a.getFechaFin() == null) {
				continue;
			}
			for (LocalDate d = a.getFechaInicio(); !d.isAfter(a.getFechaFin()); d = d.plusDays(1)) {
				if (!DiaExcepcionalService.esFinDeSemana(d) || excepciones.contains(d)) {
					dias.add(d);
				}
			}
		}
		return new ArrayList<>(dias);
	}

	/** Reservas de eventos presentes y futuros, para la cartelera pública. */
	public List<Agenda> vigentes() {
		LocalDate hoy = LocalDate.now();
		return repo.findByEstatus(1).stream().filter(a -> "RESERVADO".equals(a.getEstadoDisponibilidad()))
				.filter(a -> a.getFechaInicio() != null && a.getFechaFin() != null && !a.getFechaFin().isBefore(hoy))
				.filter(a -> a.getEvento() != null && Integer.valueOf(1).equals(a.getEvento().getEstatus()))
				.sorted(Comparator.comparing(Agenda::getFechaInicio).thenComparing(Agenda::getHoraInicio)).toList();
	}

	public List<Agenda> agendasDelDia(Integer eventoId, LocalDate fecha) {
		return repo.findByEventoIdAndEstatus(eventoId, 1).stream()
				.filter(a -> "RESERVADO".equals(a.getEstadoDisponibilidad()))
				.filter(a -> a.getFechaInicio() != null && a.getFechaFin() != null
						&& !fecha.isBefore(a.getFechaInicio()) && !fecha.isAfter(a.getFechaFin()))
				.toList();
	}
}