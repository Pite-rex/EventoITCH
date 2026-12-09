package reyes.itch.security;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class AccesoPorModulo {

	public record Modulo(String nombre, List<String> roles) {
	}

	private static final List<String> STAFF = List.of("ORGANIZADOR", "ADMINISTRADOR");
	private static final List<String> ADMIN = List.of("ADMINISTRADOR");
	private static final List<String> STAFF_DOCENTE = List.of("ORGANIZADOR", "ADMINISTRADOR", "DOCENTE");

	public static final Map<String, Modulo> MODULOS_POR_NOMBRE = Map.ofEntries(
			Map.entry("/panel", new Modulo("Panel de control", STAFF)),
			Map.entry("/evento", new Modulo("Eventos", STAFF)),
			Map.entry("/categoria", new Modulo("Categorías", STAFF)),
			Map.entry("/espacio", new Modulo("Espacios", STAFF)), Map.entry("/agenda", new Modulo("Agenda", STAFF)),
			Map.entry("/diaexcepcional", new Modulo("Días excepcionales", ADMIN)),
			Map.entry("/inscripcion", new Modulo("Inscripciones", STAFF)),
			Map.entry("/asistencia", new Modulo("Asistencia", STAFF_DOCENTE)),
			Map.entry("/qr", new Modulo("Códigos QR", STAFF)),
			Map.entry("/notificacion", new Modulo("Notificaciones", STAFF)),
			Map.entry("/reporte", new Modulo("Reportes", STAFF)), Map.entry("/clima", new Modulo("Clima", STAFF)),
			Map.entry("/usuario", new Modulo("Usuarios y roles", ADMIN)),
			Map.entry("/solicitudes", new Modulo("Solicitudes", ADMIN)));

	private AccesoPorModulo() {
	}

	public static Optional<Modulo> desdeRuta(String ruta) {
		if (ruta == null) {
			return Optional.empty();
		}
		return MODULOS_POR_NOMBRE.entrySet().stream()
				.filter(e -> ruta.equals(e.getKey()) || ruta.startsWith(e.getKey() + "/")).map(Map.Entry::getValue)
				.findFirst();
	}
}