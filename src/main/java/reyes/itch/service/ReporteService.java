package reyes.itch.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import reyes.itch.repository.AsistenciaRepository;

@Service
public class ReporteService {

	public static class ResumenEvento {
		private final Integer eventoId;
		private final String titulo;
		private final long totalAsistencias;

		public ResumenEvento(Integer eventoId, String titulo, long totalAsistencias) {
			this.eventoId = eventoId;
			this.titulo = titulo;
			this.totalAsistencias = totalAsistencias;
		}

		public Integer getEventoId() {
			return eventoId;
		}

		public String getTitulo() {
			return titulo;
		}

		public long getTotalAsistencias() {
			return totalAsistencias;
		}
	}

	public static class DetalleEstudiante {
		private final String nombreCompleto;
		private final String numeroControl;
		private final long diasAsistidos;

		public DetalleEstudiante(String nombreCompleto, String numeroControl, long diasAsistidos) {
			this.nombreCompleto = nombreCompleto;
			this.numeroControl = numeroControl;
			this.diasAsistidos = diasAsistidos;
		}

		public String getNombreCompleto() {
			return nombreCompleto;
		}

		public String getNumeroControl() {
			return numeroControl;
		}

		public long getDiasAsistidos() {
			return diasAsistidos;
		}
	}

	private final AsistenciaRepository repo;

	public ReporteService(AsistenciaRepository repo) {
		this.repo = repo;
	}

	/**
	 * Resumen por evento: cuántos asistieron según el rango de fechas y/o el evento
	 * elegido.
	 */
	public List<ResumenEvento> resumenPorEvento(LocalDate desde, LocalDate hasta, Integer eventoId) {
		List<ResumenEvento> lista = new ArrayList<>();
		for (Object[] fila : repo.resumenPorEvento(desde, hasta, eventoId)) {
			lista.add(new ResumenEvento((Integer) fila[0], (String) fila[1], (Long) fila[2]));
		}
		return lista;
	}

	/** Detalle de estudiantes de un evento, dentro del mismo rango de fechas. */
	public List<DetalleEstudiante> detallePorEvento(Integer eventoId, LocalDate desde, LocalDate hasta) {
		List<DetalleEstudiante> lista = new ArrayList<>();
		for (Object[] fila : repo.detallePorEvento(eventoId, desde, hasta)) {
			String nombre = fila[1] + (fila[2] != null ? " " + fila[2] : "");
			lista.add(new DetalleEstudiante(nombre, (String) fila[3], (Long) fila[4]));
		}
		return lista;
	}

	/** Total general de asistencias, sumando el resumen por evento. */
	public long total(List<ResumenEvento> resumen) {
		return resumen.stream().mapToLong(ResumenEvento::getTotalAsistencias).sum();
	}
}